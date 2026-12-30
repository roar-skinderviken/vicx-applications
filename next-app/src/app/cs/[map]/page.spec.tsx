import {render, screen} from "@testing-library/react"
import SmokesPage from "@/app/cs/[map]/page"
import {notFound} from "next/navigation"

jest.mock("next/navigation", () => ({
    notFound: jest.fn()
}))

describe("SmokesPage", () => {
    describe("Layout", () => {
        const SELECTED_MAP = "Mirage"

        beforeEach(async () =>
            render(await SmokesPage({params: Promise.resolve({map: SELECTED_MAP})}))
        )

        it("displays map name in Hero", async () => {
            expect(screen.queryByText(`${SELECTED_MAP} Smoke Places`)).toBeInTheDocument()
        })

        it("displays map image", async () => {
            const image = screen.queryByAltText(SELECTED_MAP)
            expect(image).toBeInTheDocument()
        })

        it("displays 'Choose Your Side' text for selected map", async () => {
            expect(screen.queryByText(`Choose Your Side for ${SELECTED_MAP}`)).toBeInTheDocument()
        })
    })

    describe("Routing", () => {
        it("avbryter rendering med notFound() ved ugyldig kart", async () => {
            const notFoundError = new Error("Not found")
            jest.mocked(notFound).mockImplementationOnce(() => {
                throw notFoundError
            })

            const page = SmokesPage({params: Promise.resolve({map: "invalidMap"})})

            await expect(page).rejects.toBe(notFoundError)
            expect(notFound).toHaveBeenCalled()
        })
    })
})
