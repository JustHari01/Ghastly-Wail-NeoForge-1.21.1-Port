package dev.hariporter.ghastlywail;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerPlayer;

public final class CryCriterion extends SimpleCriterionTrigger<CryCriterion.Conditions> {
    public void notifyNearby(ServerPlayer player){trigger(player,conditions->true);}
    @Override public Codec<Conditions> codec(){return Conditions.CODEC;}

    public record Conditions(Optional<ContextAwarePredicate> player) implements SimpleCriterionTrigger.SimpleInstance {
        public static final Codec<Conditions> CODEC=RecordCodecBuilder.create(instance->instance.group(
          EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(Conditions::player)
        ).apply(instance,Conditions::new));
    }
}

