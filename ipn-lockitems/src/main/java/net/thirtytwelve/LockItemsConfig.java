package net.thirtytwelve;

import net.fabricmc.loader.api.FabricLoader;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class LockItemsConfig {

    private static final Set<String> itemIds = new HashSet<>();
    private static final List<String> displayNameSubstrings = new ArrayList<>();

    private static final String DEFAULT_CONFIG =
            "blockeditemids;\n" +
            "minecraft:gray_stained_glass_pane\n" +
            "\n" +
            "blockeditemnames;\n" +
            "􀀅\n";

    public static void load() {
        itemIds.clear();
        displayNameSubstrings.clear();

        Path configPath = FabricLoader.getInstance().getConfigDir().resolve("ipn-lockitems.txt");
        File configFile = configPath.toFile();

        if (!configFile.exists()) {
            try (Writer w = new OutputStreamWriter(new FileOutputStream(configFile), StandardCharsets.UTF_8)) {
                w.write(DEFAULT_CONFIG);
            } catch (IOException e) {
                IPNLockitems.LOGGER.error("[ipn-lockitems] Failed to write default config", e);
            }
            itemIds.add("minecraft:gray_stained_glass_pane");
            displayNameSubstrings.add("􀀅");
            IPNLockitems.LOGGER.info("[ipn-lockitems] Created default config");
            return;
        }

        try (BufferedReader r = new BufferedReader(new InputStreamReader(new FileInputStream(configFile), StandardCharsets.UTF_8))) {
            String section = null;
            String line;
            while ((line = r.readLine()) != null) {
                line = line.strip();
                if (line.equals("blockeditemids;")) {
                    section = "ids";
                } else if (line.equals("blockeditemnames;")) {
                    section = "names";
                } else if (!line.isEmpty() && section != null) {
                    if (section.equals("ids"))        itemIds.add(line);
                    else if (section.equals("names")) displayNameSubstrings.add(line);
                }
            }
        } catch (IOException e) {
            IPNLockitems.LOGGER.error("[ipn-lockitems] Failed to read config", e);
        }

        IPNLockitems.LOGGER.info("[ipn-lockitems] Loaded {} item-id and {} display-name rules",
                itemIds.size(), displayNameSubstrings.size());
    }

    public static boolean isEmpty() {
        return itemIds.isEmpty() && displayNameSubstrings.isEmpty();
    }

    public static boolean isItemIdBlacklisted(String id) {
        return itemIds.contains(id);
    }

    public static boolean isDisplayNameBlacklisted(String name) {
        for (String sub : displayNameSubstrings) {
            if (name.contains(sub)) return true;
        }
        return false;
    }
}