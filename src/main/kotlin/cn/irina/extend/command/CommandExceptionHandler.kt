package cn.irina.extend.command

import cn.irina.extend.utils.MessageUtil
import revxrsal.commands.bukkit.actor.BukkitCommandActor
import revxrsal.commands.bukkit.exception.*
import revxrsal.commands.exception.MissingArgumentException
import revxrsal.commands.exception.NoPermissionException
import revxrsal.commands.exception.UnknownCommandException
import revxrsal.commands.node.ParameterNode

class CommandExceptionHandler: BukkitExceptionHandler() {
    override fun onMissingArgument(exception: MissingArgumentException, actor: BukkitCommandActor, parameter: ParameterNode<BukkitCommandActor, *>) { actor.error(MessageUtil.color("&c参数不全")) }

    override fun onInvalidPlayer(e: InvalidPlayerException, actor: BukkitCommandActor) { actor.error(MessageUtil.color("&c所选玩家必须在线!")) }

    override fun onNoPermission(e: NoPermissionException, actor: BukkitCommandActor) { actor.error(MessageUtil.color("&c无权限!")) }

    override fun onSenderNotPlayer(e: SenderNotPlayerException, actor: BukkitCommandActor) { actor.error(MessageUtil.color("&c此指令必须由玩家执行")) }

    override fun onEmptyEntitySelector(e: EmptyEntitySelectorException, actor: BukkitCommandActor) { actor.error(MessageUtil.color("&c实体不存在")) }

    override fun onMoreThanOneEntity(e: MoreThanOneEntityException?, actor: BukkitCommandActor) { actor.error(MessageUtil.color("&c只允许一个实体, 但提供的参数有多个实体.")) }

    override fun onUnknownCommand(e: UnknownCommandException, actor: BukkitCommandActor) { actor.error(MessageUtil.color("&c未知命令 (&f${e.input()}&7)")) }
}