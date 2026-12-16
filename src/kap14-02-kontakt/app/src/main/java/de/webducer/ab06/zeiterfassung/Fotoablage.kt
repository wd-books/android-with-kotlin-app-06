package de.webducer.ab06.zeiterfassung

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID
import kotlin.math.roundToInt

/** Legt die Fotos der Einträge im Speicher der App ab. */
class Fotoablage(private val context: Context) {
    private val ordner = File(context.filesDir, "fotos")                    // <1>

    /**
     * Die Datei, in die die Kamera-App das Foto schreibt. Die Kamera-App
     * bekommt sie nur als content://-Adresse des FileProviders.
     */
    fun neueAufnahme(): Uri {
        val aufnahmen = File(context.cacheDir, "aufnahmen")
        aufnahmen.mkdirs()
        return FileProvider.getUriForFile(                                  // <2>
            context,
            "${context.packageName}.fotos",
            File(aufnahmen, "aufnahme.jpg")
        )
    }

    /** Verkleinert und speichert das Bild, liefert den Dateinamen. */
    suspend fun ablegen(uri: Uri, kante: Int): String =
        withContext(Dispatchers.IO) {                                       // <3>
            val bild = verkleinert(uri, kante)
            val name = "${UUID.randomUUID()}.jpg"
            ordner.mkdirs()
            File(ordner, name).outputStream().use { datei ->
                bild.compress(Bitmap.CompressFormat.JPEG, 85, datei)        // <4>
            }
            name
        }

    /** Liest das Bild gleich in der Zielgröße -- nie in voller Größe. */
    private fun verkleinert(uri: Uri, kante: Int): Bitmap {
        val quelle = ImageDecoder.createSource(
            context.contentResolver,
            uri
        )
        return ImageDecoder.decodeBitmap(quelle) { decoder, info, _ ->
            val (breite, hoehe) =
                zielGroesse(info.size.width, info.size.height, kante)
            decoder.setTargetSize(breite, hoehe)                            // <5>
        }
    }

    fun datei(name: String): File = File(ordner, name)

    /** Löscht alte Fotos, zu denen es keinen Eintrag mehr gibt. */
    suspend fun aufraeumen(benutzt: List<String>) =
        withContext(Dispatchers.IO) {
            val grenze = System.currentTimeMillis() - 24 * 60 * 60 * 1000L
            ordner.listFiles()
                ?.filter { it.name !in benutzt }                            // <6>
                ?.filter { it.lastModified() < grenze }                     // <7>
                ?.forEach { it.delete() }
        }
}

/**
 * Breite und Höhe so, dass die längere Kante höchstens kante Pixel
 * misst. Das Seitenverhältnis bleibt, kleinere Bilder bleiben, wie sie
 * sind.
 */
fun zielGroesse(breite: Int, hoehe: Int, kante: Int): Pair<Int, Int> {
    val laengere = maxOf(breite, hoehe)
    if (laengere <= kante) return breite to hoehe
    val faktor = kante.toDouble() / laengere
    val neueBreite = (breite * faktor).roundToInt()
    val neueHoehe = (hoehe * faktor).roundToInt()
    return neueBreite to neueHoehe
}
