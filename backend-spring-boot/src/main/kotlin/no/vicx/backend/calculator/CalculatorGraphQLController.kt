package no.vicx.backend.calculator

import no.vicx.backend.calculator.vm.CalcVm
import no.vicx.backend.calculator.vm.PaginatedCalculations
import no.vicx.database.calculator.CalculatorOperation
import org.springframework.graphql.data.method.annotation.Argument
import org.springframework.graphql.data.method.annotation.MutationMapping
import org.springframework.graphql.data.method.annotation.QueryMapping
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.authentication.AnonymousAuthenticationToken
import org.springframework.security.core.Authentication
import org.springframework.stereotype.Controller

@Controller
class CalculatorGraphQLController(
    private val calculatorService: CalculatorService,
) {
    @Suppress("unused") // Spring GraphQL kaller metoden via skjemamappingen.
    @QueryMapping
    fun getAllCalculations(
        @Argument page: Int,
    ): PaginatedCalculations =
        calculatorService
            .getAllCalculations(page)
            .let { result ->
                PaginatedCalculations(
                    result.content,
                    result.number,
                    result.totalPages,
                )
            }

    @Suppress("unused")
    @MutationMapping
    fun createCalculation(
        @Argument firstValue: Long,
        @Argument secondValue: Long,
        @Argument operation: CalculatorOperation,
        authentication: Authentication?,
    ): CalcVm {
        val username =
            authentication
                ?.takeUnless { it is AnonymousAuthenticationToken }
                ?.name

        return calculatorService.calculate(
            firstValue,
            secondValue,
            operation,
            username,
        )
    }

    @Suppress("unused", "SameReturnValue")
    @MutationMapping
    @PreAuthorize("hasAnyRole('USER', 'GITHUB_USER') and @calculatorSecurityService.isAllowedToDelete(#ids, authentication)")
    fun deleteCalculations(
        @Argument ids: List<Long>,
    ): Boolean {
        calculatorService.deleteByIds(ids)
        // GraphQL bruker true som kvittering og rapporterer feil i errors-feltet.
        return true
    }
}
