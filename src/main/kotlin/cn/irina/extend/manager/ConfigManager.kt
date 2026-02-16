package cn.irina.extend.manager

import cn.irina.extend.Main
import org.bukkit.configuration.file.YamlConfiguration
import java.io.File
import java.util.concurrent.ConcurrentHashMap

/**
 * @author Irina
 * @since 2026/1/27 23:16
 */

class ConfigManager {
    private val instance = Main.instance
    private val configCache = ConcurrentHashMap<String, YamlConfiguration>()
    
    /**
     * 如需获取 config.yml, 需直接输入英文句号前面的名称, 如 Config
     */
    fun getConfig(name: String): YamlConfiguration {
        var cfg = configCache[name.uppercase()]
        
        if (cfg == null) {
            if (loadConfig(name)) cfg = configCache[name.uppercase()]
            return cfg!!
        } else return cfg
    }
    
    /**
     * 传入 ID, 英文句号前的名称
     */
    private fun loadConfig(name: String): Boolean = try {
        val file = File(instance.dataFolder, "${name.lowercase()}.yml")
        if (!file.exists()) instance.saveResource("${name.lowercase()}.yml", false)
        val cfg = YamlConfiguration.loadConfiguration(file)
        
        configCache[name.uppercase()] = cfg
        return true
    } catch (e: Exception) {
        e.printStackTrace()
        return false
    }
}
