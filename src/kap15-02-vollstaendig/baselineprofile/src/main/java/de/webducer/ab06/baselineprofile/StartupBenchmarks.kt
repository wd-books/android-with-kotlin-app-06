package de.webducer.ab06.baselineprofile

import androidx.benchmark.macro.BaselineProfileMode
import androidx.benchmark.macro.CompilationMode
import androidx.benchmark.macro.StartupMode
import androidx.benchmark.macro.StartupTimingMetric
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Misst den Kaltstart der App ohne und mit Baseline Profile. Vom
 * Assistenten angelegt, die ausführlichen englischen Kommentare sind
 * weggelassen.
 */
@RunWith(AndroidJUnit4::class)
@LargeTest
class StartupBenchmarks {

    @get:Rule
    val rule = MacrobenchmarkRule()

    @Test
    fun startupCompilationNone() =
        benchmark(CompilationMode.None())                                   // <1>

    @Test
    fun startupCompilationBaselineProfiles() =
        benchmark(                                                          // <2>
            CompilationMode.Partial(BaselineProfileMode.Require)
        )

    private fun benchmark(compilationMode: CompilationMode) {
        rule.measureRepeated(
            packageName = InstrumentationRegistry.getArguments()
                .getString("targetAppId")
                ?: throw Exception(
                    "targetAppId not passed as instrumentation runner arg"
                ),
            metrics = listOf(StartupTimingMetric()),                        // <3>
            compilationMode = compilationMode,
            startupMode = StartupMode.COLD,                                 // <4>
            iterations = 10,                                                // <5>
            setupBlock = {
                pressHome()
            },
            measureBlock = {
                startActivityAndWait()
                // Lösung zur Aufgabe: warten, bis die Übersicht sich nicht
                // mehr ändert, also auch das Bild nach der Fertig-Meldung steht
                waitForStableInActiveWindow()
            }
        )
    }
}
