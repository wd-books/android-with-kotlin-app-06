package de.webducer.ab06.baselineprofile

import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Erzeugt das Baseline Profile für den Start der App. Vom Assistenten
 * angelegt, die ausführlichen englischen Kommentare sind weggelassen.
 */
@RunWith(AndroidJUnit4::class)
@LargeTest
class BaselineProfileGenerator {

    @get:Rule
    val rule = BaselineProfileRule()                                        // <1>

    @Test
    fun generate() {
        rule.collect(                                                       // <2>
            packageName = InstrumentationRegistry.getArguments()
                .getString("targetAppId")
                ?: throw Exception(
                    "targetAppId not passed as instrumentation runner arg"
                ),
            includeInStartupProfile = true                                  // <3>
        ) {
            pressHome()                                                     // <4>
            startActivityAndWait()
        }
    }
}
