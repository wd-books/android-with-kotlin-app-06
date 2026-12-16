package de.webducer.ab06.zeiterfassung

import android.content.Context
import android.content.Intent
import java.time.LocalDate
import kotlin.time.Duration.Companion.minutes

/** Die Einträge eines Tages als Text, eine Zeile je Eintrag. */
fun tagesbericht(
    tag: LocalDate,
    eintraege: List<Zeiteintrag>
): String {
    val zeilen = eintraege.joinToString("\n") { eintrag ->                  // <1>
        "${eintrag.von.alsUhrzeit()} bis ${eintrag.bis.alsUhrzeit()}  " +
            "${eintrag.taetigkeit} (${eintrag.dauer.alsText()})"
    }
    val gesamt = eintraege.sumOf { it.dauer.inWholeMinutes }.minutes
    return "Zeiterfassung, ${tag.alsDatum()}\n\n" +
        "$zeilen\n\nGesamt: ${gesamt.alsText()}"
}

/** Bietet einen Text allen Apps an, die Text entgegennehmen. */
fun Context.teilen(text: String) {                                          // <2>
    val senden = Intent(Intent.ACTION_SEND).apply {                         // <3>
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    startActivity(Intent.createChooser(senden, null))                       // <4>
}
