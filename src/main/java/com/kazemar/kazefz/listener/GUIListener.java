package com.kazemar.kazefz.listener;

import com.kazemar.kazefz.KazeFZ;
import com.kazemar.kazefz.gui.BranchEditGUI;
import com.kazemar.kazefz.manager.InputManager;
import com.kazemar.kazefz.model.CommandEntry;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;

/**
 * GUI监听器 - 处理GUI点击事件
 */
public class GUIListener implements Listener {
    
    private final KazeFZ plugin;
    
    public GUIListener(KazeFZ plugin) {
        this.plugin = plugin;
    }
    
    @EventHandler(priority = EventPriority.HIGH)
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        
        if (!(event.getInventory().getHolder() instanceof BranchEditGUI gui)) {
            return;
        }
        
        event.setCancelled(true);
        
        int slot = event.getRawSlot();
        if (slot < 0 || slot >= event.getInventory().getSize()) {
            return;
        }
        
        ClickType click = event.getClick();
        
        // 添加按钮
        if (gui.isAddButtonSlot(slot)) {
            CommandEntry newEntry = new CommandEntry();
            gui.getGroup().addEntry(newEntry);
            plugin.getBranchManager().save();
            gui.refresh();
            player.sendMessage("§a已添加新的命令串，请点击进行配置");
            return;
        }
        
        // 删除分支组按钮
        if (gui.isDeleteGroupSlot(slot)) {
            String groupName = gui.getGroup().getName();
            player.closeInventory();
            plugin.getBranchManager().deleteBranch(groupName);
            player.sendMessage("§c已删除分支组: " + groupName);
            return;
        }
        
        // 保存按钮
        if (gui.isSaveSlot(slot)) {
            plugin.getBranchManager().save();
            player.sendMessage("§a已保存所有更改");
            return;
        }
        
        // 上一页
        if (gui.isPrevPageSlot(slot)) {
            gui.prevPage();
            return;
        }
        
        // 下一页
        if (gui.isNextPageSlot(slot)) {
            gui.nextPage();
            return;
        }
        
        // 命令条目区域
        if (gui.isEntrySlot(slot)) {
            CommandEntry entry = gui.getEntryAtSlot(slot);
            if (entry == null) {
                return;
            }
            
            // Shift+右键删除
            if (click == ClickType.SHIFT_RIGHT) {
                gui.getGroup().removeEntry(entry.getId());
                plugin.getBranchManager().save();
                gui.refresh();
                player.sendMessage("§c已删除命令串");
                return;
            }
            
            // Shift+左键切换执行方式（三种模式循环：玩家权限 -> 玩家+OP -> 控制台）
            if (click == ClickType.SHIFT_LEFT) {
                if (entry.isExecuteAsConsole()) {
                    // 控制台 -> 玩家权限
                    entry.setExecuteAsConsole(false);
                    entry.setExecuteAsOp(false);
                    player.sendMessage("§a已切换为: §e玩家权限执行");
                } else if (entry.isExecuteAsOp()) {
                    // 玩家+OP -> 控制台
                    entry.setExecuteAsOp(false);
                    entry.setExecuteAsConsole(true);
                    player.sendMessage("§a已切换为: §c控制台执行");
                } else {
                    // 玩家权限 -> 玩家+OP
                    entry.setExecuteAsOp(true);
                    player.sendMessage("§a已切换为: §6玩家+OP权限执行");
                }
                plugin.getBranchManager().save();
                gui.refresh();
                return;
            }
            
            // 左键设置权限
            if (click == ClickType.LEFT) {
                player.closeInventory();
                plugin.getInputManager().startInput(
                    player.getUniqueId(),
                    gui.getGroup().getName(),
                    entry.getId(),
                    InputManager.InputType.PERMISSION
                );
                player.sendMessage("§e请在聊天框中输入所需权限:");
                player.sendMessage("§7格式: §f权限节点 §7或 §dgroup:权限组ID");
                player.sendMessage("§7例如: §fmy.custom.permission §7或 §dgroup:guizu");
                player.sendMessage("§7输入 §ccancel §7取消");
                return;
            }
            
            // 右键设置命令
            if (click == ClickType.RIGHT) {
                player.closeInventory();
                plugin.getInputManager().startInput(
                    player.getUniqueId(),
                    gui.getGroup().getName(),
                    entry.getId(),
                    InputManager.InputType.COMMAND
                );
                player.sendMessage("§e请在聊天框中输入要执行的命令:");
                player.sendMessage("§7格式: §6op §f命令 §7或 §apt §f命令 §7或 §cconsole §f命令");
                player.sendMessage("§6op §7- 玩家+OP权限 | §apt §7- 玩家权限 | §cconsole §7- 控制台执行");
                player.sendMessage("§7可用占位符: §f{player} §7- 目标玩家名");
                player.sendMessage("§7例如: §cconsole fancydialogs:dialog open 1c {player}");
                player.sendMessage("§7输入 §ccancel §7取消");
                return;
            }
        }
    }
    
    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        if (event.getInventory().getHolder() instanceof BranchEditGUI) {
            event.setCancelled(true);
        }
    }
}
