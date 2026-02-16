package cn.irina.extend.listener

import cn.irina.extend.Main
import cn.irina.extend.utils.MessageUtil
import cn.irina.extend.utils.sendMsg
import net.md_5.bungee.api.chat.BaseComponent
import net.md_5.bungee.api.chat.HoverEvent
import net.md_5.bungee.api.chat.TextComponent
import net.minecraft.server.v1_8_R3.NBTTagCompound
import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.Sound
import org.bukkit.craftbukkit.v1_8_R3.inventory.CraftItemStack
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.player.AsyncPlayerChatEvent
import org.bukkit.event.player.PlayerJoinEvent
import org.bukkit.event.player.PlayerQuitEvent
import org.bukkit.inventory.ItemStack

/**
 * @author Irina
 * @since 2026/1/27 22:01
 */

class MessageListener: Listener {
    companion object {
        private const val CONFIG_KEY = "config"
        
        private val instance = Main.instance
        private val config = instance.configManager.getConfig(CONFIG_KEY)
        
        private val STRING_JOIN = config.getString("Message.Join")
        private val STRING_QUIT = config.getString("Message.Quit")
        private val STRING_CHAT = config.getString("Message.Chat")
        
        private fun getItemNBT(item: ItemStack?): String {
            if (item == null || item.type == Material.AIR) return Material.AIR.toString()
            val nmsItem = CraftItemStack.asNMSCopy(item)
            val tag = NBTTagCompound()
            nmsItem.save(tag)
            return tag.toString()
        }
        
        private fun getItemDisplayName(item: ItemStack): String {
            val meta = item.itemMeta
            return if (meta != null && meta.hasDisplayName()) "&7${meta.displayName}&r" else "&7${item.type.name}&r"
        }
    }
    
    @EventHandler(priority = EventPriority.LOW)
    fun onChat(evt: AsyncPlayerChatEvent) {
        val player = evt.player
        val parsedMessage = MessageUtil.parsePApi(player, STRING_CHAT.replace("!msg", evt.message))
        evt.format = MessageUtil.color(String.format("%s", parsedMessage.replace("%", "%%")))
        Bukkit.getOnlinePlayers().forEach { it.playSound(it.location, Sound.ITEM_PICKUP, 1.5F, 1.0F) }
    }
    
    @EventHandler
    fun onShow(evt: AsyncPlayerChatEvent) {
        if (!evt.message.lowercase().contains("%i")) return
        evt.isCancelled = true
        
        val player = evt.player
        val handItem = player.itemInHand
        
        val itemArrayNbt = arrayOf<BaseComponent>(TextComponent(getItemNBT(handItem)))
        val itemHover = HoverEvent(HoverEvent.Action.SHOW_ITEM, itemArrayNbt)
        
        val parsedMessage = MessageUtil.color(" &f[" + getItemDisplayName(handItem) + "&f] ")
        val componentMessage = TextComponent(parsedMessage)
        componentMessage.hoverEvent = itemHover
        
        val msg = TextComponent(MessageUtil.parsePApi(player, STRING_CHAT.replace("!msg", "")))
        msg.addExtra(componentMessage)
        
        Bukkit.getOnlinePlayers().forEach {
            it.spigot().sendMessage(msg)
            it.playSound(it.location, Sound.ITEM_PICKUP, 1.5F, 1.0F)
        }
    }
    
    @EventHandler(priority = EventPriority.LOW)
    fun onJoin(evt: PlayerJoinEvent) {
        val player = evt.player
        if (player.hasMetadata("NPC")) return
        
        evt.joinMessage = null
        
        val parsedMessage = MessageUtil.parsePApi(player, STRING_JOIN)
        Bukkit.broadcastMessage(MessageUtil.color(parsedMessage))
        Bukkit.getOnlinePlayers().forEach { it.playSound(it.location, Sound.NOTE_STICKS, 1.5F, 1.0F) }
    }
    
    @EventHandler(priority = EventPriority.LOW)
    fun onQuit(evt: PlayerQuitEvent) {
        val player = evt.player
        if (player.hasMetadata("NPC")) return
        
        evt.quitMessage = null
        
        val parsedMessage = MessageUtil.parsePApi(player, STRING_QUIT)
        Bukkit.broadcastMessage(MessageUtil.color(parsedMessage))
        Bukkit.getOnlinePlayers().forEach { it.playSound(it.location, Sound.NOTE_STICKS, 1.5F, 1.0F) }
    }
}