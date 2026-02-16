package cn.irina.extend.command.impl.admin

import cn.irina.extend.utils.sendMsg
import org.bukkit.Material
import org.bukkit.enchantments.Enchantment
import org.bukkit.entity.Player
import revxrsal.commands.annotation.Command
import revxrsal.commands.annotation.CommandPlaceholder
import revxrsal.commands.annotation.Subcommand
import revxrsal.commands.bukkit.actor.BukkitCommandActor
import revxrsal.commands.bukkit.annotation.CommandPermission
import revxrsal.commands.bukkit.annotation.FallbackPrefix

/**
 * @author Irina
 * @since 2026/1/28 03:22
 */

@FallbackPrefix("irina")
@Command("ench", "ec", "enchant")
@CommandPermission("irina.admin")
class EnchantCommand {
    @CommandPlaceholder
    fun onCommand(actor: BukkitCommandActor, enchantName: String?, level: Int?) {
        val sender = actor.requirePlayer()
        
        if (enchantName == null || level == null) {
            sender.sendMsg("&c参数不全!")
            return
        }
        
        if (level !in 1 ..< 32768) {
            sender.sendMsg("&c等级数不可小于等于0 或 大于等于32768!")
            return
        }
        
        val enchant = getEnchant(enchantName)
        if (enchant == null) {
            sender.sendMsg("&c不存在的附魔!")
            return
        }
        
        val itemHand = sender.itemInHand
        if (itemHand == null || itemHand.type == Material.AIR) {
            sender.sendMsg("&c必须手持任意物品!")
            return
        }
        
        itemHand.addUnsafeEnchantment(enchant, level)
        sender.sendMsg("&a成功")
    }
    
    @Subcommand("remove")
    fun onRemoveEnchant(actor: BukkitCommandActor, enchantName: String?) {
        val sender = actor.requirePlayer()
        
        if (enchantName == null) {
            sender.sendMsg("&c参数不全!")
            return
        }
        
        val enchant = getEnchant(enchantName)
        if (enchant == null) {
            sender.sendMsg("&c不存在的附魔!")
            return
        }
        
        val itemHand = sender.itemInHand
        if (itemHand == null || itemHand.type == Material.AIR) {
            sender.sendMsg("&c必须手持任意物品!")
            return
        }
        
        itemHand.removeEnchantment(enchant)
        sender.sendMsg("&a成功")
    }
    
    private fun getEnchant(name: String): Enchantment? {
        return when (name.trim()) {
            "保护" -> Enchantment.PROTECTION_ENVIRONMENTAL
            "火焰保护" -> Enchantment.PROTECTION_FIRE
            "摔落保护" -> Enchantment.PROTECTION_FALL
            "爆炸保护" -> Enchantment.PROTECTION_EXPLOSIONS
            "弹射物保护" -> Enchantment.PROTECTION_PROJECTILE
            "水下呼吸" -> Enchantment.OXYGEN
            "水下速掘" -> Enchantment.WATER_WORKER
            "深海探索者" -> Enchantment.DEPTH_STRIDER
            "锋利" -> Enchantment.DAMAGE_ALL
            "亡灵杀手" -> Enchantment.DAMAGE_UNDEAD
            "节肢杀手" -> Enchantment.DAMAGE_ARTHROPODS
            "击退" -> Enchantment.KNOCKBACK
            "火焰附加" -> Enchantment.FIRE_ASPECT
            "抢夺" -> Enchantment.LOOT_BONUS_MOBS
            "效率" -> Enchantment.DIG_SPEED
            "精准采集" -> Enchantment.SILK_TOUCH
            "耐久" -> Enchantment.DURABILITY
            "时运" -> Enchantment.LOOT_BONUS_BLOCKS
            "力量" -> Enchantment.ARROW_DAMAGE
            "冲击" -> Enchantment.ARROW_KNOCKBACK
            "火矢" -> Enchantment.ARROW_FIRE
            "无限" -> Enchantment.ARROW_INFINITE
            "海之眷顾" -> Enchantment.LUCK
            "饵钓" -> Enchantment.LURE
            "荆棘" -> Enchantment.THORNS
            else -> null
        }
    }
}