"use client"

import {useState} from "react"
import {FormProvider, useForm, useWatch} from "react-hook-form"
import {yupResolver} from "@hookform/resolvers/yup"
import * as yup from "yup"
import ValidatedTextInput from "@/components/ValidatedTextInput"
import {InferType} from "yup"
import {getSession} from "next-auth/react"
import {hasOneOfRoles} from "@/utils/authUtils"
import PreviousCalculations from "@/app/tomcat/PreviousCalculations"
import ButtonWithSpinner from "@/components/ButtonWithSpinner"
import {extractUserOrSignOut} from "@/auth/tokenUtils"
import {HelperText} from "flowbite-react"
import {createClient, gql, fetchExchange} from "urql"

export const CALC_PUBLIC_GRAPHQL_URL = "/api/graphql/calculator"
export const CALC_RESTRICTED_GRAPHQL_URL = "/api/user/calculator"

const CALCULATION_ERROR_MESSAGE = "Could not complete the calculation. Please try again."
const HISTORY_ERROR_MESSAGE = "The calculation succeeded, but previous results could not be loaded."
const MIN_CALCULATOR_VALUE = -999_999_999
const MAX_CALCULATOR_VALUE = 999_999_999

enum CalculatorOperation {
    PLUS = 'PLUS',
    MINUS = 'MINUS'
}

export const createCalculationQuery = gql`
    mutation($firstValue: Int!, $secondValue: Int!, $operation: CalculatorOperation!) {
        createCalculation(firstValue: $firstValue, secondValue: $secondValue, operation: $operation) {
            firstValue
            secondValue
            operation
            result
        }
    }`

export const previousResultsQuery = gql`
    query($page: Int!) {
        getAllCalculations(page: $page) {
            page
            totalPages
            calculations {
                id
                firstValue
                secondValue
                operation
                result
                username
                createdAt
            }
        }
    }`

export const deleteCalculationsQuery = gql`
    mutation($ids: [Int!]!) {
        deleteCalculations(ids: $ids)
    }`

const publicApiClient = () => createClient({
    url: CALC_PUBLIC_GRAPHQL_URL,
    exchanges: [fetchExchange],
    preferGetMethod: false
})

const restrictedApiClient = () => createClient({
    url: CALC_RESTRICTED_GRAPHQL_URL,
    exchanges: [fetchExchange],
    preferGetMethod: false
})

const calculatorValueSchema = (label: string) =>
    yup
        .number()
        .typeError(`${label} must be a number`)
        .required(`${label} is required`)
        .integer(`${label} must be an integer`)
        .min(MIN_CALCULATOR_VALUE, `${label} must be at least ${MIN_CALCULATOR_VALUE}`)
        .max(MAX_CALCULATOR_VALUE, `${label} must be at most ${MAX_CALCULATOR_VALUE}`)

const calculatorYupSchema = yup.object({
    firstValue: calculatorValueSchema("First value"),
    secondValue: calculatorValueSchema("Second value"),
    operation: yup
        .string()
        .required("Operation is required"),
})

type CalculatorFormData = InferType<typeof calculatorYupSchema>

export interface CalculationResult extends CalculatorFormData {
    id: number
    result: number
    username?: string
    createdAt: Date
}

