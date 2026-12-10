package me.ders.darknessutils.mixin;
import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import java.util.List;
import java.util.Set;
public final class VersionedMixinPlugin implements IMixinConfigPlugin {
 public void onLoad(String mixinPackage) {}
 public String getRefMapperConfig() { return null; }
 public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
  String version = FabricLoader.getInstance().getRawGameVersion();
  if (mixinClassName.endsWith("HandledScreenOverlay26_3Mixin")) return version.startsWith("26.3");
  if (mixinClassName.endsWith("HandledScreenOverlay26_4Mixin")) return version.startsWith("26.4");
  if (mixinClassName.endsWith("HudOverlay26_3Mixin")) return version.startsWith("26.3");
  if (mixinClassName.endsWith("HudOverlay26_4Mixin")) return version.startsWith("26.4");
  return true;
 }
 public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}
 public List<String> getMixins() { return null; }
 public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
 public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
}