import {signOut} from "next-auth/react"
import type {JWT} from "next-auth/jwt"
import type {CustomSession} from "@/types/authTypes"
import {signOutOptions} from "@/components/navbar/navbarConstants"
import {
    extractUserOrSignOut,
    REFRESH_ACCESS_TOKEN_ERROR,
    refreshAccessToken,
    revokeToken
} from "@/auth/tokenUtils"
import clearAllMocks = jest.clearAllMocks

jest.mock("next-auth/react", () => ({
    signOut: jest.fn()
}))

const mockSignOut = signOut as jest.Mock
const testUser = {id: "user-1", name: "Test User", roles: ["USER"]}
const testToken: JWT = {refreshToken: "refresh-token-test"}

const requestBody = () => new URLSearchParams(String(fetchMock.mock.calls[0]?.[1]?.body))
const requestUrl = () => String(fetchMock.mock.calls[0]?.[0])

describe("tokenUtils", () => {
    beforeEach(() => {
        clearAllMocks()
        fetchMock.resetMocks()
    })

    afterEach(() => {
        jest.restoreAllMocks()
    })

    describe("extractUserOrSignOut", () => {
        it("returnerer undefined når sesjonen mangler", async () => {
            await expect(extractUserOrSignOut(null)).resolves.toBeUndefined()
            expect(mockSignOut).not.toHaveBeenCalled()
        })

        it("returnerer brukeren fra en gyldig sesjon", async () => {
            const session: CustomSession = {
                expires: "2099-01-01",
                user: testUser
            }

            await expect(extractUserOrSignOut(session)).resolves.toBe(testUser)
            expect(mockSignOut).not.toHaveBeenCalled()
        })

        it("logger ut og avviser sesjonen ved feil under tokenfornyelse", async () => {
            const session: CustomSession = {
                expires: "2099-01-01",
                user: testUser,
                error: REFRESH_ACCESS_TOKEN_ERROR
            }

            await expect(extractUserOrSignOut(session)).rejects.toBe(REFRESH_ACCESS_TOKEN_ERROR)
            expect(mockSignOut).toHaveBeenCalledWith(signOutOptions)
        })
    })

    describe("revokeToken", () => {
        it("sender tilbakekallingsforespørsel med oppfriskningstokenet", async () => {
            const log = jest.spyOn(console, "log").mockImplementation(() => {})
            fetchMock.mockResponseOnce("", {status: 204})

            await revokeToken(testToken)

            expect(requestUrl()).toContain("/oauth2/revoke")
            expect(fetchMock.mock.calls[0]?.[1]?.method).toBe("POST")
            expect(requestBody().get("client_id")).toBe("next-app-client")
            expect(requestBody().get("token")).toBe(testToken.refreshToken)
            expect(log).toHaveBeenCalledWith("Token successfully revoked.")
        })

        it("logger at tilbakekallingen feilet ved et ikke-ok svar", async () => {
            const log = jest.spyOn(console, "log").mockImplementation(() => {})
            fetchMock.mockResponseOnce("", {status: 500})

            await revokeToken(testToken)

            expect(log).toHaveBeenCalledWith("Token revocation failed.")
        })

        it("logger nettverksfeil uten å avvise", async () => {
            const log = jest.spyOn(console, "log").mockImplementation(() => {})
            fetchMock.mockRejectOnce(new Error("network failure"))

            await expect(revokeToken(testToken)).resolves.toBeUndefined()
            expect(log).toHaveBeenCalled()
        })
    })

    describe("refreshAccessToken", () => {
        it("lagrer fornyede tokenverdier og utløpstid", async () => {
            const now = 1_700_000_000_000
            jest.spyOn(Date, "now").mockReturnValue(now)
            fetchMock.mockResponseOnce(JSON.stringify({
                access_token: "access-token-new",
                expires_in: 3600,
                refresh_token: "refresh-token-new"
            }))

            const result = await refreshAccessToken(testToken)

            expect(requestUrl()).toContain("/oauth2/token")
            expect(fetchMock.mock.calls[0]?.[1]?.method).toBe("POST")
            expect(requestBody().get("grant_type")).toBe("refresh_token")
            expect(requestBody().get("refresh_token")).toBe(testToken.refreshToken)
            expect(result).toEqual({
                ...testToken,
                accessToken: "access-token-new",
                accessTokenExpires: now + 3_600_000,
                refreshToken: "refresh-token-new"
            })
        })

        it("beholder det gamle oppfriskningstokenet hvis svaret ikke gir et nytt", async () => {
            fetchMock.mockResponseOnce(JSON.stringify({
                access_token: "access-token-new",
                expires_in: 3600
            }))

            const result = await refreshAccessToken(testToken)

            expect(result).toHaveProperty("refreshToken", testToken.refreshToken)
        })

        it("returnerer tokenfeil ved ikke-ok svar", async () => {
            jest.spyOn(console, "log").mockImplementation(() => {})
            fetchMock.mockResponseOnce(JSON.stringify({error: "invalid_grant"}), {status: 401})

            const result = await refreshAccessToken(testToken)

            expect(result).toHaveProperty("error", REFRESH_ACCESS_TOKEN_ERROR)
        })

        it("returnerer tokenfeil ved nettverksfeil", async () => {
            jest.spyOn(console, "log").mockImplementation(() => {})
            fetchMock.mockRejectOnce(new Error("network failure"))

            const result = await refreshAccessToken(testToken)

            expect(result).toHaveProperty("error", REFRESH_ACCESS_TOKEN_ERROR)
        })
    })
})
