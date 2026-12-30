package no.vicx.authserver

import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.data.Row1
import io.kotest.data.forAll
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.server.LocalManagementPort
import org.springframework.test.web.servlet.client.RestTestClient
import org.springframework.test.web.servlet.client.expectBody
import org.springframework.web.util.UriComponentsBuilder

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
class ActuatorHealthTest(
    @LocalManagementPort managementPort: Int,
    restTestClient: RestTestClient,
) : BehaviorSpec({

        Given("Actuator er aktivert") {

            forAll(
                Row1("liveness"),
                Row1("readiness"),
            ) { probeName ->

                When("helseendepunktet $probeName kalles") {
                    val uri =
                        UriComponentsBuilder
                            .fromUriString("http://localhost:{port}/actuator/health/{probeName}")
                            .buildAndExpand(managementPort, probeName)
                            .toUri()

                    val response = restTestClient.get().uri(uri).exchange()

                    Then("svaret har HTTP 200 og status UP") {
                        response
                            .expectStatus()
                            .isOk
                            .expectBody<String>()
                            .isEqualTo("{\"status\":\"UP\"}")
                    }
                }
            }
        }
    })
