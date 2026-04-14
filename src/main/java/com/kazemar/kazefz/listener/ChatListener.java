package com.kazemar.kazefz.listener;

import com.kazemar.kazefz.KazeFZ;
import com.kazemar.kazefz.gui.BranchEditGUI;
import com.kazemar.kazefz.manager.InputManager;
import com.kazemar.kazefz.model.BranchGroup;
import com.kazemar.kazefz.model.CommandEntry;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

/**
 * 聊天监听器 - 处理玩家在聊天框中的输入
 */
public class ChatListener implements Listener {
    
    private final KazeFZ plugin;
    
    public ChatListener(KazeFZ plugin) {
        this.plugin = plugin;
    }
    
    @EventHandler(priority = EventPriority.LOWEST)
    public void onChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();
        InputManager.InputSession session = plugin.getInputManager().getSession(player.getUniqueId());
        
        if (session == null) {
            return;
        }
        
        event.setCancelled(true);
        String message = event.getMessage().trim();
        
        // 取消输入
        if (message.equalsIgnoreCase("cancel")) {
            plugin.getInputManager().clearSession(player.getUniqueId());
            player.sendMessage("§c已取消输入");
            reopenGUI(player, session.getBranchName());
            return;
        }
        
        BranchGroup group = plugin.getBranchManager().getBranch(session.getBranchName());
        if (group == null) {
            plugin.getInputManager().clearSession(player.getUniqueId());
            player.sendMessage("§c分支组不存在");
            return;
        }
        
        CommandEntry entry = group.getEntry(session.getEntryId());
        if (entry == null) {
            plugin.getInputManager().clearSession(player.getUniqueId());
            player.sendMessage("§c命令条目不存在");
            reopenGUI(player, session.getBranchName());
            return;
        }
        
        if (session.getType() == InputManager.InputType.PERMISSION) {
            handlePermissionInput(player, entry, message, session.getBranchName());
        } else {
            handleCommandInput(player, entry, message, session.getBranchName());
        }
        
        plugin.getInputManager().clearSession(player.getUniqueId());
        plugin.getBranchManager().save();
    }
    
    private void handlePermissionInput(Player player, CommandEntry entry, String input, String branchName) {
        // 检查是否使用权限组格式
        if (input.toLowerCase().startsWith("group:")) {
            String groupId = input.substring(6).trim();
            entry.setRequiredPermission(groupId);
            entry.setUsePermissionGroup(true);
            player.sendMessage("§a已设置权限组: §d" + groupId);
        } else {
            entry.setRequiredPermission(input);
            entry.setUsePermissionGroup(false);
            player.sendMessage("§a已设置权限节点: §b" + input);
        }
        
        reopenGUI(player, branchName);
    }
    
    private void handleCommandInput(Player player, CommandEntry entry, String input, String branchName) {
        String lowerInput = input.toLowerCase();
        
        boolean executeAsOp = false;
        boolean executeAsConsole = false;
        String command;
        
        if (lowerInput.startsWith("console ")) {
            // 控制台执行模式 - 适用于如 fancydialogs:dialog 等需要控制台权限的命令
            executeAsConsole = true;
            command = input.substring(8).trim();
        } else if (lowerInput.startsWith("op ")) {
            // 玩家+OP权限执行
            executeAsOp = true;
            command = input.substring(3).trim();
        } else if (lowerInput.startsWith("pt ")) {
            // 玩家普通权限执行
            executeAsOp = false;
            command = input.substring(3).trim();
        } else {
            // 默认使用玩家权限
            executeAsOp = false;
            command = input;
            player.sendMessage("§7未指定执行方式，默认使用玩家权限执行");
        }
        
        // 移除命令开头的斜杠
        if (command.startsWith("/")) {
            command = command.substring(1);
        }
        
        entry.setCommand(command);
        entry.setExecuteAsOp(executeAsOp);
        entry.setExecuteAsConsole(executeAsConsole);
        
        String execType;
        if (executeAsConsole) {
            execType = "§c控制台执行";
        } else if (executeAsOp) {
            execType = "§6玩家+OP权限";
        } else {
            execType = "§a玩家权限";
        }
        
        player.sendMessage("§a已设置命令: §f/" + command);
        player.sendMessage("§7执行方式: " + execType);
        
        reopenGUI(player, branchName);
    }
    
    private void reopenGUI(Player player, String branchName) {
        Bukkit.getScheduler().runTask(plugin, () -> {
            BranchGroup group = plugin.getBranchManager().getBranch(branchName);
            if (group != null) {
                new BranchEditGUI(plugin, group).open(player);
            }
        });
    }
}
