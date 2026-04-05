package com.wurtzitane.vivisection.common.storage;

import com.wurtzitane.vivisection.common.preservation.MedicalStorageRules;
import com.wurtzitane.vivisection.common.preservation.MedicalStorageTier;
import com.wurtzitane.vivisection.common.preservation.PreservationReconciler;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ContainerChest;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntityLockableLoot;
import net.minecraft.util.NonNullList;

public abstract class TileEntityMedicalStorage extends TileEntityLockableLoot implements IMedicalStorageInventory {

    private final NonNullList<ItemStack> items;
    private final int slots;
    private final MedicalStorageTier tier;
    private final String translationKey;

    protected TileEntityMedicalStorage(int slots, MedicalStorageTier tier, String translationKey) {
        this.slots = sanitizeChestSlotCount(slots);
        this.tier = tier;
        this.translationKey = translationKey;
        this.items = NonNullList.withSize(this.slots, ItemStack.EMPTY);
    }

    @Override
    public String getName() {
        return this.hasCustomName() ? this.customName : this.translationKey;
    }

    @Override
    public int getSizeInventory() {
        return this.slots;
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack stack : this.items) {
            if (!stack.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public int getInventoryStackLimit() {
        return 64;
    }

    @Override
    public String getGuiID() {
        return "minecraft:chest";
    }

    @Override
    public Container createContainer(InventoryPlayer playerInventory, EntityPlayer playerIn) {
        this.fillWithLoot(playerIn);
        return new ContainerChest(playerInventory, this, playerIn);
    }

    @Override
    public boolean isItemValidForSlot(int index, ItemStack stack) {
        return MedicalStorageRules.canStore(stack, this.tier);
    }

    @Override
    public void markDirty() {
        if (this.world != null && !this.world.isRemote) {
            PreservationReconciler.reconcileInventory(this.items, this.world, this.tier);
        }
        super.markDirty();
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (this.world != null && !this.world.isRemote) {
            PreservationReconciler.reconcileInventory(this.items, this.world, this.tier);
            this.markDirty();
        }
    }

    @Override
    public void readFromNBT(NBTTagCompound compound) {
        super.readFromNBT(compound);
        if (!this.checkLootAndRead(compound)) {
            net.minecraft.inventory.ItemStackHelper.loadAllItems(compound, this.items);
        }
        if (compound.hasKey("CustomName", 8)) {
            this.customName = compound.getString("CustomName");
        }
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound compound) {
        if (this.world != null && !this.world.isRemote) {
            PreservationReconciler.reconcileInventory(this.items, this.world, this.tier);
        }
        super.writeToNBT(compound);
        if (!this.checkLootAndWrite(compound)) {
            net.minecraft.inventory.ItemStackHelper.saveAllItems(compound, this.items);
        }
        if (this.hasCustomName()) {
            compound.setString("CustomName", this.customName);
        }
        return compound;
    }

    @Override
    protected NonNullList<ItemStack> getItems() {
        return this.items;
    }

    @Override
    public MedicalStorageTier getMedicalStorageTier() {
        return this.tier;
    }

    private static int sanitizeChestSlotCount(int rawSlots) {
        int clamped = Math.max(9, rawSlots);
        int remainder = clamped % 9;
        return remainder == 0 ? clamped : clamped + (9 - remainder);
    }
}
