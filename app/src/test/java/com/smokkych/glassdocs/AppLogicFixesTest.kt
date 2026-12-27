package com.smokkych.glassdocs

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.smokkych.glassdocs.core.files.DocumentFormat
import com.smokkych.glassdocs.core.files.DocumentItem
import com.smokkych.glassdocs.core.files.DocumentSource
import com.smokkych.glassdocs.core.ui.AccentPreset
import com.smokkych.glassdocs.core.ui.AppStylePreset
import com.smokkych.glassdocs.core.ui.AppThemeConfig
import com.smokkych.glassdocs.core.ui.GlassBackgroundStyle
import com.smokkych.glassdocs.core.ui.LensStyle
import com.smokkych.glassdocs.core.ui.ThemeMode
import com.smokkych.glassdocs.core.ui.UiStyle
import com.smokkych.glassdocs.core.ui.accentForLightSurface
import com.smokkych.glassdocs.core.ui.contrastingOnAccent
import com.smokkych.glassdocs.ui.findTextLineMatches
import com.smokkych.glassdocs.ui.findTextMatches
import com.smokkych.glassdocs.ui.formatFilesCount
import com.smokkych.glassdocs.ui.inferActiveStylePreset
import com.smokkych.glassdocs.ui.readUtf8Chunk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.ByteArrayInputStream
import kotlin.math.ceil

class AppLogicFixesTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun readUtf8Chunk_preservesMultibyteUtf8AcrossAllChunkAlignments() {
        val original = buildString {
            append("Привет, мир! ")
            append("АБВГДЕЁЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫЬЭЮЯ ")
            append("中文日本語한국어 ")
            append("😀🚀📄✨🔥🎉 ")
            append("ASCII-end-12345")
        }
        val file = tempFolder.newFile("utf8_test.txt")
        file.writeText(original, Charsets.UTF_8)
        val totalBytes = file.length()

