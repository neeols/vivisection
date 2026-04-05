package com.wurtzitane.vivisection.compat.gregtech;

import com.wurtzitane.vivisection.common.advancement.CCAdvancements;
import com.wurtzitane.vivisection.common.preservation.MedicalStorageRules;
import com.wurtzitane.vivisection.common.preservation.MedicalStorageTier;
import com.wurtzitane.vivisection.common.preservation.PreservationReconciler;
import gregtech.api.items.itemhandlers.GTItemStackHandler;
import gregtech.api.metatileentity.MetaTileEntity;
import gregtech.api.metatileentity.interfaces.IGregTechTileEntity;
import gregtech.api.unification.material.Material;
import gregtech.common.metatileentities.storage.MetaTileEntityCrate;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

public final class MetaTileEntityVivisectionSuperFreezer extends MetaTileEntityCrate {

    private final Material material;
    private final int gridSize;
    private final int slotLimit;

    public MetaTileEntityVivisectionSuperFreezer(
        ResourceLocation metaTileEntityId,
        Material material,
        int gridSize,
        int slotLimit
    ) {
        super(metaTileEntityId, material, Math.max(1, gridSize) * Math.max(1, gridSize), Math.max(1, gridSize));
        this.material = material;
        this.gridSize = Math.max(1, gridSize);
        this.slotLimit = Math.max(1, slotLimit);
    }

    @Override
    public MetaTileEntity createMetaTileEntity(IGregTechTileEntity tileEntity) {
        return new MetaTileEntityVivisectionSuperFreezer(metaTileEntityId, material, gridSize, slotLimit);
    }

    @Override
    protected void initializeInventory() {
        super.initializeInventory();
        this.inventory = new GTItemStackHandler(this, gridSize * gridSize) {

            @Override
            public int getSlotLimit(int slot) {
                return slotLimit;
            }

            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return MedicalStorageRules.canStore(stack, MedicalStorageTier.GT_SUPER_FREEZER);
            }

            @Override
            public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
                if (!isItemValid(slot, stack)) {
                    return stack;
                }
                return super.insertItem(slot, reconcileForStorage(stack), simulate);
            }
        };
        this.itemInventory = this.inventory;
    }

    @Override
    public void update() {
        super.update();
        if (getWorld() != null && !getWorld().isRemote && getWorld().getTotalWorldTime() % 200L == 0L) {
            reconcileInventoryState();
        }
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound data) {
        reconcileInventoryState();
        return super.writeToNBT(data);
    }

    @Override
    public void readFromNBT(NBTTagCompound data) {
        super.readFromNBT(data);
        reconcileInventoryState();
    }

    @Override
    public void writeItemStackData(NBTTagCompound data) {
        reconcileInventoryState();
        super.writeItemStackData(data);
        data.setTag("Inventory", this.inventory.serializeNBT());
    }

    @Override
    public void initFromItemStackData(NBTTagCompound data) {
        super.initFromItemStackData(data);
        if (data.hasKey("Inventory", 10)) {
            this.inventory.deserializeNBT(data.getCompoundTag("Inventory"));
        }
    }

    @Override
    public void addInformation(ItemStack stack, World player, List<String> tooltip, boolean advanced) {
        super.addInformation(stack, player, tooltip, advanced);
        tooltip.add(I18n.format("tooltip.vivisection.gt_super_freezer.slot_limit", Integer.valueOf(slotLimit)));
        tooltip.add(I18n.format("tooltip.vivisection.gt_super_freezer.preservation"));
    }

    private ItemStack reconcileForStorage(ItemStack stack) {
        if (getWorld() == null || getWorld().isRemote || stack.isEmpty()) {
            return stack;
        }
        return PreservationReconciler.reconcile(stack.copy(), getWorld(), MedicalStorageTier.GT_SUPER_FREEZER);
    }

    private void reconcileInventoryState() {
        if (getWorld() == null || getWorld().isRemote) {
            return;
        }
        PreservationReconciler.reconcileHandler(this.inventory, getWorld(), MedicalStorageTier.GT_SUPER_FREEZER);
    }

    @Override
    protected gregtech.api.gui.ModularUI createUI(net.minecraft.entity.player.EntityPlayer entityPlayer) {
        if (entityPlayer != null && !entityPlayer.world.isRemote) {
            CCAdvancements.onStorageAccess(entityPlayer, MedicalStorageTier.GT_SUPER_FREEZER, inventoryContents());
        }
        return super.createUI(entityPlayer);
    }

    private List<ItemStack> inventoryContents() {
        List<ItemStack> stacks = new ArrayList<ItemStack>(this.inventory.getSlots());
        for (int i = 0; i < this.inventory.getSlots(); i++) {
            stacks.add(this.inventory.getStackInSlot(i));
        }
        return stacks;
    }

}
