package com.xiaoyu;

import com.xiaoyu.commands.EndLoginCommand;
import com.xiaoyu.commands.ForceLoginCommand;
import com.xiaoyu.commands.VTellCommand;
import com.xiaoyu.commands.VTitleCommand;
import com.xiaoyu.listeners.PlayerListener;
import com.xiaoyu.managers.LoginManager;
import com.google.inject.Inject;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.plugin.annotation.DataDirectory;
import com.velocitypowered.api.proxy.ProxyServer;
import org.slf4j.Logger;
import java.nio.file.Path;
@Plugin(
        id = "velocityloginsecurity",
        name = "VelocityLoginSecurity",
        version = "1.0.0",
        description = "Enhanced player login security for Velocity proxy servers",
        authors = {"Yu"}
)
public class LoginHelper {
    private final ProxyServer server;
    private final Logger logger;
    private LoginManager loginManager;
    @Inject
    public LoginHelper(ProxyServer server, Logger logger, @DataDirectory Path dataDirectory) {
        this.server = server;
        this.logger = logger;
    }
    @Subscribe
    public void onProxyInitialization(ProxyInitializeEvent event) {
        // 初始化登录管理器
        loginManager = new LoginManager(server);

        // 注册事件监听器
        server.getEventManager().register(this, new PlayerListener(server, loginManager));

        // 注册命令
        server.getCommandManager().register("endlogin", new EndLoginCommand(server, loginManager), "finishlogin");
        server.getCommandManager().register("forcelogin", new ForceLoginCommand(server, loginManager), "restrictlogin");

        // 注册新的消息和标题命令
        server.getCommandManager().register("vtell", new VTellCommand(server));
        server.getCommandManager().register("vtitle", new VTitleCommand(server));

        logger.info("LoginHelper plugin has been enabled!");
    }

    public LoginManager getLoginManager() {
        return loginManager;
    }
}
