package com.wurtzitane.vivisection.common.inventory;

import com.wurtzitane.vivisection.common.advancement.CCAdvancements;
import com.wurtzitane.vivisection.common.chestcavity.ChestCavityEntityAccess;
import com.wurtzitane.vivisection.common.chestcavity.ChestCavityInstance;
import com.wurtzitane.vivisection.common.chestcavity.ChestCavityResolution;
import com.wurtzitane.vivisection.common.chestcavity.ChestCavityUtil;
import com.wurtzitane.vivisection.common.init.CCItems;
import com.wurtzitane.vivisection.common.item.ChestCavityIdentifierVariant;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.ClickType;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextComponentTranslation;

import javax.annotation.Nullable;
import java.util.UUID;

public final class ChestCavityRenameContainer extends Container {

    public static final int DISPLAY_SLOT_COUNT = 3;
    private static final int GUI_WIDTH = 232;
    private static final int PLAYER_INVENTORY_START_X = (GUI_WIDTH - (9 * 18)) / 2;
    private static final int PLAYER_INVENTORY_START_Y = 162;
    private static final int HOTBAR_Y = 220;
    private static final int CURRENT_SLOT_X = 39;
    private static final int CURRENT_SLOT_Y = 46;
    private static final int PREVIEW_SLOT_X = 175;
    private static final int PREVIEW_SLOT_Y = 46;
    private static final int HIDDEN_SLOT_X = -2000;
    private static final int HIDDEN_SLOT_Y = -2000;

    private final EntityPlayerMP player;
    private final ChestCavityInstance openedChestCavity;
    private final UUID playerUuid;
    private final UUID targetUuid;
    private final int targetDimension;
    private final boolean selfTarget;
    private final ChestCavityIdentifierVariant variant;
    private final InventoryBasic displayInventory = new InventoryBasic("container.repair", false, DISPLAY_SLOT_COUNT);
    private ItemStack reservedStack;
    private final boolean creativeReservation;
    private final int metadataRevision;
    private boolean sessionSettled;

    public ChestCavityRenameContainer(
        InventoryPlayer playerInventory,
        EntityPlayerMP player,
        ChestCavityInstance chestCavity,
        UUID targetUuid,
        int targetDimension,
        boolean selfTarget,
        ChestCavityIdentifierVariant variant,
        ItemStack reservedStack,
        boolean creativeReservation,
        int metadataRevision
    ) {
        this.player = player;
        this.openedChestCavity = chestCavity;
        this.playerUuid = player.getUniqueID();
        this.targetUuid = targetUuid;
        this.targetDimension = targetDimension;
        this.selfTarget = selfTarget;
        this.variant = variant;
        this.reservedStack = reservedStack.copy();
        this.creativeReservation = creativeReservation;
        this.metadataRevision = metadataRevision;

        addSlotToContainer(new DisplaySlot(this.displayInventory, 0, CURRENT_SLOT_X, CURRENT_SLOT_Y));
        addSlotToContainer(new DisplaySlot(this.displayInventory, 1, HIDDEN_SLOT_X, HIDDEN_SLOT_Y));
        addSlotToContainer(new DisplaySlot(this.displayInventory, 2, PREVIEW_SLOT_X, PREVIEW_SLOT_Y));

        for (int row = 0; row < 3; ++row) {
            for (int column = 0; column < 9; ++column) {
                addSlotToContainer(new Slot(
                    playerInventory,
                    column + row * 9 + 9,
                    PLAYER_INVENTORY_START_X + column * 18,
                    PLAYER_INVENTORY_START_Y + row * 18
                ));
            }
        }

        for (int column = 0; column < 9; ++column) {
            addSlotToContainer(new Slot(
                playerInventory,
                column,
                PLAYER_INVENTORY_START_X + column * 18,
                HOTBAR_Y
            ));
        }

        refreshDisplayStacks();
    }

    public void attemptCommit(String rawText) {
        if (this.sessionSettled) {
            return;
        }

        ChestCavityInstance liveChestCavity = resolveLiveChestCavity();
        if (liveChestCavity == null) {
            failAndRefund("message.vivisection.chest_cavity.rename.target_unavailable");
            return;
        }

        if (!hasReservation()) {
            failAndRefund("message.vivisection.chest_cavity.rename.target_unavailable");
            return;
        }

        ChestCavityResolution resolution = liveChestCavity.getResolution();
        if (resolution.isUnopenableUnsupported()) {
            failAndRefund("message.vivisection.chest_cavity.rename.unsupported");
            return;
        }

        if (liveChestCavity.getMetadataRevision() != this.metadataRevision) {
            failAndRefund("message.vivisection.chest_cavity.rename.conflict");
            return;
        }

        ChestCavityUtil.LabelValidationResult validation = ChestCavityUtil.analyzeLabelInput(liveChestCavity, rawText);
        if (!validation.isCommitAllowed()) {
            failAndRefund(validation.getErrorTranslationKey() == null
                ? "message.vivisection.chest_cavity.rename.unchanged"
                : validation.getErrorTranslationKey());
            return;
        }

        if (validation.clearsLabel()) {
            liveChestCavity.clearCustomLabel();
            liveChestCavity.clearLabelAuthor();
        } else {
            liveChestCavity.setCustomLabel(validation.getResultingCustomLabel());
            liveChestCavity.setLabelAuthor(
                this.playerUuid,
                this.player.getDisplayNameString(),
                this.variant.revealsAuthorOnLabel()
            );
        }
        liveChestCavity.incrementMetadataRevision();
        ChestCavityEntityAccess.persist(liveChestCavity);
        ChestCavityUtil.syncOpenScreenContexts(liveChestCavity);
        this.sessionSettled = true;
        this.reservedStack = ItemStack.EMPTY;
        if (!validation.clearsLabel()) {
            CCAdvancements.triggerAction(this.player, CCAdvancements.ACTION_LABEL_APPLIED);
        }
        this.player.sendStatusMessage(
            new TextComponentTranslation(
                validation.clearsLabel()
                    ? "message.vivisection.chest_cavity.rename.reset"
                    : "message.vivisection.chest_cavity.rename.applied"
            ),
            true
        );
        this.player.closeScreen();
    }

