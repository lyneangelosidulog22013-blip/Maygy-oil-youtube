package app.margyoil.patches.youtube.ui

import app.margyoil.patches.shared.Constants.COMPATIBILITY_YOUTUBE
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import org.w3c.dom.Element

private const val EXTENSION_CLASS = "Lapp/margyoil/extension/MargyOilInjector;"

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

    val defaultAccent = stringOption(
        key = "defaultAccent",
        default = "#FF79B8FF",
        title = "Default oil glow color",
        description = "Hex color for the glowing oil wave crest (e.g. #FF79B8FF, #FF5CE1E6, or #FF000000 for pure black).",
    )

    execute {
        val accentHex = defaultAccent.value ?: "#FF79B8FF"

        val candidateActivities = listOf(
            "Lcom/google/android/apps/youtube/app/watchwhile/MainActivity;",
            "Lcom/google/android/apps/youtube/app/watchwhile/WatchWhileActivity;",
            "Lcom/google/android/apps/youtube/app/application/Shell\$HomeActivity;",
        )

        for (activityType in candidateActivities) {
            val classDef = mutableClassDefByOrNull(activityType) ?: continue
            val onCreate = classDef.methods.firstOrNull { method ->
                method.name == "onCreate" &&
                    method.parameterTypes == listOf("Landroid/os/Bundle;") &&
                    method.implementation != null
            } ?: continue

            val insertIdx = (onCreate.implementation!!.instructions.size - 1).coerceAtLeast(0)
            onCreate.addInstruction(
                insertIdx,
                "const-string v0, \"$accentHex\"\n" +
                    "invoke-static {p0, v0}, $EXTENSION_CLASS->seedDefaultAccent(Landroid/app/Activity;Ljava/lang/String;)V\n" +
                    "invoke-static {p0}, $EXTENSION_CLASS->attachTo(Landroid/app/Activity;)V",
            )
        }
    }
}
