package com.wurtzitane.vivisection.common.corpse;

import com.wurtzitane.vivisection.common.config.CCConfig;
import com.wurtzitane.vivisection.common.inventory.DissectingTableContainer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ItemStackHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntityLockableLoot;
import net.minecraft.util.NonNullList;

import javax.annotation.Nullable;

public final class TileEntityDissectingTable extends TileEntityLockableLoot {

    private final NonNullList<ItemStack> items = NonNullList.withSize(1, ItemStack.EMPTY);

    @Override
    public String getName() {
        return this.hasCustomName() ? this.customName : "container.vivisection.dissecting_table";
    }

    @Override
    public boolean hasCustomName() {
        return this.customName != null && !this.customName.isEmpty();
    }

    @Override
    public int getSizeInventory() {
        return 1;
    }

    @Override
    public boolean isEmpty() {
        return this.items.get(0).isEmpty();
    }

    @Override
    public boolean isItemValidForSlot(int index, ItemStack stack) {
        return index == 0 && CCConfig.INSTANCE.ENABLE_CORPSE_PROCESSING && CorpseItemUtil.isCorpse(stack);
    }

    @Override
    public int getInventoryStackLimit() {
        return 1;
    }

    @Override
    public String getGuiID() {
        return "vivisection:dissecting_table";
    }

    @Override
    public Container createContainer(InventoryPlayer playerInventory, EntityPlayer playerIn) {
        return new DissectingTableContainer(playerInventory, this);
    }

    @Override
    public void readFromNBT(NBTTagCompound compound) {
        super.readFromNBT(compound);
        if (!this.checkLootAndRead(compound)) {
            ItemStackHelper.loadAllItems(compound, this.items);
        }
        if (compound.hasKey("CustomName", 8)) {
            this.customName = compound.getString("CustomName");
        }
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound compound) {
        super.writeToNBT(compound);
        if (!this.checkLootAndWrite(compound)) {
            ItemStackHelper.saveAllItems(compound, this.items);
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

    public ItemStack getCorpseStack() {
        return this.items.get(0);
    }

    public CorpseSnapshot getCorpseSnapshot() {
        return CorpseItemUtil.getSnapshot(getCorpseStack());
    }

    @Nullable
    public CorpseProcessingPlan getProcessingPlan() {
        CorpseSnapshot snapshot = getCorpseSnapshot();
        return snapshot == null ? null : CorpseProcessingService.buildPlan(snapshot, CorpseProcessorKind.TABLE);
    }

    public int getAuxiliarySlotCapacity() {
        return Math.max(9, CCConfig.INSTANCE.CORPSE_AUXILIARY_OUTPUT_SLOTS);
    }

    public ItemStack getCorpseOutput(int slot) {
        CorpseProcessingPlan plan = getProcessingPlan();
        ItemStack corpseStack = getCorpseStack();
        if (plan == null || slot < 0 || slot >= plan.getChestCavityOutputs().size() || corpseStack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        if (CorpseItemUtil.isClaimedCavitySlot(corpseStack, slot)) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = plan.getChestCavityOutputs().get(slot);
        return stack.isEmpty() ? ItemStack.EMPTY : stack.copy();
    }

    public ItemStack getAuxiliaryOutput(int slot) {
        CorpseProcessingPlan plan = getProcessingPlan();
        ItemStack corpseStack = getCorpseStack();
        if (plan == null || slot < 0 || corpseStack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        if (slot >= plan.getAuxiliaryOutputs().size() || slot >= getAuxiliarySlotCapacity()) {
            return ItemStack.EMPTY;
        }
        if (CorpseItemUtil.isClaimedAuxiliarySlot(corpseStack, slot)) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = plan.getAuxiliaryOutputs().get(slot);
        return stack.isEmpty() ? ItemStack.EMPTY : stack.copy();
    }

    public ItemStack claimCorpseOutput(int slot) {
        ItemStack corpseStack = getCorpseStack();
        ItemStack output = getCorpseOutput(slot);
        if (corpseStack.isEmpty() || output.isEmpty()) {
            return ItemStack.EMPTY;
        }
        if (!CorpseItemUtil.claimCavitySlot(corpseStack, slot)) {
            return ItemStack.EMPTY;
        }
        finalizeClaims();
        return output.copy();
    }

    public ItemStack claimAuxiliaryOutput(int slot) {
        ItemStack corpseStack = getCorpseStack();
        ItemStack output = getAuxiliaryOutput(slot);
        if (corpseStack.isEmpty() || output.isEmpty()) {
            return ItemStack.EMPTY;
        }
        if (!CorpseItemUtil.claimAuxiliarySlot(corpseStack, slot)) {
            return ItemStack.EMPTY;
        }
        finalizeClaims();
        return output.copy();
    }

    private void finalizeClaims() {
        if (CorpseItemUtil.isFullyClaimed(getCorpseStack())) {
            this.items.set(0, ItemStack.EMPTY);
        }
        markDirty();
    }
}
