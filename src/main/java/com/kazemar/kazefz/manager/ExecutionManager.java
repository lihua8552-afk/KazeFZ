package com.kazemar.kazefz.manager;

import com.kazemar.kazefz.KazeFZ;
import com.kazemar.kazefz.model.BranchGroup;
import com.kazemar.kazefz.model.CommandEntry;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

/**
 * 执行管理器 - 负责检查权限并静默执行命令
 * 命令执行时玩家无法看到，后台也无提示
 * 命令以玩家身份发出(OP或普通权限)
 */
public class ExecutionManager {
    
    private final KazeFZ plugin;
    
    public ExecutionManager(KazeFZ plugin) {
        this.plugin = plugin;
    }
    
    /**
     * 执行分支组中符合权限的命令
     * @param target 目标玩家
     * @param group 分支组
     * @param executor 执行者 (用于替换占位符的玩家)
     * @return 执行的命令数量
     */
    public int executeBranch(Player target, BranchGroup group, Player executor) {
        List<CommandEntry> matchedEntries = new ArrayList<>();
        
        // 检查每个命令条目的权限
        for (CommandEntry entry : group.getEntries()) {
            if (!entry.isConfigured()) {
                continue;
            }
            
            boolean hasPermission = checkPermission(target, entry);
            if (hasPermission) {
                matchedEntries.add(entry);
            }
        }
        
        // 静默执行匹配的命令
        for (CommandEntry entry : matchedEntries) {
            executeSilentCommand(target, entry);
        }
        
        return matchedEntries.size();
    }
    
    /**
     * 检查玩家是否拥有命令条目所需的权限
     * 严格检查，确保只有真正有权限的玩家才能执行
     */
    private boolean checkPermission(Player player, CommandEntry entry) {
        String permission = entry.getRequiredPermission();
        
        if (permission == null || permission.isEmpty()) {
            return false;
        }
        
        // 如果使用权限组判断 (通过group:前缀设置的)
        if (entry.isUsePermissionGroup()) {
            return checkPermissionGroup(player, permission);
        }
        
        // 如果权限字符串不包含点号，可能是权限组名称（兼容旧数据）
        // 这种情况下也使用权限组检查
        if (!permission.contains(".")) {
            return checkPermissionGroup(player, permission);
        }
        
        // 普通权限节点检查 (如 my.custom.permission)
        return player.hasPermission(permission);
    }
    
    /**
     * 检查玩家是否在指定权限组中
     * 适配PermissionGroup插件的/qx create创建的自定义权限组
     * 同时检查主权限组和自定义权限组
     * 严格模式：只通过PermissionGroup插件检查，不使用回退
     */
    private boolean checkPermissionGroup(Player player, String groupId) {
        try {
            // 尝试获取PermissionGroup插件实例
            Class<?> pluginClass = Class.forName("com.hunterrpg.permissiongroup.PermissionGroup");
            Object pluginInstance = pluginClass.getMethod("getInstance").invoke(null);
            
            if (pluginInstance == null) {
                return false;
            }
            
            // 获取PlayerGroupManager
            Object playerGroupManager = pluginClass.getMethod("getPlayerGroupManager").invoke(pluginInstance);
            
            if (playerGroupManager == null) {
                return false;
            }
            
            Class<?> managerClass = playerGroupManager.getClass();
            
            // 优先使用isInAnyGroup - 同时检查主权限组和自定义权限组
            try {
                Boolean result = (Boolean) managerClass.getMethod("isInAnyGroup", Player.class, String.class)
                    .invoke(playerGroupManager, player, groupId);
                if (result != null && result) {
                    return true;
                }
            } catch (NoSuchMethodException e) {
                // 方法不存在，尝试其他方法
            }
            
            // 检查主权限组
            String playerMainGroup = (String) managerClass.getMethod("getPlayerGroup", Player.class)
                .invoke(playerGroupManager, player);
            if (playerMainGroup != null && playerMainGroup.equalsIgnoreCase(groupId)) {
                return true;
            }
            
            // 检查自定义权限组
            try {
                Boolean hasCustom = (Boolean) managerClass.getMethod("hasCustomGroup", Player.class, String.class)
                    .invoke(playerGroupManager, player, groupId);
                if (hasCustom != null && hasCustom) {
                    return true;
                }
            } catch (NoSuchMethodException e) {
                // 方法不存在
            }
            
            // 玩家不在该权限组中
            return false;
            
        } catch (ClassNotFoundException e) {
            // PermissionGroup插件未安装 - 返回false
            return false;
        } catch (Exception e) {
            // API调用失败 - 返回false
            return false;
        }
    }
    
    /**
     * 静默执行命令 - 玩家看不到，后台无提示
     * 支持三种执行模式：控制台、玩家+OP、玩家普通权限
     */
    private void executeSilentCommand(Player target, CommandEntry entry) {
        String command = entry.getCommand();
        
        // 替换占位符
        command = command.replace("{player}", target.getName());
        command = command.replace("(player)", target.getName());
        command = command.replace("%player%", target.getName());
        
        // 确保命令不以/开头
        if (command.startsWith("/")) {
            command = command.substring(1);
        }
        
        final String finalCommand = command;
        
        // 在主线程静默执行命令
        Bukkit.getScheduler().runTask(plugin, () -> {
            if (!target.isOnline()) {
                return;
            }
            
            if (entry.isExecuteAsConsole()) {
                // 以控制台身份执行命令（适用于需要控制台权限的命令，如fancydialogs:dialog）
                executeAsConsole(finalCommand);
            } else if (entry.isExecuteAsOp()) {
                // 以玩家身份+临时OP权限执行
                executeAsPlayerWithOp(target, finalCommand);
            } else {
                // 以玩家普通权限执行
                target.performCommand(finalCommand);
            }
        });
    }
    
    /**
     * 以控制台身份执行命令
     * 适用于需要控制台权限的命令，如 /fancydialogs:dialog open 1c {player}
     */
    private void executeAsConsole(String command) {
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command);
    }
    
    /**
     * 以玩家身份执行命令，临时授予OP权限
     * 执行完毕后恢复原状态
     */
    private void executeAsPlayerWithOp(Player player, String command) {
        boolean wasOp = player.isOp();
        
        try {
            // 临时设置OP
            if (!wasOp) {
                player.setOp(true);
            }
            
            // 以玩家身份执行命令
            player.performCommand(command);
            
        } finally {
            // 恢复原OP状态
            if (!wasOp) {
                player.setOp(false);
            }
        }
    }
}
