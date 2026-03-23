package org.ago106.templatelocker.utils;

import org.ago106.templatelocker.TemplateLocker;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.HashMap;
import java.util.Map;

public class ConfigManager {

    private final TemplateLocker plugin;
    private final Map<String, String> messages = new HashMap<>();
    private String prefix;

    public ConfigManager(TemplateLocker plugin) {
        this.plugin = plugin;
    }

    public void loadMessages() {
        FileConfiguration config = plugin.getConfig();

        prefix = config.getString("prefix", "&7[&6TL&7]");
        prefix = org.bukkit.ChatColor.translateAlternateColorCodes('&', prefix);

        messages.put("not_player", config.getString("messages.not_player", "&cOnly players can use this command."));
        messages.put("no_template_in_hand", config.getString("messages.no_template_in_hand", "&cYou must hold a smithing template in your hand!"));
        messages.put("no_permission_lock", config.getString("messages.no_permission_lock", "&cYou don't have permission to lock templates."));
        messages.put("no_permission_unlock", config.getString("messages.no_permission_unlock", "&cYou don't have permission to unlock templates."));
        messages.put("already_locked", config.getString("messages.already_locked", "&cThis template is already locked!"));
        messages.put("not_owner", config.getString("messages.not_owner", "&cYou are not the owner of this template!"));
        messages.put("locked_success", config.getString("messages.locked_success", "&aTemplate locked by: &f%player%"));
        messages.put("unlocked_success", config.getString("messages.unlocked_success", "&aTemplate unlocked."));
        messages.put("cannot_use_locked", config.getString("messages.cannot_use_locked", "&cYou cannot use a locked template in the smithing table!"));
        messages.put("cannot_copy_locked", config.getString("messages.cannot_copy_locked", "&cYou cannot duplicate a locked template!"));
    }

    public String getMessage(String key) {
        return messages.getOrDefault(key, "&cMessage not found: " + key);
    }

    public String getPrefix() {
        return prefix;
    }

    public String getColoredMessage(String key) {
        return prefix + " " + org.bukkit.ChatColor.translateAlternateColorCodes('&', getMessage(key));
    }
}