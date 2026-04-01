package com.wurtzitane.vivisection.mixin;

import com.wurtzitane.vivisection.common.chestcavity.ChestCavityEntityAccess;
import com.wurtzitane.vivisection.common.chestcavity.ChestCavityInstance;
import com.wurtzitane.vivisection.common.chestcavity.ChestCavityUtil;
import com.wurtzitane.vivisection.common.food.IFoodStatsAccess;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.FoodStats;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Mixin exists only because 1.12 has no Forge hook for the internal food timer
 * or the exhaustion value before FoodStats mutates it.
 */
@Mixin(FoodStats.class)
public abstract class FoodStatsMixin implements IFoodStatsAccess {

    @Shadow
    private int foodLevel;
    @Shadow
    private float foodSaturationLevel;
    @Shadow
    private int foodTimer;

    @Unique
    private EntityPlayer vivisection$owner;

    @Inject(method = "onUpdate", at = @At("HEAD"))
    private void vivisection$cacheOwnerAndApplyMetabolism(EntityPlayer player, CallbackInfo callbackInfo) {
        vivisection$owner = player;
        ChestCavityInstance chestCavity = ChestCavityEntityAccess.find(player).orElse(null);
        if (chestCavity != null) {
            foodTimer = ChestCavityUtil.applySpleenMetabolism(chestCavity, foodTimer);
        }
    }

    @ModifyVariable(method = "addExhaustion", at = @At("HEAD"), ordinal = 0, argsOnly = true)
    private float vivisection$applyEndurance(float exhaustion) {
        if (Float.isNaN(exhaustion) || vivisection$owner == null) {
            return exhaustion;
        }

        ChestCavityInstance chestCavity = ChestCavityEntityAccess.find(vivisection$owner).orElse(null);
        return chestCavity == null ? exhaustion : ChestCavityUtil.applyEnduranceToExhaustion(chestCavity, exhaustion);
    }

    @Override
    public EntityPlayer vivisection$getOwner() {
        return vivisection$owner;
    }

    @Override
    public void vivisection$setOwner(EntityPlayer owner) {
        vivisection$owner = owner;
    }

    @Override
    public int vivisection$getFoodLevel() {
        return foodLevel;
    }

    @Override
    public void vivisection$setFoodLevel(int foodLevel) {
        this.foodLevel = foodLevel;
    }

    @Override
    public float vivisection$getSaturationLevel() {
        return foodSaturationLevel;
    }

    @Override
    public void vivisection$setSaturationLevel(float saturationLevel) {
        this.foodSaturationLevel = saturationLevel;
    }
}
