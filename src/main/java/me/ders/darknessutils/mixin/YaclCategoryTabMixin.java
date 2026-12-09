package me.ders.darknessutils.mixin;

import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "dev.isxander.yacl3.gui.YACLScreen$CategoryTab", remap = false)
public abstract class YaclCategoryTabMixin {
    @Inject(method = "getTabTitle", at = @At("RETURN"), cancellable = true, remap = false)
    private void darknessutils$makeRoomForTabIcon(CallbackInfoReturnable<Component> cir) {
        Component title = cir.getReturnValue();
        String name = title.getString();
        if (name.equals("Slot locking") || name.equals("Warnings") || name.equals("Highlighting")) {
            cir.setReturnValue(Component.literal("     ").append(title));
        }
    }
}
