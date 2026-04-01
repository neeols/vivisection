package com.wurtzitane.vivisection.common.potion;

import com.wurtzitane.vivisection.common.chestcavity.ChestCavityEntityAccess;
import com.wurtzitane.vivisection.common.chestcavity.ChestCavityInstance;
import com.wurtzitane.vivisection.common.init.CCItems;
import com.wurtzitane.vivisection.common.util.CCOrganUtil;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;

public final class FurnacePowerStatusEffect extends CCStatusEffect {

    public FurnacePowerStatusEffect() {
        super(false, 0xC8FF00, true);
    }

    @Override
    public boolean isReady(int duration, int amplifier) {
        return true;
    }

    @Override
    public void performEffect(EntityLivingBase entityLivingBaseIn, int amplifier) {
        if (entityLivingBaseIn.world.isRemote || !(entityLivingBaseIn instanceof EntityPlayer) || !(CCItems.FURNACE_POWER instanceof ItemFood)) {
            return;
        }

        ChestCavityInstance chestCavity = ChestCavityEntityAccess.getOrCreate(entityLivingBaseIn);

        if (chestCavity.incrementFurnaceProgress() < 200) {
            return;
        }

        chestCavity.setFurnaceProgress(0);
        ItemStack stack = new ItemStack(CCItems.FURNACE_POWER);
        for (int i = 0; i <= amplifier; i++) {
            CCOrganUtil.addFoodFromItem((EntityPlayer) entityLivingBaseIn, (ItemFood) CCItems.FURNACE_POWER, stack);
        }
    }
}
