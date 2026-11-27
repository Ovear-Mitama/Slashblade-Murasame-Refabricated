package cn.adwadg.murasame.mixin;

import mods.flammpfeil.slashblade.capability.slashblade.CapabilitySlashBlade;
import mods.flammpfeil.slashblade.entity.EntityDrive;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(EntityDrive.class)
public abstract class WaveEdgeColorMixin {

    @ModifyVariable(method = "setColor", at = @At("HEAD"), argsOnly = true, remap = false)
    private int murasame$greenWave(int color) {
        EntityDrive self = (EntityDrive) (Object) this;
        if (self.level().isClientSide()) return color;
        if (self.getShooter() instanceof LivingEntity living) {
            var state = CapabilitySlashBlade.getBladeState(living.getMainHandItem());
            if (state.isPresent() && "item.murasame.murasamemaru".equals(state.get().getTranslationKey())) {
                return 65350;
            }
        }
        return color;
    }
}
