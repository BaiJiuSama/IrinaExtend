package cn.irina.extend.command.impl.admin

import cn.irina.extend.utils.MessageUtil
import cn.irina.extend.utils.sendMsg
import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.entity.Player
import revxrsal.commands.annotation.Command
import revxrsal.commands.annotation.CommandPlaceholder
import revxrsal.commands.annotation.Optional
import revxrsal.commands.annotation.Subcommand
import revxrsal.commands.bukkit.actor.BukkitCommandActor
import revxrsal.commands.bukkit.annotation.CommandPermission
import revxrsal.commands.bukkit.annotation.FallbackPrefix
import kotlin.collections.listOf

/**
 * @author Irina
 * @since 2025/7/2 03:02
 */

@FallbackPrefix("irina")
@Command("lore")
@CommandPermission("irina.admin")
class LoreCommand {
    @CommandPlaceholder
    fun onCommand(actor: BukkitCommandActor) {
        val myself = actor.requirePlayer()

        showHelp(myself)
    }

    @Subcommand("help")
    fun handleHelp(actor: BukkitCommandActor) {
        val myself = actor.requirePlayer()

        showHelp(myself)
    }

    @Subcommand("name")
    fun handleSetName(actor: BukkitCommandActor, @Optional name: String, ) {
        val myself = actor.requirePlayer()

        if (!checkHandItemNotEmpty(myself)) return
        val handItem = myself.inventory.itemInHand

        val meta = handItem.itemMeta ?: Bukkit.getItemFactory().getItemMeta(handItem.type)!!
        meta.displayName = MessageUtil.color(name)
        handItem.itemMeta = meta

        myself.inventory.itemInHand = handItem
        myself.sendMsg("&a成功!")
    }

    @Subcommand("add")
    fun handleAdd(actor: BukkitCommandActor, @Optional arg: String) {
        val myself = actor.requirePlayer()

        if (!checkHandItemNotEmpty(myself)) return
        val handItem = myself.inventory.itemInHand

        val meta = handItem.itemMeta ?: Bukkit.getItemFactory().getItemMeta(handItem.type)!!
        val lore = meta.lore ?: mutableListOf<String>()

        lore.add(MessageUtil.color(arg))

        meta.lore = lore
        handItem.itemMeta = meta

        myself.inventory.itemInHand = handItem
        myself.sendMsg("&a成功!")
    }

    @Subcommand("set")
    fun handleSet(actor: BukkitCommandActor, @Optional line: Int, @Optional arg: String) {
        val myself = actor.requirePlayer()

        if (!checkHandItemNotEmpty(myself)) return
        val handItem = myself.inventory.itemInHand

        val meta = handItem.clone().itemMeta ?: Bukkit.getItemFactory().getItemMeta(handItem.type)!!
        val lore = meta.lore ?: mutableListOf<String>()

        if (lore.size < line || lore[line - 1] == null) {
            myself.sendMsg("&c你的物品描述并未达到此行数!")
            return
        }

        lore[line] = MessageUtil.color(arg)

        meta.lore = lore
        handItem.itemMeta = meta

        myself.inventory.itemInHand = handItem
        myself.sendMsg("&a成功!")
    }

    @Subcommand("del")
    fun handleDel(actor: BukkitCommandActor, @Optional line: Int) {
        val myself = actor.requirePlayer()

        if (!checkHandItemNotEmpty(myself)) return
        val handItem = myself.inventory.itemInHand

        val meta = handItem.clone().itemMeta ?: Bukkit.getItemFactory().getItemMeta(handItem.type)!!
        val lore = meta.lore ?: mutableListOf<String>()

        if (lore.size < line || lore[line - 1] == null) {
            myself.sendMsg("&c你的物品描述并未达到此行数!")
            return
        }

        lore.removeAt(line - 1)

        meta.lore = lore
        handItem.itemMeta = meta

        myself.inventory.itemInHand = handItem
        myself.sendMsg("&a成功!")
    }

    @Subcommand("lastDel")
    fun handleLastDel(actor: BukkitCommandActor) {
        val myself = actor.requirePlayer()

        if (!checkHandItemNotEmpty(myself)) return
        val handItem = myself.inventory.itemInHand

        val meta = handItem.clone().itemMeta ?: Bukkit.getItemFactory().getItemMeta(handItem.type)!!
        val lore = meta.lore ?: mutableListOf<String>()

        if (lore.isEmpty()) {
            myself.sendMsg("&c你的物品描述并未达到此行数!")
            return
        }

        lore.removeAt(lore.size - 1)

        meta.lore = lore
        handItem.itemMeta = meta

        myself.inventory.itemInHand = handItem
        myself.sendMsg("&a成功!")
    }

    @Subcommand("clear")
    fun handleClear(actor: BukkitCommandActor) {
        val myself = actor.requirePlayer()

        if (!checkHandItemNotEmpty(myself)) return
        val handItem = myself.inventory.itemInHand

        val meta = Bukkit.getItemFactory().getItemMeta(handItem.type)!!

        handItem.itemMeta = meta

        myself.inventory.itemInHand = handItem
        myself.sendMsg("&a成功!")
    }

    private fun checkHandItemNotEmpty(player: Player): Boolean {
        val handItem = player.inventory.itemInHand

        if (handItem.type == Material.AIR) {
            player.sendMsg("&c手持物不得为空!")
            return false
        }

        return true
    }

    private fun showHelp(myself: Player) {
        MessageUtil.color(helpList).forEach { myself.sendMessage(it) }
    }

    val barChar = "&f&m                           &r"
    private val helpList = listOf(
        "",
        barChar,
        "",
        "&7展示此文本",
        "&f/lore help | /lore",
        "",
        "&7编辑手持物名称",
        "&f/lore name &8<String>",
        "",
        "&7将手持物的描述增加一行",
        "&f/lore add &8<String>",
        "",
        "&7设置手持物的某一行描述",
        "&f/lore set &8<Line> <String>",
        "",
        "&7删除手持物的某一行描述",
        "&f/lore del &8<line>",
        "",
        "&7删除手持物的最下一行描述",
        "&f/lore lastDel",
        "",
        "&7一键清除手持物描述",
        "&f/lore clear",
        "",
        barChar,
        ""
    )
}

