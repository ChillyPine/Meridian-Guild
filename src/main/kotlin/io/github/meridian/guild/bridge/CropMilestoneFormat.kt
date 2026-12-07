package io.github.meridian.guild.bridge

import io.github.meridian.guild.bridge.BridgeText.botPrefix
import io.github.meridian.guild.bridge.BridgeText.header
import io.github.meridian.guild.bridge.BridgeText.hover
import net.minecraft.network.chat.Component

// Garden crop milestone. Two shapes:
//   Guild > [VIP] 2BridgeD: ChillyPine: Wheat milestone 33 434k/800k (54% to 34) | 10.2M collected | Upgrade 9/9
//     -> Guild » ✦ ChillyPine ┃ Wheat 33 ■■■■■□□□□□ 434k/800k ┃ 10.2M collected ┃ Upgrade 9/9
//   Guild > [VIP] 2BridgeD: ChillyPine: Melon milestone 46 MAX +225M overflow | 326M collected | Upgrade 9/9
//     -> Guild » ✦ ChillyPine ┃ Melon 46 MAXED ┃ +225M overflow ┃ 326M collected ┃ Upgrade 9/9
// Any crop name is accepted (Sugar Cane, Cocoa Beans, Nether Wart, ...).
object CropMilestoneFormat : BridgeFormat {
    private val cropColors = mapOf(
        "Wheat" to "§e",
        "Carrot" to "§6",
        "Potato" to "§e",
        "Pumpkin" to "§6",
        "Melon" to "§a",
        "Sugar Cane" to "§a",
        "Cocoa Beans" to "§6",
        "Cactus" to "§2",
        "Mushroom" to "§c",
        "Nether Wart" to "§4",
    )

    private val regex = Regex(
        """$botPrefix(\w+): ([A-Za-z ]+?) milestone (\d+) (?:MAX \+(\S+) overflow|(\S+)/(\S+) \((\d+)% to (\d+)\)) \| (\S+) collected \| Upgrade (\d+)/(\d+)""",
        RegexOption.IGNORE_CASE,
    )

    override fun format(plain: String): Component? {
        val g = regex.matchEntire(plain)?.groupValues ?: return null
        val ign = g[1]
        val crop = g[2]
        val level = g[3]
        val overflow = g[4]
        val xp = g[5]
        val needed = g[6]
        val percentStr = g[7]
        val next = g[8]
        val collected = g[9]
        val upgrade = g[10].toInt()
        val upgradeMax = g[11].toInt()
        val cropColor = cropColors.entries.firstOrNull { it.key.equals(crop, true) }?.value ?: "§a"

        val out = header(ign, plain).append(" §8┃ ")

        if (xp.isEmpty()) {
            out.append(hover("$cropColor$crop §6$level §6§lMAXED", "$cropColor$crop §7Milestone §6$level §6§lMAXED"))
                .append(" §8┃ ")
                .append(hover("§d+$overflow §7overflow", "§7Collected past max milestone: §d$overflow"))
        } else {
            val percent = percentStr.toInt().coerceIn(0, 100)
            val segments = 10
            val filled = (percent * segments / 100).coerceIn(0, segments)
            val bar = "$cropColor${"■".repeat(filled)}§8${"■".repeat(segments - filled)}"
            out.append(hover("$cropColor$crop §f$level", "$cropColor$crop §7Milestone §f$level"))
                .append(" ")
                .append(hover(bar, "§7Progress to milestone §f$next§7: §f$xp§7/§f$needed §8($percent%)"))
                .append(" §f$xp§7/§f$needed")
        }

        val upgradeColor = if (upgrade >= upgradeMax) "§6" else "§e"
        val upgradeStatus = if (upgrade >= upgradeMax) " §6§lMAXED" else ""
        return out
            .append(" §8┃ ")
            .append(hover("§f$collected §7collected", "§7Total $cropColor$crop §7collected: §f$collected"))
            .append(" §8┃ ")
            .append(hover("§7Upgrade $upgradeColor$upgrade§7/§6$upgradeMax", "$cropColor$crop §7Crop Upgrade $upgradeColor$upgrade§7/§6$upgradeMax$upgradeStatus"))
    }
}
