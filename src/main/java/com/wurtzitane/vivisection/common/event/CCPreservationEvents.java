package com.wurtzitane.vivisection.common.event;

import com.wurtzitane.vivisection.Tags;
import com.wurtzitane.vivisection.common.config.CCConfig;
import com.wurtzitane.vivisection.common.preservation.MedicalStorageTier;
import com.wurtzitane.vivisection.common.preservation.PreservationReconciler;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class CCPreservationEvents {

    private CCPreservationEvents() {
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        EntityPlayer player = event.player;
        if (event.phase != TickEvent.Phase.END || player == null || player.world.isRemote) {
            return;
        }
        if (CCConfig.INSTANCE.PRESERVATION_SWEEP_INTERVAL <= 0) {
            return;
        }
        if ((player.ticksExisted % CCConfig.INSTANCE.PRESERVATION_SWEEP_INTERVAL) == 0) {
            PreservationReconciler.reconcilePlayerInventory(player);
        }
    }

    @SubscribeEvent
    public static void onEntityJoinWorld(EntityJoinWorldEvent event) {
        if (!CCConfig.INSTANCE.RECONCILE_DROPPED_ITEMS || event.getWorld().isRemote || !(event.getEntity() instanceof EntityItem)) {
            return;
        }
        EntityItem entityItem = (EntityItem) event.getEntity();
        entityItem.setItem(PreservationReconciler.reconcile(entityItem.getItem(), event.getWorld(), MedicalStorageTier.NONE));
    }
}
