package com.jorns.clickcontrol

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { ClickControlScreen() } }
    }
}

@Composable
private fun ClickControlScreen() {
    val context = LocalContext.current
    var count by remember { mutableIntStateOf(0) }
    var speed by remember { mutableIntStateOf(100) }
    var running by remember { mutableStateOf(false) }
    var remaining by remember { mutableIntStateOf(0) }
    var link by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("Bereit. Die Simulation arbeitet ausschließlich lokal.") }
    val currentSpeed by rememberUpdatedState(speed)

    LaunchedEffect(running) {
        if (running) {
            repeat(100) { step ->
                delay((60_000L / currentSpeed.coerceIn(10, 1000)).coerceAtLeast(1L))
                count += 1
                remaining = 99 - step
            }
            running = false
            remaining = 0
            message = "100 lokale Simulationsschritte abgeschlossen."
        }
    }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("ClickControl", style = MaterialTheme.typography.headlineMedium)
            Text("Lokale Android-Testsimulation", style = MaterialTheme.typography.titleMedium)
            Text("Zähler: $count", style = MaterialTheme.typography.headlineSmall)
            Text("Geschwindigkeit: $speed Schritte pro Minute")
            Slider(value = speed.toFloat(), onValueChange = { speed = it.toInt().coerceIn(10, 1000) }, valueRange = 10f..1000f, steps = 98)
            if (running) Text("Noch $remaining Simulationsschritte")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { if (!running) { remaining = 100; running = true; message = "Lokale Simulation läuft …" } }, enabled = !running) { Text("100 Schritte simulieren") }
                Button(onClick = { running = false; remaining = 0; message = "Simulation gestoppt." }, enabled = running) { Text("Stoppen") }
            }
            Button(onClick = { count = 0; message = "Lokaler Zähler zurückgesetzt." }) { Text("Zähler zurücksetzen") }
            Text("Link öffnen oder teilen", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(value = link, onValueChange = { link = it }, label = { Text("HTTP(S)-Link") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {
                    val safe = LinkPolicy.normalizeHttpUrl(link)
                    if (safe == null) message = "Ungültiger Link. Nur gültige HTTP- oder HTTPS-Adressen sind erlaubt."
                    else try {
                        context.startActivity(Intent.createChooser(Intent(Intent.ACTION_VIEW, Uri.parse(safe)), "Link öffnen"))
                        message = "Android-Auswahl zum Öffnen wurde gestartet."
                    } catch (_: ActivityNotFoundException) { message = "Keine passende App zum Öffnen dieses Links gefunden." }
                }) { Text("Öffnen") }
                Button(onClick = {
                    val safe = LinkPolicy.normalizeHttpUrl(link)
                    if (safe == null) message = "Ungültiger Link. Nur gültige HTTP- oder HTTPS-Adressen sind erlaubt."
                    else {
                        val intent = Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, safe) }
                        context.startActivity(Intent.createChooser(intent, "Link teilen"))
                        message = "Android-Auswahl zum Teilen wurde gestartet."
                    }
                }) { Text("Teilen") }
            }
            Text(message)
            Text("Sicherheitsgrenze: Der Zähler simuliert nur lokale Schritte. Die App automatisiert keine Klicks, Aufrufe, Likes, Abos, Anzeigen oder Interaktionen auf Plattformen.", style = MaterialTheme.typography.bodySmall)
        }
    }
}
