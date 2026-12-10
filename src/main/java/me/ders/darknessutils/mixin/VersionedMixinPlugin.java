package me.ders.darknessutils.mixin;

import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

public final class VersionedMixinPlugin implements IMixinConfigPlugin {
    @Override
    public void onLoad(String mixinPackage) {}

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        String version = FabricLoader.getInstance().getRawGameVersion();

        if (mixinClassName.contains("YACL") || mixinClassName.contains("DarknessConfigTitle")) {
            if (!FabricLoader.getInstance().isModLoaded("yet_another_config_lib_v3")) {
                return false;
            }
        }

        if (mixinClassName.endsWith("HandledScreenAccessor")
                || mixinClassName.endsWith("HandledScreenKeybind26_3Mixin")) {
            return version.startsWith("26.3");
        }

        if (mixinClassName.endsWith("HandledScreenKeybind26_4Mixin")) {
            return version.startsWith("26.4");
        }

        if (mixinClassName.endsWith("HandledScreenOverlay26_3Mixin")
                || mixinClassName.endsWith("HudOverlay26_3Mixin")
                || mixinClassName.endsWith("DarknessConfigTitle26_3Mixin")) {
            return version.startsWith("26.3");
        }

        if (mixinClassName.endsWith("HandledScreenOverlay26_4Mixin")
                || mixinClassName.endsWith("HudOverlay26_4Mixin")
                || mixinClassName.endsWith("DarknessConfigTitle26_4Mixin")) {
            return version.startsWith("26.4");
        }

        return true;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
}
