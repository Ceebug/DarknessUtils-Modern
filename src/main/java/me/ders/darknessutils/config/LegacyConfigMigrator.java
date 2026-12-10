package me.ders.darknessutils.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import com.google.gson.stream.JsonReader;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Imports settings from the original owo-config based DarknessUtils release.
 *
 * The old config is named darkness-settings.json5. It is intentionally left
 * untouched after migration so users retain a backup of their original file.
 */
final class LegacyConfigMigrator {
    private static final Path LEGACY_CONFIG_PATH = FabricConfigPath.configDirectory()
            .resolve("darkness-settings.json5");

    private LegacyConfigMigrator() {}

    static boolean legacyConfigExists() {
        return Files.isRegularFile(LEGACY_CONFIG_PATH);
    }

    static boolean migrate(DarknessModSettings settings) {
        if (!legacyConfigExists()) return false;

        try (Reader reader = Files.newBufferedReader(LEGACY_CONFIG_PATH)) {
            // owo-lib writes JSON5 (unquoted keys and optional comments), so
            // use Gson's lenient reader for the legacy file.
            JsonReader jsonReader = new JsonReader(reader);
            jsonReader.setLenient(true);
            JsonElement element = JsonParser.parseReader(jsonReader);
            if (element == null || !element.isJsonObject()) {
                throw new IllegalStateException("Legacy config root is not an object");
            }

            JsonObject root = element.getAsJsonObject();
            copyBoolean(root, "doSlotLocking", value -> settings.doSlotLocking = value);
            copyBoolean(root, "playLockSounds", value -> settings.playLockSounds = value);
            copyBoolean(root, "showBossHighlights", value -> settings.showBossHighlights = value);

            copyBoss(root, "skeletonKingOptions", settings.skeletonKingOptions);
            copyBoss(root, "zombieKingOptions", settings.zombieKingOptions);
            copyBoss(root, "netherKingOptions", settings.netherKingOptions);
            copyBoss(root, "spiderKingOptions", settings.spiderKingOptions);
            copyBoss(root, "dragonSlayerOptions", settings.dragonSlayerOptions);
            copyBoss(root, "pandaKingOptions", settings.pandaKingOptions);
            copyBoss(root, "pumpkinKingOptions", settings.pumpkinKingOptions);
            copyBoss(root, "oceanPrinceOptions", settings.oceanPrinceOptions);
            copyBoss(root, "witchQueenOptions", settings.witchQueenOptions);
            copyBoss(root, "dragonKingOptions", settings.dragonKingOptions);
            copyBoss(root, "superWardenOptions", settings.superWardenOptions);
            copyBoss(root, "cursedAFOptions", settings.cursedAFOptions);
            copyBoss(root, "cursedZEDDY1977Options", settings.cursedZEDDY1977Options);
            copyBoss(root, "cursedCranklesOptions", settings.cursedCranklesOptions);
            copyBoss(root, "cursedSolphireOptions", settings.cursedSolphireOptions);
            copyBoss(root, "cursedFunMummyOptions", settings.cursedFunMummyOptions);

            JsonObject oldTheme = object(root, "modColors");
            if (oldTheme != null) {
                settings.themePrimaryColor = color(oldTheme, "primary", settings.themePrimaryColor);
                settings.themeSecondaryColor = color(oldTheme, "secondary", settings.themeSecondaryColor);
                settings.themeTertiaryColor = color(oldTheme, "tertiary", settings.themeTertiaryColor);
            }

            System.getLogger("DarknessUtils").log(System.Logger.Level.INFO,
                    "Migrated original DarknessUtils settings from " + LEGACY_CONFIG_PATH
                            + ". The original file was kept as a backup.");
            return true;
        } catch (IOException | RuntimeException exception) {
            System.getLogger("DarknessUtils").log(System.Logger.Level.WARNING,
                    "Could not migrate original DarknessUtils settings from "
                            + LEGACY_CONFIG_PATH + "; the legacy file was left untouched.", exception);
            return false;
        }
    }

    private static void copyBoss(JsonObject root, String key, BossOptions.Entry target) {
        JsonObject oldBoss = object(root, key);
        if (oldBoss == null) return;

        copyBoolean(oldBoss, "isEnabled", value -> target.isEnabled = value);
        target.color = color(oldBoss, "color", target.color);
    }

    private static void copyBoolean(JsonObject object, String key, BooleanSetter setter) {
        JsonElement value = object.get(key);
        if (value != null && value.isJsonPrimitive() && value.getAsJsonPrimitive().isBoolean()) {
            setter.set(value.getAsBoolean());
        }
    }

    private static JsonObject object(JsonObject parent, String key) {
        JsonElement value = parent.get(key);
        return value != null && value.isJsonObject() ? value.getAsJsonObject() : null;
    }

    private static int color(JsonObject object, String key, int fallback) {
        JsonElement element = object.get(key);
        if (element == null || !element.isJsonPrimitive()) return fallback;

        JsonPrimitive primitive = element.getAsJsonPrimitive();
        try {
            if (primitive.isNumber()) return primitive.getAsInt() & 0xFFFFFF;
            String value = primitive.getAsString().trim();
            if (value.startsWith("#")) value = value.substring(1);
            if (value.length() == 8) return (int) Long.parseLong(value, 16) & 0xFFFFFF;
            if (value.length() == 6) return Integer.parseInt(value, 16) & 0xFFFFFF;
        } catch (NumberFormatException ignored) {
            // Keep the modern default for malformed individual color values.
        }
        return fallback;
    }

    @FunctionalInterface
    private interface BooleanSetter {
        void set(boolean value);
    }

    private static final class FabricConfigPath {
        private static Path configDirectory() {
            return net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir();
        }
    }
}
