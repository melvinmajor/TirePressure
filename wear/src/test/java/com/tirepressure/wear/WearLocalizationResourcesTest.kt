package com.tirepressure.wear

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

class WearLocalizationResourcesTest {

    private val translatedLocales = listOf("fr", "nl", "de", "it", "es", "pt")

    private fun resolveResDir(): File {
        val candidates = listOf(
            File("src/main/res"),
            File("wear/src/main/res")
        )
        return candidates.firstOrNull { it.exists() && it.isDirectory }
            ?: error("Could not locate wear/src/main/res from ${File(".").absolutePath}")
    }

    private fun parseStringsXml(file: File): Map<String, String> {
        assertTrue("Expected strings file: ${file.absolutePath}", file.exists())
        val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
        doc.documentElement.normalize()
        val nodes = doc.getElementsByTagName("string")
        val map = linkedMapOf<String, String>()
        for (i in 0 until nodes.length) {
            val element = nodes.item(i) as Element
            val name = element.getAttribute("name")
            val value = element.textContent
            assertFalse("Blank key in ${file.path}", name.isBlank())
            assertFalse("Blank value for $name in ${file.path}", value.isBlank())
            map[name] = value
        }
        return map
    }

    @Test
    fun `all 7 wear locales exist with 100 percent key parity`() {
        val resDir = resolveResDir()
        val baseStrings = parseStringsXml(File(resDir, "values/strings.xml"))
        assertTrue(baseStrings.isNotEmpty())

        translatedLocales.forEach { lang ->
            val localized = parseStringsXml(File(resDir, "values-$lang/strings.xml"))
            val missing = baseStrings.keys - localized.keys
            val extra = localized.keys - baseStrings.keys
            assertTrue("Missing wear strings in values-$lang: $missing", missing.isEmpty())
            assertTrue("Extra wear strings in values-$lang: $extra", extra.isEmpty())
        }
    }
}
