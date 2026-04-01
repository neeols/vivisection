package com.wurtzitane.vivisection.common.item;

import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.world.World;

public abstract class MedicalDrinkItem extends CCBaseItem {

    protected MedicalDrinkItem(int maxStackSize) {
        super(maxStackSize);
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World worldIn, EntityPlayer playerIn, EnumHand handIn) {
        playerIn.setActiveHand(handIn);
        return new ActionResult<ItemStack>(EnumActionResult.SUCCESS, playerIn.getHeldItem(handIn));
    }

    @Override
    public EnumAction getItemUseAction(ItemStack stack) {
        return EnumAction.DRINK;
    }

    @Override
    public int getMaxItemUseDuration(ItemStack stack) {
        return 32;
    }

    @Override
    public ItemStack onItemUseFinish(ItemStack stack, World worldIn, EntityLivingBase entityLiving) {
        if (!worldIn.isRemote) {
            applyEffect(entityLiving, stack);
        }

        if (entityLiving instanceof EntityPlayerMP) {
            CriteriaTriggers.CONSUME_ITEM.trigger((EntityPlayerMP) entityLiving, stack);
        }
        if (entityLiving instanceof EntityPlayer) {
            ((EntityPlayer) entityLiving).addStat(StatList.getObjectUseStats(this));
        }

        if (entityLiving instanceof EntityPlayer && ((EntityPlayer) entityLiving).capabilities.isCreativeMode) {
            return stack;
        }

        stack.shrink(1);
        ItemStack bottle = new ItemStack(Items.GLASS_BOTTLE);
        if (stack.isEmpty()) {
            return bottle;
        }
        if (entityLiving instanceof EntityPlayer && !((EntityPlayer) entityLiving).inventory.addItemStackToInventory(bottle)) {
            ((EntityPlayer) entityLiving).dropItem(bottle, false);
        }
        return stack;
    }

    protected abstract void applyEffect(EntityLivingBase entityLiving, ItemStack stack);
}
