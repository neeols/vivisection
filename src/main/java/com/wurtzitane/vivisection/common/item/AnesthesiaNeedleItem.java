package com.wurtzitane.vivisection.common.item;

import com.wurtzitane.vivisection.common.advancement.CCAdvancements;
import com.wurtzitane.vivisection.common.init.CCStatusEffects;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.world.World;

public final class AnesthesiaNeedleItem extends CCBaseItem {

    public AnesthesiaNeedleItem() {
        super(16);
    }

    @Override
    public boolean itemInteractionForEntity(ItemStack stack, EntityPlayer playerIn, EntityLivingBase target, EnumHand hand) {
        if (playerIn.world.isRemote || target == null || !target.isEntityAlive()) {
            return true;
        }
        applyAnesthesia(target);
        CCAdvancements.triggerAction(playerIn, CCAdvancements.ACTION_TREATMENT_ANESTHESIA);
        consumeNeedle(stack, playerIn);
        return true;
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World worldIn, EntityPlayer playerIn, EnumHand handIn) {
        ItemStack stack = playerIn.getHeldItem(handIn);
        if (!worldIn.isRemote) {
            applyAnesthesia(playerIn);
            CCAdvancements.triggerAction(playerIn, CCAdvancements.ACTION_TREATMENT_ANESTHESIA);
            consumeNeedle(stack, playerIn);
        }
        return new ActionResult<ItemStack>(EnumActionResult.SUCCESS, stack);
    }

    private static void applyAnesthesia(EntityLivingBase target) {
        target.addPotionEffect(new PotionEffect(CCStatusEffects.ANESTHETIZED, 20 * 45, 0, false, true));
    }

    private static void consumeNeedle(ItemStack stack, EntityPlayer player) {
        if (!player.capabilities.isCreativeMode) {
            stack.shrink(1);
        }
    }
}
