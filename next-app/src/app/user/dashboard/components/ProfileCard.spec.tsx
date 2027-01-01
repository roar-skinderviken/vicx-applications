import {act, fireEvent, render, screen} from "@testing-library/react"
import {getSession} from "next-auth/react"
import ProfileCard from "@/app/user/dashboard/components/ProfileCard"
import {changeInputValueByInput} from "@/testUtils"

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

    it("viser detaljen fra en Problem Details-respons når profilinnlasting feiler", async () => {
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

    it("viser profilfeltene når innlasting lykkes uten profilbilde", async () => {
        fetchMock.mockResponseOnce(JSON.stringify({
            username: "test-user",
            name: "Test User",
            email: "test@example.com",
            hasImage: false
        }))

        render(<ProfileCard/>)

        expect(await screen.findByText("test-user")).toBeInTheDocument()
        expect(screen.getByText("Test User")).toBeInTheDocument()
        expect(screen.getByText("test@example.com")).toBeInTheDocument()
        expect(screen.getByText("No Image")).toBeInTheDocument()
    })

    it("viser ekstern profil uten å hente eller tilby redigering", () => {
        render(<ProfileCard nonVicxUserInfo={{
            username: "github-user",
            name: "GitHub User",
            email: "github@example.com"
        }}/>)

        expect(screen.getByText("github-user")).toBeInTheDocument()
        expect(screen.getByText("GitHub User")).toBeInTheDocument()
        expect(screen.getByText("github@example.com")).toBeInTheDocument()
        expect(screen.queryByTitle("Edit name")).not.toBeInTheDocument()
        expect(fetchMock).not.toHaveBeenCalled()
    })

    it("åpner og lukker navneendring", async () => {
        fetchMock.mockResponseOnce(JSON.stringify({
            username: "test-user",
            name: "Test User",
            email: "test@example.com",
            hasImage: false
        }))

        render(<ProfileCard/>)

        fireEvent.click(await screen.findByTitle("Edit name"))
        expect(screen.getByRole("textbox", {name: "Name"})).toHaveValue("Test User")

        fireEvent.click(screen.getByRole("button", {name: "Cancel"}))
        expect(await screen.findByTitle("Edit name")).toBeInTheDocument()
    })

    it("oppdaterer profilvisningen etter vellykket navneendring", async () => {
        const originalProfile = {
            username: "test-user",
            name: "Test User",
            email: "test@example.com",
            hasImage: false
        }
        const updatedProfile = {...originalProfile, name: "Updated User"}
        fetchMock
            .mockResponseOnce(JSON.stringify(originalProfile))
            .mockResponseOnce("Name updated")
            .mockResponseOnce(JSON.stringify(updatedProfile))

        render(<ProfileCard/>)

        fireEvent.click(await screen.findByTitle("Edit name"))
        await changeInputValueByInput(screen.getByRole("textbox", {name: "Name"}), "Updated User")
        const saveButton = screen.getByRole("button", {name: "Save"})
        expect(saveButton).toBeEnabled()
        await act(() => fireEvent.click(saveButton))

        expect(await screen.findByText("Name updated")).toBeInTheDocument()
        expect(screen.getByText("Updated User")).toBeInTheDocument()
    })

    it("åpner og lukker bildeopplastingsskjemaet", async () => {
        fetchMock.mockResponseOnce(JSON.stringify({
            username: "test-user",
            name: "Test User",
            email: "test@example.com",
            hasImage: false
        }))

        render(<ProfileCard/>)

        fireEvent.click(await screen.findByRole("button", {name: "Profile image options"}))
        fireEvent.click(await screen.findByText("Upload new image"))
        expect(screen.getByTestId("image-update-file-input")).toBeInTheDocument()

        fireEvent.click(screen.getByRole("button", {name: "Cancel"}))
        expect(await screen.findByRole("button", {name: "Profile image options"})).toBeInTheDocument()
    })

    it("sletter profilbildet og laster profilen på nytt", async () => {
        const profileWithImage = {
            username: "test-user",
            name: "Test User",
            email: "test@example.com",
            hasImage: true
        }
        const profileWithoutImage = {...profileWithImage, hasImage: false}
        fetchMock
            .mockResponseOnce(JSON.stringify(profileWithImage))
            .mockResponseOnce("", {status: 204})
            .mockResponseOnce(JSON.stringify(profileWithoutImage))

        render(<ProfileCard/>)

        expect(await screen.findByRole("img", {name: "test-user image"})).toBeInTheDocument()
        fireEvent.click(screen.getByRole("button", {name: "Profile image options"}))
        fireEvent.click(await screen.findByText("Delete image"))

        expect(await screen.findByText("Image successfully deleted")).toBeInTheDocument()
        expect(screen.getByText("No Image")).toBeInTheDocument()
    })

    it("viser API-feil hvis sletting av profilbildet feiler", async () => {
        const detail = "Image deletion failed"
        fetchMock
            .mockResponseOnce(JSON.stringify({
                username: "test-user",
                name: "Test User",
                email: "test@example.com",
                hasImage: true
            }))
            .mockResponseOnce(JSON.stringify({
                type: "about:blank",
                title: "Internal Server Error",
                status: 500,
                detail
            }), {status: 500})

        render(<ProfileCard/>)

        expect(await screen.findByRole("img", {name: "test-user image"})).toBeInTheDocument()
        fireEvent.click(screen.getByRole("button", {name: "Profile image options"}))
        fireEvent.click(await screen.findByText("Delete image"))

        expect(await screen.findByRole("alert")).toHaveTextContent(detail)
    })
})
