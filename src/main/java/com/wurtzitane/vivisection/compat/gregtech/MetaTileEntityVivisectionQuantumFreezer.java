package com.wurtzitane.vivisection.compat.gregtech;

import com.wurtzitane.vivisection.common.advancement.CCAdvancements;
import com.wurtzitane.vivisection.common.preservation.MedicalStorageRules;
import com.wurtzitane.vivisection.common.preservation.MedicalStorageTier;
import com.wurtzitane.vivisection.common.preservation.PreservationReconciler;
import gregtech.api.items.itemhandlers.GTItemStackHandler;
import gregtech.api.metatileentity.MetaTileEntity;
import gregtech.api.metatileentity.interfaces.IGregTechTileEntity;
import gregtech.api.util.GTTransferUtils;
import gregtech.common.metatileentities.storage.MetaTileEntityQuantumChest;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.items.IItemHandlerModifiable;

import java.util.ArrayList;
import java.util.List;

public final class MetaTileEntityVivisectionQuantumFreezer extends MetaTileEntityQuantumChest {

    private final int vivisectionTier;
    private final long capacity;

    public MetaTileEntityVivisectionQuantumFreezer(ResourceLocation metaTileEntityId, int tier, long maxStoredItems) {
        super(metaTileEntityId, tier, maxStoredItems);
        this.vivisectionTier = tier;
        this.capacity = maxStoredItems;
    }

    @Override
    public MetaTileEntity createMetaTileEntity(IGregTechTileEntity tileEntity) {
        return new MetaTileEntityVivisectionQuantumFreezer(metaTileEntityId, vivisectionTier, capacity);
    }

    @Override
    protected IItemHandlerModifiable createImportItemHandler() {
        return new GTItemStackHandler(this, 1) {

            @Override
            public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
                if (!isItemValid(slot, stack)) {
                    return stack;
                }
                return GTTransferUtils.insertItem(getCombinedInventory(), reconcileForStorage(stack.copy()), simulate);
            }

            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                ItemStack outStack = exportItems.getStackInSlot(0);
                return MedicalStorageRules.canStore(stack, MedicalStorageTier.GT_QUANTUM_FREEZER)
                    && (outStack.isEmpty() || areItemStackIdentical(stack, outStack));
            }
        };
    }

    @Override
    public void update() {
        super.update();
        if (getWorld() != null && !getWorld().isRemote && getWorld().getTotalWorldTime() % 200L == 0L) {
            reconcileStoredStacks();
        }
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound data) {
        reconcileStoredStacks();
        return super.writeToNBT(data);
    }

    @Override
    public void readFromNBT(NBTTagCompound data) {
        super.readFromNBT(data);
        reconcileStoredStacks();
    }

    @Override
    public void writeItemStackData(NBTTagCompound itemStack) {
        reconcileStoredStacks();
        super.writeItemStackData(itemStack);
    }

    @Override
    public void initFromItemStackData(NBTTagCompound itemStack) {
        super.initFromItemStackData(itemStack);
        reconcileStoredStacks();
    }

    @Override
    public void addInformation(ItemStack stack, World player, List<String> tooltip, boolean advanced) {
        super.addInformation(stack, player, tooltip, advanced);
        tooltip.add(I18n.format("tooltip.vivisection.gt_quantum_freezer.preservation"));
    }

    private ItemStack reconcileForStorage(ItemStack stack) {
        if (getWorld() == null || getWorld().isRemote || stack.isEmpty()) {
            return stack;
        }
        return PreservationReconciler.reconcile(stack, getWorld(), MedicalStorageTier.GT_QUANTUM_FREEZER);
    }

    private void reconcileStoredStacks() {
        if (getWorld() == null || getWorld().isRemote) {
            return;
        }
        this.virtualItemStack = reconcileForStorage(this.virtualItemStack.copy());
        PreservationReconciler.reconcileHandler(this.importItems, getWorld(), MedicalStorageTier.GT_QUANTUM_FREEZER);
        PreservationReconciler.reconcileHandler(this.exportItems, getWorld(), MedicalStorageTier.GT_QUANTUM_FREEZER);
    }

    @Override
    protected gregtech.api.gui.ModularUI createUI(net.minecraft.entity.player.EntityPlayer entityPlayer) {
        if (entityPlayer != null && !entityPlayer.world.isRemote) {
            CCAdvancements.onStorageAccess(entityPlayer, MedicalStorageTier.GT_QUANTUM_FREEZER, storedStacks());
        }
        return super.createUI(entityPlayer);
    }

    private List<ItemStack> storedStacks() {
        List<ItemStack> stacks = new ArrayList<ItemStack>();
        if (!this.virtualItemStack.isEmpty()) {
            stacks.add(this.virtualItemStack);
        }
        for (int i = 0; i < this.importItems.getSlots(); i++) {
            stacks.add(this.importItems.getStackInSlot(i));
        }
        for (int i = 0; i < this.exportItems.getSlots(); i++) {
            stacks.add(this.exportItems.getStackInSlot(i));
        }
        return stacks;
    }
}
