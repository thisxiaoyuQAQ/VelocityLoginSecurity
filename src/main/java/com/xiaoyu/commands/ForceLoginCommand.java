package com.xiaoyu.commands;

import com.xiaoyu.managers.LoginManager;
import com.velocitypowered.api.command.SimpleCommand;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

public class ForceLoginCommand implements SimpleCommand {

    private final ProxyServer server;
    private final LoginManager loginManager;

    public ForceLoginCommand(ProxyServer server, LoginManager loginManager) {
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
            invocation.source().sendMessage(Component.text("用法: /forcelogin <玩家名>", NamedTextColor.RED));
            return;
        }

        String playerName = args[0];
        Player targetPlayer = loginManager.getPlayerByName(playerName);

        if (targetPlayer == null) {
            invocation.source().sendMessage(Component.text("玩家 " + playerName + " 不在线!", NamedTextColor.RED));
            return;
        }

        // 添加玩家的登录限制
        loginManager.addRestriction(targetPlayer);

        // 通知玩家和命令执行者
        targetPlayer.sendMessage(Component.text("您的游戏操作已被限制，请等待登录验证!", NamedTextColor.RED));
        invocation.source().sendMessage(Component.text("已对玩家 " + playerName + " 添加登录限制", NamedTextColor.GREEN));
    }

    @Override
    public boolean hasPermission(Invocation invocation) {
        return invocation.source().hasPermission("loginhelper.use");
    }
}
