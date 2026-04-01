package com.wurtzitane.vivisection.common.potion;

import com.wurtzitane.vivisection.common.config.CCConfig;
import com.wurtzitane.vivisection.common.init.CCItems;
import com.wurtzitane.vivisection.common.util.CCOrganUtil;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;

public final class RuminatingStatusEffect extends CCStatusEffect {

    public RuminatingStatusEffect() {
        super(false, 0xC8FF00, true);
    }

    @Override
    public boolean isReady(int duration, int amplifier) {
        return duration % CCConfig.INSTANCE.RUMINATION_TIME == 1;
    }

    @Override
    public void performEffect(EntityLivingBase entityLivingBaseIn, int amplifier) {
        if (entityLivingBaseIn.world.isRemote || !(entityLivingBaseIn instanceof EntityPlayer) || !(CCItems.CUD instanceof ItemFood)) {
            return;
        }

        CCOrganUtil.addFoodFromItem((EntityPlayer) entityLivingBaseIn, (ItemFood) CCItems.CUD, new ItemStack(CCItems.CUD));
    }
}
