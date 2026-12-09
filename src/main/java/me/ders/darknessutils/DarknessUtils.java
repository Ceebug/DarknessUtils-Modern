package me.ders.darknessutils;

import com.mojang.blaze3d.platform.InputConstants;
import me.ders.darknessutils.config.DarknessConfigScreen;
import me.ders.darknessutils.config.DarknessModSettings;
import me.ders.darknessutils.features.HealthWarning;
import me.ders.darknessutils.features.LowDurabilityWarning;
import me.ders.darknessutils.features.SlotLocking;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.regex.Pattern;

public class DarknessUtils implements ClientModInitializer {
    public static final DarknessModSettings CONFIG = DarknessModSettings.createAndLoad();

    public static LowDurabilityWarning lowDurabilityWarning;
    public static HealthWarning healthWarning;

    public static KeyMapping lockBinding;
    public static KeyMapping fixBinding;
    public static KeyMapping healBinding;

    public static boolean isSaveDirty = false;
    private long lastDirtyCheck = System.currentTimeMillis();
    public static LinkedHashSet<Integer> lockedSlots = new LinkedHashSet<>();

    private static final Pattern FIXED_MESSAGE = Pattern.compile("\\bfixed\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern HEALED_MESSAGE = Pattern.compile("\\bhealed\\b", Pattern.CASE_INSENSITIVE);

    private static final KeyMapping.Category KEY_CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath("darknessutils", "main")
    );

    @Override
    public void onInitializeClient() {
        lockBinding = registerKey("key.slotlock", InputConstants.KEY_LALT);
        fixBinding = registerKey("key.fix", InputConstants.KEY_G);
        healBinding = registerKey("key.heal", InputConstants.KEY_H);

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommands.literal("darkness")
                        .then(ClientCommands.literal("config")
                                .executes(context -> {
                                    Minecraft client = Minecraft.getInstance();
                                    var source = context.getSource();

                                    if (!FabricLoader.getInstance().isModLoaded("yet_another_config_lib_v3")) {
                                        source.sendFeedback(Component.translatable(
                                                "message.darknessutils.config.yacl_missing"
                                        ));
                                        return 0;
                                    }

                                    // Defer screen changes until command/chat processing has finished.
                                    client.execute(() -> {
                                        try {
                                            client.gui.setScreen(
                                                    DarknessConfigScreen.create(client.gui.screen())
                                            );
                                        } catch (LinkageError | RuntimeException exception) {
                                            System.getLogger("DarknessUtils").log(
                                                    System.Logger.Level.ERROR,
                                                    "Could not open the config screen because YACL failed to load correctly",
                                                    exception
                                            );
                                            source.sendFeedback(Component.translatable(
                                                    "message.darknessutils.config.yacl_missing"
                                            ));
                                        }
                                    });
                                    return 1;
                                })
                        )
                )
        );

        lowDurabilityWarning = LowDurabilityWarning.getInstance();
        healthWarning = HealthWarning.getInstance();

        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            String received = message.getString().toLowerCase(Locale.ROOT);
            if (FIXED_MESSAGE.matcher(received).find()) {
                lowDurabilityWarning.onFixedMessage();
            }
            if (HEALED_MESSAGE.matcher(received).find()) {
                healthWarning.onHealedMessage();
            }
        });

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> SlotLocking.handleJoinWorld());
        ClientLifecycleEvents.CLIENT_STARTED.register(client ->
                org.spongepowered.asm.mixin.MixinEnvironment.getCurrentEnvironment().audit());
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            long now = System.currentTimeMillis();
            if (now - lastDirtyCheck <= 2000) return;

            if (isSaveDirty) {
                Path slotLockPath = FabricLoader.getInstance().getGameDir().resolve("slotlock.json");
                String json = "{ }";
                try {
                    if (Files.exists(slotLockPath)) json = Files.readString(slotLockPath);
                } catch (Exception ignored) {
                }

                com.google.gson.JsonObject jsonObject =
                        new com.google.gson.Gson().fromJson(json, com.google.gson.JsonObject.class);
                if (jsonObject == null) jsonObject = new com.google.gson.JsonObject();
                com.google.gson.JsonArray jsonArray = new com.google.gson.JsonArray();
                lockedSlots.forEach(jsonArray::add);
                jsonObject.add("lockedSlots", jsonArray);

                try {
                    Files.writeString(slotLockPath, jsonObject.toString());
                } catch (Exception exception) {
                    System.getLogger("DarknessUtils").log(System.Logger.Level.INFO,
                            "Failed to update slotlock file", exception);
                }
                isSaveDirty = false;
            }

            lastDirtyCheck = now;
        });
    }

    private static KeyMapping registerKey(String translationKey, int defaultKey) {
        return KeyMappingHelper.registerKeyMapping(new KeyMapping(
                translationKey,
                InputConstants.Type.KEYBOARD,
                defaultKey,
                KEY_CATEGORY
        ));
    }
}
