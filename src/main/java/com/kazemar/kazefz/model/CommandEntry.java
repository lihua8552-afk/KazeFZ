package com.kazemar.kazefz.model;

import java.util.UUID;

/**
 * 命令条目 - 存储单个命令串的信息
 */
public class CommandEntry {
    
    private final UUID id;
    private String requiredPermission;      // 所需权限 (可以是权限节点或权限组ID)
    private boolean usePermissionGroup;     // 是否使用权限组判断
    private String command;                 // 要执行的命令
    private boolean executeAsOp;            // 是否以OP权限执行（玩家身份+临时OP）
    private boolean executeAsConsole;       // 是否以控制台身份执行
    
    public CommandEntry() {
        this.id = UUID.randomUUID();
        this.requiredPermission = "";
        this.usePermissionGroup = false;
        this.command = "";
        this.executeAsOp = false;
        this.executeAsConsole = false;
    }
    
    public CommandEntry(UUID id, String requiredPermission, boolean usePermissionGroup, 
                        String command, boolean executeAsOp) {
        this.id = id;
        this.requiredPermission = requiredPermission;
        this.usePermissionGroup = usePermissionGroup;
        this.command = command;
        this.executeAsOp = executeAsOp;
        this.executeAsConsole = false;
    }
    
    public CommandEntry(UUID id, String requiredPermission, boolean usePermissionGroup, 
                        String command, boolean executeAsOp, boolean executeAsConsole) {
        this.id = id;
        this.requiredPermission = requiredPermission;
        this.usePermissionGroup = usePermissionGroup;
        this.command = command;
        this.executeAsOp = executeAsOp;
        this.executeAsConsole = executeAsConsole;
    }
    
    public UUID getId() {
        return id;
    }
    
    public String getRequiredPermission() {
        return requiredPermission;
    }
    
    public void setRequiredPermission(String requiredPermission) {
        this.requiredPermission = requiredPermission;
    }
    
    public boolean isUsePermissionGroup() {
        return usePermissionGroup;
    }
    
    public void setUsePermissionGroup(boolean usePermissionGroup) {
        this.usePermissionGroup = usePermissionGroup;
    }
    
    public String getCommand() {
        return command;
    }
    
    public void setCommand(String command) {
        this.command = command;
    }
    
    public boolean isExecuteAsOp() {
        return executeAsOp;
    }
    
    public void setExecuteAsOp(boolean executeAsOp) {
        this.executeAsOp = executeAsOp;
    }
    
    public boolean isExecuteAsConsole() {
        return executeAsConsole;
    }
    
    public void setExecuteAsConsole(boolean executeAsConsole) {
        this.executeAsConsole = executeAsConsole;
    }
    
    public boolean isConfigured() {
        return requiredPermission != null && !requiredPermission.isEmpty() 
            && command != null && !command.isEmpty();
    }
}
