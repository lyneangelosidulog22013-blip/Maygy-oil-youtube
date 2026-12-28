package app.margyoil.patches.youtube.ui

import app.margyoil.patches.shared.Constants.COMPATIBILITY_YOUTUBE
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.Opcode
import org.w3c.dom.Element

private const val EXTENSION_CLASS = "Lapp/margyoil/extension/MargyOilInjector;"

object MainActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/apps/youtube/app/watchwhile/MainActivity;",
    name = "onCreate",
    parameters = listOf("Landroid/os/Bundle;"),
)

val margyOilColorsResourcePatch = resourcePatch(
    name = "Margy Oil dark surfaces",
    description = "Sets YouTube dark background colors to pure obsidian black for the Margy Oil UI style.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE)

    execute {
        val pureBlack = "#FF000000"
        val oilCard = "#FF0B0D12"
        val oilElevated = "#FF12151E"

        val overrides = mapOf(
            "yt_black0" to pureBlack,
            "yt_black1" to pureBlack,
            "yt_black2" to oilCard,
            "yt_black3" to oilCard,
            "yt_black4" to oilElevated,
            "yt_black_pure" to pureBlack,
            "yt_raised_black" to oilElevated,
        )

        listOf("res/values/colors.xml", "res/values-night/colors.xml").forEach { path ->
            runCatching {
                document(path).use { doc ->
                    val colors = doc.getElementsByTagName("color")
                    for (i in 0 until colors.length) {
                        val el = colors.item(i) as? Element ?: continue
                        val replacement = overrides[el.getAttribute("name")] ?: continue
                        el.textContent = replacement
                    }
                }
            }
        }
    }
}

@Suppress("unused")
val margyOilThemePatch = patch(
    name = "Margy Oil UI",
    description = "Adds a MargyT-inspired liquid oil bottom nav wave, curved oil headers, black/colored oil swatches, and an adjustable water-to-honey viscosity slider.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE)

    dependsOn(margyOilColorsResourcePatch)
    extendWith("extensions/extension.mpe")

    execute {
        val method = MainActivityOnCreateFingerprint.method
        val instructions = method.implementation!!.instructions
        val returnIndices = instructions
            .withIndex()
            .filter { it.value.opcode == Opcode.RETURN_VOID }
            .map { it.index }
            .sortedDescending()

        for (idx in returnIndices) {
            method.addInstructions(
                idx,
                "invoke-static {p0}, $EXTENSION_CLASS->attachTo(Landroid/app/Activity;)V",
            )
        }
    }
}
