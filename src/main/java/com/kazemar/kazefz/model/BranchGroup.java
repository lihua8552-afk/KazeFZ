package com.kazemar.kazefz.model;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * 权限分支组 - 存储一组命令条目
 */
public class BranchGroup {
    
    private final String name;
    private final List<CommandEntry> entries;
    
    public BranchGroup(String name) {
        this.name = name;
        this.entries = new ArrayList<>();
    }
    
    public String getName() {
        return name;
    }
    
    public List<CommandEntry> getEntries() {
        return entries;
    }
    
    public void addEntry(CommandEntry entry) {
        entries.add(entry);
    }
    
    public boolean removeEntry(UUID entryId) {
        return entries.removeIf(e -> e.getId().equals(entryId));
    }
    
    public CommandEntry getEntry(UUID entryId) {
        return entries.stream()
            .filter(e -> e.getId().equals(entryId))
            .findFirst()
            .orElse(null);
    }
    
    public int getEntryCount() {
        return entries.size();
    }
    
    public CommandEntry removeEntryByIndex(int index) {
        if (index >= 0 && index < entries.size()) {
            return entries.remove(index);
        }
        return null;
    }
    
    public CommandEntry getEntryByIndex(int index) {
        if (index >= 0 && index < entries.size()) {
            return entries.get(index);
        }
        return null;
    }
}
