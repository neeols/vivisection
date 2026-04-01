package com.wurtzitane.vivisection.common.potion;

import com.wurtzitane.vivisection.common.config.CCConfig;
import com.wurtzitane.vivisection.common.util.CCDamageSource;
import net.minecraft.entity.EntityLivingBase;

public final class OrganRejectionStatusEffect extends CCStatusEffect {

    public OrganRejectionStatusEffect() {
        super(false, 0xC8FF00);
    }

    @Override
    public boolean isReady(int duration, int amplifier) {
        return duration <= 1;
    }

    @Override
    public void performEffect(EntityLivingBase entityLivingBaseIn, int amplifier) {
        if (!entityLivingBaseIn.world.isRemote) {
            entityLivingBaseIn.attackEntityFrom(CCDamageSource.ORGAN_REJECTION, CCConfig.INSTANCE.ORGAN_REJECTION_DAMAGE);
        }
    }
}
