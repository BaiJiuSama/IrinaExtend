package cn.irina.extend.command.impl.admin

import cn.irina.extend.utils.Log
import revxrsal.commands.annotation.Command
import revxrsal.commands.annotation.CommandPlaceholder
import revxrsal.commands.bukkit.actor.BukkitCommandActor
import revxrsal.commands.bukkit.annotation.CommandPermission
import revxrsal.commands.bukkit.annotation.FallbackPrefix

/**
 * @author Irina
 * @since 2026/2/16 05:08
 *
 * 为了给某些插件运行指令时没有日志报告而补充的类
 */

@FallbackPrefix("irina")
@Command("log")
@CommandPermission("irina.admin")
class LogCommand {
    @CommandPlaceholder
    fun onCommand(actor: BukkitCommandActor, str: String) = Log.info(str)
}