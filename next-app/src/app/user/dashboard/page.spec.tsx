import {render, screen} from "@testing-library/react"
import {getServerSession} from "next-auth"
import DashboardPage from "@/app/user/dashboard/page"

jest.mock("next-auth", () => ({
    getServerSession: jest.fn()
}))

jest.mock("@/auth/authOptions", () => ({
    __esModule: true,
    default: {}
}))

jest.mock("@/components/Hero", () => {
    const React = require("react")
    return {
        __esModule: true,
        default: ({title, lead}: {title: string, lead: string}) => React.createElement(
            React.Fragment,
            null,
            React.createElement("h1", null, title),
            React.createElement("p", null, lead)
        )
    }
})

jest.mock("@/app/user/dashboard/components/ProfileCard", () => {
    const React = require("react")
    return {
        __esModule: true,
        default: ({nonVicxUserInfo}: {
            nonVicxUserInfo?: {
                username: string
                name: string
                email: string
                image?: string
            }
        }) => React.createElement(
            "div",
            {"data-testid": "profile-card"},
            nonVicxUserInfo?.username ?? "Vicx profile"
        )
    }
})

jest.mock("@/app/user/dashboard/components/UpdatePasswordForm", () => {
    const React = require("react")
    return {
        __esModule: true,
        default: () => React.createElement("div", null, "Password form")
    }
})

const mockGetServerSession = getServerSession as jest.Mock

describe("DashboardPage", () => {
    beforeEach(() => {
        jest.clearAllMocks()
    })

    it("viser standardhilsen når det ikke finnes en sesjon", async () => {
        mockGetServerSession.mockResolvedValueOnce(null)

        render(await DashboardPage())

        expect(screen.getByRole("heading", {name: "Greetings User"})).toBeInTheDocument()
        expect(screen.queryByTestId("profile-card")).not.toBeInTheDocument()
        expect(screen.queryByText("Password form")).not.toBeInTheDocument()
    })

    it("viser GitHub-informasjon for en bruker uten Vicx-rolle", async () => {
        mockGetServerSession.mockResolvedValueOnce({
            user: {
                id: "github-user",
                name: "GitHub User",
                email: "github@example.com",
                image: "https://example.com/avatar.png",
                roles: ["GITHUB_USER"]
            }
        })

        render(await DashboardPage())

        expect(screen.getByRole("heading", {name: "Greetings GitHub User"})).toBeInTheDocument()
        expect(screen.getByText(/cannot be modified here/)).toBeInTheDocument()
        expect(screen.getByTestId("profile-card")).toHaveTextContent("github-user")
        expect(screen.queryByText("Password form")).not.toBeInTheDocument()
    })

    it("viser Vicx-velkomst og passordskjema for en Vicx-bruker", async () => {
        mockGetServerSession.mockResolvedValueOnce({
            user: {
                id: "vicx-user",
                name: "Vicx User",
                email: "vicx@example.com",
                roles: ["USER"]
            }
        })

        render(await DashboardPage())

        expect(screen.getByRole("heading", {name: "Greetings Vicx User"})).toBeInTheDocument()
        expect(screen.getByText(/manage and update your account details/)).toBeInTheDocument()
        expect(screen.getByTestId("profile-card")).toHaveTextContent("Vicx profile")
        expect(screen.getByText("Password form")).toBeInTheDocument()
    })
})
