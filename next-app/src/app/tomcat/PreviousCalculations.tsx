"use client"

import {Checkbox, HelperText, Label, Table, TableBody, TableCell, TableHead, TableHeadCell, TableRow} from "flowbite-react"
import {CalculationResult} from "@/app/tomcat/CalculatorFormAndResult"
import {ChangeEvent, useEffect, useState} from "react"
import ButtonWithSpinner from "@/components/ButtonWithSpinner"

export const formatDate = (date: Date) =>
    new Intl.DateTimeFormat('en-US', {
        dateStyle: 'medium',
        timeStyle: 'short'
    }).format(new Date(date))

export const formatCalculation = (calculation: CalculationResult) => {
    const operation = calculation.operation === "PLUS" ? "+" : "-"

    return `${calculation.firstValue} ${operation} ${calculation.secondValue} = ${calculation.result}`
}

/** Displays calculation history and actions for paging or deleting selected rows. */
const PreviousCalculations = (
    {
        calculations,
        username,
        hasMorePages = false,
        onDelete = () => {
        },
        onFetchMore = () => {
        }
    }: {
        calculations: CalculationResult[],
        username?: string,
        hasMorePages?: boolean
        onDelete?: (idsToDelete: number[]) => void | Promise<void>
        onFetchMore?: () => void | Promise<void>
    }) => {
    const [selectedItems, setSelectedItems] = useState<number[]>([])
    const [isLoadingDeleteItems, setIsLoadingDeleteItems] = useState(false)
    const [isLoadingFetchMore, setIsLoadingFetchMore] = useState(false)
    const [actionError, setActionError] = useState<string>()

    useEffect(() => {
        const reset = () => {
            setSelectedItems([])
        }

        const timeout = setTimeout(reset, 0)

        return () => clearTimeout(timeout)
    }, [calculations])

    const isAllSelected = selectedItems.length > 0 && calculations
        .filter(it => it.username === username)
        .every(it => selectedItems.includes(it.id))

    const handleCheckboxChange = (event: ChangeEvent<HTMLInputElement>) => {
        const {checked, value} = event.target
        const numericValue = Number(value)

        setSelectedItems(prev =>
            checked
                ? [...prev, numericValue]
                : prev.filter(it => it !== numericValue)
        )
    }

    const handleSelectAllChange = (event: ChangeEvent<HTMLInputElement>) =>
        setSelectedItems(event.target.checked
            ? calculations
                .filter(it => it.username === username)
                .map(it => it.id)
            : []
        )

    /** Deletes selected calculations and reports failures while resetting the spinner. */
    const handleDeleteSelected = async () => {
        setActionError(undefined)
        setIsLoadingDeleteItems(true)
        try {
            await onDelete(selectedItems)
        } catch {
            setActionError("Could not complete the request. Please try again.")
        } finally {
            setIsLoadingDeleteItems(false)
        }
    }

    /** Fetches the next page and reports failures while resetting the spinner. */
    const handleFetchMore = async () => {
        setActionError(undefined)
        setIsLoadingFetchMore(true)
        try {
            await onFetchMore()
        } catch {
            setActionError("Could not complete the request. Please try again.")
        } finally {
            setIsLoadingFetchMore(false)
        }
    }

    if (calculations.length < 1) return <></>

    return (
        <div className="mt-8">
            {actionError && (
                <div role="alert" className="mb-3">
                    <HelperText color="failure">{actionError}</HelperText>
                </div>
            )}
            <div className="relative flex flex-col md:flex-row items-center md:justify-center mb-3">
                <h3 className="text-base font-semibold text-gray-700 mb-2 md:mb-0">
                    Previous results on this server
                </h3>

                {username && (
                    <ButtonWithSpinner
                        buttonText="Delete selected"
                        type="button"
                        isLoading={isLoadingDeleteItems}
                        disabled={!selectedItems.length}
                        onClick={handleDeleteSelected}
                        className="sm:absolute sm:left-4"
                        size="sm"/>
                )}
            </div>

            <div className="overflow-x-auto">
                <Table hoverable>
                    <TableHead>
                        <TableRow>
                            {username && (
                                <TableHeadCell className="p-4">
                                    <div className="flex items-center gap-2">
                                        <Checkbox
                                            id="selectAll"
                                            checked={isAllSelected}
                                            disabled={!calculations.some(it => it.username === username)}
                                            onChange={handleSelectAllChange}
                                        />
                                        <Label
                                            htmlFor="selectAll"
                                            className="text-sm text-gray-500 dark:text-gray-400 sr-only sm:not-sr-only"
                                        >Select all</Label>
                                    </div>
                                </TableHeadCell>
                            )}
                            <TableHeadCell>Calculation</TableHeadCell>
                            <TableHeadCell>Username</TableHeadCell>
                            <TableHeadCell>Date</TableHeadCell>
                        </TableRow>
                    </TableHead>
                    <TableBody className="divide-y divide-gray-200 dark:divide-gray-700">
                        {calculations.map((currentCalculation, index) => (
                            <TableRow
                                key={index}
                                className="bg-white dark:border-gray-700 dark:bg-gray-800">
                                {username && (
                                    <TableCell className="p-4">
                                        {username === currentCalculation.username &&
                                            <Checkbox
                                                value={currentCalculation.id}
                                                checked={selectedItems.some(it => it === currentCalculation.id)}
                                                onChange={handleCheckboxChange}
                                                data-testid={`checkbox-${currentCalculation.id}`}
                                            />
                                        }
                                    </TableCell>
                                )}
                                <TableCell className="whitespace-nowrap font-medium text-gray-900 dark:text-white">
                                    {formatCalculation(currentCalculation)}
                                </TableCell>
                                <TableCell>{currentCalculation.username || "Anonymous"}</TableCell>
                                <TableCell>{formatDate(currentCalculation.createdAt)}</TableCell>
                            </TableRow>
                        ))}
                    </TableBody>
                </Table>
            </div>

            {hasMorePages && (
                <div className="flex justify-center mt-4">
                    <ButtonWithSpinner
                        buttonText="Fetch more"
                        type="button"
                        isLoading={isLoadingFetchMore}
                        onClick={handleFetchMore}
                        className="flex items-center space-x-2"
                        size="sm"/>
                </div>
            )}
        </div>
    )
}

export default PreviousCalculations