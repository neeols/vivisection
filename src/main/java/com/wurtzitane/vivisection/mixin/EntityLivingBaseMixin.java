package com.wurtzitane.vivisection.mixin;

import com.wurtzitane.vivisection.common.chestcavity.ChestCavityEntityAccess;
import com.wurtzitane.vivisection.common.chestcavity.ChestCavityInstance;
import com.wurtzitane.vivisection.common.chestcavity.ChestCavityInstanceFactory;
import com.wurtzitane.vivisection.common.chestcavity.ChestCavityUtil;
import com.wurtzitane.vivisection.common.chestcavity.IChestCavityEntity;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Mixin exists only to attach chest cavity state directly to every living entity
 * and patch the missing 1.12 air hooks that Forge does not expose as events.
 */
@Mixin(EntityLivingBase.class)
public abstract class EntityLivingBaseMixin extends Entity implements IChestCavityEntity {

    @Unique
    private ChestCavityInstance vivisection$chestCavityInstance;
    @Unique
    private int vivisection$airBeforeUpdate;

    protected EntityLivingBaseMixin(World worldIn) {
        super(worldIn);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void vivisection$initChestCavity(World worldIn, CallbackInfo callbackInfo) {
        ChestCavityEntityAccess.attach(
            (EntityLivingBase) (Object) this,
            ChestCavityInstanceFactory.create((EntityLivingBase) (Object) this)
        );
    }

    // Host-player saves and reloaded mobs come back through real entity NBT, so
    // keep the attached runtime instance in sync here instead of relying only on
    // later player file callbacks.
    @Inject(method = "writeEntityToNBT", at = @At("TAIL"))
    private void vivisection$writeChestCavityToNbt(NBTTagCompound compound, CallbackInfo callbackInfo) {
        ChestCavityInstance chestCavityInstance =
            ChestCavityEntityAccess.find((EntityLivingBase) (Object) this).orElse(null);
        if (chestCavityInstance != null) {
            chestCavityInstance.writeToNBT(compound);
        }
    }

    @Inject(method = "readEntityFromNBT", at = @At("TAIL"))
    private void vivisection$readChestCavityFromNbt(NBTTagCompound compound, CallbackInfo callbackInfo) {
        EntityLivingBase self = (EntityLivingBase) (Object) this;
        ChestCavityInstance chestCavityInstance =
            ChestCavityEntityAccess.find(self).orElse(null);
        if (chestCavityInstance != null) {
            if (!ChestCavityEntityAccess.loadPersistedData(self, chestCavityInstance)) {
                chestCavityInstance.readFromNBT(compound);
            }
        }
    }

    @Inject(method = "onEntityUpdate", at = @At("HEAD"))
    private void vivisection$captureAirBeforeUpdate(CallbackInfo callbackInfo) {
        vivisection$airBeforeUpdate = this.getAir();
    }

    @Inject(method = "onEntityUpdate", at = @At("TAIL"))
    private void vivisection$applyBreathOnLand(CallbackInfo callbackInfo) {
        EntityLivingBase self = (EntityLivingBase) (Object) this;
        if (!self.isEntityAlive() || self.isInsideOfMaterial(Material.WATER)) {
            return;
        }

        ChestCavityInstance chestCavityInstance = ChestCavityEntityAccess.find(self).orElse(null);
        if (chestCavityInstance == null) {
            return;
        }

        int airGain = self.getAir() - vivisection$airBeforeUpdate;
        self.setAir(ChestCavityUtil.applyBreathOnLand(chestCavityInstance, vivisection$airBeforeUpdate, airGain));
    }

    @Inject(method = "decreaseAirSupply", at = @At("RETURN"), cancellable = true)
    private void vivisection$applyBreathInWater(int air, CallbackInfoReturnable<Integer> callbackInfo) {
        ChestCavityInstance chestCavityInstance =
            ChestCavityEntityAccess.find((EntityLivingBase) (Object) this).orElse(null);
        if (chestCavityInstance == null) {
            return;
        }
        callbackInfo.setReturnValue(
            Integer.valueOf(ChestCavityUtil.applyBreathInWater(chestCavityInstance, air, callbackInfo.getReturnValue()))
        );
    }

    @ModifyVariable(method = "addPotionEffect", at = @At("HEAD"), ordinal = 0, argsOnly = true)
    private PotionEffect vivisection$rewritePotionEffect(PotionEffect effect) {
        ChestCavityInstance chestCavityInstance =
            ChestCavityEntityAccess.find((EntityLivingBase) (Object) this).orElse(null);
        return chestCavityInstance == null ? effect : ChestCavityUtil.onAddStatusEffect(chestCavityInstance, effect);
    }

    @Override
    public ChestCavityInstance getChestCavityInstance() {
        return vivisection$chestCavityInstance;
    }

    @Override
    public void setChestCavityInstance(ChestCavityInstance chestCavityInstance) {
        vivisection$chestCavityInstance = chestCavityInstance;
    }
}
