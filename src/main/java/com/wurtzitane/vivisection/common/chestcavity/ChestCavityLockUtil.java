package com.wurtzitane.vivisection.common.chestcavity;

import com.wurtzitane.vivisection.common.item.ChestKeyUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextComponentTranslation;

import javax.annotation.Nullable;
import java.util.UUID;

public final class ChestCavityLockUtil {

    public enum MutationResult {
        TARGET_UNAVAILABLE,
        UNSUPPORTED,
        SOUL_TIE_MISMATCH,
        LOCKED,
        UNLOCKED,
        KEY_MISMATCH,
        ADMIN_LOCKED,
        ALREADY_LOCKED,
        ALREADY_UNLOCKED
    }

    private ChestCavityLockUtil() {
    }

    public static MutationResult toggleWithKey(EntityPlayer actor, @Nullable EntityLivingBase target, ItemStack keyStack) {
        ChestCavityInstance chestCavity = resolveSupportedChestCavity(target);
        if (chestCavity == null) {
            return unsupportedResult(target);
        }
        if (!ChestKeyUtil.mayOperateOnTarget(keyStack, target)) {
            return MutationResult.SOUL_TIE_MISMATCH;
        }

        if (!chestCavity.isChestLocked()) {
            UUID keyUuid = ChestKeyUtil.ensureKeyUuid(keyStack);
            ChestKeyUtil.syncPlayerInventory(actor);
            if (!chestCavity.setKeyedLock(keyUuid)) {
                return MutationResult.ALREADY_LOCKED;
            }
            finalizeMutation(chestCavity);
            return MutationResult.LOCKED;
        }

        if (chestCavity.isAdminLocked()) {
            return MutationResult.ADMIN_LOCKED;
        }

        UUID keyUuid = ChestKeyUtil.ensureKeyUuid(keyStack);
        ChestKeyUtil.syncPlayerInventory(actor);
        if (!chestCavity.isLockedByKey(keyUuid)) {
            return MutationResult.KEY_MISMATCH;
        }

        if (!chestCavity.clearLock()) {
            return MutationResult.ALREADY_UNLOCKED;
        }
        finalizeMutation(chestCavity);
        return MutationResult.UNLOCKED;
    }

    public static MutationResult applyKeyedLock(EntityPlayer actor, @Nullable EntityLivingBase target, ItemStack keyStack) {
        ChestCavityInstance chestCavity = resolveSupportedChestCavity(target);
        if (chestCavity == null) {
            return unsupportedResult(target);
        }
        if (!ChestKeyUtil.mayOperateOnTarget(keyStack, target)) {
            return MutationResult.SOUL_TIE_MISMATCH;
        }
        if (chestCavity.isChestLocked()) {
            return MutationResult.ALREADY_LOCKED;
        }

        UUID keyUuid = ChestKeyUtil.ensureKeyUuid(keyStack);
        ChestKeyUtil.syncPlayerInventory(actor);
        if (!chestCavity.setKeyedLock(keyUuid)) {
            return MutationResult.ALREADY_LOCKED;
        }
        finalizeMutation(chestCavity);
        return MutationResult.LOCKED;
    }

    public static MutationResult applyAdminLock(@Nullable EntityLivingBase target) {
        ChestCavityInstance chestCavity = resolveSupportedChestCavity(target);
        if (chestCavity == null) {
            return unsupportedResult(target);
        }
        if (chestCavity.isChestLocked()) {
            return MutationResult.ALREADY_LOCKED;
        }
        if (!chestCavity.setAdminLock()) {
            return MutationResult.ALREADY_LOCKED;
        }
        finalizeMutation(chestCavity);
        return MutationResult.LOCKED;
    }

    public static MutationResult clearLock(@Nullable EntityLivingBase target) {
        ChestCavityInstance chestCavity = resolveSupportedChestCavity(target);
        if (chestCavity == null) {
            return unsupportedResult(target);
        }
        if (!chestCavity.isChestLocked()) {
            return MutationResult.ALREADY_UNLOCKED;
        }
        if (!chestCavity.clearLock()) {
            return MutationResult.ALREADY_UNLOCKED;
        }
        finalizeMutation(chestCavity);
        return MutationResult.UNLOCKED;
    }

    public static void sendStatusQuery(EntityPlayerMP player, int queriedEntityId) {
        EntityLivingBase target = resolveQueryTarget(player, queriedEntityId);
        ChestCavityInstance chestCavity = resolveSupportedChestCavity(target);
        if (chestCavity == null) {
            player.sendMessage(new TextComponentTranslation("message.vivisection.chest_key.status.unsupported"));
            return;
        }

        String key = target == player
            ? (chestCavity.isChestLocked()
                ? "message.vivisection.chest_key.status.self.locked"
                : "message.vivisection.chest_key.status.self.unlocked")
            : (chestCavity.isChestLocked()
                ? "message.vivisection.chest_key.status.target.locked"
                : "message.vivisection.chest_key.status.target.unlocked");
        if (target == player) {
            player.sendMessage(new TextComponentTranslation(key));
        } else {
            player.sendMessage(new TextComponentTranslation(key, target.getDisplayName()));
        }
    }

    @Nullable
    private static EntityLivingBase resolveQueryTarget(EntityPlayerMP player, int queriedEntityId) {
        if (queriedEntityId > -1) {
            Entity queried = player.world.getEntityByID(queriedEntityId);
            if (queried instanceof EntityLivingBase) {
                ChestCavityInstance queriedChestCavity = resolveSupportedChestCavity((EntityLivingBase) queried);
                if (queriedChestCavity != null) {
                    return (EntityLivingBase) queried;
                }
            }
        }
        return player;
    }

    @Nullable
    private static ChestCavityInstance resolveSupportedChestCavity(@Nullable EntityLivingBase target) {
        if (target == null || !target.isEntityAlive()) {
            return null;
        }
        ChestCavityInstance chestCavity = ChestCavityEntityAccess.getOrCreate(target);
        return chestCavity.getResolution().isUnopenableUnsupported() ? null : chestCavity;
    }

    private static MutationResult unsupportedResult(@Nullable EntityLivingBase target) {
        return target == null || !target.isEntityAlive()
            ? MutationResult.TARGET_UNAVAILABLE
            : MutationResult.UNSUPPORTED;
    }

    private static void finalizeMutation(ChestCavityInstance chestCavity) {
        chestCavity.incrementMetadataRevision();
        ChestCavityEntityAccess.persist(chestCavity);
        ChestCavityUtil.syncOpenScreenContexts(chestCavity);
    }
}
