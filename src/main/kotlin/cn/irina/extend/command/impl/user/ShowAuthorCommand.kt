package cn.irina.extend.command.impl.user

import cn.irina.extend.Main
import cn.irina.extend.utils.sendMsg
import revxrsal.commands.annotation.Command
import revxrsal.commands.annotation.CommandPlaceholder
import revxrsal.commands.bukkit.actor.BukkitCommandActor
import revxrsal.commands.bukkit.annotation.FallbackPrefix

/**
 * @author Irina
 * @since 2026/1/28 01:10
 */

@FallbackPrefix("irina")
@Command("irinaextend", "ie", "irina", "extend")
class ShowAuthorCommand {
    companion object {
        private val MESSAGE = listOf(
            "&7IrinaExtend - &fv${Main.instance.description.version}&7.",
            "&7Support by &e_Ir1na_&7."
        )
    }
    
    @CommandPlaceholder
    fun onCommand(actor: BukkitCommandActor) { MESSAGE.forEach { actor.sendMsg(it) } }
}