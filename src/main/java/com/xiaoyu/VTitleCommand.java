package com.xiaoyu.commands;

import com.velocitypowered.api.command.SimpleCommand;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.title.Title;

import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;

public class VTitleCommand implements SimpleCommand {

    private final ProxyServer server;

    public VTitleCommand(ProxyServer server) {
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
            invocation.source().sendMessage(Component.text("用法: /vtitle <玩家名> <标题> [副标题]", NamedTextColor.RED));
            return;
        }

        String playerName = args[0];
        String titleText = args[1];

        // 构建副标题（如果有）
        String subtitleText = "";
        if (args.length > 2) {
            StringBuilder subtitleBuilder = new StringBuilder();
            for (int i = 2; i < args.length; i++) {
                subtitleBuilder.append(args[i]).append(" ");
            }
            subtitleText = subtitleBuilder.toString().trim();
        }

        // 转换为带格式的标题和副标题
        Component titleComponent = LegacyComponentSerializer.legacyAmpersand()
                .deserialize(titleText);
        Component subtitleComponent = LegacyComponentSerializer.legacyAmpersand()
                .deserialize(subtitleText);

        // 创建标题对象
        Title.Times times = Title.Times.of(
                Duration.ofMillis(500),  // 淡入时间
                Duration.ofMillis(3000), // 显示时间
                Duration.ofMillis(500)   // 淡出时间
        );
        Title title = Title.title(titleComponent, subtitleComponent, times);

        // 发送给指定玩家
        if (playerName.equalsIgnoreCase("all") || playerName.equalsIgnoreCase("@a")) {
            // 发送给所有玩家
            server.getAllPlayers().forEach(player -> player.showTitle(title));
            invocation.source().sendMessage(Component.text("标题已发送给所有玩家", NamedTextColor.GREEN));
        } else {
            // 发送给指定玩家
            server.getPlayer(playerName).ifPresentOrElse(
                    player -> {
                        player.showTitle(title);
                        invocation.source().sendMessage(Component.text("标题已发送给 " + playerName, NamedTextColor.GREEN));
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
