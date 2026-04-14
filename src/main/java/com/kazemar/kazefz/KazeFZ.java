package com.kazemar.kazefz;

import com.kazemar.kazefz.command.FZCommand;
import com.kazemar.kazefz.listener.ChatListener;
import com.kazemar.kazefz.listener.GUIListener;
import com.kazemar.kazefz.manager.BranchManager;
import com.kazemar.kazefz.manager.ExecutionManager;
import com.kazemar.kazefz.manager.InputManager;
import org.bukkit.Bukkit;
import org.bukkit.event.HandlerList;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * KazeFZ - 权限分支执行插件
 * 根据玩家权限执行不同的命令分支
 * 
 * @author Kazemar
 * @version 1.0.0
 * @since MC 1.21.1
 * Copyright (c) 2024 Kazemar. All rights reserved.
 */
public class KazeFZ extends JavaPlugin {
    
    private static KazeFZ instance;
    
    // ANSI渐变色前缀
    public static final String PREFIX = "\u001B[38;2;255;165;0mK\u001B[38;2;255;140;0ma\u001B[38;2;255;115;0mz\u001B[38;2;255;90;0me\u001B[38;2;255;65;0mF\u001B[38;2;255;40;0mZ\u001B[0m ";
    public static final String CHAT_PREFIX = "§6K§ea§6z§ee§6F§eZ §7» §r";
    
    private BranchManager branchManager;
    private InputManager inputManager;
    private ExecutionManager executionManager;
    private GUIListener guiListener;
    private ChatListener chatListener;
    
    @Override
    public void onEnable() {
        instance = this;
        
        // 创建数据文件夹
        if (!getDataFolder().exists()) {
            getDataFolder().mkdirs();
        }
        
        // 初始化管理器
        initManagers();
        
        // 注册命令
        FZCommand fzCommand = new FZCommand(this);
        getCommand("fz").setExecutor(fzCommand);
        getCommand("fz").setTabCompleter(fzCommand);
        
        // 注册监听器
        registerListeners();
        
        // 检查PermissionGroup插件
        if (getServer().getPluginManager().getPlugin("PermissionGroup") != null) {
            logInfo("检测到 PermissionGroup 插件，已启用权限组集成");
        } else {
            logInfo("未检测到 PermissionGroup 插件，将使用标准权限检查");
        }
        
        logInfo("权限分支插件已启用! 版本: " + getDescription().getVersion());
        logInfo("作者: Kazemar | MC 1.21.1+");
    }
    
    @Override
    public void onDisable() {
        // 保存数据
        if (branchManager != null) {
            branchManager.save();
        }
        
        // 清理资源
        cleanup();
        
        // [BUG修复] 清理静态实例防止内存泄漏
        instance = null;
        
        logInfo("权限分支插件已禁用!");
    }
    
    private void initManagers() {
        branchManager = new BranchManager(this);
        inputManager = new InputManager(this);
        executionManager = new ExecutionManager(this);
    }
    
    private void registerListeners() {
        guiListener = new GUIListener(this);
        chatListener = new ChatListener(this);
        getServer().getPluginManager().registerEvents(guiListener, this);
        getServer().getPluginManager().registerEvents(chatListener, this);
    }
    
    private void cleanup() {
        // 注销所有监听器
        HandlerList.unregisterAll(this);
        
        // 取消所有任务
        Bukkit.getScheduler().cancelTasks(this);
        
        // 清理输入会话
        if (inputManager != null) {
            inputManager.clearAll();
        }
        
        // 清空引用
        guiListener = null;
        chatListener = null;
        branchManager = null;
        inputManager = null;
        executionManager = null;
    }
    
    /**
     * 热重载插件
     */
    public void reload() {
        logInfo("正在重载配置...");
        
        // 保存当前数据
        if (branchManager != null) {
            branchManager.save();
        }
        
        // 重新加载
        branchManager.reload();
        
        logInfo("配置重载完成!");
    }
    
    public void logInfo(String message) {
        getLogger().info(PREFIX + message);
    }
    
    public static KazeFZ getInstance() {
        return instance;
    }
    
    public BranchManager getBranchManager() {
        return branchManager;
    }
    
    public InputManager getInputManager() {
        return inputManager;
    }
    
    public ExecutionManager getExecutionManager() {
        return executionManager;
    }
}
