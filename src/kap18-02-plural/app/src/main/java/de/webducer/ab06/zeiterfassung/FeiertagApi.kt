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

/** Ein Feiertag, wie die OpenHolidays API ihn schickt -- gekürzt. */
@Serializable
data class FeiertagDto(
    val startDate: String,
    val name: List<NameDto>
)

/** Der Name in einer Sprache, etwa »DE« und »Neujahr«. */
@Serializable
data class NameDto(
    val language: String,
    val text: String
)

private const val ADRESSE =
    "https://openholidaysapi.org/PublicHolidays"

/** Fragt die OpenHolidays API nach den Feiertagen eines Jahres. */
class FeiertagApi(
    engine: HttpClientEngine = OkHttp.create()
) {
    private val client = HttpClient(engine) {
        expectSuccess = true
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }
        install(HttpTimeout) {
            requestTimeoutMillis = 10_000
        }
    }

    suspend fun feiertage(
        jahr: Int,
        land: Bundesland,
        sprache: String
    ): List<FeiertagDto> =
        client.get(ADRESSE) {
            parameter("countryIsoCode", "DE")
            parameter("subdivisionCode", land.code)
            parameter("languageIsoCode", sprache)                           // <1>
            parameter("validFrom", "$jahr-01-01")
            parameter("validTo", "$jahr-12-31")
        }.body()
}
