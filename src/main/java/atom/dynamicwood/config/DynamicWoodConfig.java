package atom.dynamicwood.config;

import atom.dynamicwood.DynamicWoodMod;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class DynamicWoodConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("universalwood.json");

    private static ConfigData data = createDefault();
    private static Set<String> blacklistedPlanksSet = Set.of();
    private static Set<String> blacklistedNamespacesSet = Set.of();

    public static final class ConfigData {
        public Map<String, Boolean> enabledBlocks = new LinkedHashMap<>();
        public List<String> blacklistedPlanks = new ArrayList<>();
        public List<String> blacklistedNamespaces = new ArrayList<>();
    }

    private DynamicWoodConfig() {
    }

    private static ConfigData createDefault() {
        ConfigData cfg = new ConfigData();
        ensureDefaultBlocks(cfg);
        return cfg;
    }

    private static boolean ensureDefaultBlocks(ConfigData cfg) {
        boolean changed = false;
        if (cfg.enabledBlocks == null) {
            cfg.enabledBlocks = new LinkedHashMap<>();
            changed = true;
        }
        String[] blocks = {
                "crafting_table",
                "bookshelf",
                "ladder",
                "chest",
                "beehive",
                "barrel",
                "composter",
                "lectern"
        };
        for (String key : blocks) {
            if (!cfg.enabledBlocks.containsKey(key)) {
                cfg.enabledBlocks.put(key, true);
                changed = true;
            }
        }
        if (cfg.blacklistedPlanks == null) {
            cfg.blacklistedPlanks = new ArrayList<>();
            changed = true;
        }
        if (cfg.blacklistedNamespaces == null) {
            cfg.blacklistedNamespaces = new ArrayList<>();
            changed = true;
        }
        return changed;
    }

    public static void load() {
        if (Files.exists(CONFIG_PATH)) {
            try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
                ConfigData loaded = GSON.fromJson(reader, ConfigData.class);
                if (loaded != null) {
                    boolean upgraded = ensureDefaultBlocks(loaded);
                    data = loaded;
                    rebuildCaches();
                    if (upgraded) {
                        save();
                    }
                    return;
                }
            } catch (Exception e) {
                DynamicWoodMod.LOGGER.error("[UniversalWood] Failed to read config {}, using defaults", CONFIG_PATH, e);
            }
        }
        data = createDefault();
        rebuildCaches();
        save();
    }

    private static void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
                GSON.toJson(data, writer);
            }
        } catch (IOException e) {
            DynamicWoodMod.LOGGER.error("[UniversalWood] Failed to write config {}", CONFIG_PATH, e);
        }
    }

    private static void rebuildCaches() {
        Set<String> planks = new HashSet<>();
        for (String entry : data.blacklistedPlanks) {
            if (entry != null && !entry.isBlank()) {
                planks.add(entry.trim().toLowerCase());
            }
        }
        Set<String> namespaces = new HashSet<>();
        for (String entry : data.blacklistedNamespaces) {
            if (entry != null && !entry.isBlank()) {
                namespaces.add(entry.trim().toLowerCase());
            }
        }
        blacklistedPlanksSet = planks;
        blacklistedNamespacesSet = namespaces;
    }

    public static boolean isBlockEnabled(String blockKey) {
        return data.enabledBlocks.getOrDefault(blockKey, true);
    }

    public static boolean isPlankBlacklisted(@Nullable ResourceLocation woodId) {
        if (woodId == null) {
            return false;
        }
        if (blacklistedNamespacesSet.contains(woodId.getNamespace().toLowerCase())) {
            return true;
        }
        if (blacklistedPlanksSet.contains(woodId.toString().toLowerCase())) {
            return true;
        }
        String path = woodId.getPath();
        if (path.startsWith("block/")) {
            String normalized = woodId.getNamespace() + ":" + path.substring(6);
            return blacklistedPlanksSet.contains(normalized.toLowerCase());
        }
        return false;
    }
}
