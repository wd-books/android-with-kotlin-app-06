package de.webducer.ab06.zeiterfassung

import android.content.Context
import android.content.Intent
import java.time.LocalDate
import kotlin.time.Duration.Companion.minutes

/** Die Einträge eines Tages als Text, eine Zeile je Eintrag. */
fun tagesbericht(
    context: Context,                                                       // <1>
    tag: LocalDate,
    eintraege: List<Zeiteintrag>
): String {
    val zeilen = eintraege.joinToString("\n") { eintrag ->
        context.getString(                                                  // <2>
            R.string.bericht_zeile,
            eintrag.von.alsUhrzeit(context),
            eintrag.bis.alsUhrzeit(context),
            eintrag.taetigkeit,
            eintrag.dauer.alsText(context)
        )
    }
    val gesamt = eintraege.sumOf { it.dauer.inWholeMinutes }.minutes
    val titel = context.getString(
        R.string.bericht_titel,
        tag.alsDatum(context)
    )
    val summe = context.getString(
        R.string.bericht_gesamt,
        gesamt.alsText(context)
    )
    return "$titel\n\n$zeilen\n\n$summe"                                    // <3>
}

/** Bietet einen Text allen Apps an, die Text entgegennehmen. */
fun Context.teilen(text: String) {
    val senden = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    startActivity(Intent.createChooser(senden, null))
}
