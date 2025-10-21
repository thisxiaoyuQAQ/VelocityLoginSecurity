package com.xiaoyu.listeners;

import com.xiaoyu.managers.LoginManager;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.DisconnectEvent;
import com.velocitypowered.api.event.connection.PostLoginEvent;
import com.velocitypowered.api.event.player.PlayerChatEvent;
import com.velocitypowered.api.event.player.ServerPreConnectEvent;
import com.velocitypowered.api.event.command.CommandExecuteEvent;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.server.RegisteredServer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

import java.util.Optional;

public class PlayerListener {

    private final ProxyServer server;
    private final LoginManager loginManager;

    public PlayerListener(ProxyServer server, LoginManager loginManager) {
        this.server = server;
        this.loginManager = loginManager;
    }

    @Subscribe
    public void onPostLogin(PostLoginEvent event) {
        // 玩家连接到代理服务器时，添加限制
        loginManager.addRestriction(event.getPlayer());

        // 发送消息告知玩家他们需要登录
        event.getPlayer().sendMessage(Component.text("请等待登录验证完成...", NamedTextColor.RED));

        // 获取一个临时服务器让玩家连接，通常是第一个服务器
        if (server.getConfiguration().getAttemptConnectionOrder().size() > 0) {
            String firstServerName = server.getConfiguration().getAttemptConnectionOrder().get(0);
            Optional<RegisteredServer> limboBasisServer = server.getServer(firstServerName);

            // 如果有可用的临时服务器，连接玩家到那里
            if (limboBasisServer.isPresent()) {
                event.getPlayer().createConnectionRequest(limboBasisServer.get()).fireAndForget();
            }
        }
    }

    @Subscribe
    public void onDisconnect(DisconnectEvent event) {
        // 玩家断开连接时，移除限制
        loginManager.removeRestriction(event.getPlayer());
    }


    @Subscribe
    public void onPlayerChat(PlayerChatEvent event) {
        // 阻止受限玩家聊天
        if (loginManager.isRestricted(event.getPlayer())) {
            event.setResult(PlayerChatEvent.ChatResult.denied());
            event.getPlayer().sendMessage(Component.text("您需要先完成登录才能聊天!", NamedTextColor.RED));
        }
    }

    @Subscribe
    public void onCommandExecute(CommandExecuteEvent event) {
        // 获取发送命令的玩家（如果是玩家）
        if (event.getCommandSource() instanceof Player) {
            Player player = (Player) event.getCommandSource();

            // 阻止受限玩家执行命令（除了内置的几个命令）
            if (loginManager.isRestricted(player)) {
                String command = event.getCommand().toLowerCase();

                // 允许执行登录相关命令
                if (!command.startsWith("login") && !command.startsWith("register")) {
                    event.setResult(CommandExecuteEvent.CommandResult.denied());
                    player.sendMessage(Component.text("您需要先完成登录才能执行命令!", NamedTextColor.RED));
                }
            }
        }
    }

    @Subscribe
    public void onServerPreConnect(ServerPreConnectEvent event) {
        Player player = event.getPlayer();

        // 获取正在尝试连接的服务器
        RegisteredServer targetServer = event.getOriginalServer();

        // 检查是否是限制中的玩家
        if (loginManager.isRestricted(player)) {
            // 如果玩家是第一次连接（没有当前服务器），允许他们连接到第一个服务器
            if (player.getCurrentServer().isEmpty()) {
                // 获取默认服务器（通常是第一个）
                String defaultServerName = server.getConfiguration().getAttemptConnectionOrder().get(0);
                Optional<RegisteredServer> defaultServer = server.getServer(defaultServerName);

                // 如果尝试连接的不是默认服务器，则强制连接到默认服务器
                if (defaultServer.isPresent() && !targetServer.equals(defaultServer.get())) {
                    event.setResult(ServerPreConnectEvent.ServerResult.allowed(defaultServer.get()));
                    player.sendMessage(Component.text("您需要先完成登录才能连接到其他服务器!", NamedTextColor.RED));
                    return;
                }

                // 如果尝试连接的就是默认服务器，允许
                return;
            }

            // 如果已经在某个服务器上，且尝试连接到其他服务器，阻止
            if (!targetServer.equals(player.getCurrentServer().get().getServer())) {
                event.setResult(ServerPreConnectEvent.ServerResult.denied());
                player.sendMessage(Component.text("您需要先完成登录才能连接到其他服务器!", NamedTextColor.RED));
            }
        }
    }
}
