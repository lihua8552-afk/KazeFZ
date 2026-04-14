package com.kazemar.kazefz.command;

import com.kazemar.kazefz.KazeFZ;
import com.kazemar.kazefz.gui.BranchEditGUI;
import com.kazemar.kazefz.model.BranchGroup;
import com.kazemar.kazefz.model.CommandEntry;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * FZ主命令处理器
 */
public class FZCommand implements CommandExecutor, TabCompleter {
    
    private final KazeFZ plugin;
    
    public FZCommand(KazeFZ plugin) {
        this.plugin = plugin;
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }
        
        String subCommand = args[0].toLowerCase();
        
        switch (subCommand) {
            case "create" -> handleCreate(sender, args);
            case "edit" -> handleEdit(sender, args);
            case "delete" -> handleDelete(sender, args);
            case "open" -> handleOpen(sender, args);
            case "add" -> handleAdd(sender, args);
            case "remove" -> handleRemove(sender, args);
            case "info" -> handleInfo(sender, args);
            case "list" -> handleList(sender);
            case "reload" -> handleReload(sender);
            case "enable" -> handleEnable(sender);
            case "disable" -> handleDisable(sender);
            case "help" -> sendHelp(sender);
            default -> msg(sender, "§c未知命令，使用 /fz help 查看帮助");
        }
        
