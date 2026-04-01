package com.wurtzitane.vivisection.common.item;

import com.wurtzitane.vivisection.common.chestcavity.ChestCavityInstance;
import com.wurtzitane.vivisection.common.config.CCConfig;
import com.wurtzitane.vivisection.common.event.OrganOnHitListener;
import com.wurtzitane.vivisection.common.init.CCCreativeTabs;
import com.wurtzitane.vivisection.common.init.CCFoodComponents;
import com.wurtzitane.vivisection.common.init.CCStatusEffects;
import com.wurtzitane.vivisection.common.util.CCOrganUtil;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityLlamaSpit;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;

import java.util.List;

public class VenomGlandItem extends CCFoodItem implements OrganOnHitListener {

    public VenomGlandItem() {
        super(CCFoodComponents.RAW_TOXIC_ORGAN_MEAT_FOOD_COMPONENT, 1);
        this.setCreativeTab(CCCreativeTabs.ORGANS);
    }

    @Override
    public float onHit(
        DamageSource source,
        EntityLivingBase attacker,
        EntityLivingBase target,
        ChestCavityInstance chestCavity,
        ItemStack organ,
        float damage
    ) {
        if (!attacker.getActiveItemStack().isEmpty()) {
            return damage;
        }
        if (source.isProjectile() && !(source.getImmediateSource() instanceof EntityLlamaSpit)) {
            return damage;
        }

        if (attacker.isPotionActive(CCStatusEffects.VENOM_COOLDOWN)) {
            PotionEffect cooldown = attacker.getActivePotionEffect(CCStatusEffects.VENOM_COOLDOWN);
            if (cooldown != null && cooldown.getDuration() != CCConfig.INSTANCE.VENOM_COOLDOWN) {
                return damage;
            }
        }

        List<PotionEffect> effects = CCOrganUtil.getStatusEffects(organ);
        if (effects.isEmpty()) {
            target.addPotionEffect(new PotionEffect(net.minecraft.init.MobEffects.POISON, 200, 0));
        } else {
            for (PotionEffect effect : effects) {
                target.addPotionEffect(new PotionEffect(effect));
            }
        }

        attacker.addPotionEffect(
            new PotionEffect(CCStatusEffects.VENOM_COOLDOWN, CCConfig.INSTANCE.VENOM_COOLDOWN, 0, false, false)
        );
        if (attacker instanceof EntityPlayer) {
            ((EntityPlayer) attacker).addExhaustion(0.1F);
        }
        return damage;
    }
}