        // Test multiple small chunk sizes so 2-byte, 3-byte, and 4-byte UTF-8 sequences land across boundaries
        for (chunkSize in listOf(4, 5, 7, 11, 16, 31)) {
            val totalChunks = ceil(totalBytes.toDouble() / chunkSize.toDouble()).toInt()
            val reconstructed = buildString {
                for (i in 0 until totalChunks) {
                    val part = readUtf8Chunk(file, i, chunkSize)
                    assertFalse("Replacement char found for chunkSize=$chunkSize idx=$i", '\uFFFD' in part)
                    append(part)
                }
            }
            assertEquals("Mismatch for chunkSize=$chunkSize", original, reconstructed)
        }
    }

    @Test
    fun updateChecker_validateReleaseUrl_enforcesStrictGithubRepoHttps() {
        val checker = UpdateChecker(owner = "Smokkyych", repo = "Vitro", currentVersion = "1.0.0-alpha")
        val fallback = "https://github.com/Smokkyych/Vitro/releases"

        val valid = "https://github.com/Smokkyych/Vitro/releases/tag/v1.0.0"
        assertEquals(valid, checker.validateReleaseUrl(valid))

        assertEquals(fallback, checker.validateReleaseUrl("http://github.com/Smokkyych/Vitro/releases/tag/v1.0.0"))
        assertEquals(fallback, checker.validateReleaseUrl("intent://evil/#Intent;end"))
        assertEquals(fallback, checker.validateReleaseUrl("file:///etc/hosts"))
        assertEquals(fallback, checker.validateReleaseUrl("https://evil-github.com/Smokkyych/Vitro/releases"))
        assertEquals(fallback, checker.validateReleaseUrl("https://github.com/OtherOwner/OtherRepo/releases"))
        assertEquals(fallback, checker.validateReleaseUrl("https://github.com/Smokkyych/Vitro/../../Other/Repo"))
        assertEquals(fallback, checker.validateReleaseUrl("https://user@github.com/Smokkyych/Vitro/releases"))
        assertEquals(fallback, checker.validateReleaseUrl("https://github.com:8443/Smokkyych/Vitro/releases"))
        assertEquals(fallback, checker.validateReleaseUrl(""))
    }

    @Test
    fun updateChecker_readBoundedUtf8_enforcesMaxBytesLimit() {
        val okPayload = "hello-utf8-привет".toByteArray(Charsets.UTF_8)
        assertEquals(
            "hello-utf8-привет",
            UpdateChecker.readBoundedUtf8(ByteArrayInputStream(okPayload), maxBytes = okPayload.size)
        )

        val tooBig = ByteArray(129) { 'A'.code.toByte() }
        try {
            UpdateChecker.readBoundedUtf8(ByteArrayInputStream(tooBig), maxBytes = 128)
            fail("Expected IllegalStateException when stream exceeds maxBytes")
        } catch (_: IllegalStateException) {
            // Expected
        }
    }

    @Test
    fun appIconOptions_haveUniqueAliasesAndSingleDefault() {
        val entries = AppIconOption.entries
        assertEquals(8, entries.size)
        assertEquals(entries.size, entries.map { it.aliasSimpleName }.toSet().size)
        assertEquals(entries.size, entries.map { it.mipmapRes }.toSet().size)
        assertEquals(1, entries.count { it.enabledByDefault })
        assertEquals(AppIconOption.DEFAULT, entries.first { it.enabledByDefault })
    }

    @Test
    fun updateChecker_isNewerVersion_handlesSemverPrereleaseAndDowngrades() {
        assertTrue(UpdateChecker.isNewerVersion("v0.2.0", "0.1.0-alpha"))
        assertTrue(UpdateChecker.isNewerVersion("0.1.0", "0.1.0-alpha"))
        assertTrue(UpdateChecker.isNewerVersion("v0.1.0-beta", "0.1.0-alpha"))
        assertTrue(UpdateChecker.isNewerVersion("1.0.0", "0.9.9"))

        assertFalse(UpdateChecker.isNewerVersion("0.1.0-alpha", "0.1.0-alpha"))
        assertFalse(UpdateChecker.isNewerVersion("v0.1.0-alpha", "0.1.0"))
        assertFalse(UpdateChecker.isNewerVersion("0.1.0", "0.2.0"))
        assertFalse(UpdateChecker.isNewerVersion("not-a-version", "0.1.0"))
    }

    @Test
    fun findTextMatches_andLineMatches_areCaseInsensitiveAndNonOverlapping() {
        val sample = "{\"dim_on\": true, \"DIM_level\": 5, \"dim\": \"ПриВет привет\"}"
        val dimHits = findTextMatches(sample, "dim")
        assertEquals(3, dimHits.size)
        assertEquals("dim", sample.substring(dimHits[0]).lowercase())
        assertEquals("dim", sample.substring(dimHits[1]).lowercase())
        assertEquals("dim", sample.substring(dimHits[2]).lowercase())

        val ruHits = findTextMatches(sample, "привет")
        assertEquals(2, ruHits.size)

        // Non-overlapping: "aaaa" with query "aa" -> 2 hits (0..1, 2..3)
        assertEquals(listOf(0..1, 2..3), findTextMatches("aaaa", "aa"))
        assertTrue(findTextMatches(sample, "").isEmpty())

        val lines = listOf("INFO boot started", "WARN dim_on=true; dim=1", "ERROR failed")
        val lineHits = findTextLineMatches(lines, "DIM")
        assertEquals(2, lineHits.size)
        assertEquals(1, lineHits[0].first)
        assertEquals(1, lineHits[1].first)
        assertTrue(lineHits[0].second.last < lineHits[1].second.first)
    }

    @Test
    fun formatFilesCount_pluralizesRussianAndEnglishCorrectly() {
        assertEquals("0 файлов", formatFilesCount(0, en = false))
        assertEquals("1 файл", formatFilesCount(1, en = false))
        assertEquals("2 файла", formatFilesCount(2, en = false))
        assertEquals("4 файла", formatFilesCount(4, en = false))
        assertEquals("5 файлов", formatFilesCount(5, en = false))
        assertEquals("11 файлов", formatFilesCount(11, en = false))
        assertEquals("14 файлов", formatFilesCount(14, en = false))
        assertEquals("21 файл", formatFilesCount(21, en = false))
        assertEquals("22 файла", formatFilesCount(22, en = false))
        assertEquals("25 файлов", formatFilesCount(25, en = false))
        assertEquals("111 файлов", formatFilesCount(111, en = false))
        assertEquals("358 файлов", formatFilesCount(358, en = false))

        assertEquals("0 files", formatFilesCount(0, en = true))
        assertEquals("1 file", formatFilesCount(1, en = true))
        assertEquals("2 files", formatFilesCount(2, en = true))
        assertEquals("358 files", formatFilesCount(358, en = true))
    }

    @Test
    fun inferActiveStylePreset_distinguishesAllPresets() {
        val defaultCfg = AppThemeConfig()
        assertEquals(UiStyle.LIQUID_GLASS, defaultCfg.style)
        assertEquals(AccentPreset.GLACIER, defaultCfg.accent)
        assertEquals(GlassBackgroundStyle.GRAPHITE, defaultCfg.glassBackgroundStyle)
        assertEquals(AppStylePreset.APPLE_GLASS, inferActiveStylePreset(defaultCfg))
        assertEquals(AppStylePreset.APPLE_GLASS, inferActiveStylePreset(AppThemeConfig(style = UiStyle.LIQUID_GLASS, glassBlurRadiusDp = 7f)))
        assertEquals(AppStylePreset.FROSTED_ICE, inferActiveStylePreset(AppThemeConfig(style = UiStyle.LIQUID_GLASS, glassBlurRadiusDp = 30f, lensStyle = LensStyle.OUTLINE)))
        assertEquals(AppStylePreset.PIXEL_EXPRESSIVE, inferActiveStylePreset(AppThemeConfig(style = UiStyle.MATERIAL_3_EXPRESSIVE, themeMode = ThemeMode.SYSTEM)))
        assertEquals(AppStylePreset.WARM_PAPER, inferActiveStylePreset(AppThemeConfig(style = UiStyle.MATERIAL_3_EXPRESSIVE, themeMode = ThemeMode.LIGHT, accent = AccentPreset.AMBER)))
        assertEquals(AppStylePreset.WINDOWS_FLUENT, inferActiveStylePreset(AppThemeConfig(style = UiStyle.FLUENT_2)))
        assertEquals(AppStylePreset.PURE_AMOLED, inferActiveStylePreset(AppThemeConfig(style = UiStyle.AMOLED_MINIMAL)))
        assertEquals(AppStylePreset.CLASSIC_LITE, inferActiveStylePreset(AppThemeConfig(style = UiStyle.CLASSIC_LITE)))
    }

    @Test
    fun mainNavViewModel_clampsThreeTabsAndRoutesStudioRequestsWithDocument() {
        val vm = MainNavViewModel()
        vm.selectTab(99)
        assertEquals(2, vm.selectedTab.value)
        vm.selectTab(-5)
        assertEquals(0, vm.selectedTab.value)

        val doc = DocumentItem(
            id = "file:///tmp/sample.pdf",
            source = DocumentSource.LocalFile("/tmp/sample.pdf"),
            displayName = "sample.pdf",
            format = DocumentFormat.PDF,
            sizeBytes = 1024L,
            lastModifiedMs = 1L
        )
        vm.openDocument(doc)
        vm.openPdfTool("compress_pdf", doc)
        assertEquals(1, vm.selectedTab.value)
        assertEquals(null, vm.activeDocument.value)
        assertEquals(StudioLaunchRequest.OpenPdfTool("compress_pdf", doc), vm.pendingStudioRequest.value)
        vm.consumePendingStudioRequest()
        assertEquals(null, vm.pendingStudioRequest.value)

        vm.openConverterForDocument(doc)
        assertEquals(1, vm.selectedTab.value)
        assertEquals(StudioLaunchRequest.ConvertDocument(doc), vm.pendingStudioRequest.value)

        vm.updateStudioConversion { it.copy(conversionError = "err") }
        assertEquals("err", vm.studioConversionState.value.conversionError)
        vm.cancelStudioConversion()
        assertEquals(null, vm.studioConversionState.value.conversionError)

        vm.updateToolkitState("compress_pdf") { it.copy(statusMsg = "done") }
        assertEquals("done", vm.toolkitRunState.value.statusMsg)
        vm.resetToolkitState("compress_pdf")
        assertEquals(null, vm.toolkitRunState.value.statusMsg)
    }

    @Test
    fun vitroAccentContrast_meetsWcagAAAcrossAllPalettePresets() {
        fun contrastRatio(a: Color, b: Color): Float {
            val l1 = maxOf(a.luminance(), b.luminance())
            val l2 = minOf(a.luminance(), b.luminance())
            return (l1 + 0.05f) / (l2 + 0.05f)
        }
        val lightSurfaceHigh = Color(0xFFDFE7F1)
        val lightBg = Color(0xFFF1F5FA)

        for (preset in AccentPreset.palettePresets) {
            val lightAccent = accentForLightSurface(preset.toColor())
            val onLightAccent = contrastingOnAccent(lightAccent)
            assertTrue(
                "onPrimary contrast failed for ${preset.name}",
                contrastRatio(lightAccent, onLightAccent) >= 4.5f
            )
            assertTrue(
                "lightBg contrast failed for ${preset.name}",
                contrastRatio(lightAccent, lightBg) >= 4.5f
            )
            assertTrue(
                "surfaceContainerHigh contrast failed for ${preset.name}",
                contrastRatio(lightAccent, lightSurfaceHigh) >= 4.5f
            )
        }

        // Glacier dark mode: #38BDF8 with contrasting dark ink exceeds AAA (>= 7:1)
        val glacier = AccentPreset.GLACIER.toColor()
        assertTrue(contrastRatio(glacier, contrastingOnAccent(glacier)) >= 7.0f)
    }
}
