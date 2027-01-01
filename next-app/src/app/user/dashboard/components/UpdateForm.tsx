"use client"

import React, {useState, useRef, useEffect} from "react"
import {DefaultValues, FormProvider, useForm, useWatch} from "react-hook-form"
import {yupResolver} from "@hookform/resolvers/yup"
import ButtonWithSpinner from "@/components/ButtonWithSpinner"
import ValidatedTextInput from "@/components/ValidatedTextInput"
import {Card, Button, HelperText} from "flowbite-react"
import {getSession} from "next-auth/react"
import {extractUserOrSignOut} from "@/auth/tokenUtils"
import * as yup from "yup"
import {parseProblemDetails} from "@/utils/problemDetails"

type UpdateFormProps<T extends yup.AnyObjectSchema> = {
    schema: T
    defaultValues: DefaultValues<yup.InferType<T>>
    fields: Array<{
        name: keyof yup.InferType<T>
        label: string
        type?: "text" | "password"
    }>
    endpoint: string
    cardTitle?: string
    onUpdateSuccess?: (message: string) => void | Promise<void>
    onCancel?: () => void
    resetFormAfterSubmit?: boolean
    showSuccessMessage?: boolean
}

/** Renders a schema-driven update form with field-level and API error feedback. */
const UpdateForm = <T extends yup.AnyObjectSchema>({
                                                       schema,
                                                       defaultValues,
                                                       fields,
                                                       endpoint,
                                                       cardTitle,
                                                       onUpdateSuccess,
                                                       onCancel,
                                                       resetFormAfterSubmit = false,
                                                       showSuccessMessage = true,
                                                   }: UpdateFormProps<T>) => {
    const [isLoading, setIsLoading] = useState(false)
    const [result, setResult] = useState<string>()
    const [validationErrors, setValidationErrors] = useState<Record<string, string>>()
    const [apiError, setApiError] = useState<string>()

    const methods = useForm<yup.InferType<T>>({
        resolver: yupResolver(schema),
        mode: "onChange",
        defaultValues,
    })

    const {handleSubmit, formState} = methods
    const watchedValues = useWatch({
        control: methods.control,
        name: undefined,
    })
    const prevWatchedValuesRef = useRef<yup.InferType<T>>(defaultValues)

    const isSubmitDisabled =
        !formState.isValid || JSON.stringify(watchedValues) === JSON.stringify(defaultValues)

    useEffect(() => {
        if (JSON.stringify(watchedValues) !== JSON.stringify(prevWatchedValuesRef.current)) {
            setValidationErrors(undefined)
            setApiError(undefined)
            prevWatchedValuesRef.current = watchedValues
        }
    }, [watchedValues])

    /** Submits the form and maps Problem Details into field or API feedback. */
    const onSubmit = async (formData: yup.InferType<T>) => {
        setIsLoading(true)
        setResult(undefined)
        setValidationErrors(undefined)
        setApiError(undefined)

        getSession()
            .then(extractUserOrSignOut)
            .then(() =>
                fetch(endpoint, {
                    method: "PATCH",
                    headers: {"Content-Type": "application/json"},
                    body: JSON.stringify(formData),
                })
            )
            .then(async (response) => {
                if (!response.ok) throw await response.json()
                return response.text()
            })
            .then(async (data) => {
                if (onUpdateSuccess) {
                    await onUpdateSuccess(data)
                } else {
                    setResult(data)
                }
                if (resetFormAfterSubmit) methods.reset(defaultValues)
            })
            .catch((error) => {
                const problem = parseProblemDetails(error)
                const hasValidationErrors = Object.keys(problem.validationErrors).length > 0
                setValidationErrors(hasValidationErrors ? problem.validationErrors : undefined)
                setApiError(hasValidationErrors ? undefined : problem.detail)
            })
            .finally(() => setIsLoading(false))
    }

    return (
        <Card className="max-w-md sm:max-w-lg md:max-w-xl lg:max-w-2xl m-2 w-full">
            {result && showSuccessMessage && (
                <>
                    <h2 className="text-xl font-semibold text-gray-800 text-center flex items-center justify-center gap-2">
                        <span className="text-green-500">✓</span>
                        {result}
                    </h2>
                    <p className="text-center text-gray-700">
                        Please log out and log back in to see the changes take effect.
                    </p>
                </>
            )}
            {cardTitle && <h5 className="text-2xl tracking-tight text-gray-900 dark:text-white">{cardTitle}</h5>}
            <FormProvider {...methods}>
                <form onSubmit={handleSubmit(onSubmit)} className="grid gap-4">
                    {apiError && (
                        <div role="alert">
                            <HelperText color="failure">{apiError}</HelperText>
                        </div>
                    )}
                    {fields.map((field) => (
                        <ValidatedTextInput
                            key={String(field.name)}
                            label={field.label}
                            name={String(field.name)}
                            type={field.type || "text"}
                            errorMessage={validationErrors?.[field.name as string]}
                        />
                    ))}
                    <div className="flex items-center justify-center gap-2">
                        <ButtonWithSpinner
                            buttonText={onUpdateSuccess ? "Save" : "Submit"}
                            isLoading={isLoading}
                            disabled={isSubmitDisabled}
                            className="w-24"
                        />
                        {onCancel && <Button onClick={onCancel}>Cancel</Button>}
                    </div>
                </form>
            </FormProvider>
        </Card>
    )
}

export default UpdateForm
