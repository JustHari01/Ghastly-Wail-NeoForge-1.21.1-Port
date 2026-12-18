package dev.hariporter.ghastlywail.mixin;

import dev.hariporter.ghastlywail.PortalWail;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
abstract class LivingDeathCommitMixin {
    @Inject(method="die(Lnet/minecraft/world/damagesource/DamageSource;)V",at=@At(value="FIELD",
         target="Lnet/minecraft/world/entity/LivingEntity;dead:Z",opcode=Opcodes.PUTFIELD,shift=At.Shift.AFTER))
    private void ghastlyWail$afterAcceptedDeath(DamageSource source,CallbackInfo ci){
        PortalWail.onCommittedDeath((LivingEntity)(Object)this);
    }
}

