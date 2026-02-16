package cn.irina.extend.utils

import com.sun.org.apache.xml.internal.serializer.utils.Utils.messages
import me.clip.placeholderapi.PlaceholderAPI
import org.bukkit.Bukkit
import org.bukkit.ChatColor
import org.bukkit.entity.Player
import revxrsal.commands.bukkit.actor.BukkitCommandActor

/**
 * @Author Irina
 * @Date 2025/10/27 18:36
 */

object MessageUtil {
    fun send(p: Player, msg: String) = p.sendMessage(color(msg))
    fun send(p: Player, msg: List<String>) = msg.forEach { send(p, color(it)) }
    
    fun color(str: String): String = ChatColor.translateAlternateColorCodes('&', str)

    fun color(str: List<String>): List<String> = str.map { color(it) }
    
    fun parsePApi(player: Player, str: String): String {
        val msg = if (Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI"))
            PlaceholderAPI.setPlaceholders(player, str) else str
        return color(msg)
    }
}

fun Player.sendMsg0(message: String) {
    this.sendMessage(MessageUtil.color(message))
}

fun Player.sendMsg0(messages: List<String>) {
    messages.forEach { this.sendMsg0(it) }
}

fun Player.sendMsg(message: String) {
    this.sendMessage(MessageUtil.color("&8[&bI&fRINA&8] &f| $message"))
}

fun Player.sendMsg(messages: List<String>) {
    messages.forEach { this.sendMsg(it) }
}

fun BukkitCommandActor.sendMsg(message: String) {
    this.sendRawMessage(MessageUtil.color("&8[&bI&fRINA&8] &f| $message"))
}

fun BukkitCommandActor.sendMsg(messages: List<String>) {
    messages.forEach { this.sendMsg(it) }
}
