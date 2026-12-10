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
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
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
        org.slf4j.LoggerFactory.getLogger("DarknessUtils").info("DarknessUtils client initialized");

        if (Boolean.getBoolean("darknessutils.smokeTestYaclMixins")) {
            try {
                ClassLoader classLoader = DarknessUtils.class.getClassLoader();
                if (FabricLoader.getInstance().isModLoaded("yet_another_config_lib_v3")) {
                    Class.forName("dev.isxander.yacl3.gui.YACLScreen", false, classLoader);
                    Class.forName("dev.isxander.yacl3.gui.tab.ScrollableNavigationBar", false, classLoader);
                    org.slf4j.LoggerFactory.getLogger("DarknessUtils").info(
                            "YACL title mixin smoke-test targets loaded"
                    );
                }

                if (FabricLoader.getInstance().getRawGameVersion().startsWith("26.4")) {
                    Class<?> slotWidget = Class.forName(
                            "net.minecraft.client.gui.components.inventory.SlotWidget",
                            false,
                            classLoader
                    );
                    // Verify the exact method descriptor used by the 26.4 overlay mixin.
                    // Merely loading SlotWidget would not catch a stale injection signature.
                    slotWidget.getDeclaredMethod(
                            "extractWidgetRenderState",
                            net.minecraft.client.gui.GuiGraphicsExtractor.class,
                            int.class,
                            int.class,
                            float.class
                    );
                    slotWidget.getMethod("slot");
                    slotWidget.getMethod("getX");
                    slotWidget.getMethod("getY");
                    org.slf4j.LoggerFactory.getLogger("DarknessUtils").info(
                            "26.4 SlotWidget render hook and slot accessors verified"
                    );
                }
            } catch (ClassNotFoundException exception) {
                throw new IllegalStateException("Could not load a mixin smoke-test target", exception);
            }
        }

        if (Boolean.getBoolean("darknessutils.smokeTestYaclMixins")
                && FabricLoader.getInstance().isModLoaded("yet_another_config_lib_v3")) {
            net.minecraft.client.gui.screens.Screen[] previousScreen = new net.minecraft.client.gui.screens.Screen[1];
            int[] smokeTestStage = {0};
            ClientTickEvents.END_CLIENT_TICK.register(client -> {
                if (smokeTestStage[0] == 0) {
                    previousScreen[0] = client.gui.screen();
                    try {
                        // setScreen initializes the screen immediately, exercising YACL
                        // option/controller creation as well as screen construction.
                        client.gui.setScreen(DarknessConfigScreen.create(previousScreen[0]));
                        smokeTestStage[0] = 1;
                        org.slf4j.LoggerFactory.getLogger("DarknessUtils")
                                .info("YACL config screen smoke-test opened successfully");
                    } catch (RuntimeException | LinkageError exception) {
                        throw new IllegalStateException("YACL config screen smoke-test failed", exception);
                    }
                } else if (smokeTestStage[0] == 1) {
                    client.gui.setScreen(previousScreen[0]);
                    smokeTestStage[0] = 2;
                    org.slf4j.LoggerFactory.getLogger("DarknessUtils")
                            .info("YACL config screen smoke-test completed successfully");
                }
            });
        }

        lockBinding = registerKey("key.slotlock", InputConstants.KEY_LALT);
        fixBinding = registerKey("key.fix", InputConstants.KEY_G);
        healBinding = registerKey("key.heal", InputConstants.KEY_H);

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(ClientCommands.literal("darkness")
                    .then(ClientCommands.literal("config")
                            .executes(context -> openConfig(context.getSource()))
                    )
            );
        });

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
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            // Consume the registered mapping from the client tick instead of relying on
            // AbstractContainerScreen.keyPressed, which no longer receives this key path
            // consistently after the 26.4 SlotWidget input refactor.
            if (lockBinding != null && lockBinding.consumeClick()) {
                SlotLocking.handleLockKeyPress(client);
            }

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

    private static int openConfig(FabricClientCommandSource source) {
        Minecraft client = source.getClient();

        // Defer the screen transition until command dispatch has finished. This is
        // important on newer client versions where changing screens during command
        // execution can be overwritten by the surrounding chat/command UI update.
        // execute() may run inline when called from the client thread. schedule()
        // always queues the transition, so chat cannot replace the screen afterward.
        client.schedule(() -> {
            if (!FabricLoader.getInstance().isModLoaded("yet_another_config_lib_v3")) {
                source.sendError(net.minecraft.network.chat.Component.translatable(
                        "message.darknessutils.config.yacl_required.message"
                ));
                return;
            }

            try {
                client.gui.setScreen(DarknessConfigScreen.create(client.gui.screen()));
            } catch (RuntimeException | LinkageError exception) {
                org.slf4j.LoggerFactory.getLogger("DarknessUtils")
                        .error("Failed to create the DarknessUtils config screen", exception);
                source.sendError(net.minecraft.network.chat.Component.translatable(
                        "message.darknessutils.config.open_failed"
                ));
            }
        });

        return 1;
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
