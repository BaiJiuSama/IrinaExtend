package cn.irina.extend.command.impl.admin

import cn.irina.extend.listener.PlayerListener
import cn.irina.extend.utils.sendMsg
import org.bukkit.entity.Player
import revxrsal.commands.annotation.Command
import revxrsal.commands.annotation.CommandPlaceholder
import revxrsal.commands.annotation.Default
import revxrsal.commands.annotation.Subcommand
import revxrsal.commands.bukkit.actor.BukkitCommandActor
import revxrsal.commands.bukkit.annotation.CommandPermission
import revxrsal.commands.bukkit.annotation.FallbackPrefix

/**
 * @author Irina
 * @since 2026/1/29 22:32
 */

@FallbackPrefix("irina")
@Command("dc")
@CommandPermission("irina.admin")
class DamageChangeCommand {
    @CommandPlaceholder
    fun onCommand(actor: BukkitCommandActor, amount: Double, @Default("me") target: Player) {
        if (target == actor.requirePlayer()) {
            val player = actor.requirePlayer()
            PlayerListener.damageChanged[player.uniqueId] = amount
        } else PlayerListener.damageChanged[target.uniqueId] = amount
        
        actor.sendMsg("&a成功 &7目标 &e${target.displayName} &7当前只可造成 &e${amount * 100}% &7的伤害")
    }
    
    @Subcommand("remove")
    fun onRemove(actor: BukkitCommandActor, @Default("me") target: Player) {
        if (PlayerListener.damageChanged[target.uniqueId] == null) {
            actor.sendMsg("&c该玩家未被更改伤害百分比!")
            return
        }
        
        PlayerListener.damageChanged.remove(target.uniqueId)
        actor.sendMsg("&a成功!")
    }
}