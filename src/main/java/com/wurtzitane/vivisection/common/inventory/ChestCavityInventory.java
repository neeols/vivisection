package com.wurtzitane.vivisection.common.inventory;

import com.wurtzitane.vivisection.common.chestcavity.ChestCavityInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.IInventoryChangedListener;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.NonNullList;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.IInteractionObject;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

public final class ChestCavityInventory implements IInventory, IInteractionObject {

    public static final int ROW_WIDTH = 9;
    public static final int BASE_ACTIVE_ROWS = 3;
    public static final int PHYSICAL_ROWS = 4;
    public static final int BASE_ACTIVE_SIZE = 27;
    public static final int PHYSICAL_SIZE = 36;

    private final NonNullList<ItemStack> stacks = NonNullList.withSize(PHYSICAL_SIZE, ItemStack.EMPTY);
    private final List<IInventoryChangedListener> listeners = new ArrayList<IInventoryChangedListener>();
    private ChestCavityInstance instance;
    private int visibleSlotCount = BASE_ACTIVE_SIZE;
    private int suppressedChangeDepth;
    private int internalMutationDepth;
    private String customName;
    @Nullable
    private Boolean clientLockedOverride;

    public ChestCavityInstance getInstance() {
        return instance;
    }

    public void setInstance(ChestCavityInstance instance) {
        this.instance = instance;
    }

    public void setDisplayName(String displayName) {
        this.customName = displayName == null || displayName.isEmpty() ? null : displayName;
    }

    public void setClientLockedOverride(@Nullable Boolean clientLockedOverride) {
        this.clientLockedOverride = clientLockedOverride;
    }

    public int size() {
        return visibleSlotCount;
    }

    public int physicalSize() {
        return PHYSICAL_SIZE;
    }

    public int getVisibleSlotCount() {
        return visibleSlotCount;
    }

    public void setVisibleSlotCount(int visibleSlotCount) {
        this.visibleSlotCount = normalizeVisibleSlotCount(visibleSlotCount);
    }

    public int getDormantSlotCount() {
        int dormantCount = 0;
        for (int i = visibleSlotCount; i < PHYSICAL_SIZE; i++) {
            if (!stacks.get(i).isEmpty()) {
                dormantCount++;
            }
        }
        return dormantCount;
    }

    public ItemStack getStack(int index) {
        return getPhysicalStack(index);
    }

    public ItemStack getPhysicalStack(int index) {
        return index >= 0 && index < PHYSICAL_SIZE ? stacks.get(index) : ItemStack.EMPTY;
    }

    public void setStack(int index, ItemStack stack) {
        setPhysicalStack(index, stack.isEmpty() ? ItemStack.EMPTY : stack.copy());
    }

    public void setPhysicalStack(int index, ItemStack stack) {
        if (index < 0 || index >= PHYSICAL_SIZE) {
            return;
        }
        if (isMutationLocked()) {
            return;
        }
        stacks.set(index, stack.isEmpty() ? ItemStack.EMPTY : stack);
        if (suppressedChangeDepth == 0) {
            markDirty();
        }
    }

    public ItemStack removeStack(int index) {
        return removePhysicalStack(index);
    }

    public ItemStack removePhysicalStack(int index) {
        if (index < 0 || index >= PHYSICAL_SIZE) {
            return ItemStack.EMPTY;
        }
        if (isMutationLocked()) {
            return ItemStack.EMPTY;
        }
        ItemStack removed = stacks.get(index);
        stacks.set(index, ItemStack.EMPTY);
        if (!removed.isEmpty() && suppressedChangeDepth == 0) {
            markDirty();
        }
        return removed;
    }

