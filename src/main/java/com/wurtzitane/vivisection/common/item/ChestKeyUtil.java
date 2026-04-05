package com.wurtzitane.vivisection.common.item;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumHand;

import javax.annotation.Nullable;
import java.util.UUID;

public final class ChestKeyUtil {

    private static final String KEY_UUID_TAG = "ChestKeyUuid";
    private static final String SOUL_TIE_TAG = "SoulTie";
    private static final String SOUL_TIE_NAME_TAG = "Name";

    private ChestKeyUtil() {
    }

    public static boolean isChestKey(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() instanceof ChestKeyItem;
    }

    public static ItemStack getHeldChestKey(EntityPlayer player) {
        ItemStack mainHand = player.getHeldItemMainhand();
        if (isChestKey(mainHand)) {
            return mainHand;
        }
        ItemStack offHand = player.getHeldItemOffhand();
        return isChestKey(offHand) ? offHand : ItemStack.EMPTY;
    }

    @Nullable
    public static EnumHand findHeldChestKeyHand(EntityPlayer player) {
        if (isChestKey(player.getHeldItemMainhand())) {
            return EnumHand.MAIN_HAND;
        }
        if (isChestKey(player.getHeldItemOffhand())) {
            return EnumHand.OFF_HAND;
        }
        return null;
    }

    @Nullable
    public static UUID getKeyUuid(ItemStack stack) {
        if (!isChestKey(stack)) {
            return null;
        }
        NBTTagCompound tag = stack.getTagCompound();
        return tag != null && tag.hasUniqueId(KEY_UUID_TAG) ? tag.getUniqueId(KEY_UUID_TAG) : null;
    }

    public static UUID ensureKeyUuid(ItemStack stack) {
        UUID existing = getKeyUuid(stack);
        if (existing != null) {
            return existing;
        }
        UUID created = UUID.randomUUID();
        getOrCreateTag(stack).setUniqueId(KEY_UUID_TAG, created);
        return created;
    }

    public static boolean isSoulTied(ItemStack stack) {
        return getSoulTiePlayerUuid(stack) != null && getSoulTiePlayerName(stack) != null;
    }

    @Nullable
    public static UUID getSoulTiePlayerUuid(ItemStack stack) {
        if (!isChestKey(stack)) {
            return null;
        }
        NBTTagCompound tag = stack.getTagCompound();
        return tag != null && tag.hasUniqueId(SOUL_TIE_TAG) ? tag.getUniqueId(SOUL_TIE_TAG) : null;
    }

    @Nullable
    public static String getSoulTiePlayerName(ItemStack stack) {
        if (!isChestKey(stack)) {
            return null;
        }
        NBTTagCompound tag = stack.getTagCompound();
        if (tag == null || !tag.hasKey(SOUL_TIE_NAME_TAG, 8)) {
            return null;
        }
        String name = tag.getString(SOUL_TIE_NAME_TAG).trim();
        return name.isEmpty() ? null : name;
    }

    public static void soulTieToPlayer(ItemStack stack, EntityPlayer targetPlayer) {
        ensureKeyUuid(stack);
        NBTTagCompound tag = getOrCreateTag(stack);
        tag.setUniqueId(SOUL_TIE_TAG, targetPlayer.getUniqueID());
        tag.setString(SOUL_TIE_NAME_TAG, targetPlayer.getDisplayName().getUnformattedText());
    }

    public static boolean mayOperateOnTarget(ItemStack stack, EntityLivingBase target) {
        UUID soulTieUuid = getSoulTiePlayerUuid(stack);
        if (soulTieUuid == null) {
            return true;
        }
        return target instanceof EntityPlayer && soulTieUuid.equals(target.getUniqueID());
    }

    public static void syncPlayerInventory(EntityPlayer player) {
        player.inventory.markDirty();
        if (player instanceof net.minecraft.entity.player.EntityPlayerMP) {
            ((net.minecraft.entity.player.EntityPlayerMP) player).inventoryContainer.detectAndSendChanges();
        }
    }

    private static NBTTagCompound getOrCreateTag(ItemStack stack) {
        NBTTagCompound tag = stack.getTagCompound();
        if (tag == null) {
            tag = new NBTTagCompound();
            stack.setTagCompound(tag);
        }
        return tag;
    }
}
