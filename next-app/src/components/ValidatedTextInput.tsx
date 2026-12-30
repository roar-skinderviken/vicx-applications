"use client"

import {HelperText, Label, TextInput} from "flowbite-react"
import {useFormContext} from "react-hook-form"
import {HiCheck, HiExclamationCircle} from "react-icons/hi"

const InvisibleIcon = () => (
    <svg width="1em" height="1em" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg"
         style={{visibility: 'hidden'}}>
        <path d="M0 0h24v24H0z" fill="none"/>
    </svg>
)

const ValidatedTextInput = ({name, label, type = "text", errorMessage}: {
    name: string
    label?: string
    type?: string,
    errorMessage?: string
}) => {
    const {
        register,
        watch,
        formState: {
            errors
        }
    } = useFormContext()
    const value = watch(name)

    const fieldError = errors[name]?.message
    const helperText = errorMessage || (typeof fieldError === "string" ? fieldError : undefined)
    const helperTextId = `${name}-error`
    const color = helperText || errors[name] ? "failure" : "success"

    return (
        <div className="flex flex-col">
            {label && <Label
                htmlFor={name}
                className={`mb-1 text-left ${color === "failure" ? "text-red-500" : "text-gray-700"}`}
                color={color}
            >{label}</Label>}
            <TextInput
                id={name}
                data-testid={`${name}-input`}
                {...register(name)}
                color={color}
                rightIcon={
                    helperText
                        ? HiExclamationCircle
                        : value ? HiCheck : InvisibleIcon
                }
                type={type}
                sizing="md"
                aria-describedby={helperText ? helperTextId : undefined}
                aria-invalid={color === "failure"}
            />
            {helperText && <HelperText id={helperTextId} color="failure" className="font-medium text-left">
                {helperText}
            </HelperText>}
        </div>
    )
}

export default ValidatedTextInput