package no.vicx.backend.jwt.github.vm

import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.data.Row1
import io.kotest.data.forAll
import io.kotest.matchers.shouldBe

class GitHubUserVmTest :
    BehaviorSpec({

        Given("a GitHubUserVm with all values set to empty") {
            val sut = GitHubUserVm(id = 0L)

            When("calling isEmpty") {
                val isEmpty = sut.isEmpty

                Then("It should be empty") {
                    isEmpty shouldBe true
                }
            }
        }

        Given("a GitHubUserVm with at least one value") {
            forAll(
                Row1(GitHubUserVm(id = 1L)),
                Row1(GitHubUserVm(id = 0L, login = "~login~")),
                Row1(GitHubUserVm(id = 0L, name = "~name~")),
                Row1(GitHubUserVm(id = 0L, email = "~email~")),
                Row1(GitHubUserVm(id = 0L, avatarUrl = "~avatar~")),
            ) { sut ->

                When("calling isEmpty: $sut") {
                    val isEmpty = sut.isEmpty

                    Then("It should not be empty") {
                        isEmpty shouldBe false
                    }
                }
            }
        }

        Given("GitHub-bruker med valgfrie profilfelter som er null") {
            val sut = GitHubUserVm(id = 0L, login = "~login~")

            When("brukeren sjekkes for å være tom") {
                val isEmpty = sut.isEmpty

                Then("brukeren skal regnes som gyldig når login er satt") {
                    isEmpty shouldBe false
                }
            }
        }
    })
