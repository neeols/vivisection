package com.wurtzitane.vivisection.common.item;

import com.wurtzitane.vivisection.common.advancement.CCAdvancements;
import com.wurtzitane.vivisection.common.chestcavity.ChestCavityLockUtil;
import com.wurtzitane.vivisection.common.config.CCConfig;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.List;

public final class ChestKeyItem extends CCBaseItem {

    public ChestKeyItem() {
        super(1);
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World worldIn, EntityPlayer playerIn, EnumHand handIn) {
        ItemStack heldStack = playerIn.getHeldItem(handIn);
        if (playerIn.isSpectator()) {
            return new ActionResult<ItemStack>(EnumActionResult.PASS, heldStack);
        }
        boolean handled = playerIn.isSneaking()
            ? soulTie(playerIn, playerIn, handIn)
            : toggleLock(playerIn, playerIn, handIn);
        return new ActionResult<ItemStack>(handled ? EnumActionResult.SUCCESS : EnumActionResult.PASS, heldStack);
    }

    @Override
    public boolean itemInteractionForEntity(ItemStack stack, EntityPlayer playerIn, EntityLivingBase target, EnumHand hand) {
        if (target instanceof EntityPlayer && target != playerIn && !CCConfig.INSTANCE.CAN_OPEN_OTHER_PLAYERS) {
            return false;
        }
        if (playerIn.isSpectator()) {
            return false;
        }
        return playerIn.isSneaking()
            ? soulTie(playerIn, target, hand)
            : toggleLock(playerIn, target, hand);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
        tooltip.add(TextFormatting.GRAY + translate("self"));
        tooltip.add(TextFormatting.GRAY + translate("target"));
        tooltip.add(TextFormatting.DARK_GRAY + translate("reusable"));
        tooltip.add(TextFormatting.DARK_GRAY + translate("unlock"));
        tooltip.add(TextFormatting.DARK_GRAY + translate("tie"));
        tooltip.add(TextFormatting.DARK_GRAY + translate("locked"));
        String soulTieName = ChestKeyUtil.getSoulTiePlayerName(stack);
        if (soulTieName != null) {
            tooltip.add(TextFormatting.LIGHT_PURPLE + translate("soul_tie", soulTieName));
        }
    }

    private boolean toggleLock(EntityPlayer player, @Nullable EntityLivingBase target, EnumHand hand) {
        if (player.world.isRemote) {
            return target != null;
        }

        ChestCavityLockUtil.MutationResult result =
            ChestCavityLockUtil.toggleWithKey(player, target, player.getHeldItem(hand));
        if (result == ChestCavityLockUtil.MutationResult.LOCKED) {
            CCAdvancements.triggerAction(player, CCAdvancements.ACTION_CHEST_KEY_LOCKED);
        } else if (result == ChestCavityLockUtil.MutationResult.UNLOCKED) {
            CCAdvancements.triggerAction(player, CCAdvancements.ACTION_CHEST_KEY_UNLOCKED);
        }
        sendLockFeedback(player, player.getHeldItem(hand), target, result);
        return result != ChestCavityLockUtil.MutationResult.TARGET_UNAVAILABLE;
    }

    private boolean soulTie(EntityPlayer player, @Nullable EntityLivingBase target, EnumHand hand) {
        if (target == null || !target.isEntityAlive()) {
            if (!player.world.isRemote) {
                player.sendStatusMessage(new TextComponentTranslation("message.vivisection.chest_key.target_unavailable"), true);
            }
            return false;
        }
        if (player.world.isRemote) {
            return true;
        }

        if (!(target instanceof EntityPlayer)) {
            player.sendStatusMessage(new TextComponentTranslation("message.vivisection.chest_key.soul_tie.players_only"), true);
            return true;
        }

        ItemStack heldStack = player.getHeldItem(hand);
        ChestKeyUtil.soulTieToPlayer(heldStack, (EntityPlayer) target);
        ChestKeyUtil.syncPlayerInventory(player);
        CCAdvancements.triggerAction(player, CCAdvancements.ACTION_CHEST_KEY_SOUL_TIED);
        player.sendStatusMessage(
            new TextComponentTranslation("message.vivisection.chest_key.soul_tied", target.getDisplayName()),
            true
        );
        return true;
    }

    private void sendLockFeedback(
        EntityPlayer player,
        ItemStack keyStack,
        @Nullable EntityLivingBase target,
        ChestCavityLockUtil.MutationResult result
    ) {
        switch (result) {
            case LOCKED:
                player.sendStatusMessage(new TextComponentTranslation("message.vivisection.chest_key.locked"), true);
                break;
            case UNLOCKED:
                player.sendStatusMessage(new TextComponentTranslation("message.vivisection.chest_key.unlocked"), true);
                break;
            case KEY_MISMATCH:
                player.sendStatusMessage(new TextComponentTranslation("message.vivisection.chest_key.key_mismatch"), true);
                break;
            case ADMIN_LOCKED:
                player.sendStatusMessage(new TextComponentTranslation("message.vivisection.chest_key.admin_locked"), true);
                break;
            case TARGET_UNAVAILABLE:
                player.sendStatusMessage(new TextComponentTranslation("message.vivisection.chest_key.target_unavailable"), true);
                break;
            case UNSUPPORTED:
                player.sendStatusMessage(
                    new TextComponentTranslation("message.vivisection.chest_key.unsupported", target == null ? "" : target.getDisplayName()),
                    true
                );
                break;
            case SOUL_TIE_MISMATCH:
                player.sendStatusMessage(
                    new TextComponentTranslation(
                        "message.vivisection.chest_key.soul_tie_mismatch",
                        ChestKeyUtil.getSoulTiePlayerName(keyStack)
                    ),
                    true
                );
                break;
            case ALREADY_LOCKED:
            case ALREADY_UNLOCKED:
            default:
                break;
        }
    }

    private static String translate(String suffix, Object... args) {
        return net.minecraft.util.text.translation.I18n.translateToLocalFormatted(
            "tooltip.vivisection.chest_key." + suffix,
            args
        );
    }
}
