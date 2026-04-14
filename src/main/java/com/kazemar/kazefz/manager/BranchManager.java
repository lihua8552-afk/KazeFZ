package com.kazemar.kazefz.manager;

import com.kazemar.kazefz.KazeFZ;
import com.kazemar.kazefz.model.BranchGroup;
import com.kazemar.kazefz.model.CommandEntry;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 分支组管理器 - 管理所有权限分支组的创建、删除、保存和加载
 */
public class BranchManager {
    
    private final KazeFZ plugin;
    private final Map<String, BranchGroup> branchGroups;
    private final File dataFile;
    
    public BranchManager(KazeFZ plugin) {
        this.plugin = plugin;
        this.branchGroups = new ConcurrentHashMap<>();
        this.dataFile = new File(plugin.getDataFolder(), "branches.yml");
        load();
    }
    
    public boolean createBranch(String name) {
        if (branchGroups.containsKey(name.toLowerCase())) {
            return false;
        }
        branchGroups.put(name.toLowerCase(), new BranchGroup(name));
        save();
        return true;
    }
    
    public boolean deleteBranch(String name) {
        if (branchGroups.remove(name.toLowerCase()) != null) {
            save();
            return true;
        }
        return false;
    }
    
    public BranchGroup getBranch(String name) {
        return branchGroups.get(name.toLowerCase());
    }
    
    public boolean hasBranch(String name) {
        return branchGroups.containsKey(name.toLowerCase());
    }
    
    public Set<String> getAllBranchNames() {
        return new HashSet<>(branchGroups.keySet());
    }
    
    public void save() {
        YamlConfiguration config = new YamlConfiguration();
        
        for (Map.Entry<String, BranchGroup> entry : branchGroups.entrySet()) {
            BranchGroup group = entry.getValue();
            String path = "branches." + entry.getKey();
            
            config.set(path + ".name", group.getName());
            
            List<Map<String, Object>> entriesList = new ArrayList<>();
            for (CommandEntry cmdEntry : group.getEntries()) {
                Map<String, Object> entryMap = new LinkedHashMap<>();
                entryMap.put("id", cmdEntry.getId().toString());
                entryMap.put("permission", cmdEntry.getRequiredPermission());
                entryMap.put("usePermissionGroup", cmdEntry.isUsePermissionGroup());
                entryMap.put("command", cmdEntry.getCommand());
                entryMap.put("executeAsOp", cmdEntry.isExecuteAsOp());
                entryMap.put("executeAsConsole", cmdEntry.isExecuteAsConsole());
                entriesList.add(entryMap);
            }
            config.set(path + ".entries", entriesList);
        }
        
        try {
            config.save(dataFile);
        } catch (IOException e) {
            plugin.getLogger().severe("无法保存分支数据: " + e.getMessage());
        }
    }
    
    public void load() {
        branchGroups.clear();
        
        if (!dataFile.exists()) {
            return;
        }
        
        YamlConfiguration config = YamlConfiguration.loadConfiguration(dataFile);
        ConfigurationSection branchesSection = config.getConfigurationSection("branches");
        
        if (branchesSection == null) {
            return;
        }
        
        for (String key : branchesSection.getKeys(false)) {
            ConfigurationSection groupSection = branchesSection.getConfigurationSection(key);
            if (groupSection == null) continue;
            
            String name = groupSection.getString("name", key);
            BranchGroup group = new BranchGroup(name);
            
            List<Map<?, ?>> entriesList = groupSection.getMapList("entries");
            for (Map<?, ?> entryMap : entriesList) {
                try {
                    UUID id = UUID.fromString((String) entryMap.get("id"));
                    String permission = (String) entryMap.get("permission");
                    boolean usePermGroup = parseBoolean(entryMap.get("usePermissionGroup"));
                    String command = (String) entryMap.get("command");
                    boolean executeAsOp = parseBoolean(entryMap.get("executeAsOp"));
                    boolean executeAsConsole = parseBoolean(entryMap.get("executeAsConsole"));
                    
                    CommandEntry cmdEntry = new CommandEntry(id, permission, usePermGroup, command, executeAsOp, executeAsConsole);
                    group.addEntry(cmdEntry);
                } catch (Exception e) {
                    plugin.getLogger().warning("加载命令条目失败: " + e.getMessage());
                }
            }
            
            branchGroups.put(key.toLowerCase(), group);
        }
        
        plugin.getLogger().info("已加载 " + branchGroups.size() + " 个权限分支组");
    }
    
    public void reload() {
        load();
    }
    
    /**
     * 保存指定分支组（实际上保存所有数据，因为使用单文件存储）
     */
    public void saveBranch(BranchGroup group) {
        save();
    }
    
    /**
     * 解析布尔值，支持Boolean对象和字符串"true"/"false"
     */
    private boolean parseBoolean(Object obj) {
        if (obj == null) {
            return false;
        }
        if (obj instanceof Boolean) {
            return (Boolean) obj;
        }
        if (obj instanceof String) {
            return "true".equalsIgnoreCase((String) obj);
        }
        return false;
    }
}
