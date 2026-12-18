package dev.hariporter.ghastlywail.mixin;

import dev.hariporter.ghastlywail.PortalContactRecord;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(NetherPortalBlock.class)
abstract class PortalContactMixin {
    @Inject(method="entityInside(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/Entity;)V",at=@At("HEAD"))
    private void ghastlyWail$captureTrueContact(BlockState state,Level level,BlockPos pos,Entity entity,CallbackInfo ci){
        if(!level.isClientSide && entity.getType()==EntityType.GHAST && entity.getBoundingBox().contains(Vec3.atCenterOf(pos))){
            ((PortalContactRecord)entity).ghastlyWail$remember(pos);
        }
    }
}

