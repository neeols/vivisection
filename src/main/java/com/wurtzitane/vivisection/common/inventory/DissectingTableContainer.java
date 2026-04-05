package com.wurtzitane.vivisection.common.inventory;

import com.wurtzitane.vivisection.common.corpse.CorpseItemUtil;
import com.wurtzitane.vivisection.common.corpse.TileEntityDissectingTable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

public final class DissectingTableContainer extends Container {

    private static final int INPUT_SLOT = 0;
    private static final int CORPSE_OUTPUT_START = 1;

    private final TileEntityDissectingTable table;
    private final DissectingTableOutputInventory corpseOutputs;
    private final DissectingTableOutputInventory auxiliaryOutputs;
    private final int auxiliaryOutputStart;
    private final int playerInventoryStart;
    private final int playerInventoryEnd;

    public DissectingTableContainer(InventoryPlayer playerInventory, TileEntityDissectingTable table) {
        this.table = table;
        this.corpseOutputs = new DissectingTableOutputInventory(table, false);
        this.auxiliaryOutputs = new DissectingTableOutputInventory(table, true);
        addSlotToContainer(new Slot(table, 0, 16, 18) {
            @Override
            public boolean isItemValid(ItemStack stack) {
                return CorpseItemUtil.isCorpse(stack);
            }

            @Override
            public int getSlotStackLimit() {
                return 1;
            }
        });

        for (int row = 0; row < 4; row++) {
            for (int column = 0; column < 9; column++) {
                final int slotIndex = row * 9 + column;
                addSlotToContainer(new Slot(corpseOutputs, slotIndex, 148 + column * 18, 20 + row * 18) {
                    @Override
                    public boolean isItemValid(ItemStack stack) {
                        return false;
                    }
                });
            }
        }

        this.auxiliaryOutputStart = inventorySlots.size();
        int auxiliaryRows = (int) Math.ceil(table.getAuxiliarySlotCapacity() / 9.0D);
        for (int row = 0; row < auxiliaryRows; row++) {
            for (int column = 0; column < 9; column++) {
                final int slotIndex = row * 9 + column;
                if (slotIndex >= table.getAuxiliarySlotCapacity()) {
                    break;
                }
                addSlotToContainer(new Slot(auxiliaryOutputs, slotIndex, 148 + column * 18, 98 + row * 18) {
                    @Override
                    public boolean isItemValid(ItemStack stack) {
                        return false;
                    }
                });
            }
        }

        this.playerInventoryStart = inventorySlots.size();
        int playerStartY = 160 + Math.max(0, auxiliaryRows - 2) * 18;
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlotToContainer(new Slot(playerInventory, column + row * 9 + 9, 8 + column * 18, playerStartY + row * 18));
            }
        }
        for (int column = 0; column < 9; column++) {
            addSlotToContainer(new Slot(playerInventory, column, 8 + column * 18, playerStartY + 58));
        }
        this.playerInventoryEnd = inventorySlots.size();
    }

    public TileEntityDissectingTable getTable() {
        return table;
    }

    @Override
    public boolean canInteractWith(EntityPlayer playerIn) {
        return table.isUsableByPlayer(playerIn);
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer playerIn, int index) {
        Slot slot = this.inventorySlots.get(index);
        if (slot == null || !slot.getHasStack()) {
            return ItemStack.EMPTY;
        }

        ItemStack stackInSlot = slot.getStack();
        ItemStack copied = stackInSlot.copy();
        if (index == INPUT_SLOT) {
            if (!mergeItemStack(stackInSlot, playerInventoryStart, playerInventoryEnd, false)) {
                return ItemStack.EMPTY;
            }
            slot.onSlotChange(stackInSlot, copied);
        } else if (index < playerInventoryStart) {
            ItemStack extracted = slot.decrStackSize(stackInSlot.getCount());
            if (extracted.isEmpty() || !mergeItemStack(extracted, playerInventoryStart, playerInventoryEnd, false)) {
                return ItemStack.EMPTY;
            }
            slot.onTake(playerIn, extracted);
            return copied;
        } else {
            if (!table.isItemValidForSlot(0, stackInSlot) || !mergeItemStack(stackInSlot, INPUT_SLOT, INPUT_SLOT + 1, false)) {
                return ItemStack.EMPTY;
            }
        }

        if (stackInSlot.isEmpty()) {
            slot.putStack(ItemStack.EMPTY);
        } else {
            slot.onSlotChanged();
        }
        return copied;
    }
}
