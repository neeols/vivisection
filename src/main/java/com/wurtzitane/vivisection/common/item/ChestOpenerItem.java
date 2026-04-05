package com.wurtzitane.vivisection.common.item;

import com.wurtzitane.vivisection.Vivisection;
import com.wurtzitane.vivisection.common.advancement.CCAdvancements;
import com.wurtzitane.vivisection.common.chestcavity.ChestCavityEntityAccess;
import com.wurtzitane.vivisection.common.chestcavity.ChestCavityInstance;
import com.wurtzitane.vivisection.common.chestcavity.ChestCavityResolution;
import com.wurtzitane.vivisection.common.chestcavity.ChestCavityUtil;
import com.wurtzitane.vivisection.common.config.CCConfig;
import com.wurtzitane.vivisection.common.enchantment.BiologicalOutcomeContext;
import com.wurtzitane.vivisection.common.init.CCEnchantments;
import com.wurtzitane.vivisection.common.init.CCOrganScores;
import com.wurtzitane.vivisection.common.init.CCStatusEffects;
import com.wurtzitane.vivisection.common.inventory.ChestCavityExtractionInventory;
import com.wurtzitane.vivisection.common.network.CCNetwork;
import com.wurtzitane.vivisection.common.network.ChestCavityScreenContextMessage;
import com.wurtzitane.vivisection.common.util.CCDamageSource;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;

public class ChestOpenerItem extends CCBaseItem {

    private static final String MODE_TAG = "ChestOpenerMode";

    public ChestOpenerItem() {
        super(1);
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World worldIn, EntityPlayer playerIn, EnumHand handIn) {
        ItemStack heldStack = playerIn.getHeldItem(handIn);
        if (playerIn.isSneaking()) {
            if (!worldIn.isRemote) {
                ChestOpenerMode nextMode = toggleMode(heldStack);
                playerIn.sendStatusMessage(
                    new TextComponentTranslation("message.vivisection.chest_opener.mode", formatMode(nextMode)),
                    true
                );
            }
            return new ActionResult<ItemStack>(EnumActionResult.SUCCESS, heldStack);
        }
        if (openChestCavity(playerIn, playerIn, heldStack, false)) {
            return new ActionResult<ItemStack>(EnumActionResult.SUCCESS, heldStack);
        }
        return new ActionResult<ItemStack>(EnumActionResult.PASS, heldStack);
    }

    @Override
    public boolean itemInteractionForEntity(ItemStack stack, EntityPlayer playerIn, EntityLivingBase target, EnumHand hand) {
        if (target instanceof EntityPlayer && target != playerIn && !CCConfig.INSTANCE.CAN_OPEN_OTHER_PLAYERS) {
            return false;
        }
        return playerIn.world.isRemote && canAttemptOpen(playerIn, target);
    }

    public boolean openChestCavity(EntityPlayer opener, EntityLivingBase target, ItemStack openerStack) {
        return openChestCavity(opener, target, openerStack, true);
    }

    public boolean openChestCavity(
        EntityPlayer opener,
        EntityLivingBase target,
        ItemStack openerStack,
        boolean shouldKnockback
    ) {
        if (opener.isSpectator()) {
            return false;
        }

        ChestCavityInstance chestCavity = ChestCavityEntityAccess.getOrCreate(target);
        ChestCavityResolution resolution = chestCavity.getResolution();
        if (resolution.isUnopenableUnsupported()) {
            if (!opener.world.isRemote) {
                opener.sendStatusMessage(
                    new TextComponentTranslation(
                        "message.vivisection.chest_opener.unsupported",
                        target.getDisplayName()
                    ),
                    true
                );
            }
            return false;
        }

        boolean creativeBypass = opener.capabilities.isCreativeMode;
        if (target != opener && !creativeBypass && !chestCavity.getChestCavityType().isOpenable(chestCavity)) {
            if (!opener.world.isRemote) {
                sendBlockedMessage(opener, target);
            }
            return false;
        }

        if (opener.world.isRemote) {
            return true;
        }

        ChestOpenerMode mode = getMode(openerStack);
        boolean extractionMode = mode == ChestOpenerMode.EXTRACTION;

        if (chestCavity.getOrganScore(CCOrganScores.EASE_OF_ACCESS) > 0.0F) {
            opener.world.playSound(
                null,
                target.posX,
                target.posY,
                target.posZ,
                SoundEvents.BLOCK_CHEST_OPEN,
                SoundCategory.PLAYERS,
                0.75F,
                1.0F
            );
        } else if (!opener.capabilities.isCreativeMode) {
            float appliedDamage = computeOpenDamage(openerStack, target, extractionMode);
            if (!(target instanceof EntityPlayer)) {
                appliedDamage = Math.min(appliedDamage, Math.max(0.0F, target.getHealth() - 1.0F));
            }
            if (appliedDamage > 0.0F) {
                target.hurtResistantTime = 0;
                target.attackEntityFrom(
                    CCDamageSource.chestOpener(opener, shouldKnockback && !target.isPotionActive(CCStatusEffects.ANESTHETIZED)),
                    appliedDamage
                );
            }
        }

        if (!target.isEntityAlive()) {
            return true;
        }

        if (!(opener instanceof EntityPlayerMP)) {
            Vivisection.LOGGER.warn(
                "Skipped chest cavity GUI open for {} because opener {} is not a server player",
                target.getName(),
                opener.getName()
            );
            return false;
        }

        ChestCavityUtil.openChestCavity(chestCavity);
        if (extractionMode) {
            ChestCavityExtractionInventory extractionInventory =
                new ChestCavityExtractionInventory(
                    chestCavity,
                    chestCavity.getExtractionDisplayName(),
                    BiologicalOutcomeContext.fromStack(openerStack)
                );
            if (!extractionInventory.hasExtractableOrgans()) {
                opener.sendStatusMessage(new TextComponentTranslation("message.vivisection.chest_opener.no_extractable_organs"), true);
                return false;
            }
            ((EntityPlayerMP) opener).displayGUIChest(extractionInventory);
            CCNetwork.CHANNEL.sendTo(
                new ChestCavityScreenContextMessage(
                    opener.openContainer.windowId,
                    ChestCavityExtractionInventory.SIZE,
                    true,
                    extractionInventory.getDisplayName().getUnformattedText(),
                    target.getDisplayName().getUnformattedText(),
                    chestCavity
                ),
                (EntityPlayerMP) opener
            );
            CCAdvancements.triggerAction((EntityPlayerMP) opener, CCAdvancements.ACTION_CAVITY_OPENED);
            return true;
        }

        chestCavity.getInventory().setDisplayName(chestCavity.getDisplayName());
        ((EntityPlayerMP) opener).displayGUIChest(chestCavity.getInventory());
        CCNetwork.CHANNEL.sendTo(
            new ChestCavityScreenContextMessage(
                opener.openContainer.windowId,
                chestCavity.getInventory().size(),
                false,
                chestCavity.getInventory().getDisplayName().getUnformattedText(),
                target.getDisplayName().getUnformattedText(),
                chestCavity
            ),
            (EntityPlayerMP) opener
        );
        CCAdvancements.triggerAction((EntityPlayerMP) opener, CCAdvancements.ACTION_CAVITY_OPENED);
        return true;
    }

