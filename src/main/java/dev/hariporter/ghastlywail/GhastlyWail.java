package dev.hariporter.ghastlywail;

import dev.hariporter.ghastlywail.mixin.IntegerGameRuleFactory;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.GameRules;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(GhastlyWail.ID)
public final class GhastlyWail {
    public static final String ID="ghastly_wail";
    private static final DeferredRegister<CriterionTrigger<?>> TRIGGERS=DeferredRegister.create(Registries.TRIGGER_TYPE,ID);
    static final DeferredHolder<CriterionTrigger<?>,CryCriterion> CONVERTED=TRIGGERS.register("made_obsidian_cry",CryCriterion::new);
    public static final GameRules.Key<GameRules.IntegerValue> CONVERSION=percent("obsidianConversionChance");
    public static final GameRules.Key<GameRules.IntegerValue> SHATTER=percent("convertedObsidianBreakChance");

    public GhastlyWail(IEventBus mod){TRIGGERS.register(mod);}
    private static GameRules.Key<GameRules.IntegerValue> percent(String id){
        return GameRules.register(ID+":"+id,GameRules.Category.MOBS,IntegerGameRuleFactory.ghastlyWail$boundedPercent(100,0,100,(server,value)->{}));
    }
}

