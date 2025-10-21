package com.xiaoyu.commands;

import com.xiaoyu.managers.LoginManager;
import com.velocitypowered.api.command.SimpleCommand;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.server.RegisteredServer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

import java.util.Optional;
import java.util.concurrent.TimeUnit;

public class EndLoginCommand implements SimpleCommand {

    private final ProxyServer server;
    private final LoginManager loginManager;

    public EndLoginCommand(ProxyServer server, LoginManager loginManager) {
        this.server = server;
        this.loginManager = loginManager;
    }

    @Override
    public void execute(Invocation invocation) {
        if (!invocation.source().hasPermission("loginhelper.use")) {
            invocation.source().sendMessage(Component.text("你没有权限使用此命令!", NamedTextColor.RED));
            return;
        }

        String[] args = invocation.arguments();
        if (args.length < 1) {
            invocation.source().sendMessage(Component.text("用法: /endlogin <玩家名>", NamedTextColor.RED));
            return;
        }

        String playerName = args[0];
        Player targetPlayer = loginManager.getPlayerByName(playerName);

        if (targetPlayer == null) {
            invocation.source().sendMessage(Component.text("玩家 " + playerName + " 不在线!", NamedTextColor.RED));
            return;
        }

        // 移除玩家的限制
        loginManager.removeRestriction(targetPlayer);

        // 通知玩家和命令执行者
        targetPlayer.sendMessage(Component.text("您的登录限制已被解除，现在可以正常游戏了!", NamedTextColor.GREEN));
        invocation.source().sendMessage(Component.text("已解除玩家 " + playerName + " 的登录限制", NamedTextColor.GREEN));

        // 连接玩家到目标服务器
        server.getScheduler().buildTask(server.getPluginManager().getPlugin("loginhelper").get(), () -> {
            // 获取玩家的连接状态
            Optional<RegisteredServer> currentServer = targetPlayer.getCurrentServer()
                    .map(serverConnection -> serverConnection.getServer());

            // 玩家已在某服务器上，且该服务器是临时服务器（第一个服务器）
            if (currentServer.isPresent() &&
                    server.getConfiguration().getAttemptConnectionOrder().get(0).equals(
                            currentServer.get().getServerInfo().getName())) {

                // 尝试获取玩家应该去的服务器（第二个服务器）
                if (server.getConfiguration().getAttemptConnectionOrder().size() > 1) {
                    String nextServerName = server.getConfiguration().getAttemptConnectionOrder().get(1);
                    Optional<RegisteredServer> nextServer = server.getServer(nextServerName);

                    if (nextServer.isPresent() && targetPlayer.isActive()) {
                        targetPlayer.sendMessage(Component.text("正在将您传送到主服务器...", NamedTextColor.GREEN));
                        targetPlayer.createConnectionRequest(nextServer.get()).fireAndForget();
                    }
                }
            }
        }).delay(500, TimeUnit.MILLISECONDS).schedule();
    }

    @Override
    public boolean hasPermission(Invocation invocation) {
        return invocation.source().hasPermission("loginhelper.use");
    }
}
