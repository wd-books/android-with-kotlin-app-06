package de.webducer.ab06.zeiterfassung

import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import kotlinx.coroutines.launch

/** Das Foto zum Eintrag: aufnehmen, aus der Galerie, entfernen. */
@Composable
fun FotoFeld(
    foto: String?,
    ablage: Fotoablage,
    kante: Int,
    onFotoChange: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val hatKamera = remember {                                              // <1>
        context.packageManager
            .hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)
    }
    var aufnahme by rememberSaveable { mutableStateOf<Uri?>(null) }

    // Verkleinert das Bild im Hintergrund und meldet den neuen Namen.
    fun uebernehmen(uri: Uri) {
        scope.launch { onFotoChange(ablage.ablegen(uri, kante)) }
    }

    val kamera = rememberLauncherForActivityResult(                         // <2>
        ActivityResultContracts.TakePicture()
    ) { aufgenommen ->
        val uri = aufnahme
        if (aufgenommen && uri != null) uebernehmen(uri)
    }
    val galerie = rememberLauncherForActivityResult(                        // <3>
        PickVisualMedia()
    ) { uri ->
        if (uri != null) uebernehmen(uri)
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (foto != null) {
            AsyncImage(                                                     // <4>
                model = ablage.datei(foto),
                contentDescription = "Foto zum Eintrag",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 240.dp)
            )
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (hatKamera) {
                OutlinedButton(
                    onClick = {
                        val uri = ablage.neueAufnahme()
                        aufnahme = uri
                        kamera.launch(uri)                                  // <5>
                    }
                ) {
                    Text("Foto aufnehmen")
                }
            }
            OutlinedButton(
                onClick = {
                    galerie.launch(
                        PickVisualMediaRequest(PickVisualMedia.ImageOnly)
                    )
                }
            ) {
                Text("Aus der Galerie")
            }
            if (foto != null) {
                TextButton(onClick = { onFotoChange(null) }) {
                    Text("Entfernen")
                }
            }
        }
    }
}
