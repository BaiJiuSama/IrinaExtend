package cn.irina.extend

import cn.irina.extend.command.CommandExceptionHandler
import cn.irina.extend.manager.ConfigManager
import cn.irina.extend.utils.ClassUtil
import cn.irina.extend.utils.Log
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.bukkit.event.HandlerList
import org.bukkit.event.Listener
import org.bukkit.plugin.java.JavaPlugin
import revxrsal.commands.Lamp
import revxrsal.commands.bukkit.BukkitLamp
import revxrsal.commands.bukkit.actor.BukkitCommandActor

class Main : JavaPlugin() {
    companion object {
        @JvmStatic
        lateinit var instance: Main
        
        private lateinit var lamp: Lamp<BukkitCommandActor>
    }
    
    lateinit var configManager: ConfigManager
    
    override fun onEnable() {
        instance = this
        saveDefaultConfig()
        
        if (!checkDepend()) return
        
        Bukkit.getScheduler().runTaskLater(this, {
            Log.info("[Main] | 加载中...")
            val startTime = System.currentTimeMillis()
            
            runCatching {
                //加载逻辑
                
                initManager()
                initListener()
                initCommand()
            }.onFailure {
                it.printStackTrace()
                Log.error("[Main] | 加载失败")
                
                Thread.sleep(2000L)
                Runtime.getRuntime().halt(0)
            }
            
            val endTime = System.currentTimeMillis()
            val finalTime = (endTime - startTime) / 1000.0
            Log.info("[Main] | 本次启动时长: $finalTime 秒")
        }, 21L)
    }
    
    override fun onDisable() {
        HandlerList.unregisterAll(this)
        lamp.unregisterAllCommands()
    }
    
    private val depends = listOf("XConomy")
    private fun checkDepend(): Boolean {
        Log.info("开始检查硬前置...")
        
        depends.forEach {
            val plugin = Bukkit.getPluginManager().getPlugin(it)
            if (plugin == null || !plugin.isEnabled) {
                Log.error("前置 $it 缺失, 插件即将关闭.")
                
                Thread.sleep(2000L)
                Runtime.getRuntime().halt(0)
                return false
            } else Log.info("前置: $it | √")
        }
        
        Log.info("前置检查完毕!")
        return true
    }
    
    private fun initManager() {
        configManager = ConfigManager()
    }
    
    private fun initCommand() = runCatching {
        Log.info("[Command] | 开始加载...")
        lamp = BukkitLamp.builder(this)
            .exceptionHandler(CommandExceptionHandler())
            .suggestionProviders { providers ->
                providers.addProvider(Player::class.java) { _ -> Bukkit.getOnlinePlayers().map { it.name } }
            }
            .build()
        
        val objects = ClassUtil.getClassesInPackage(this, "cn.irina.extend.command.impl")
        
        objects.forEach {
            if (it.canonicalName == null || it.canonicalName.endsWith(".Companion") || it.isSynthetic) return@forEach
            lamp.register(it.getConstructor().newInstance())
            Log.info("[Command] | 加载指令类: ${it!!.simpleName}")
        }
        
        Log.info("[Command] | 加载完毕")
    }.onFailure {
        it.printStackTrace()
        Log.error("[Command] | 加载指令类失败!")
        
        Runtime.getRuntime().halt(0)
    }
    
    private fun initListener() {
        Log.info("[Listener] | 开始加载...")
        val classes = ClassUtil.getClassesInPackage(this, "cn.irina.extend")
            .filter { Listener::class.java.isAssignableFrom(it) }
            .filterNotNull()
        
        classes.forEach { c ->
            runCatching {
                Bukkit.getPluginManager().registerEvents(c.getConstructor().newInstance() as Listener, this)
                Log.info("[Listener] | 加载事件: ${c.simpleName}")
            }.onFailure {
                Log.error("[Listener] | 无法加载 ${c.simpleName}")
                it.printStackTrace()
            }
        }
        
        Log.info("[Listener] | 加载完毕")
    }
}