    @Override
    public boolean canInteractWith(EntityPlayer playerIn) {
        return playerIn != null
            && playerIn.isEntityAlive()
            && !playerIn.isSpectator()
            && this.playerUuid.equals(playerIn.getUniqueID())
            && isTargetAvailable();
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer playerIn, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public ItemStack slotClick(int slotId, int dragType, ClickType clickTypeIn, EntityPlayer player) {
        if (slotId >= 0 && slotId < DISPLAY_SLOT_COUNT) {
            return ItemStack.EMPTY;
        }
        return super.slotClick(slotId, dragType, clickTypeIn, player);
    }

    @Override
    public boolean canDragIntoSlot(Slot slotIn) {
        return !(slotIn instanceof DisplaySlot);
    }

    @Override
    public boolean canMergeSlot(ItemStack stack, Slot slotIn) {
        return !(slotIn instanceof DisplaySlot) && super.canMergeSlot(stack, slotIn);
    }

    @Override
    public void onContainerClosed(EntityPlayer playerIn) {
        super.onContainerClosed(playerIn);
        refundReservationIfNeeded();
    }

    private void refreshDisplayStacks() {
        this.displayInventory.setInventorySlotContents(0, buildIdentifierDisplayStack(this.openedChestCavity.getEffectiveDisplayName()));
        this.displayInventory.setInventorySlotContents(1, ItemStack.EMPTY);
        this.displayInventory.setInventorySlotContents(2, buildIdentifierDisplayStack(this.openedChestCavity.getEffectiveDisplayName()));
        detectAndSendChanges();
    }

    private ItemStack buildIdentifierDisplayStack(String displayName) {
        ItemStack displayStack = this.reservedStack.isEmpty()
            ? new ItemStack(
                this.variant == ChestCavityIdentifierVariant.LUMINOUS
                    ? CCItems.LUMINOUS_CHEST_CAVITY_IDENTIFIER
                    : CCItems.CHEST_CAVITY_IDENTIFIER
            )
            : this.reservedStack.copy();
        displayStack.setCount(1);
        if (displayName == null || displayName.isEmpty()) {
            displayStack.clearCustomName();
        } else {
            displayStack.setStackDisplayName(displayName);
        }
        return displayStack;
    }

    private void failAndRefund(String translationKey) {
        refundReservationIfNeeded();
        this.player.sendStatusMessage(new TextComponentTranslation(translationKey), true);
        this.player.closeScreen();
    }

    private boolean isTargetAvailable() {
        return resolveLiveTarget() != null;
    }

    @Nullable
    private ChestCavityInstance resolveLiveChestCavity() {
        EntityLivingBase target = resolveLiveTarget();
        return target == null ? null : ChestCavityEntityAccess.getOrCreate(target);
    }

    @Nullable
    private EntityLivingBase resolveLiveTarget() {
        EntityLivingBase target = this.openedChestCavity.getOwner();
        if (target == null || !target.isEntityAlive()) {
            return null;
        }
        if (!this.targetUuid.equals(target.getUniqueID()) || target.dimension != this.targetDimension) {
            return null;
        }
        if (this.selfTarget && target != this.player) {
            return null;
        }
        return target;
    }

    private boolean hasReservation() {
        return this.creativeReservation || (!this.sessionSettled && !this.reservedStack.isEmpty());
    }

    private void refundReservationIfNeeded() {
        if (this.sessionSettled || this.creativeReservation || this.reservedStack.isEmpty()) {
            this.sessionSettled = true;
            this.reservedStack = ItemStack.EMPTY;
            return;
        }
        ItemStack refundStack = this.reservedStack.copy();
        this.reservedStack = ItemStack.EMPTY;
        this.sessionSettled = true;
        if (!this.player.inventory.addItemStackToInventory(refundStack)) {
            this.player.dropItem(refundStack, false);
        }
    }

    private static final class DisplaySlot extends Slot {

        private DisplaySlot(InventoryBasic inventory, int index, int xPosition, int yPosition) {
            super(inventory, index, xPosition, yPosition);
        }

        @Override
        public boolean isItemValid(ItemStack stack) {
            return false;
        }

        @Override
        public boolean canTakeStack(EntityPlayer playerIn) {
            return false;
        }
    }
}
