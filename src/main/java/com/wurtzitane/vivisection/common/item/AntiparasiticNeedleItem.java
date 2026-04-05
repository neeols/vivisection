package com.wurtzitane.vivisection.common.item;

import com.wurtzitane.vivisection.common.advancement.CCAdvancements;
import com.wurtzitane.vivisection.common.chestcavity.ChestCavityEntityAccess;
import com.wurtzitane.vivisection.common.chestcavity.ChestCavityInstance;
import com.wurtzitane.vivisection.common.parasite.ParasiteUtil;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.world.World;

public final class AntiparasiticNeedleItem extends CCBaseItem {

    public AntiparasiticNeedleItem() {
        super(16);
    }

    @Override
    public boolean itemInteractionForEntity(ItemStack stack, EntityPlayer playerIn, EntityLivingBase target, EnumHand hand) {
        if (playerIn.world.isRemote || target == null || !target.isEntityAlive()) {
            return true;
        }
        if (treat(target)) {
            CCAdvancements.triggerAction(playerIn, CCAdvancements.ACTION_PARASITE_CURED);
            consume(stack, playerIn);
        }
        return true;
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World worldIn, EntityPlayer playerIn, EnumHand handIn) {
        ItemStack stack = playerIn.getHeldItem(handIn);
        if (!worldIn.isRemote && treat(playerIn)) {
            CCAdvancements.triggerAction(playerIn, CCAdvancements.ACTION_PARASITE_CURED);
            consume(stack, playerIn);
        }
        return new ActionResult<ItemStack>(EnumActionResult.SUCCESS, stack);
    }

    private static boolean treat(EntityLivingBase target) {
        ChestCavityInstance chestCavity = ChestCavityEntityAccess.getOrCreate(target);
        int cleared = ParasiteUtil.treatWithNeedle(chestCavity);
        if (cleared > 0) {
            target.addPotionEffect(new PotionEffect(MobEffects.WEAKNESS, 20 * 8, 0, false, true));
            target.addPotionEffect(new PotionEffect(MobEffects.NAUSEA, 20 * 4, 0, false, true));
            chestCavity.refreshOrganScores();
            return true;
        }
        return false;
    }

    private static void consume(ItemStack stack, EntityPlayer player) {
        if (!player.capabilities.isCreativeMode) {
            stack.shrink(1);
        }
    }
}
