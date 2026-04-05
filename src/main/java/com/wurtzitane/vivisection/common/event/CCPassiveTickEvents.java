package com.wurtzitane.vivisection.common.event;

import com.wurtzitane.vivisection.Tags;
import com.wurtzitane.vivisection.common.chestcavity.ChestCavityEntityAccess;
import com.wurtzitane.vivisection.common.chestcavity.ChestCavityInstance;
import com.wurtzitane.vivisection.common.chestcavity.ChestCavityUtil;
import com.wurtzitane.vivisection.common.corpse.CorpseDeathTracker;
import net.minecraft.entity.item.EntityEnderCrystal;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class CCPassiveTickEvents {

    private CCPassiveTickEvents() {
    }

    @SubscribeEvent
    public static void onLivingUpdate(LivingEvent.LivingUpdateEvent event) {
        if (event.getEntityLiving().world.isRemote) {
            return;
        }

        ChestCavityUtil.onTick(ChestCavityEntityAccess.getOrCreate(event.getEntityLiving()));
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (CorpseDeathTracker.shouldCapture(event.getEntityLiving())) {
            CorpseDeathTracker.capture(event.getEntityLiving(), event.getSource());
            return;
        }
        ChestCavityUtil.onDeath(ChestCavityEntityAccess.getOrCreate(event.getEntityLiving()));
    }
}
