package me.ders.darknessutils.features;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import me.ders.darknessutils.DarknessUtils;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;

import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashSet;

public final class SlotLocking {
    private static final Gson GSON = new Gson();

    private SlotLocking() {}

    public static LinkedHashSet<Integer> getLockedSlots() {
        return new LinkedHashSet<>(DarknessUtils.lockedSlots);
    }

    public static boolean isLocked(int slot) {
        return DarknessUtils.CONFIG.doSlotLocking() && DarknessUtils.lockedSlots.contains(slot);
    }

    public static void lockSlot(int slot) {
        if (slot < 0 || slot >= 41 || !DarknessUtils.lockedSlots.add(slot)) return;
        playLockSound(1.0F);
        DarknessUtils.isSaveDirty = true;
    }

    public static void unlockSlot(int slot) {
        if (!DarknessUtils.lockedSlots.remove(slot)) return;
        playLockSound(0.5F);
        DarknessUtils.isSaveDirty = true;
    }

    public static void toggleSlot(int slot) {
        if (!DarknessUtils.CONFIG.doSlotLocking()) return;
        if (DarknessUtils.lockedSlots.contains(slot)) {
            unlockSlot(slot);
        } else {
            lockSlot(slot);
        }
    }

    private static void playLockSound(float pitch) {
        Minecraft client = Minecraft.getInstance();
        if (DarknessUtils.CONFIG.playLockSounds()) {
            // Client UI playback is local to this player and does not depend on a world sound source.
            // The UI sound factory changed its first parameter from SoundEvent to
            // Holder<SoundEvent> between supported Minecraft versions. Resolve the
            // matching overload at runtime so this shared source compiles on both.
            try {
                Object soundHolder = SoundEvents.NOTE_BLOCK_PLING;
                Object soundEvent = soundHolder;
                try {
                    Class<?> holderType = Class.forName("net.minecraft.core.Holder");
                    if (holderType.isInstance(soundHolder)) {
                        soundEvent = holderType.getMethod("value").invoke(soundHolder);
                    }
                } catch (ClassNotFoundException ignored) {
                    // Older versions may expose the SoundEvent directly.
                }

                for (Method method : SimpleSoundInstance.class.getMethods()) {
                    Class<?>[] parameters = method.getParameterTypes();
                    if (!method.getName().equals("forUI")
                            || (parameters.length != 2 && parameters.length != 3)
                            || parameters[1] != float.class
                            || (parameters.length == 3 && parameters[2] != float.class)) {
                        continue;
                    }

                    Object soundArgument = parameters[0].isInstance(soundHolder) ? soundHolder
                            : parameters[0].isInstance(soundEvent) ? soundEvent : null;
                    if (soundArgument == null) continue;

                    Object sound = parameters.length == 3
                            ? method.invoke(null, soundArgument, pitch, 0.5F)
                            : method.invoke(null, soundArgument, pitch);
                    client.getSoundManager().play(
                            (net.minecraft.client.resources.sounds.SoundInstance) sound
                    );
                    return;
                }

                throw new NoSuchMethodException("No compatible SimpleSoundInstance.forUI overload");
            } catch (ReflectiveOperationException exception) {
                throw new IllegalStateException("Unable to play the slot-lock UI sound", exception);
            }
        }
    }

    public static int getPlayerSlotIndex(
            net.minecraft.world.inventory.Slot slot,
            net.minecraft.world.entity.player.Inventory inventory
    ) {
        if (slot.container == inventory) return slot.getContainerSlot();

        return -1;
    }

    public static void handleJoinWorld() {
        DarknessUtils.lockedSlots.clear();
        Path file = FabricLoader.getInstance().getGameDir().resolve("slotlock.json");
        try {
            if (Files.notExists(file)) Files.writeString(file, "{ }");
            JsonObject root = GSON.fromJson(Files.readString(file), JsonObject.class);
            if (root == null) return;
            JsonArray values = root.getAsJsonArray("lockedSlots");
            if (values == null) return;
            values.forEach(value -> {
                try {
                    int slot = value.getAsInt();
                    if (slot >= 0 && slot < 41) DarknessUtils.lockedSlots.add(slot);
                } catch (RuntimeException ignored) {
                }
            });
        } catch (Exception exception) {
            System.getLogger("DarknessUtils").log(System.Logger.Level.WARNING,
                    "Unable to load locked slots", exception);
        }
    }
}
