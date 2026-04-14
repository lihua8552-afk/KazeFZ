package com.kazemar.kazefz.gui;

import com.kazemar.kazefz.KazeFZ;
import com.kazemar.kazefz.model.BranchGroup;
import com.kazemar.kazefz.model.CommandEntry;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * 分支编辑GUI - 用于编辑权限分支组
 */
public class BranchEditGUI implements InventoryHolder {
    
    private final KazeFZ plugin;
    private final BranchGroup group;
    private final Inventory inventory;
    private int currentPage;
    
    private static final int ENTRIES_PER_PAGE = 45; // 上方5行用于显示命令条目
    private static final int ADD_BUTTON_SLOT = 49;  // 底部中间添加按钮
    private static final int PREV_PAGE_SLOT = 45;   // 上一页
    private static final int NEXT_PAGE_SLOT = 53;   // 下一页
    private static final int DELETE_GROUP_SLOT = 48; // 删除分支组
    private static final int SAVE_SLOT = 50;        // 保存按钮
    
    public BranchEditGUI(KazeFZ plugin, BranchGroup group) {
        this.plugin = plugin;
        this.group = group;
        this.currentPage = 0;
        this.inventory = Bukkit.createInventory(this, 54, "§6编辑分支: §e" + group.getName());
        refresh();
    }
    
    public void refresh() {
        inventory.clear();
        
        // 填充底部边框
        ItemStack border = createItem(Material.GRAY_STAINED_GLASS_PANE, " ");
        for (int i = 45; i < 54; i++) {
            inventory.setItem(i, border);
        }
        
        // 添加按钮
        inventory.setItem(ADD_BUTTON_SLOT, createItem(Material.LIME_DYE, 
            "§a✚ 添加命令串",
            "§7点击添加新的命令条目",
            "",
            "§e左键 §7- 添加新条目"));
        
        // 删除分支组按钮
        inventory.setItem(DELETE_GROUP_SLOT, createItem(Material.BARRIER,
            "§c✖ 删除此分支组",
            "§7点击删除整个分支组",
            "",
            "§c警告: 此操作不可逆!"));
        
        // 保存按钮
        inventory.setItem(SAVE_SLOT, createItem(Material.WRITABLE_BOOK,
            "§a✔ 保存更改",
            "§7点击保存所有更改"));
        
        // 显示命令条目
        List<CommandEntry> entries = group.getEntries();
        int startIndex = currentPage * ENTRIES_PER_PAGE;
        int endIndex = Math.min(startIndex + ENTRIES_PER_PAGE, entries.size());
        
        for (int i = startIndex; i < endIndex; i++) {
            CommandEntry entry = entries.get(i);
            int slot = i - startIndex;
            inventory.setItem(slot, createEntryItem(entry, i + 1));
        }
        
        // 分页按钮
        if (currentPage > 0) {
            inventory.setItem(PREV_PAGE_SLOT, createItem(Material.ARROW, 
                "§e◀ 上一页",
                "§7当前页: " + (currentPage + 1)));
        }
        
        int totalPages = (int) Math.ceil((double) entries.size() / ENTRIES_PER_PAGE);
        if (currentPage < totalPages - 1) {
            inventory.setItem(NEXT_PAGE_SLOT, createItem(Material.ARROW,
                "§e下一页 ▶",
                "§7当前页: " + (currentPage + 1) + "/" + totalPages));
        }
    }
    
    private ItemStack createEntryItem(CommandEntry entry, int index) {
        Material material;
        String statusColor;
        
        if (entry.isConfigured()) {
            material = Material.COMMAND_BLOCK;
            statusColor = "§a";
        } else if (entry.getRequiredPermission() != null && !entry.getRequiredPermission().isEmpty()) {
            material = Material.CHAIN_COMMAND_BLOCK;
            statusColor = "§e";
        } else {
            material = Material.STRUCTURE_BLOCK;
            statusColor = "§c";
        }
        
        // 确定执行方式显示
        String executeMode;
        if (entry.isExecuteAsConsole()) {
            executeMode = "§c控制台执行";
        } else if (entry.isExecuteAsOp()) {
            executeMode = "§6玩家+OP权限";
        } else {
            executeMode = "§a玩家权限";
        }
        
        List<String> lore = new ArrayList<>();
        lore.add("");
        lore.add("§7权限: " + (entry.getRequiredPermission().isEmpty() ? "§c未设置" : "§f" + entry.getRequiredPermission()));
        lore.add("§7权限类型: " + (entry.isUsePermissionGroup() ? "§d权限组" : "§b权限节点"));
        lore.add("§7命令: " + (entry.getCommand().isEmpty() ? "§c未设置" : "§f" + entry.getCommand()));
        lore.add("§7执行方式: " + executeMode);
        lore.add("");
        lore.add("§e左键 §7- 设置所需权限");
        lore.add("§e右键 §7- 设置执行命令");
        lore.add("§6Shift+左键 §7- 切换执行方式");
        lore.add("§cShift+右键 §7- 删除此条目");
        
        return createItem(material, statusColor + "命令串 #" + index, lore.toArray(new String[0]));
    }
    
    private ItemStack createItem(Material material, String name, String... lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(name);
            if (lore.length > 0) {
                List<String> loreList = new ArrayList<>();
                for (String line : lore) {
                    loreList.add(line);
                }
                meta.setLore(loreList);
            }
            item.setItemMeta(meta);
        }
        return item;
    }
    
    @Override
    public Inventory getInventory() {
        return inventory;
    }
    
    public BranchGroup getGroup() {
        return group;
    }
    
    public int getCurrentPage() {
        return currentPage;
    }
    
    public void setCurrentPage(int page) {
        this.currentPage = page;
        refresh();
    }
    
    public void nextPage() {
        int totalPages = (int) Math.ceil((double) group.getEntries().size() / ENTRIES_PER_PAGE);
        if (currentPage < totalPages - 1) {
            currentPage++;
            refresh();
        }
    }
    
    public void prevPage() {
        if (currentPage > 0) {
            currentPage--;
            refresh();
        }
    }
    
    public CommandEntry getEntryAtSlot(int slot) {
        if (slot < 0 || slot >= ENTRIES_PER_PAGE) {
            return null;
        }
        int index = currentPage * ENTRIES_PER_PAGE + slot;
        List<CommandEntry> entries = group.getEntries();
        if (index >= 0 && index < entries.size()) {
            return entries.get(index);
        }
        return null;
    }
    
    public boolean isAddButtonSlot(int slot) {
        return slot == ADD_BUTTON_SLOT;
    }
    
    public boolean isDeleteGroupSlot(int slot) {
        return slot == DELETE_GROUP_SLOT;
    }
    
    public boolean isSaveSlot(int slot) {
        return slot == SAVE_SLOT;
    }
    
    public boolean isPrevPageSlot(int slot) {
        return slot == PREV_PAGE_SLOT;
    }
    
    public boolean isNextPageSlot(int slot) {
        return slot == NEXT_PAGE_SLOT;
    }
    
    public boolean isEntrySlot(int slot) {
        return slot >= 0 && slot < ENTRIES_PER_PAGE;
    }
    
    public void open(Player player) {
        player.openInventory(inventory);
    }
}
