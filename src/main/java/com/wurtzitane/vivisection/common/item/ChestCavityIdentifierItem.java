package com.wurtzitane.vivisection.common.item;

import com.wurtzitane.vivisection.Vivisection;
import com.wurtzitane.vivisection.common.advancement.CCAdvancements;
import com.wurtzitane.vivisection.common.chestcavity.ChestCavityEntityAccess;
import com.wurtzitane.vivisection.common.chestcavity.ChestCavityInstance;
import com.wurtzitane.vivisection.common.chestcavity.ChestCavityResolution;
import com.wurtzitane.vivisection.common.chestcavity.ChestCavityUtil;
import com.wurtzitane.vivisection.common.config.CCConfig;
import com.wurtzitane.vivisection.common.inventory.ChestCavityRenameInteraction;
import com.wurtzitane.vivisection.common.network.CCNetwork;
import com.wurtzitane.vivisection.common.network.ChestCavityRenameScreenMessage;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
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

public final class ChestCavityIdentifierItem extends CCBaseItem {

    private final ChestCavityIdentifierVariant variant;

    public ChestCavityIdentifierItem(ChestCavityIdentifierVariant variant) {
        super(1);
        this.variant = variant;
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World worldIn, EntityPlayer playerIn, EnumHand handIn) {
        ItemStack heldStack = playerIn.getHeldItem(handIn);
        if (playerIn.isSpectator()) {
            return new ActionResult<ItemStack>(EnumActionResult.PASS, heldStack);
        }
        boolean handled = playerIn.isSneaking()
            ? inspectTarget(playerIn, playerIn, handIn)
            : openRenameGui(playerIn, playerIn, handIn);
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
            ? inspectTarget(playerIn, target, hand)
            : openRenameGui(playerIn, target, hand);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
        tooltip.add(TextFormatting.GRAY + translate("self"));
        tooltip.add(TextFormatting.GRAY + translate("target"));
        tooltip.add(TextFormatting.DARK_GRAY + translate("inspect"));
        tooltip.add(TextFormatting.DARK_GRAY + translate("consume"));
        if (this.variant == ChestCavityIdentifierVariant.LUMINOUS) {
            tooltip.add(TextFormatting.GOLD + translate("reveal"));
        }
    }

    private boolean inspectTarget(EntityPlayer player, EntityLivingBase target, EnumHand hand) {
        if (!validateImmediateTarget(player, target, true)) {
            return false;
        }
        if (player.world.isRemote) {
            return true;
        }

        ChestCavityInstance chestCavity = ChestCavityEntityAccess.getOrCreate(target);
        if (this.variant == ChestCavityIdentifierVariant.LUMINOUS
            && chestCavity.hasLabelAuthor()
            && !chestCavity.isLabelAuthorRevealed()) {
            chestCavity.revealLabelAuthor();
            chestCavity.incrementMetadataRevision();
            ChestCavityEntityAccess.persist(chestCavity);
            ChestCavityUtil.syncOpenScreenContexts(chestCavity);
            if (!player.capabilities.isCreativeMode) {
                player.getHeldItem(hand).shrink(1);
            }
            CCAdvancements.triggerAction(player, CCAdvancements.ACTION_LABEL_REVEALED);
            player.sendStatusMessage(
                new TextComponentTranslation("message.vivisection.chest_cavity.authorship_revealed"),
                true
            );
        }

        for (net.minecraft.util.text.ITextComponent line : ChestCavityUtil.buildIdentifierInspectionLines(chestCavity)) {
            player.sendMessage(line);
        }
        return true;
    }

    private boolean openRenameGui(EntityPlayer player, EntityLivingBase target, EnumHand hand) {
        if (!validateImmediateTarget(player, target, false)) {
            return false;
        }
        if (player.world.isRemote) {
            return true;
        }
        if (!(player instanceof EntityPlayerMP)) {
            Vivisection.LOGGER.warn(
                "Skipped chest cavity identifier GUI open for {} because opener {} is not a server player",
                target.getName(),
                player.getName()
            );
            return false;
        }

        EntityPlayerMP playerMP = (EntityPlayerMP) player;
        ChestCavityInstance chestCavity = ChestCavityEntityAccess.getOrCreate(target);
        ItemStack heldStack = player.getHeldItem(hand);
        boolean creativeReservation = player.capabilities.isCreativeMode;
        ItemStack reservedStack = creativeReservation ? new ItemStack(this) : heldStack.splitStack(1);
        if (reservedStack.isEmpty()) {
            return false;
        }

        try {
            if (playerMP.openContainer != playerMP.inventoryContainer) {
                playerMP.closeScreen();
            }
            playerMP.displayGui(new ChestCavityRenameInteraction(
                chestCavity,
                target == player,
                this.variant,
                reservedStack,
                creativeReservation,
                chestCavity.getMetadataRevision()
            ));
            CCNetwork.CHANNEL.sendTo(
                new ChestCavityRenameScreenMessage(
                    playerMP.openContainer.windowId,
                    chestCavity.hasCustomLabel() ? chestCavity.getCustomLabel() : chestCavity.getEffectiveDisplayName(),
                    ChestCavityUtil.buildDefaultChestCavityDisplayName(target),
                    chestCavity.getEffectiveDisplayName(),
                    chestCavity.hasCustomLabel()
                ),
                playerMP
            );
            return true;
        } catch (RuntimeException exception) {
            if (!creativeReservation) {
                if (!player.inventory.addItemStackToInventory(reservedStack.copy())) {
                    player.dropItem(reservedStack, false);
                }
            }
            throw exception;
        }
    }

    private boolean validateImmediateTarget(EntityPlayer player, @Nullable EntityLivingBase target, boolean inspectionMode) {
        if (target == null || !target.isEntityAlive()) {
            if (!player.world.isRemote) {
                player.sendStatusMessage(
                    new TextComponentTranslation(
                        inspectionMode
                            ? "message.vivisection.chest_cavity.inspect.unavailable"
                            : "message.vivisection.chest_cavity.rename.target_unavailable"
                    ),
                    true
                );
            }
            return false;
        }
        if (player.world.isRemote) {
            return true;
        }

        ChestCavityInstance chestCavity = ChestCavityEntityAccess.getOrCreate(target);
        ChestCavityResolution resolution = chestCavity.getResolution();
        if (resolution.isUnopenableUnsupported()) {
            if (!player.world.isRemote) {
                player.sendStatusMessage(
                    new TextComponentTranslation(
                        inspectionMode
                            ? "message.vivisection.chest_cavity.inspect.unsupported"
                            : "message.vivisection.chest_cavity.rename.unsupported",
                        target.getDisplayName()
                    ),
                    true
                );
            }
            return false;
        }
        return true;
    }

    private String translate(String suffix) {
        return net.minecraft.util.text.translation.I18n.translateToLocal(
            (this.variant == ChestCavityIdentifierVariant.LUMINOUS
                ? "tooltip.vivisection.luminous_chest_cavity_identifier."
                : "tooltip.vivisection.chest_cavity_identifier.")
                + suffix
        );
    }
}