    @Override
    public int getSizeInventory() {
        return visibleSlotCount;
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack stack : stacks) {
            if (!stack.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public ItemStack getStackInSlot(int index) {
        return getPhysicalStack(index);
    }

    @Override
    public ItemStack decrStackSize(int index, int count) {
        if (index < 0 || index >= PHYSICAL_SIZE) {
            return ItemStack.EMPTY;
        }
        if (isMutationLocked()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = stacks.get(index);
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ItemStack removed = stack.splitStack(count);
        if (stack.getCount() <= 0) {
            stacks.set(index, ItemStack.EMPTY);
        }
        if (!removed.isEmpty() && suppressedChangeDepth == 0) {
            markDirty();
        }
        return removed;
    }

    @Override
    public ItemStack removeStackFromSlot(int index) {
        return removePhysicalStack(index);
    }

    @Override
    public void setInventorySlotContents(int index, ItemStack stack) {
        setPhysicalStack(index, stack);
    }

    @Override
    public int getInventoryStackLimit() {
        return 64;
    }

    @Override
    public void markDirty() {
        if (suppressedChangeDepth != 0) {
            return;
        }
        for (IInventoryChangedListener listener : listeners) {
            listener.onInventoryChanged(this);
        }
    }

    @Override
    public boolean isUsableByPlayer(EntityPlayer player) {
        return true;
    }

    @Override
    public void openInventory(EntityPlayer player) {
    }

    @Override
    public void closeInventory(EntityPlayer player) {
    }

    @Override
    public boolean isItemValidForSlot(int index, ItemStack stack) {
        return !isLockedForMutation() && (instance == null || !instance.getChestCavityType().isSlotForbidden(index));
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
        if (isMutationLocked()) {
            return;
        }
        boolean shouldNotify = suppressedChangeDepth == 0;
        runWithoutCallbacks(() -> {
            for (int i = 0; i < PHYSICAL_SIZE; i++) {
                stacks.set(i, ItemStack.EMPTY);
            }
        });
        if (shouldNotify) {
            markDirty();
        }
    }

    @Override
    public String getName() {
        return hasCustomName() ? customName : "container.vivisection.chest_cavity";
    }

    @Override
    public boolean hasCustomName() {
        return customName != null && !customName.isEmpty();
    }

    @Override
    public ITextComponent getDisplayName() {
        return hasCustomName() ? new TextComponentString(customName) : new TextComponentTranslation(getName());
    }

    @Override
    public Container createContainer(InventoryPlayer playerInventory, EntityPlayer playerIn) {
        return ChestCavityContainer.createServer(
            playerInventory,
            instance,
            getDisplayName().getUnformattedText()
        );
    }

    @Override
    public String getGuiID() {
        return "minecraft:container";
    }

    public void addInventoryChangeListener(IInventoryChangedListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public void removeInventoryChangeListener(IInventoryChangedListener listener) {
        listeners.remove(listener);
    }

    public void copyFrom(ChestCavityInventory other) {
        boolean shouldNotify = suppressedChangeDepth == 0;
        runWithoutCallbacks(() -> {
            this.visibleSlotCount = normalizeVisibleSlotCount(other.visibleSlotCount);
            this.customName = other.customName;
            for (int i = 0; i < PHYSICAL_SIZE; i++) {
                ItemStack stack = other.getPhysicalStack(i);
                stacks.set(i, stack.isEmpty() ? ItemStack.EMPTY : stack.copy());
            }
        });
        if (shouldNotify) {
            markDirty();
        }
    }

    public void readFromNbt(NBTTagList tags) {
        boolean shouldNotify = suppressedChangeDepth == 0;
        runWithoutCallbacks(() -> {
            for (int i = 0; i < PHYSICAL_SIZE; i++) {
                stacks.set(i, ItemStack.EMPTY);
            }
            for (int i = 0; i < tags.tagCount(); i++) {
                NBTTagCompound stackTag = tags.getCompoundTagAt(i);
                int slot = stackTag.getByte("Slot") & 255;
                if (slot >= 0 && slot < PHYSICAL_SIZE) {
                    stacks.set(slot, new ItemStack(stackTag));
                }
            }
        });
        if (shouldNotify) {
            markDirty();
        }
    }

    public NBTTagList writeToNbt() {
        NBTTagList tags = new NBTTagList();
        for (int i = 0; i < PHYSICAL_SIZE; i++) {
            ItemStack stack = stacks.get(i);
            if (stack.isEmpty()) {
                continue;
            }
            NBTTagCompound stackTag = new NBTTagCompound();
            stackTag.setByte("Slot", (byte) i);
            stack.writeToNBT(stackTag);
            tags.appendTag(stackTag);
        }
        return tags;
    }

    public ChestCavityInventory copy() {
        ChestCavityInventory inventory = new ChestCavityInventory();
        inventory.copyFrom(this);
        return inventory;
    }

    public static int normalizeVisibleSlotCount(int requestedSlotCount) {
        int clampedSlots = Math.max(BASE_ACTIVE_SIZE, Math.min(PHYSICAL_SIZE, requestedSlotCount));
        int normalizedRows = Math.max(
            BASE_ACTIVE_ROWS,
            Math.min(PHYSICAL_ROWS, (int) Math.ceil(clampedSlots / (double) ROW_WIDTH))
        );
        return normalizedRows * ROW_WIDTH;
    }

    public static int normalizeExtraActiveSlots(int requestedExtraSlots) {
        int clampedExtraSlots = Math.max(0, Math.min(PHYSICAL_SIZE - BASE_ACTIVE_SIZE, requestedExtraSlots));
        if (clampedExtraSlots <= 0) {
            return 0;
        }
        int normalizedRows = (int) Math.ceil(clampedExtraSlots / (double) ROW_WIDTH);
        int maxExtraRows = PHYSICAL_ROWS - BASE_ACTIVE_ROWS;
        return Math.min(maxExtraRows, normalizedRows) * ROW_WIDTH;
    }

    public static int rowCountForVisibleSlots(int visibleSlotCount) {
        return normalizeVisibleSlotCount(visibleSlotCount) / ROW_WIDTH;
    }

    public void runWithoutCallbacks(Runnable runnable) {
        suppressedChangeDepth++;
        internalMutationDepth++;
        try {
            runnable.run();
        } finally {
            internalMutationDepth--;
            suppressedChangeDepth--;
        }
    }

    public boolean isLockedForMutation() {
        return clientLockedOverride != null
            ? clientLockedOverride.booleanValue()
            : instance != null && instance.isChestLocked();
    }

    private boolean isMutationLocked() {
        return isLockedForMutation() && internalMutationDepth <= 0;
    }
}
