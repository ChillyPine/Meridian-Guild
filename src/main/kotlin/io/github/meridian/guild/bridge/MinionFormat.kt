package io.github.meridian.guild.bridge

import io.github.meridian.guild.bridge.BridgeText.botPrefix
import io.github.meridian.guild.bridge.BridgeText.header
import io.github.meridian.guild.bridge.BridgeText.hover
import net.minecraft.network.chat.Component

// Minion crafts + slots.
//   Guild > [VIP] 2BridgeD: ChillyPine: 679 unique crafts | 31 slots (26 + 5 community) | 21 more for the next slot
//     -> Guild » ✦ ChillyPine ┃ Minions ┃ 679 crafts ┃ 31 slots ┃ 21 to next slot
// The last part is optional and anything other than "N more for the next slot" is shown as-is,
// in case the bot words it differently once a player has every slot.
object MinionFormat : BridgeFormat {
    private val regex = Regex(
        """$botPrefix(\w+): ([\d,]+) unique crafts \| (\d+) slots \((\d+) \+ (\d+) community\)(?: \| (.+))?""",
    )
    private val nextSlotRegex = Regex("""([\d,]+) more for the next slot""")

    override fun format(plain: String): Component? {
        val (ign, crafts, slots, craftedSlots, communitySlots, tail) = regex.matchEntire(plain)?.destructured ?: return null

        val out = header(ign, plain)
            .append(" §8┃ §eMinions")
            .append(" §8┃ ")
            .append(hover("§f$crafts §7crafts", "§7Unique minion crafts: §f$crafts"))
            .append(" §8┃ ")
            .append(
                hover(
                    "§a$slots §7slots",
                    "§7Minion slots: §a$slots\n§7From crafts: §f$craftedSlots\n§7From community upgrades: §b$communitySlots",
                ),
            )

        if (tail.isEmpty()) return out

        out.append(" §8┃ ")
        val next = nextSlotRegex.matchEntire(tail)?.groupValues?.get(1)
        if (next != null) {
            out.append(hover("§e$next §7to next slot", "§e$next §7more unique crafts until slot §a${slots.toInt() + 1}"))
        } else {
            out.append("§7$tail")
        }
        return out
    }
}
