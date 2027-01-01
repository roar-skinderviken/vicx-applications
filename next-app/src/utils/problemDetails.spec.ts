import {parseProblemDetails} from "@/utils/problemDetails"

describe("parseProblemDetails", () => {
    it("reads the detail and validation extension", () => {
        expect(parseProblemDetails({
            type: "about:blank",
            title: "Bad Request",
            status: 400,
            detail: "Validation failed",
            validationErrors: {username: "This name is in use"}
        })).toEqual({
            detail: "Validation failed",
            validationErrors: {username: "This name is in use"}
        })
    })

    it("uses a safe fallback when detail is missing", () => {
        expect(parseProblemDetails({title: "Bad Request", status: 400}).detail)
            .toBe("An unexpected error occurred. Please try again.")
    })

    it("does not expose an unexpected error message", () => {
        expect(parseProblemDetails(new Error("Internal implementation detail")).detail)
            .toBe("An unexpected error occurred. Please try again.")
    })
})
