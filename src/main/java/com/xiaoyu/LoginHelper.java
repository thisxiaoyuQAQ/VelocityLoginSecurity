package com.example.loginhelper;

import com.example.loginhelper.commands.EndLoginCommand;
import com.example.loginhelper.commands.ForceLoginCommand;
import com.example.loginhelper.listeners.PlayerListener;
import com.example.loginhelper.managers.LoginManager;
import com.google.inject.Inject;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.plugin.annotation.DataDirectory;
import com.velocitypowered.api.proxy.ProxyServer;
import org.slf4j.Logger;

import java.nio.file.Path;

@Plugin(
        id = "loginhelper",
        name = "LoginHelper",
        version = "1.0.0",
        description = "Controls player actions before login",
        authors = {"YourName"}
)
public class LoginHelper {

    private final ProxyServer server;
    private final Logger logger;
    private final Path dataDirectory;
    private LoginManager loginManager;

    @Inject
    public LoginHelper(ProxyServer server, Logger logger, @DataDirectory Path dataDirectory) {
        this.server = server;
        this.logger = logger;
        this.dataDirectory = dataDirectory;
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

        logger.info("LoginHelper plugin has been enabled!");
    }

    public LoginManager getLoginManager() {
        return loginManager;
    }
}
