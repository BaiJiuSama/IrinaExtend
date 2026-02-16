package cn.irina.extend.listener

import cn.irina.extend.Main
import cn.irina.extend.task.RecurringReward
import cn.irina.extend.utils.sendMsg0
import org.bukkit.Bukkit
import org.bukkit.Sound
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.block.Action
import org.bukkit.event.entity.EntityDamageByEntityEvent
import org.bukkit.event.entity.EntityDeathEvent
import org.bukkit.event.entity.PlayerDeathEvent
import org.bukkit.event.player.PlayerDropItemEvent
import org.bukkit.event.player.PlayerInteractEvent
import org.bukkit.event.player.PlayerItemHeldEvent
import org.bukkit.event.player.PlayerJoinEvent
import org.bukkit.event.player.PlayerQuitEvent
import org.bukkit.event.player.PlayerRespawnEvent
import org.bukkit.inventory.ItemStack
import org.bukkit.potion.PotionEffect
import org.bukkit.potion.PotionEffectType
import org.bukkit.scheduler.BukkitTask
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * @author Irina
 * @since 2026/1/28 01:45
 */

class PlayerListener: Listener {
    companion object {
        private val instance = Main.instance
        private val config = instance.configManager.getConfig("config")
        
        val damageChanged = ConcurrentHashMap<UUID, Double>()
        
        val reportDamageActives = mutableListOf<UUID>()
        private fun getDamageMessages(sd: String, fd: String, dd: String): String = "&7原伤: &f$sd &c❤ &8| &7终伤: &f$fd &c❤ &8| &7抵消: &f$dd &c❤"
        
        private val rewardTasks = ConcurrentHashMap<UUID, BukkitTask>()
        private val rewardSpeed = config.getInt("RecurringReward.Speed")
        private val rewardDelay = config.getInt("RecurringReward.Delay")
        
        private val DEFAULT_ADD_EFFECTS = listOf(
            PotionEffect(PotionEffectType.SATURATION, 999999, 4),
            PotionEffect(PotionEffectType.NIGHT_VISION, 999999, 4)
        )
    }
    
    @EventHandler(priority = EventPriority.LOW)
    fun onChangeDamage(evt: EntityDamageByEntityEvent) {
        if (evt.entity !is Player) return
        val perpetrator = evt.damager as? Player ?: return
        val uid = perpetrator.uniqueId
        
        val damageAmount = damageChanged[uid] ?: return
        evt.damage *= damageAmount
    }
    
    @EventHandler
    fun onReportDamage(evt: EntityDamageByEntityEvent) {
        if (evt.entity !is Player) return
        val perpetrator = evt.damager as? Player ?: return
        val uid = perpetrator.uniqueId
        
        if (!reportDamageActives.contains(uid)) return
        Bukkit.getScheduler().runTaskAsynchronously(Main.instance) {
            val sourceDamage =
                String.format("%.2f", evt.damage)
            
            val finalDamage =
                String.format("%.2f", evt.finalDamage)
            
            val defenseDamage =
                String.format("%.2f", (100 - (evt.finalDamage / evt.damage) * 100)) + "% &7- &f" + String.format("%.2f", evt.damage - evt.finalDamage)
            
            perpetrator.sendMsg0(getDamageMessages(sourceDamage, finalDamage, defenseDamage))
        }
    }
    
    @EventHandler
    fun onJoin(evt: PlayerJoinEvent) {
        val player = evt.player
        if (player.hasMetadata("NPC")) return
        
        rewardTasks[player.uniqueId] =
            RecurringReward(player).runTaskTimerAsynchronously(instance, rewardDelay.toLong(), rewardSpeed.toLong())
        
        DEFAULT_ADD_EFFECTS.forEach { player.addPotionEffect(it) }
    }
    
    @EventHandler
    fun onDeath(evt: PlayerRespawnEvent) {
        val player = evt.player
        
        Bukkit.getScheduler().runTaskLater(instance, { DEFAULT_ADD_EFFECTS.forEach { player.addPotionEffect(it) } }, 21L)
    }
    
    @EventHandler
    fun onQuit(evt: PlayerQuitEvent) {
        val player = evt.player
        if (player.hasMetadata("NPC")) return
        
        val uid = player.uniqueId
        if (reportDamageActives.contains(uid)) reportDamageActives.remove(uid)
        
        if (rewardTasks[uid] == null) return
        rewardTasks[uid]!!.cancel()
        rewardTasks.remove(uid)
    }
    
    @EventHandler
    fun onChangeSlot(evt: PlayerItemHeldEvent) {
        val player = evt.player
        
        player.playSound(player.location, Sound.NOTE_STICKS, 1.0F, 1.2F)
    }
}