    private void sendBlockedMessage(EntityPlayer opener, EntityLivingBase target) {
        if (ChestCavityUtil.isChestObstructed(target)) {
            opener.sendStatusMessage(new TextComponentTranslation("message.vivisection.chest_opener.obstructed"), true);
        } else {
            opener.sendStatusMessage(new TextComponentTranslation("message.vivisection.chest_opener.too_healthy"), true);
        }
    }

    private boolean canAttemptOpen(EntityPlayer opener, EntityLivingBase target) {
        return !opener.isSpectator() && target != null && target.isEntityAlive();
    }

    private float computeOpenDamage(ItemStack openerStack, EntityLivingBase target, boolean extractionMode) {
        float damage = CCConfig.INSTANCE.CHEST_OPENER_DAMAGE * CCConfig.INSTANCE.CHEST_OPENER_DAMAGE_MULTIPLIER;
        if (extractionMode) {
            damage *= CCConfig.INSTANCE.CHEST_OPENER_EXTRACTION_DAMAGE_FACTOR;
        }
        if (target.isPotionActive(CCStatusEffects.ANESTHETIZED)) {
            damage *= CCConfig.INSTANCE.CHEST_OPENER_ANESTHESIA_FACTOR;
        }
        int surgicalLevel = EnchantmentHelper.getEnchantmentLevel(CCEnchantments.SURGICAL, openerStack);
        if (CCConfig.INSTANCE.ENABLE_SURGICAL_RECOVERY_EFFECTS && surgicalLevel > 0) {
            damage *= Math.max(0.1F, 1.0F - (CCConfig.INSTANCE.SURGICAL_DAMAGE_REDUCTION_PER_LEVEL * surgicalLevel));
        }
        return Math.max(0.0F, damage);
    }

    public static ChestOpenerMode getMode(ItemStack stack) {
        if (stack.isEmpty()) {
            return ChestOpenerMode.SURGERY;
        }
        NBTTagCompound tag = stack.getTagCompound();
        if (tag == null || !tag.hasKey(MODE_TAG, 8)) {
            return ChestOpenerMode.SURGERY;
        }
        try {
            return ChestOpenerMode.valueOf(tag.getString(MODE_TAG));
        } catch (IllegalArgumentException exception) {
            return ChestOpenerMode.SURGERY;
        }
    }

    private static ChestOpenerMode toggleMode(ItemStack stack) {
        ChestOpenerMode nextMode = getMode(stack) == ChestOpenerMode.SURGERY
            ? ChestOpenerMode.EXTRACTION
            : ChestOpenerMode.SURGERY;
        NBTTagCompound tag = stack.getTagCompound();
        if (tag == null) {
            tag = new NBTTagCompound();
            stack.setTagCompound(tag);
        }
        tag.setString(MODE_TAG, nextMode.name());
        return nextMode;
    }

    private static ITextComponent formatMode(ChestOpenerMode mode) {
        return new TextComponentTranslation(
            mode == ChestOpenerMode.EXTRACTION
                ? "message.vivisection.chest_opener.mode.extraction"
                : "message.vivisection.chest_opener.mode.surgery"
        );
    }
}