        return true;
    }
    
    private void handleCreate(CommandSender sender, String[] args) {
        if (!sender.hasPermission("kazefz.admin")) {
            msg(sender, "§c你没有权限执行此命令");
            return;
        }
        
        if (args.length < 2) {
            msg(sender, "§c用法: /fz create <名称>");
            return;
        }
        
        String name = args[1];
        
        if (plugin.getBranchManager().hasBranch(name)) {
            msg(sender, "§c分支组 §e" + name + " §c已存在");
            return;
        }
        
        if (plugin.getBranchManager().createBranch(name)) {
            msg(sender, "§a成功创建分支组: §e" + name);
            msg(sender, "§7使用 §f/fz edit " + name + " §7进行编辑");
        } else {
            msg(sender, "§c创建分支组失败");
        }
    }
    
    private void handleEdit(CommandSender sender, String[] args) {
        if (!sender.hasPermission("kazefz.admin")) {
            msg(sender, "§c你没有权限执行此命令");
            return;
        }
        
        if (!(sender instanceof Player player)) {
            msg(sender, "§c此命令只能由玩家执行");
            return;
        }
        
        if (args.length < 2) {
            msg(sender, "§c用法: /fz edit <名称>");
            return;
        }
        
        String name = args[1];
        BranchGroup group = plugin.getBranchManager().getBranch(name);
        
        if (group == null) {
            msg(sender, "§c分支组 §e" + name + " §c不存在");
            return;
        }
        
        new BranchEditGUI(plugin, group).open(player);
    }
    
    private void handleDelete(CommandSender sender, String[] args) {
        if (!sender.hasPermission("kazefz.admin")) {
            msg(sender, "§c你没有权限执行此命令");
            return;
        }
        
        if (args.length < 2) {
            msg(sender, "§c用法: /fz delete <名称>");
            return;
        }
        
        String name = args[1];
        
        if (plugin.getBranchManager().deleteBranch(name)) {
            msg(sender, "§a成功删除分支组: §e" + name);
        } else {
            msg(sender, "§c分支组 §e" + name + " §c不存在");
        }
    }
    
    private void handleOpen(CommandSender sender, String[] args) {
        if (!sender.hasPermission("kazefz.use")) {
            msg(sender, "§c你没有权限执行此命令");
            return;
        }
        
        if (args.length < 3) {
            msg(sender, "§c用法: /fz open <玩家名> <分支组名>");
            return;
        }
        
        String playerName = args[1];
        String branchName = args[2];
        
        Player target = Bukkit.getPlayer(playerName);
        if (target == null) {
            msg(sender, "§c玩家 §e" + playerName + " §c不在线");
            return;
        }
        
        BranchGroup group = plugin.getBranchManager().getBranch(branchName);
        if (group == null) {
            msg(sender, "§c分支组 §e" + branchName + " §c不存在");
            return;
        }
        
        // 获取执行者 (用于占位符替换)
        Player executor = (sender instanceof Player) ? (Player) sender : target;
        
        // 静默执行，不输出任何消息
        plugin.getExecutionManager().executeBranch(target, group, executor);
    }
    
    private void handleAdd(CommandSender sender, String[] args) {
        if (!sender.hasPermission("kazefz.admin")) {
            msg(sender, "§c你没有权限执行此命令");
            return;
        }
        
        // /fz add <分支组> <权限> <命令...>
        // /fz add <分支组> group:<权限组> <命令...>
        if (args.length < 4) {
            msg(sender, "§c用法: /fz add <分支组> <权限> <命令>");
            msg(sender, "§7权限格式: 普通权限节点 或 group:权限组名");
            return;
        }
        
        String branchName = args[1];
        String permission = args[2];
        
        BranchGroup group = plugin.getBranchManager().getBranch(branchName);
        if (group == null) {
            msg(sender, "§c分支组 §e" + branchName + " §c不存在");
            return;
        }
        
        // 拼接命令（从第4个参数开始）
        StringBuilder cmdBuilder = new StringBuilder();
        for (int i = 3; i < args.length; i++) {
            if (i > 3) cmdBuilder.append(" ");
            cmdBuilder.append(args[i]);
        }
        String command = cmdBuilder.toString();
        
        // 创建命令条目
        CommandEntry entry = new CommandEntry();
        
        // 检查是否使用权限组
        if (permission.toLowerCase().startsWith("group:")) {
            entry.setRequiredPermission(permission.substring(6));
            entry.setUsePermissionGroup(true);
        } else {
            entry.setRequiredPermission(permission);
            entry.setUsePermissionGroup(false);
        }
        
        entry.setCommand(command);
        entry.setExecuteAsOp(true); // 默认以OP权限执行
        
        group.addEntry(entry);
        plugin.getBranchManager().saveBranch(group);
        
        msg(sender, "§a成功添加命令到分支组 §e" + branchName);
        msg(sender, "§7权限: §f" + permission);
        msg(sender, "§7命令: §f" + command);
    }
    
    private void handleRemove(CommandSender sender, String[] args) {
        if (!sender.hasPermission("kazefz.admin")) {
            msg(sender, "§c你没有权限执行此命令");
            return;
        }
        
        if (args.length < 3) {
            msg(sender, "§c用法: /fz remove <分支组> <索引>");
            msg(sender, "§7使用 /fz info <分支组> 查看索引");
            return;
        }
        
        String branchName = args[1];
        int index;
        
        try {
            index = Integer.parseInt(args[2]) - 1; // 用户输入从1开始
        } catch (NumberFormatException e) {
            msg(sender, "§c索引必须是数字");
            return;
        }
        
        BranchGroup group = plugin.getBranchManager().getBranch(branchName);
        if (group == null) {
            msg(sender, "§c分支组 §e" + branchName + " §c不存在");
            return;
        }
        
        CommandEntry removed = group.removeEntryByIndex(index);
        if (removed == null) {
            msg(sender, "§c索引超出范围，当前共 §e" + group.getEntryCount() + " §c条命令");
            return;
        }
        
        plugin.getBranchManager().saveBranch(group);
        msg(sender, "§a成功删除第 §e" + (index + 1) + " §a条命令");
        msg(sender, "§7已删除: §f" + removed.getCommand());
    }
    
    private void handleInfo(CommandSender sender, String[] args) {
        if (!sender.hasPermission("kazefz.admin")) {
            msg(sender, "§c你没有权限执行此命令");
            return;
        }
        
        if (args.length < 2) {
            msg(sender, "§c用法: /fz info <分支组>");
            return;
        }
        
        String branchName = args[1];
        BranchGroup group = plugin.getBranchManager().getBranch(branchName);
        
        if (group == null) {
            msg(sender, "§c分支组 §e" + branchName + " §c不存在");
            return;
        }
        
        msg(sender, "§6=== 分支组: " + branchName + " ===");
        
        List<CommandEntry> entries = group.getEntries();
        if (entries.isEmpty()) {
            msg(sender, "§7(空，暂无命令条目)");
            return;
        }
        
        for (int i = 0; i < entries.size(); i++) {
            CommandEntry entry = entries.get(i);
            String permType = entry.isUsePermissionGroup() ? "§b[组]" : "§a[权限]";
            String opTag = entry.isExecuteAsOp() ? "§c[OP]" : "";
            msg(sender, "§e" + (i + 1) + ". " + permType + " §f" + entry.getRequiredPermission() + " " + opTag);
            msg(sender, "   §7命令: §f" + entry.getCommand());
        }
    }
    
    private void handleList(CommandSender sender) {
        if (!sender.hasPermission("kazefz.admin")) {
            msg(sender, "§c你没有权限执行此命令");
            return;
        }
        
        Set<String> branches = plugin.getBranchManager().getAllBranchNames();
        
        if (branches.isEmpty()) {
            msg(sender, "§7当前没有任何分支组");
            return;
        }
        
        msg(sender, "§6=== 权限分支组列表 ===");
        for (String name : branches) {
            BranchGroup group = plugin.getBranchManager().getBranch(name);
            int count = group != null ? group.getEntryCount() : 0;
            msg(sender, "§e• " + name + " §7(" + count + " 条命令)");
        }
    }
    
    private void handleReload(CommandSender sender) {
        if (!sender.hasPermission("kazefz.admin")) {
            msg(sender, "§c你没有权限执行此命令");
            return;
        }
        
        plugin.reload();
        msg(sender, "§a配置已重载");
    }
    
    private void handleEnable(CommandSender sender) {
        if (!sender.hasPermission("kazefz.admin")) {
            msg(sender, "§c你没有权限执行此命令");
            return;
        }
        
        if (plugin.isEnabled()) {
            msg(sender, "§e插件已经处于启用状态");
        } else {
            Bukkit.getPluginManager().enablePlugin(plugin);
            msg(sender, "§a插件已启用");
        }
    }
    
    private void handleDisable(CommandSender sender) {
        if (!sender.hasPermission("kazefz.admin")) {
            msg(sender, "§c你没有权限执行此命令");
            return;
        }
        
        msg(sender, "§e插件即将禁用...");
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            Bukkit.getPluginManager().disablePlugin(plugin);
        }, 1L);
    }
    
    private void sendHelp(CommandSender sender) {
        msg(sender, "§6=== KazeFZ 权限分支插件 ===");
        msg(sender, "§e/fz create <名称> §7- 创建分支组");
        msg(sender, "§e/fz edit <名称> §7- 编辑分支组 (GUI,仅玩家)");
        msg(sender, "§e/fz delete <名称> §7- 删除分支组");
        msg(sender, "§e/fz add <分支组> <权限> <命令> §7- 添加命令");
        msg(sender, "§e/fz remove <分支组> <索引> §7- 删除命令");
        msg(sender, "§e/fz info <分支组> §7- 查看分支组详情");
        msg(sender, "§e/fz open <玩家> <分支组> §7- 为玩家执行分支");
        msg(sender, "§e/fz list §7- 列出所有分支组");
        msg(sender, "§e/fz reload §7- 热重载配置");
        msg(sender, "§e/fz enable §7- 热启用插件");
        msg(sender, "§e/fz disable §7- 热禁用插件");
    }
    
    private void msg(CommandSender sender, String message) {
        sender.sendMessage(KazeFZ.CHAT_PREFIX + message);
    }
    
    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();
        
        if (args.length == 1) {
            String input = args[0].toLowerCase();
            for (String cmd : new String[]{"create", "edit", "delete", "add", "remove", "info", "open", "list", "reload", "enable", "disable", "help"}) {
                if (cmd.startsWith(input)) {
                    completions.add(cmd);
                }
            }
        } else if (args.length == 2) {
            String subCmd = args[0].toLowerCase();
            String input = args[1].toLowerCase();
            
            if (subCmd.equals("edit") || subCmd.equals("delete") || subCmd.equals("add") || subCmd.equals("remove") || subCmd.equals("info")) {
                for (String name : plugin.getBranchManager().getAllBranchNames()) {
                    if (name.toLowerCase().startsWith(input)) {
                        completions.add(name);
                    }
                }
            } else if (subCmd.equals("open")) {
                for (Player player : Bukkit.getOnlinePlayers()) {
                    if (player.getName().toLowerCase().startsWith(input)) {
                        completions.add(player.getName());
                    }
                }
            }
        } else if (args.length == 3 && args[0].equalsIgnoreCase("open")) {
            String input = args[2].toLowerCase();
            for (String name : plugin.getBranchManager().getAllBranchNames()) {
                if (name.toLowerCase().startsWith(input)) {
                    completions.add(name);
                }
            }
        }
        
        return completions;
    }
}
