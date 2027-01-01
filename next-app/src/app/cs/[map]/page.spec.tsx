import {render, screen} from "@testing-library/react"
import SmokesPage, {generateMetadata, generateStaticParams} from "@/app/cs/[map]/page"
import {notFound} from "next/navigation"
import {MAPS} from "@/app/cs/mapEntries"

jest.mock("next/navigation", () => ({
    notFound: jest.fn()
}))

describe("SmokesPage", () => {
    describe("Metadata", () => {
        it("genererer metadata for et kjent kart", async () => {
            const metadata = await generateMetadata({params: Promise.resolve({map: "Mirage"})})

            expect(metadata).toEqual({
                title: "Mirage Smoke Places | VICX",
                description: "Discover the best smoke places for Mirage in Counter Strike."
            })
        })

        it("genererer metadata for et ukjent kart", async () => {
            const metadata = await generateMetadata({params: Promise.resolve({map: "Unknown"})})

            expect(metadata).toEqual({
                title: "Map Not Found | VICX",
                description: "The specified map could not be found. Check out other Counter Strike smokes."
            })
        })
    })

    it("genererer statiske ruter for alle kart", async () => {
        await expect(generateStaticParams()).resolves.toEqual(
            MAPS.map(({name}) => ({map: name}))
        )
    })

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
