package com.kazemar.kazefz.manager;

import com.kazemar.kazefz.KazeFZ;
import com.kazemar.kazefz.model.CommandEntry;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 输入管理器 - 管理玩家在聊天框中的输入状态
 */
public class InputManager {
    
    public enum InputType {
        PERMISSION,  // 输入权限
        COMMAND      // 输入命令
    }
    
    public static class InputSession {
        private final String branchName;
        private final UUID entryId;
        private final InputType type;
        private final long createTime;
        
        public InputSession(String branchName, UUID entryId, InputType type) {
            this.branchName = branchName;
            this.entryId = entryId;
            this.type = type;
            this.createTime = System.currentTimeMillis();
        }
        
        public String getBranchName() {
            return branchName;
        }
        
        public UUID getEntryId() {
            return entryId;
        }
        
        public InputType getType() {
            return type;
        }
        
        public boolean isExpired() {
            return System.currentTimeMillis() - createTime > 60000; // 60秒过期
        }
    }
    
    private final KazeFZ plugin;
    private final Map<UUID, InputSession> pendingInputs;
    
    public InputManager(KazeFZ plugin) {
        this.plugin = plugin;
        this.pendingInputs = new ConcurrentHashMap<>();
    }
    
    public void startInput(UUID playerUuid, String branchName, UUID entryId, InputType type) {
        pendingInputs.put(playerUuid, new InputSession(branchName, entryId, type));
    }
    
    public InputSession getSession(UUID playerUuid) {
        InputSession session = pendingInputs.get(playerUuid);
        if (session != null && session.isExpired()) {
            pendingInputs.remove(playerUuid);
            return null;
        }
        return session;
    }
    
    public void clearSession(UUID playerUuid) {
        pendingInputs.remove(playerUuid);
    }
    
    public boolean hasSession(UUID playerUuid) {
        InputSession session = pendingInputs.get(playerUuid);
        if (session != null && session.isExpired()) {
            pendingInputs.remove(playerUuid);
            return false;
        }
        return session != null;
    }
    
    public void clearAll() {
        pendingInputs.clear();
    }
}
