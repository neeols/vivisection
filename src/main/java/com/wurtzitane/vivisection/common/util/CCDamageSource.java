package com.wurtzitane.vivisection.common.util;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;

import javax.annotation.Nullable;

public class CCDamageSource extends DamageSource {

    public static final DamageSource HEARTBLEED = new CCDamageSource("ccHeartbleed").setDamageBypassesArmor();
    public static final DamageSource ORGAN_REJECTION = new CCDamageSource("ccOrganRejection").setDamageBypassesArmor();

    public CCDamageSource(String damageTypeIn) {
        super(damageTypeIn);
    }

    public static DamageSource chestOpener(@Nullable EntityPlayer opener, boolean shouldKnockback) {
        return shouldKnockback && opener != null ? DamageSource.causePlayerDamage(opener) : DamageSource.GENERIC;
    }
}
