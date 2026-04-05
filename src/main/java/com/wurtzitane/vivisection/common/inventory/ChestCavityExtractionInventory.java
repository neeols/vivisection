package com.wurtzitane.vivisection.common.inventory;

import com.wurtzitane.vivisection.common.chestcavity.ChestCavityInstance;
import com.wurtzitane.vivisection.common.enchantment.BiologicalOutcomeContext;
import com.wurtzitane.vivisection.common.enchantment.CCEnchantmentUtil;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.ItemStack;
import net.minecraft.world.IInteractionObject;

import java.util.Arrays;

import javax.annotation.Nullable;

public final class ChestCavityExtractionInventory extends InventoryBasic implements IInteractionObject {

    public static final int SIZE = 9;

    private final ChestCavityInstance instance;
    private final BiologicalOutcomeContext outcomeContext;
    private final int[] sourceSlots = new int[SIZE];
    @Nullable
    private Boolean clientLockedOverride;

    public ChestCavityExtractionInventory(ChestCavityInstance instance, String displayName) {
        this(instance, displayName, BiologicalOutcomeContext.EMPTY);
    }

    public ChestCavityExtractionInventory(
        ChestCavityInstance instance,
        String displayName,
        BiologicalOutcomeContext outcomeContext
    ) {
        super("container.vivisection.chest_cavity_extraction", false, SIZE);
        this.instance = instance;
        this.outcomeContext = outcomeContext == null ? BiologicalOutcomeContext.EMPTY : outcomeContext;
        this.setCustomName(displayName);
        Arrays.fill(this.sourceSlots, -1);
        rebuild();
    }

    public ChestCavityInstance getInstance() {
        return instance;
    }

    public boolean hasExtractableOrgans() {
        for (int sourceSlot : sourceSlots) {
            if (sourceSlot >= 0) {
                return true;
            }
        }
        return false;
    }

    @Override
    public ItemStack decrStackSize(int index, int count) {
        return removeStackFromSlot(index);
    }

    @Override
    public ItemStack removeStackFromSlot(int index) {
        if (instance.isChestLocked()) {
            return ItemStack.EMPTY;
        }
        int sourceSlot = sourceSlot(index);
        if (sourceSlot < 0) {
            return ItemStack.EMPTY;
        }
        ItemStack removed = instance.getInventory().removeStack(sourceSlot);
        sourceSlots[index] = -1;
        super.setInventorySlotContents(index, ItemStack.EMPTY);
        if (!removed.isEmpty()) {
            removed = CCEnchantmentUtil.applyRecoveryOutcome(
                this.outcomeContext,
                removed,
                this.instance.getOwner().world,
                this.instance.getOwner().getRNG()
            );
            markDirty();
        }
        return removed;
    }

    @Override
    public void setInventorySlotContents(int index, ItemStack stack) {
        super.setInventorySlotContents(index, stack);
    }

    @Override
    public void clear() {
        for (int i = 0; i < getSizeInventory(); i++) {
            super.setInventorySlotContents(i, ItemStack.EMPTY);
            sourceSlots[i] = -1;
        }
    }

    @Override
    public boolean isItemValidForSlot(int index, ItemStack stack) {
        return false;
    }

    public boolean isLocked() {
        return clientLockedOverride != null
            ? clientLockedOverride.booleanValue()
            : instance.isChestLocked();
    }

    public void setClientLockedOverride(@Nullable Boolean clientLockedOverride) {
        this.clientLockedOverride = clientLockedOverride;
    }

    @Override
    public Container createContainer(InventoryPlayer playerInventory, EntityPlayer playerIn) {
        return new ChestCavityExtractionContainer(playerInventory, this);
    }

    @Override
    public String getGuiID() {
        return "minecraft:container";
    }

    void rebuild() {
        clear();
        int extractionIndex = 0;
        for (int sourceSlot = 0; sourceSlot < instance.getInventory().size() && extractionIndex < SIZE; sourceSlot++) {
            if (instance.getChestCavityType().isSlotForbidden(sourceSlot)) {
                continue;
            }
            ItemStack stack = instance.getInventory().getStack(sourceSlot);
            if (stack.isEmpty()) {
                continue;
            }
            sourceSlots[extractionIndex] = sourceSlot;
            super.setInventorySlotContents(extractionIndex, stack.copy());
            extractionIndex++;
        }
    }

    int sourceSlot(int index) {
        return index >= 0 && index < sourceSlots.length ? sourceSlots[index] : -1;
    }
}
