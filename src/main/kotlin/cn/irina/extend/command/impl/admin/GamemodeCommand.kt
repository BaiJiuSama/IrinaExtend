package cn.irina.extend.command.impl.admin

import cn.irina.extend.utils.MessageUtil
import cn.irina.extend.utils.sendMsg
import org.bukkit.GameMode
import org.bukkit.entity.Player
import revxrsal.commands.annotation.Command
import revxrsal.commands.annotation.CommandPlaceholder
import revxrsal.commands.annotation.Default
import revxrsal.commands.annotation.Suggest
import revxrsal.commands.bukkit.actor.BukkitCommandActor
import revxrsal.commands.bukkit.annotation.CommandPermission
import revxrsal.commands.bukkit.annotation.FallbackPrefix

/**
 * @author Irina
 * @since 2026/1/28 00:56
 */

@FallbackPrefix("irina")
@Command("gm")
@CommandPermission("irina.admin")
class GamemodeCommand {
    companion object {
        private const val LINE = "&f&m                                         "
        private val HELP = listOf(
            "",
            LINE,
            "",
            "&7/gm &8< 0 / 1 / 2 / 3 >",
            "&f切换游戏模式",
            "",
            LINE,
            ""
        )
        
        private val MODE_COLLECTION = intArrayOf(0, 1, 2, 3)
    }
    
    @CommandPlaceholder
    fun onCommand(actor: BukkitCommandActor, @Suggest("0", "1", "2", "3") mode: Int?, @Default("me") player: Player) {
        val sender = actor.requirePlayer()
        
        if (mode == null || !MODE_COLLECTION.contains(mode)) {
            HELP.forEach { actor.sendRawMessage(MessageUtil.color(it)) }
            return
        }
        
        val gameMode = getMode(mode)
        if (gameMode == null) {
            sender.sendMsg("&c非法的Mode数值! &f< 0 / 1 / 2 / 3 >")
            return
        }
        
        player.gameMode = gameMode
        player.sendMsg("&7您的游戏模式更改为 ${getModeName(gameMode)}")
        if (actor.requirePlayer() != player) player.sendMsg("&7您的游戏模式已被 &e${actor.name()} &7变更")
    }
    
    private fun getMode(num: Int): GameMode? {
        return when (num) {
            0 -> GameMode.SURVIVAL
            1 -> GameMode.CREATIVE
            2 -> GameMode.ADVENTURE
            3 -> GameMode.SPECTATOR
            else -> null
        }
    }
    
    private fun getModeName(mode: GameMode): String {
        return when (mode) {
            GameMode.SURVIVAL -> "&e生存"
            GameMode.CREATIVE -> "&e创造"
            GameMode.ADVENTURE -> "&e冒险"
            GameMode.SPECTATOR -> "&e旁观"
        }
    }
}
