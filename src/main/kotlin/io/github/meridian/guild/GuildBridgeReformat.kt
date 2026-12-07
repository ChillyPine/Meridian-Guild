package io.github.meridian.guild

import io.github.meridian.features.types.SwitchFeature
import io.github.meridian.guild.bridge.CataFormat
import io.github.meridian.guild.bridge.ClassFormat
import io.github.meridian.guild.bridge.CoinsFormat
import io.github.meridian.guild.bridge.CollectionFormat
import io.github.meridian.guild.bridge.CrimsonFormat
import io.github.meridian.guild.bridge.CropMilestoneFormat
import io.github.meridian.guild.bridge.DiscordFormat
import io.github.meridian.guild.bridge.EssenceFormat
import io.github.meridian.guild.bridge.FairySoulsFormat
import io.github.meridian.guild.bridge.FloorFormat
import io.github.meridian.guild.bridge.HotmFormat
import io.github.meridian.guild.bridge.JacobBestFormat
import io.github.meridian.guild.bridge.JacobFormat
import io.github.meridian.guild.bridge.LevelFormat
import io.github.meridian.guild.bridge.MinionFormat
import io.github.meridian.guild.bridge.NetworthFormat
import io.github.meridian.guild.bridge.PestsFormat
import io.github.meridian.guild.bridge.PetFormat
import io.github.meridian.guild.bridge.ProfilesFormat
import io.github.meridian.guild.bridge.SkillProgressFormat
import io.github.meridian.guild.bridge.SlayerFormat
import io.github.meridian.guild.bridge.SkillsFormat
import io.github.meridian.guild.bridge.StatsFormat
import io.github.meridian.guild.bridge.WeightFormat
import io.github.meridian.utils.simulateGameMessage

// this is managed by no one. god and claude only know whats happening in here
// hours wasted here: 1
//
// Each message format lives in its own file under guild/bridge/. To add one, make a new
// BridgeFormat object there and add it to the list below.
object GuildBridgeReformat : SwitchFeature(
    name = "Reformat Guild Bridge Messages",
    description = "Reformats 2_B_Determined's guild bridge messages for readability.",
    category = "General",
    configKey = "guild_bridge_reformat",
    subcategory = "Miscellaneous",
) {
    private val formattingRegex = Regex("§.")

    // Checked in order — Discord first, so relayed chat never gets mistaken for a bot reply.
    private val formats = listOf(
        DiscordFormat,
        StatsFormat,
        LevelFormat,
        SkillsFormat,
        CoinsFormat,
        ProfilesFormat,
        HotmFormat,
        PetFormat,
        EssenceFormat,
        CrimsonFormat,
        MinionFormat,
        FairySoulsFormat,
        CropMilestoneFormat,
        JacobFormat,
        JacobBestFormat,
        PestsFormat,
        CollectionFormat,
        WeightFormat,
        NetworthFormat,
        SlayerFormat,
        CataFormat,
        FloorFormat,
        ClassFormat, // before SkillProgressFormat, which would also match class replies
        SkillProgressFormat,
    )

    init {
        blockChatRaw { message ->
            val plain = message.string.replace(formattingRegex, "").trim()
            val formatted = formats.firstNotNullOfOrNull { it.format(plain) } ?: return@blockChatRaw false
            simulateGameMessage(formatted)
            true
        }
    }
}
