package org.ago106.templatelocker.utils;

import org.bukkit.NamespacedKey;
import org.ago106.templatelocker.TemplateLocker;

public class Utils {

    public static NamespacedKey key(String key) {
        return new NamespacedKey(TemplateLocker.getInstance(), key);
    }
}