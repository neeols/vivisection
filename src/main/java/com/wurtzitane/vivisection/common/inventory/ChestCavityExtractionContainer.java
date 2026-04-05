package com.wurtzitane.vivisection.common.inventory;

import com.wurtzitane.vivisection.common.advancement.CCAdvancements;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.ClickType;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextComponentTranslation;

public final class ChestCavityExtractionContainer extends Container {

    private static final int EXTRACTION_SLOT_COUNT = ChestCavityExtractionInventory.SIZE;

    private final EntityPlayer player;
    private final ChestCavityExtractionInventory extractionInventory;
    private final CCAdvancements.CavityInventorySnapshot openingSnapshot;
    private long lastLockedFeedbackTick = Long.MIN_VALUE;

    public ChestCavityExtractionContainer(InventoryPlayer playerInventory, ChestCavityExtractionInventory extractionInventory) {
        this.player = playerInventory.player;
        this.extractionInventory = extractionInventory;
        this.extractionInventory.openInventory(playerInventory.player);
        this.openingSnapshot = CCAdvancements.capture(extractionInventory.getInstance().getInventory());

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
        if (this.extractionInventory.isLocked()) {
            sendLockedFeedback(playerIn);
            return ItemStack.EMPTY;
        }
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
        CCAdvancements.awardCavityMutation(this.player, this.openingSnapshot, this.extractionInventory.getInstance().getInventory());
        this.extractionInventory.getInstance().refreshOrganScores();
    }

    @Override
    public ItemStack slotClick(int slotId, int dragType, ClickType clickTypeIn, EntityPlayer player) {
        if (this.extractionInventory.isLocked()
            && slotId >= 0
            && slotId < EXTRACTION_SLOT_COUNT) {
            sendLockedFeedback(player);
            return ItemStack.EMPTY;
        }
        return super.slotClick(slotId, dragType, clickTypeIn, player);
    }

    @Override
    public boolean canDragIntoSlot(Slot slotIn) {
        return !(slotIn instanceof ExtractionSlot) || !this.extractionInventory.isLocked();
    }

    public ChestCavityExtractionInventory getExtractionInventory() {
        return extractionInventory;
    }

    private void sendLockedFeedback(EntityPlayer player) {
        long currentTick = player.world.getTotalWorldTime();
        if (currentTick == lastLockedFeedbackTick) {
            return;
        }
        lastLockedFeedbackTick = currentTick;
        if (!player.world.isRemote) {
            player.sendStatusMessage(
                new TextComponentTranslation("message.vivisection.chest_cavity.locked_mutation_blocked"),
                true
            );
        }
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
        public boolean canTakeStack(EntityPlayer playerIn) {
            return !((ChestCavityExtractionInventory) this.inventory).isLocked() && super.canTakeStack(playerIn);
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
