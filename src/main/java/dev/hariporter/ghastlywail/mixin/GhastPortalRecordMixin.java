package dev.hariporter.ghastlywail.mixin;

import dev.hariporter.ghastlywail.PortalContactRecord;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.monster.Ghast;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Ghast.class)
abstract class GhastPortalRecordMixin implements PortalContactRecord {
    @Unique private BlockPos ghastlyWail$portalPosition;
    @Override public void ghastlyWail$remember(BlockPos p){ghastlyWail$portalPosition=p.immutable();}
    @Override public BlockPos ghastlyWail$lastPortal(){return ghastlyWail$portalPosition;}
}

