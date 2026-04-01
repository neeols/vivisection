package com.wurtzitane.vivisection.common.inventory;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

public final class ChestCavityExtractionContainer extends Container {

    private static final int EXTRACTION_SLOT_COUNT = ChestCavityExtractionInventory.SIZE;

    private final ChestCavityExtractionInventory extractionInventory;

    public ChestCavityExtractionContainer(InventoryPlayer playerInventory, ChestCavityExtractionInventory extractionInventory) {
        this.extractionInventory = extractionInventory;
        this.extractionInventory.openInventory(playerInventory.player);

        for (int column = 0; column < EXTRACTION_SLOT_COUNT; ++column) {
            this.addSlotToContainer(new ExtractionSlot(extractionInventory, column, 8 + column * 18, 18));
        }

        for (int row = 0; row < 3; ++row) {
            for (int column = 0; column < 9; ++column) {
                this.addSlotToContainer(new Slot(
                    playerInventory,
                    column + row * 9 + 9,
                    8 + column * 18,
                    50 + row * 18
                ));
            }
        }

        for (int column = 0; column < 9; ++column) {
            this.addSlotToContainer(new Slot(
                playerInventory,
                column,
                8 + column * 18,
                108
            ));
        }
    }

    @Override
    public boolean canInteractWith(EntityPlayer playerIn) {
        return true;
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer playerIn, int index) {
        Slot slot = this.inventorySlots.get(index);
        if (slot == null || !slot.getHasStack()) {
            return ItemStack.EMPTY;
        }

        ItemStack original = slot.getStack();
        ItemStack copied = original.copy();
        if (index < EXTRACTION_SLOT_COUNT) {
            if (!this.mergeItemStack(original, EXTRACTION_SLOT_COUNT, this.inventorySlots.size(), true)) {
                return ItemStack.EMPTY;
            }
            slot.onTake(playerIn, copied);
            return copied;
        }
        return ItemStack.EMPTY;
    }

    @Override
    public void onContainerClosed(EntityPlayer playerIn) {
        super.onContainerClosed(playerIn);
        this.extractionInventory.closeInventory(playerIn);
        this.extractionInventory.getInstance().refreshOrganScores();
    }

    private static final class ExtractionSlot extends Slot {

        private ExtractionSlot(ChestCavityExtractionInventory inventory, int index, int xPosition, int yPosition) {
            super(inventory, index, xPosition, yPosition);
        }

        @Override
        public boolean isItemValid(ItemStack stack) {
            return false;
        }

        @Override
        public ItemStack onTake(EntityPlayer thePlayer, ItemStack stack) {
            ItemStack taken = super.onTake(thePlayer, stack);
            if (!thePlayer.world.isRemote) {
                thePlayer.closeScreen();
            }
            return taken;
        }
    }
}
