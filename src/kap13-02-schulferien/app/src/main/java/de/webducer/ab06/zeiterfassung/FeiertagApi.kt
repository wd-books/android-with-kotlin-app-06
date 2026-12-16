package de.webducer.ab06.zeiterfassung

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** Feiertag oder Ferien, so wie die OpenHolidays API sie schickt. */
@Serializable
data class FeiertagDto(
    val startDate: String,
    val endDate: String,                                                    // <1>
    val name: List<NameDto>
)

/** Der Name in einer Sprache, etwa »DE« und »Neujahr«. */
@Serializable
data class NameDto(
    val language: String,
    val text: String
)

private const val ADRESSE = "https://openholidaysapi.org"

/** Fragt die OpenHolidays API nach Feiertagen und Schulferien. */
class FeiertagApi(
    engine: HttpClientEngine = OkHttp.create()                              // <2>
) {
    private val client = HttpClient(engine) {
        expectSuccess = true                                                // <3>
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })                         // <4>
        }
        install(HttpTimeout) {
            requestTimeoutMillis = 10_000
        }
    }

    suspend fun feiertage(jahr: Int, land: Bundesland) =
        abrufen("PublicHolidays", jahr, land)

    suspend fun schulferien(jahr: Int, land: Bundesland) =                  // <5>
        abrufen("SchoolHolidays", jahr, land)

    private suspend fun abrufen(
        pfad: String,
        jahr: Int,
        land: Bundesland
    ): List<FeiertagDto> =
        client.get("$ADRESSE/$pfad") {                                      // <6>
            parameter("countryIsoCode", "DE")
            parameter("subdivisionCode", land.code)
            parameter("languageIsoCode", "DE")
            parameter("validFrom", "$jahr-01-01")
            parameter("validTo", "$jahr-12-31")
        }.body()
}
