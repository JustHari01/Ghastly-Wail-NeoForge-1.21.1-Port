package dev.hariporter.ghastlywail.mixin;

import java.util.function.BiConsumer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(GameRules.IntegerValue.class)
public interface IntegerGameRuleFactory {
    @Invoker("create")
    static GameRules.Type<GameRules.IntegerValue> ghastlyWail$boundedPercent(
       int initial,int min,int max,BiConsumer<MinecraftServer,GameRules.IntegerValue> callback){
        throw new UnsupportedOperationException("Game rule invoker not applied");
    }
}

