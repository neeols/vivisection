package com.wurtzitane.vivisection.common.inventory;

import com.wurtzitane.vivisection.common.chestcavity.ChestCavityInstance;
import com.wurtzitane.vivisection.common.data.ChestCavityType;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

public final class ChestCavityContainer extends Container {

    private final ChestCavityInstance instance;
    private final ChestCavityType chestCavityType;
    private final ChestCavityInventory chestInventory;
    private final int chestSlotCount;
    private final boolean enforceUsability;

    private ChestCavityContainer(
        InventoryPlayer playerInventory,
        ChestCavityInstance instance,
        ChestCavityType chestCavityType,
        ChestCavityInventory chestInventory,
        String title,
        boolean enforceUsability
    ) {
        this.instance = instance;
        this.chestCavityType = chestCavityType;
        this.chestInventory = chestInventory;
        this.chestInventory.setDisplayName(title);
        this.chestSlotCount = this.chestInventory.getSizeInventory();
        this.enforceUsability = enforceUsability;
        if (enforceUsability) {
            this.chestInventory.openInventory(playerInventory.player);
        }

        int rows = this.chestSlotCount / 9;
        int playerInventoryOffset = (rows - 4) * 18;

        for (int row = 0; row < rows; ++row) {
            for (int column = 0; column < 9; ++column) {
                int slotIndex = column + row * 9;
                this.addSlotToContainer(new ChestCavitySlot(
                    this.chestInventory,
                    slotIndex,
                    8 + column * 18,
                    18 + row * 18,
                    this.chestCavityType
                ));
            }
        }

        for (int row = 0; row < 3; ++row) {
            for (int column = 0; column < 9; ++column) {
                this.addSlotToContainer(new Slot(
                    playerInventory,
                    column + row * 9 + 9,
                    8 + column * 18,
                    103 + row * 18 + playerInventoryOffset
                ));
            }
        }

        for (int column = 0; column < 9; ++column) {
        this.addSlotToContainer(new Slot(
                playerInventory,
                column,
                8 + column * 18,
                161 + playerInventoryOffset
            ));
        }
    }

    public static ChestCavityContainer createServer(
        InventoryPlayer playerInventory,
        ChestCavityInstance instance,
        String title
    ) {
        return new ChestCavityContainer(
            playerInventory,
            instance,
            instance.getChestCavityType(),
            instance.getInventory(),
            title,
            true
        );
    }

    public static ChestCavityContainer createClient(
        InventoryPlayer playerInventory,
        ChestCavityInstance instance,
        String title
    ) {
        ChestCavityInventory inventory = new ChestCavityInventory();
        if (instance != null) {
            inventory.copyFrom(instance.getInventory());
        }
        return new ChestCavityContainer(
            playerInventory,
            instance,
            instance == null ? null : instance.getChestCavityType(),
            inventory,
            title,
            false
        );
    }

    public ChestCavityInventory getChestInventory() {
        return chestInventory;
    }

    public ChestCavityInstance getInstance() {
        return instance;
    }

    @Override
    public boolean canInteractWith(EntityPlayer playerIn) {
        return true;
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer playerIn, int index) {
        ItemStack copiedStack = ItemStack.EMPTY;
        Slot slot = this.inventorySlots.get(index);

        if (slot != null && slot.getHasStack()) {
            ItemStack originalStack = slot.getStack();
            copiedStack = originalStack.copy();

            if (index < this.chestSlotCount) {
                if (!this.mergeItemStack(originalStack, this.chestSlotCount, this.inventorySlots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.mergeItemStack(originalStack, 0, this.chestSlotCount, false)) {
                return ItemStack.EMPTY;
            }

            if (originalStack.isEmpty()) {
                slot.putStack(ItemStack.EMPTY);
            } else {
                slot.onSlotChanged();
            }
        }

        return copiedStack;
    }

    @Override
    public boolean canMergeSlot(ItemStack stack, Slot slotIn) {
        if (slotIn instanceof ChestCavitySlot && !slotIn.isItemValid(stack)) {
            return false;
        }
        return super.canMergeSlot(stack, slotIn);
    }

    @Override
    public void onContainerClosed(EntityPlayer playerIn) {
        super.onContainerClosed(playerIn);
        if (instance != null) {
            instance.refreshOrganScores();
        }
        if (enforceUsability) {
            this.chestInventory.closeInventory(playerIn);
        }
    }

    private static final class ChestCavitySlot extends Slot {

        private final ChestCavityType chestCavityType;

        private ChestCavitySlot(
            ChestCavityInventory inventory,
            int index,
            int xPosition,
            int yPosition,
            ChestCavityType chestCavityType
        ) {
            super(inventory, index, xPosition, yPosition);
            this.chestCavityType = chestCavityType;
        }

        @Override
        public boolean isItemValid(ItemStack stack) {
            return chestCavityType == null || !chestCavityType.isSlotForbidden(this.getSlotIndex());
        }
    }
}
