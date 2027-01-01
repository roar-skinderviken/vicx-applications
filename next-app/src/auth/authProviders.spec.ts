import {githubProvider, springBootProvider} from "@/auth/authProviders"
import type {GithubProfile} from "next-auth/providers/github"

const githubProfile = (overrides: Partial<GithubProfile> = {}): GithubProfile => ({
    login: "octocat",
    id: 1,
    node_id: "node-1",
    avatar_url: "https://example.com/avatar.png",
    gravatar_id: null,
    url: "https://api.github.com/users/octocat",
    html_url: "https://github.com/octocat",
    followers_url: "https://api.github.com/users/octocat/followers",
    following_url: "https://api.github.com/users/octocat/following{/other_user}",
    gists_url: "https://api.github.com/users/octocat/gists{/gist_id}",
    starred_url: "https://api.github.com/users/octocat/starred{/owner}{/repo}",
    subscriptions_url: "https://api.github.com/users/octocat/subscriptions",
    organizations_url: "https://api.github.com/users/octocat/orgs",
    repos_url: "https://api.github.com/users/octocat/repos",
    events_url: "https://api.github.com/users/octocat/events{/privacy}",
    received_events_url: "https://api.github.com/users/octocat/received_events",
    type: "User",
    site_admin: false,
    name: "Octo Cat",
    company: null,
    blog: null,
    location: null,
    email: "octocat@example.com",
    hireable: null,
    bio: null,
    public_repos: 0,
    public_gists: 0,
    followers: 0,
    following: 0,
    created_at: "2020-01-01T00:00:00Z",
    updated_at: "2020-01-01T00:00:00Z",
    two_factor_authentication: false,
    ...overrides
})

const mapGithubProfile = (profile: GithubProfile) => {
    const profileMapper = githubProvider.options?.profile
    if (typeof profileMapper !== "function") {
        throw new Error("GitHub provider must define a custom profile mapper")
    }

    return profileMapper(profile, {})
}

const mapSpringBootProfile = (profile: object) => {
    if (!("profile" in springBootProvider)) {
        throw new Error("Vicx OAuth provider must define a profile mapper")
    }

    return springBootProvider.profile(profile, {})
}

describe("authProviders", () => {
    describe("GitHub provider", () => {
        it("mapper profilfeltene til en bruker med GitHub-rollen", async () => {
            const profile = githubProfile()

            const user = await mapGithubProfile(profile)

            expect(user).toEqual({
                id: "octocat",
                name: "Octo Cat",
                roles: ["GITHUB_USER"],
                email: "octocat@example.com",
                image: "https://example.com/avatar.png"
            })
        })

        it("bruker GitHub-påloggingen når profilnavnet mangler", async () => {
            const profile = githubProfile({name: null})

            const user = await mapGithubProfile(profile)

            expect(user.name).toBe("octocat")
        })
    })

    describe("Vicx OAuth-provider", () => {
        it("mapper brukerfeltene og bruker en lokal profilbilderute", async () => {
            const user = await mapSpringBootProfile({
                sub: "vicx-user",
                name: "Vicx User",
                email: "vicx@example.com",
                image: "remote-image",
                roles: ["USER"]
            })

            expect(user).toEqual({
                id: "vicx-user",
                name: "Vicx User",
                email: "vicx@example.com",
                image: "/api/user/image?vicx-user",
                roles: ["USER"]
            })
        })

        it("bruker subject som navn og utelater bilderute når verdier mangler", async () => {
            const user = await mapSpringBootProfile({
                sub: "vicx-user",
                image: undefined
            })

            expect(user).toEqual({
                id: "vicx-user",
                name: "vicx-user",
                email: undefined,
                image: undefined,
                roles: undefined
            })
        })
    })
})
