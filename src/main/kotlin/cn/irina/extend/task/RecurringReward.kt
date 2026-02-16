package cn.irina.extend.task

import cn.irina.extend.Main
import cn.irina.extend.utils.RandomUtil
import cn.irina.extend.utils.sendMsg0
import me.yic.xconomy.api.XConomyAPI
import org.bukkit.Sound
import org.bukkit.entity.Player
import org.bukkit.scheduler.BukkitRunnable

/**
 * @author Irina
 * @since 2026/1/29 00:42
 */

class RecurringReward(private val player: Player): BukkitRunnable() {
    companion object {
        private val xApi = XConomyAPI()
    }
    
    override fun run() {
        player.playSound(player.location, Sound.LEVEL_UP, 1.0F, 1.0F)
        player.sendMsg0("&6&l福利! &7参与游戏获得 &e${rewardCoin()}$ &7金币")
    }
    
    private fun rewardCoin(): Int {
        val amount = if (RandomUtil.hasSuccessfullyByChance(0.03)) 88888 else 2000
        xApi.changePlayerBalance(player.uniqueId, player.displayName, amount.toBigDecimal(), true)
        return amount
    }
}