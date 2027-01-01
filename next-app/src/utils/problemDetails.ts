export type ApiProblemDetails = {
    detail: string
    validationErrors: Record<string, string>
}

const GENERIC_ERROR_DETAIL = "An unexpected error occurred. Please try again."

/** Checks whether a value is a non-null, non-array object. */
const isRecord = (value: unknown): value is Record<string, unknown> =>
    typeof value === "object" && value !== null && !Array.isArray(value)

/** Checks whether every property value in an object is a string. */
const isStringRecord = (value: unknown): value is Record<string, string> =>
    isRecord(value) && Object.values(value).every((item) => typeof item === "string")

/** Extracts Problem Details fields and provides safe defaults when they are missing. */
export const parseProblemDetails = (value: unknown): ApiProblemDetails => {
    if (!isRecord(value)) {
        return {detail: GENERIC_ERROR_DETAIL, validationErrors: {}}
    }

    const detail = typeof value.detail === "string"
        ? value.detail
        : GENERIC_ERROR_DETAIL

    return {
        detail: detail.trim() ? detail : GENERIC_ERROR_DETAIL,
        validationErrors: isStringRecord(value.validationErrors) ? value.validationErrors : {},
    }
}
