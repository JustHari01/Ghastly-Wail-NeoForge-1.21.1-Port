package dev.hariporter.ghastlywail;
import net.minecraft.core.BlockPos;

public interface PortalContactRecord {
    void ghastlyWail$remember(BlockPos point);
    BlockPos ghastlyWail$lastPortal();
}

