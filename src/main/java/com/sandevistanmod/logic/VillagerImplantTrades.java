package com.sandevistanmod.logic;

import com.sandevistanmod.SandevistanMod;
import com.sandevistanmod.registry.ModRegistries;
import java.util.Optional;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/**
 * Aldeoes com profissao tem 15% de chance (sorteada uma unica vez por aldeao, inclusive os que ja existiam no mundo)
 * de vender 1 implante aleatorio por 2,5x a Carga Cibernetica em esmeraldas. Quanto melhor o implante, mais raro.
 */
@EventBusSubscriber(modid = SandevistanMod.MODID)
public final class VillagerImplantTrades {
    private VillagerImplantTrades() {}

    public static final float CHANCE = 0.15f;
    private static final String TAG = "sd_imp_roll";

    @SubscribeEvent
    public static void tick(EntityTickEvent.Post e) {
        if (!(e.getEntity() instanceof Villager v) || v.level().isClientSide() || v.tickCount % 100 != 7) return;
        var data = v.getPersistentData();
        if (data.getBooleanOr(TAG, false)) return;
        var prof = v.getVillagerData().profession();
        if (prof.is(VillagerProfession.NONE) || prof.is(VillagerProfession.NITWIT)
                || prof.value() == ModRegistries.RIPPERDOC.get() || v.isBaby()) return;
        data.putBoolean(TAG, true);
        if (v.getRandom().nextFloat() >= CHANCE) return;
        ImplantCatalog.Entry en = ImplantCatalog.all().get(ImplantCatalog.pick(v.getRandom(), null));
        int price = Math.min(64, ImplantCatalog.price(en, ImplantCatalog.VILLAGER_MULT));
        v.getOffers().add(new MerchantOffer(new ItemCost(Items.EMERALD, price), Optional.empty(), en.copy(), 1, 15, 0.05f));
    }
}
