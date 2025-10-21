package com.xiaoyu.commands;

import com.velocitypowered.api.command.SimpleCommand;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

import java.util.List;
import java.util.stream.Collectors;

public class VTellCommand implements SimpleCommand {

    private final ProxyServer server;

    public VTellCommand(ProxyServer server) {
        this.server = server;
    }

    @Override
    public void execute(Invocation invocation) {
        if (!invocation.source().hasPermission("loginhelper.use")) {
            invocation.source().sendMessage(Component.text("你没有权限使用此命令!", NamedTextColor.RED));
            return;
        }

        String[] args = invocation.arguments();
        if (args.length < 2) {
            invocation.source().sendMessage(Component.text("用法: /vtell <玩家名> <消息>", NamedTextColor.RED));
            return;
        }

        String playerName = args[0];

        // 构建消息内容（将除了第一个参数外的所有参数拼接起来）
        StringBuilder messageBuilder = new StringBuilder();
        for (int i = 1; i < args.length; i++) {
            messageBuilder.append(args[i]).append(" ");
        }
        String message = messageBuilder.toString().trim();

        // 转换为带格式的消息
        Component formattedMessage = LegacyComponentSerializer.legacyAmpersand()
                .deserialize(message);

        // 发送给指定玩家
        if (playerName.equalsIgnoreCase("all") || playerName.equalsIgnoreCase("@a")) {
            // 发送给所有玩家
            server.getAllPlayers().forEach(player -> player.sendMessage(formattedMessage));
            invocation.source().sendMessage(Component.text("消息已发送给所有玩家", NamedTextColor.GREEN));
        } else {
            // 发送给指定玩家
            server.getPlayer(playerName).ifPresentOrElse(
                    player -> {
                        player.sendMessage(formattedMessage);
                        invocation.source().sendMessage(Component.text("消息已发送给 " + playerName, NamedTextColor.GREEN));
                    },
                    () -> invocation.source().sendMessage(Component.text("玩家 " + playerName + " 不在线!", NamedTextColor.RED))
            );
        }
    }

    @Override
    public List<String> suggest(Invocation invocation) {
        String[] args = invocation.arguments();
        if (args.length == 1) {
            // 在输入玩家名时提供在线玩家列表
            String partialName = args[0].toLowerCase();
            List<String> playerNames = server.getAllPlayers().stream()
                    .map(Player::getUsername)
                    .filter(name -> name.toLowerCase().startsWith(partialName))
                    .collect(Collectors.toList());
            // 添加全局选项
            if ("all".startsWith(partialName)) {
                playerNames.add("all");
            }
            if ("@a".startsWith(partialName)) {
                playerNames.add("@a");
            }
            return playerNames;
        }
        return List.of();
    }

    @Override
    public boolean hasPermission(Invocation invocation) {
        return invocation.source().hasPermission("loginhelper.use");
    }
}
