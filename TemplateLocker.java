package org.ago106.templatelocker;

import org.bukkit.plugin.java.JavaPlugin;
import org.ago106.templatelocker.listeners.CraftingProtectionListener;
import org.ago106.templatelocker.listeners.SmithingProtectionListener;
import org.ago106.templatelocker.commands.CommandHandler;
import org.ago106.templatelocker.utils.ConfigManager;

public class TemplateLocker extends JavaPlugin {

    private static TemplateLocker instance;
    private ConfigManager configManager;

    @Override
    public void onEnable() {
        instance = this;

        saveDefaultConfig();
        configManager = new ConfigManager(this);
        configManager.loadMessages();

        getServer().getPluginManager().registerEvents(new SmithingProtectionListener(), this);
        getServer().getPluginManager().registerEvents(new CraftingProtectionListener(), this);

        CommandHandler commandHandler = new CommandHandler();
        getCommand("lock").setExecutor(commandHandler);
        getCommand("unlock").setExecutor(commandHandler);

        getLogger().info("Template Locker successfully loaded!");
    }

    @Override
    public void onDisable() {
        getLogger().info("Template Locker disabled.");
    }

    public static TemplateLocker getInstance() {
        return instance;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }
}