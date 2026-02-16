package cn.irina.extend.listener

import org.bukkit.World
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.weather.ThunderChangeEvent
import org.bukkit.event.weather.WeatherChangeEvent

/**
 * @author Irina
 * @since 2026/1/28 00:46
 */

class WorldListener: Listener {
    @EventHandler
    fun onWeatherChange(evt: WeatherChangeEvent) {
        if (!evt.toWeatherState()) return
        evt.isCancelled = true
        clearWeather(evt.world)
    }
    
    @EventHandler
    fun onThunder(evt: ThunderChangeEvent) {
        if (!evt.toThunderState()) return
        evt.isCancelled = true
        clearWeather(evt.world)
    }
    
    private fun clearWeather(world: World) {
        world.setStorm(false)
        world.isThundering = false
        world.weatherDuration = 0
        world.thunderDuration = 0
    }
}