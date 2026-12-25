package top.aenp.mwt.mixin;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.aenp.mwt.config.v2.ConfigManager;

@Mixin(MobEntity.class)
public abstract class MobEntityMixin extends LivingEntity {
    protected MobEntityMixin(EntityType<? extends LivingEntity> entityType, World world) {
        super(entityType, world);
    }

    @Redirect(at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/ItemEntity;cannotPickup()Z"), method = "tickMovement")
    private boolean cannotPickup(ItemEntity instance) {
        return instance.cannotPickup() || (ConfigManager.getConfig().tweaks().valueTweaks().playerDeathItemProtection().enabled() &&
                instance.mythicWorldTweaks$isUnderProtection() &&
                (ConfigManager.getConfig().tweaks().valueTweaks().playerDeathItemProtection().preventMobPickup() || ConfigManager.getConfig().tweaks().valueTweaks().playerDeathItemProtection().strictPickup()));
    }

    @Inject(method = "isInAttackRange", at = @At(value = "HEAD"), cancellable = true)
    private void isInAttackRange(LivingEntity entity, CallbackInfoReturnable<Boolean> info) {
        if (ConfigManager.getInstance().getLegacyAttackRangeEntities().contains(getType())) {
            double maxAttackSquaredDistance = (getWidth() * 2) * (getWidth() * 2) * getWidth();
            info.setReturnValue(squaredDistanceTo(entity) <= maxAttackSquaredDistance);
        }
    }
}
