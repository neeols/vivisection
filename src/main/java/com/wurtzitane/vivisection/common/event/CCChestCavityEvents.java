package com.wurtzitane.vivisection.common.event;

import com.wurtzitane.vivisection.Tags;
import com.wurtzitane.vivisection.Vivisection;
import com.wurtzitane.vivisection.common.chestcavity.ChestCavityEntityAccess;
import com.wurtzitane.vivisection.common.chestcavity.ChestCavityInstance;
import com.wurtzitane.vivisection.common.chestcavity.ChestCavityPlayerFileStorage;
import com.wurtzitane.vivisection.common.config.CCConfig;
import com.wurtzitane.vivisection.common.corpse.CorpseDeathTracker;
import com.wurtzitane.vivisection.common.item.ChestOpenerItem;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumActionResult;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.io.IOException;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class CCChestCavityEvents {

    private CCChestCavityEvents() {
    }

    @SubscribeEvent
    public static void onEntityJoinWorld(EntityJoinWorldEvent event) {
        if (!event.getWorld().isRemote && event.getEntity() instanceof EntityLivingBase) {
            ChestCavityEntityAccess.getOrCreate((EntityLivingBase) event.getEntity()).refreshOrganScores();
        }
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        if (CorpseDeathTracker.consumeAuthoritativePlayerClone(event.getOriginal().getPersistentID())) {
            return;
        }
        ChestCavityEntityAccess.getOrCreate(event.getEntityPlayer())
            .copyFrom(ChestCavityEntityAccess.getOrCreate(event.getOriginal()));
    }

    @SubscribeEvent
    public static void onPlayerLoadFromFile(PlayerEvent.LoadFromFile event) {
        if (event.getEntityPlayer().world.isRemote) {
            return;
        }
        if (ChestCavityEntityAccess.hasPersistedData(event.getEntityPlayer())) {
            return;
        }

        try {
            ChestCavityInstance chestCavity = ChestCavityEntityAccess.getOrCreate(event.getEntityPlayer());
            if (ChestCavityPlayerFileStorage.loadFromPlayerDataFile(
                event.getPlayerDirectory(),
                event.getPlayerUUID(),
                chestCavity
            ) || ChestCavityPlayerFileStorage.loadFromBackupFile(
                event.getPlayerDirectory(),
                event.getPlayerUUID(),
                chestCavity
            )) {
                ChestCavityEntityAccess.persist(chestCavity);
                ChestCavityPlayerFileStorage.patchPlayerDataFile(
                    event.getPlayerDirectory(),
                    event.getPlayerUUID(),
                    chestCavity
                );
            }
        } catch (IOException exception) {
            Vivisection.LOGGER.error(
                "Failed to load player chest cavity data for {}",
                event.getPlayerUUID(),
                exception
            );
        }
    }

    @SubscribeEvent
    public static void onPlayerSaveToFile(PlayerEvent.SaveToFile event) {
        if (event.getEntityPlayer().world.isRemote) {
            return;
        }

        ChestCavityInstance chestCavity = ChestCavityEntityAccess.getOrCreate(event.getEntityPlayer());
        ChestCavityEntityAccess.persist(chestCavity);
        try {
            ChestCavityPlayerFileStorage.saveBackupFile(event.getPlayerDirectory(), event.getPlayerUUID(), chestCavity);
            ChestCavityPlayerFileStorage.patchPlayerDataFile(
                event.getPlayerDirectory(),
                event.getPlayerUUID(),
                chestCavity
            );
        } catch (IOException exception) {
            Vivisection.LOGGER.error(
                "Failed to save player chest cavity data for {}",
                event.getPlayerUUID(),
                exception
            );
        }
    }

    @SubscribeEvent
    public static void onEntityInteractSpecific(PlayerInteractEvent.EntityInteractSpecific event) {
        if (event.getEntityPlayer().world.isRemote) {
            return;
        }
        if (handleChestOpenerInteract(event.getEntityPlayer(), event.getTarget(), event.getItemStack())) {
            event.setCancellationResult(EnumActionResult.SUCCESS);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (event.getEntityPlayer().world.isRemote) {
            return;
        }
        if (handleChestOpenerInteract(event.getEntityPlayer(), event.getTarget(), event.getItemStack())) {
            event.setCancellationResult(EnumActionResult.SUCCESS);
            event.setCanceled(true);
        }
    }

    private static boolean handleChestOpenerInteract(EntityPlayer player, Entity target, net.minecraft.item.ItemStack heldStack) {
        if (player.isSpectator() || !(target instanceof EntityLivingBase) || !(heldStack.getItem() instanceof ChestOpenerItem)) {
            return false;
        }
        ChestOpenerItem chestOpener = (ChestOpenerItem) heldStack.getItem();
        EntityLivingBase livingTarget = (EntityLivingBase) target;
        if (livingTarget instanceof EntityPlayer && livingTarget != player && !CCConfig.INSTANCE.CAN_OPEN_OTHER_PLAYERS) {
            return false;
        }

        return chestOpener.openChestCavity(player, livingTarget, heldStack, true);
    }
}
