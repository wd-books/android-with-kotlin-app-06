package de.webducer.ab06.zeiterfassung

import android.content.Context
import android.net.Uri
import android.provider.ContactsContract

/**
 * Der Name des Kontakts hinter uri. Die Kontakte-App gibt der App mit
 * der Auswahl das Recht, genau diesen einen Kontakt zu lesen.
 */
fun Context.kontaktName(uri: Uri): String? =
    contentResolver.query(
        uri,
        arrayOf(ContactsContract.Contacts.DISPLAY_NAME),
        null,
        null,
        null
    )?.use { zeilen ->
        if (zeilen.moveToFirst()) zeilen.getString(0) else null
    }
