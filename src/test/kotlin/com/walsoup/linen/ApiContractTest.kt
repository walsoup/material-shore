package com.walsoup.linen

import java.io.File
import java.lang.reflect.Modifier
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ApiContractTest {
    @Test
    fun themeLocalsAreInternal() {
        val theme = repoFile("src/main/java/com/walsoup/linen/Theme.kt").readText()
        val themeKt = Class.forName("com.walsoup.linen.ThemeKt")
        listOf(
            "LocalLinenDialect",
            "LocalLinenColors",
            "LocalLinenType",
            "LocalLinenShapes",
        ).forEach { name ->
            assertTrue(
                Regex("""(?m)^@get:JvmSynthetic\s*\ninternal val $name\b""").containsMatchIn(theme),
                "$name must stay an internal val hidden from Java",
            )
            val field = themeKt.getDeclaredField(name)
            assertTrue(Modifier.isPrivate(field.modifiers), "$name field is visible")
            val getter = themeKt.getDeclaredMethod("get$name")
            assertTrue(getter.modifiers and ACC_SYNTHETIC != 0, "$name getter is on the Java API")
        }
    }

    @Test
    fun tokenColorRolesMatchTheScheme() {
        val tokens = contractColorRoles()
        val scheme = LinenColorScheme::class.java.declaredFields
            .map { it.name }
            .filter { !it.startsWith("$") && it != "isDark" }
            .toSet()
        assertEquals(tokens.toSet(), scheme)
        assertEquals(16, tokens.size)
        assertTrue(tokens.none { it == "isDark" })
        assertTrue(LinenColorScheme::class.java.declaredFields.any { it.name == "isDark" })
        listOf("bg", "primary", "rec", "recSoft", "container", "muted").forEach { retired ->
            assertTrue(retired !in scheme, retired)
            assertTrue(retired !in tokens, retired)
        }
    }
}

private fun contractColorRoles(): List<String> {
    val text = tokensJson().readText()
    val array = Regex(""""color"\s*:\s*\[([^\]]+)]""")
        .find(text)
        ?.groupValues
        ?.get(1)
        ?: error("contract.color is missing from ${tokensJson().absolutePath}")
    return Regex(""""([^"]+)"""").findAll(array).map { it.groupValues[1] }.toList()
}

private const val ACC_SYNTHETIC = 0x1000

private fun tokensJson(): File = repoFile("tokens.json")

private fun repoFile(relative: String): File {
    val start = File(System.getProperty("user.dir") ?: ".")
    return generateSequence(start) { it.parentFile }
        .map { File(it, relative) }
        .firstOrNull { it.isFile }
        ?: error("$relative not found from ${start.absolutePath}")
}
