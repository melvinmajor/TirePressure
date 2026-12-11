package com.tirepressure.app.util

import com.tirepressure.app.core.model.AppLanguage
import com.tirepressure.app.core.model.PressureUnit
import com.tirepressure.app.core.util.LocaleHelper
import com.tirepressure.app.domain.model.RimType
import com.tirepressure.app.ui.components.formatLanguageDropdownTrailing
import com.tirepressure.app.ui.components.formatRimTypeDropdownTrailing
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element
import java.io.File
import java.util.Locale
import javax.xml.parsers.DocumentBuilderFactory

class LocalizationResourcesTest {

    private val translatedLocales = listOf("fr", "nl", "de", "it", "es", "pt")
    private val placeholderRegex = Regex("""%\d+\$[a-zA-Z]""")

    private fun resolveResDir(): File {
        val candidates = listOf(
            File("src/main/res"),
            File("app/src/main/res")
        )
        return candidates.firstOrNull { it.exists() && it.isDirectory }
            ?: error("Could not locate src/main/res directory from working dir ${File(".").absolutePath}")
    }

    private fun parseStringsXml(file: File): Map<String, Pair<Boolean, String>> {
        assertTrue("Expected strings file to exist: ${file.absolutePath}", file.exists())
        val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
        doc.documentElement.normalize()
        val nodes = doc.getElementsByTagName("string")
        val map = linkedMapOf<String, Pair<Boolean, String>>()
        for (i in 0 until nodes.length) {
            val element = nodes.item(i) as Element
            val name = element.getAttribute("name")
            assertFalse("Blank string resource name in ${file.name}", name.isBlank())
            val formatted = element.getAttribute("formatted") != "false"
            val value = element.textContent
            assertFalse("Empty translation for '$name' in ${file.path}", value.isBlank())
            map[name] = formatted to value
        }
        return map
    }

    @Test
    fun `all 7 locales exist with 100 percent key and placeholder parity`() {
        val resDir = resolveResDir()
        val baseStrings = parseStringsXml(File(resDir, "values/strings.xml"))
        assertTrue("Base strings.xml should not be empty", baseStrings.isNotEmpty())

        translatedLocales.forEach { langCode ->
            val localeFile = File(resDir, "values-$langCode/strings.xml")
            val localizedStrings = parseStringsXml(localeFile)

            val missingKeys = baseStrings.keys - localizedStrings.keys
            val extraKeys = localizedStrings.keys - baseStrings.keys
            assertTrue("Missing keys in values-$langCode/strings.xml: $missingKeys", missingKeys.isEmpty())
            assertTrue("Unexpected extra keys in values-$langCode/strings.xml: $extraKeys", extraKeys.isEmpty())

            baseStrings.forEach { (key, baseEntry) ->
                val (baseFormatted, baseValue) = baseEntry
                val (locFormatted, locValue) = localizedStrings.getValue(key)
                if (!baseFormatted) {
                    assertFalse(
                        "Key '$key' in values-$langCode/strings.xml must preserve formatted=\"false\"",
                        locFormatted
                    )
                }
                val basePlaceholders = placeholderRegex.findAll(baseValue).map { it.value }.sorted().toList()
                val locPlaceholders = placeholderRegex.findAll(locValue).map { it.value }.sorted().toList()
                assertEquals(
                    "Placeholder mismatch for '$key' in values-$langCode/strings.xml",
                    basePlaceholders,
                    locPlaceholders
                )
            }
        }
    }

    @Test
    fun `system locale resolves Belgian European and fallback locales accurately`() {
        val expectedMappings = mapOf(
            "en" to "en",
            "en-US" to "en",
            "en-GB" to "en",
            "fr" to "fr",
            "fr-BE" to "fr",
            "fr-FR" to "fr",
            "nl" to "nl",
            "nl-BE" to "nl",
            "nl-NL" to "nl",
            "de" to "de",
            "de-BE" to "de",
            "de-AT" to "de",
            "it" to "it",
            "it-IT" to "it",
            "es" to "es",
            "es-ES" to "es",
            "es-MX" to "es",
            "pt" to "pt",
            "pt-BR" to "pt",
            "pt-PT" to "pt",
            "ja-JP" to "en",
            "pl-PL" to "en",
            "" to "en"
        )

        expectedMappings.forEach { (systemTag, expectedCode) ->
            assertEquals(
                "System tag '$systemTag' should resolve to '$expectedCode'",
                expectedCode,
                LocaleHelper.resolveSystemLocale(systemTag).language
            )
        }
    }

