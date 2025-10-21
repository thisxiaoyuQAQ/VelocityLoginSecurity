package com.xiaoyu.managers;

import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
public class LoginManager {
    private final ProxyServer server;
    private final Set<UUID> restrictedPlayers = new HashSet<>();
    public LoginManager(ProxyServer server) {
        this.server = server;
    }
    /**
     * 添加玩家到限制列表
     */
    public void addRestriction(Player player) {
        restrictedPlayers.add(player.getUniqueId());
    }
    /**
     * 移除玩家的限制
     */
    public void removeRestriction(Player player) {
        restrictedPlayers.remove(player.getUniqueId());
    }
    /**
     * 检查玩家是否受限
     */
    public boolean isRestricted(Player player) {
        return restrictedPlayers.contains(player.getUniqueId());
    }
    /**
     * 根据玩家ID获取玩家对象
     */
    public Player getPlayerByName(String name) {
        return server.getPlayer(name).orElse(null);
    }

    /**
     * 获取默认的临时服务器
     */
    public String getLimboServerName() {
        if (server.getConfiguration().getAttemptConnectionOrder().isEmpty()) {
            return null;
        }
        return server.getConfiguration().getAttemptConnectionOrder().get(0);
    }

    /**
     * 获取登录后应该去的服务器
     */
    public String getDestinationServerName() {
        if (server.getConfiguration().getAttemptConnectionOrder().size() < 2) {
            return getLimboServerName();
        }
        return server.getConfiguration().getAttemptConnectionOrder().get(1);
    }
}