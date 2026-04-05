package com.wurtzitane.vivisection.common.inventory;

import com.wurtzitane.vivisection.common.corpse.TileEntityDissectingTable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentTranslation;

public final class DissectingTableOutputInventory implements IInventory {

    private final TileEntityDissectingTable table;
    private final boolean auxiliary;

    public DissectingTableOutputInventory(TileEntityDissectingTable table, boolean auxiliary) {
        this.table = table;
        this.auxiliary = auxiliary;
    }

    @Override
    public int getSizeInventory() {
        return auxiliary ? table.getAuxiliarySlotCapacity() : 36;
    }

    @Override
    public boolean isEmpty() {
        for (int i = 0; i < getSizeInventory(); i++) {
            if (!getStackInSlot(i).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public ItemStack getStackInSlot(int index) {
        return auxiliary ? table.getAuxiliaryOutput(index) : table.getCorpseOutput(index);
    }

    @Override
    public ItemStack decrStackSize(int index, int count) {
        return auxiliary ? table.claimAuxiliaryOutput(index) : table.claimCorpseOutput(index);
    }

    @Override
    public ItemStack removeStackFromSlot(int index) {
        return decrStackSize(index, getInventoryStackLimit());
    }

    @Override
    public void setInventorySlotContents(int index, ItemStack stack) {
    }

    @Override
    public int getInventoryStackLimit() {
        return 64;
    }

    @Override
    public void markDirty() {
        table.markDirty();
    }

    @Override
    public boolean isUsableByPlayer(EntityPlayer player) {
        return table.isUsableByPlayer(player);
    }

    @Override
    public void openInventory(EntityPlayer player) {
    }

    @Override
    public void closeInventory(EntityPlayer player) {
    }

    @Override
    public boolean isItemValidForSlot(int index, ItemStack stack) {
        return false;
    }

    @Override
    public int getField(int id) {
        return 0;
    }

    @Override
    public void setField(int id, int value) {
    }

    @Override
    public int getFieldCount() {
        return 0;
    }

    @Override
    public void clear() {
    }

    @Override
    public String getName() {
        return auxiliary
            ? "container.vivisection.dissecting_table.auxiliary"
            : "container.vivisection.dissecting_table.cavity";
    }

    @Override
    public boolean hasCustomName() {
        return false;
    }

    @Override
    public ITextComponent getDisplayName() {
        return new TextComponentTranslation(getName());
    }

}
