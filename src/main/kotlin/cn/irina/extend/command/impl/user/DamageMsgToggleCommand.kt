package cn.irina.extend.command.impl.user

import cn.irina.extend.listener.PlayerListener.Companion.reportDamageActives
import cn.irina.extend.utils.sendMsg
import revxrsal.commands.annotation.Command
import revxrsal.commands.annotation.CommandPlaceholder
import revxrsal.commands.bukkit.actor.BukkitCommandActor
import revxrsal.commands.bukkit.annotation.FallbackPrefix

/**
 * @author Irina
 * @since 2026/1/28 01:16
 */

@FallbackPrefix("irina")
@Command("dmsg", "damage", "damagemsg", "damagemessage")
class DamageMsgToggleCommand {
    @CommandPlaceholder
    fun onCommand(actor: BukkitCommandActor) {
        val sender = actor.requirePlayer()
        val uid = sender.uniqueId
        
        if (reportDamageActives.contains(uid)) {
            reportDamageActives.remove(uid)
            sender.sendMsg("&c关闭伤害计录...")
        } else {
            reportDamageActives.add(uid)
            sender.sendMsg("&a开启伤害计录...")
        }
    }
}