/** Runs calculations and manages the user's paginated calculation history. */
const CalculatorFormAndResult = () => {
    const [result, setResult] = useState<CalculationResult>()
    const [username, setUsername] = useState<string>()
    const [previousResults, setPreviousResults] = useState<CalculationResult[]>([])
    const [currentPreviousResultPage, setCurrentPreviousResultPage] = useState(0)
    const [hasMorePreviousResults, setHasMorePreviousResults] = useState(false)
    const [isLoading, setIsLoading] = useState<boolean>(false)
    const [apiError, setApiError] = useState<string>()

    const methods = useForm<CalculatorFormData>({
        resolver: yupResolver(calculatorYupSchema),
        mode: "onChange",
        defaultValues: {
            operation: "PLUS"
        },
    })

    const {handleSubmit, formState, register} = methods

    const operationFromForm = useWatch({
        control: methods.control,
        name: "operation"
    })

    /** Loads a page of prior calculations, optionally replacing the existing list. */
    const fetchPreviousCalculations = async (pageNumber: number, replaceResults = false) => {
        const response = await publicApiClient()
            .query(previousResultsQuery, {page: pageNumber}).toPromise()
        if (response.error || !response.data) {
            throw response.error ?? new Error("No calculation history was returned")
        }
        const innerResult = response.data.getAllCalculations
        setHasMorePreviousResults(innerResult.page < innerResult.totalPages - 1)
        setPreviousResults(prev => replaceResults ? innerResult.calculations : [...prev, ...innerResult.calculations])
    }

    /** Loads the next page and returns its request so callers can await completion. */
    const onFetchMore = async () => {
        const nextPage = currentPreviousResultPage + 1
        await fetchPreviousCalculations(nextPage)
        setCurrentPreviousResultPage(nextPage)
    }

    /** Deletes selected calculations and reloads the first page. */
    const onDeleteCallback = async (idsToDelete: number[]) => {
        const session = await getSession()
        const sessionUser = await extractUserOrSignOut(session)
        const hasUserRole = hasOneOfRoles(["USER", "GITHUB_USER"], sessionUser)
        if (!hasUserRole) {
            throw new Error("User not allowed to perform this operation")
        }

        const result = await restrictedApiClient()
            .mutation(deleteCalculationsQuery, {ids: idsToDelete})
            .toPromise()
        if (result.error) throw result.error

        setCurrentPreviousResultPage(0)
        await fetchPreviousCalculations(0, true)
    }

    /** Creates a calculation and waits for the initial history page to refresh. */
    const onSubmit = async (formData: CalculatorFormData) => {
        setIsLoading(true)
        setApiError(undefined)
        setResult(undefined)
        setCurrentPreviousResultPage(0)
        setPreviousResults([])

        try {
            const session = await getSession()
            const sessionUser = await extractUserOrSignOut(session)
            const hasUserRole = hasOneOfRoles(["USER", "GITHUB_USER"], sessionUser)
            if (hasUserRole) {
                setUsername(sessionUser.id || undefined)
            }

            const client = hasUserRole ? restrictedApiClient() : publicApiClient()
            const result = await client
                .mutation(createCalculationQuery, {
                    firstValue: formData.firstValue,
                    secondValue: formData.secondValue,
                    operation: formData.operation as CalculatorOperation
                })
                .toPromise()
            if (result.error) {
                setApiError(CALCULATION_ERROR_MESSAGE)
                return
            }

            setResult(result.data.createCalculation)
            try {
                await fetchPreviousCalculations(0)
            } catch {
                setApiError(HISTORY_ERROR_MESSAGE)
            }
        } catch {
            setApiError(CALCULATION_ERROR_MESSAGE)
        } finally {
            setIsLoading(false)
        }
    }

    return (
        <div className="container mx-auto my-10 text-center">
            {apiError && (
                <div role="alert" className="mb-4">
                    <HelperText color="failure">{apiError}</HelperText>
                </div>
            )}
            <div className="flex justify-center">
                <FormProvider {...methods}>
                    <form onSubmit={handleSubmit(onSubmit)} className="grid gap-4 max-w-md">
                        <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                            <ValidatedTextInput label="First Value" name="firstValue"/>
                            <ValidatedTextInput label="Second Value" name="secondValue"/>

                            <input type="hidden" {...register("operation")} />

                            <ButtonWithSpinner
                                disabled={!formState.isValid || isLoading}
                                buttonText="Add"
                                isLoading={isLoading && "PLUS" === operationFromForm}
                                onClick={() => methods.setValue("operation", "PLUS")}/>

                            <ButtonWithSpinner
                                disabled={!formState.isValid || isLoading}
                                buttonText="Subtract"
                                isLoading={isLoading && "MINUS" === operationFromForm}
                                onClick={() => methods.setValue("operation", "MINUS")}/>
                        </div>
                    </form>
                </FormProvider>
            </div>

            {result && (
                <div className="mt-6 p-6 bg-gray-50 border border-gray-200 rounded-lg shadow-xs">
                    <h2 className="text-xl font-semibold text-gray-800 text-center flex items-center justify-center gap-2">
                        <span className="text-green-500">✓</span>
                        Calculation Result
                    </h2>
                    <div className="mt-4 flex justify-center items-baseline text-3xl font-bold text-gray-700 ">
                        <span>{result.firstValue}</span>
                        <span className="mx-2 text-gray-500">
                            {result.operation === 'PLUS' ? '+' : '-'}
                        </span>
                        <span>{result.secondValue}</span>
                        <span className="mx-2 text-gray-500">=</span>
                        <span className="text-green-600">{result.result}</span>
                    </div>

                    {previousResults.length > 0 && (
                        <PreviousCalculations
                            username={username}
                            calculations={previousResults}
                            onDelete={onDeleteCallback}
                            hasMorePages={hasMorePreviousResults}
                            onFetchMore={onFetchMore}
                        />
                    )}
                </div>
            )}
        </div>
    )
}

export default CalculatorFormAndResult