import {render, screen} from "@testing-library/react"
import {getSession} from "next-auth/react"
import ProfileCard from "@/app/user/dashboard/components/ProfileCard"

jest.mock("next-auth/react", () => ({
    getSession: jest.fn()
}))

jest.mock("@/auth/tokenUtils", () => ({
    extractUserOrSignOut: jest.fn((session: unknown) => Promise.resolve(session))
}))

const mockGetSession = getSession as jest.Mock

describe("ProfileCard", () => {
    beforeEach(() => {
        jest.clearAllMocks()
        fetchMock.resetMocks()
        mockGetSession.mockResolvedValue({})
    })

    it("displays the detail from a ProblemDetail response when loading the user fails", async () => {
        const detail = "The profile service is temporarily unavailable"
        fetchMock.mockResponseOnce(
            JSON.stringify({
                type: "about:blank",
                title: "Service Unavailable",
                status: 503,
                detail
            }),
            {status: 503}
        )

        render(<ProfileCard/>)

        expect(await screen.findByRole("alert")).toHaveTextContent(detail)
    })
})