    @Test
    fun `all AppLanguage entries map cleanly between codes and locales`() {
        assertEquals(8, AppLanguage.entries.size)
        AppLanguage.supportedLanguages.forEach { lang ->
            val resolved = LocaleHelper.resolveLocale(language = lang)
            assertEquals(lang.code, resolved.language)
            assertEquals(lang, AppLanguage.fromLanguageCode(lang.code))
            assertEquals(lang, AppLanguage.fromLanguageCode("${lang.code}-BE"))
        }
        assertEquals(Locale.ENGLISH, AppLanguage.ENGLISH.toLocaleOrNull())
        assertEquals(null, AppLanguage.SYSTEM.toLocaleOrNull())
    }

    @Test
    fun `dropdown trailing helpers format ISO codes and rim hookless limits`() {
        assertEquals("NL", formatLanguageDropdownTrailing(AppLanguage.SYSTEM, "nl"))
        assertEquals("EN", formatLanguageDropdownTrailing(AppLanguage.ENGLISH, "fr"))
        assertEquals("DE", formatLanguageDropdownTrailing(AppLanguage.GERMAN, "en"))
        assertEquals("PT", formatLanguageDropdownTrailing(AppLanguage.PORTUGUESE, "en"))

        assertEquals("≤ 5.0 bar", formatRimTypeDropdownTrailing(RimType.TUBELESS_STRAIGHT_SIDE, PressureUnit.BAR, "Tubeless"))
        assertEquals("≤ 72.5 psi", formatRimTypeDropdownTrailing(RimType.WIDE_AERO_HOOKLESS, PressureUnit.PSI, "Tubeless"))
        assertEquals("≤ 500 kPa", formatRimTypeDropdownTrailing(RimType.TUBELESS_STRAIGHT_SIDE, PressureUnit.KPA, "Tubeless"))
        assertEquals("Tubeless", formatRimTypeDropdownTrailing(RimType.TUBELESS_CROCHET, PressureUnit.BAR, "Tubeless"))
        assertEquals(null, formatRimTypeDropdownTrailing(RimType.TUBES, PressureUnit.BAR, "Tubeless"))
        assertEquals(null, formatRimTypeDropdownTrailing(RimType.TUBULAR, PressureUnit.PSI, "Tubeless"))
    }

    @Test
    fun `auto language trailing badge follows system locale independent of selected app language`() {
        val originalDefault = Locale.getDefault()
        try {
            val initialResolvedCode = LocaleHelper.resolveDeviceSystemLocale(context = null).language

            // User selected French app locale on an English system -> Auto must still show EN
            Locale.setDefault(Locale.FRENCH)
            val englishSystemCode = LocaleHelper.resolveSystemLocaleFromTags(listOf("en-US")).language
            assertEquals("en", englishSystemCode)
            assertEquals("EN", formatLanguageDropdownTrailing(AppLanguage.SYSTEM, englishSystemCode))
            assertEquals("FR", formatLanguageDropdownTrailing(AppLanguage.FRENCH, englishSystemCode))

            // User selected English app locale on a Belgian French or Dutch system -> Auto shows FR / NL
            Locale.setDefault(Locale.ENGLISH)
            val belgianFrenchCode = LocaleHelper.resolveSystemLocaleFromTags(listOf("fr-BE")).language
            assertEquals("FR", formatLanguageDropdownTrailing(AppLanguage.SYSTEM, belgianFrenchCode))
            val belgianDutchCode = LocaleHelper.resolveSystemLocaleFromTags(listOf("nl-BE")).language
            assertEquals("NL", formatLanguageDropdownTrailing(AppLanguage.SYSTEM, belgianDutchCode))

            // Unsupported system locale falls back to EN even when user selected French
            Locale.setDefault(Locale.FRENCH)
            val unsupportedCode = LocaleHelper.resolveSystemLocaleFromTags(listOf("ja-JP")).language
            assertEquals("EN", formatLanguageDropdownTrailing(AppLanguage.SYSTEM, unsupportedCode))

            // Mutating JVM Locale.setDefault must not override resolveDeviceSystemLocale
            Locale.setDefault(Locale.ITALIAN)
            assertEquals(initialResolvedCode, LocaleHelper.resolveDeviceSystemLocale(context = null).language)
            Locale.setDefault(Locale.GERMAN)
            assertEquals(initialResolvedCode, LocaleHelper.resolveDeviceSystemLocale(context = null).language)
        } finally {
            Locale.setDefault(originalDefault)
        }
    }
}
