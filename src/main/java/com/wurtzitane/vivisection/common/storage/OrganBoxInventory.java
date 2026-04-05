package com.wurtzitane.vivisection.common.storage;

import com.wurtzitane.vivisection.common.config.CCConfig;
import com.wurtzitane.vivisection.common.enchantment.CCEnchantmentUtil;
import com.wurtzitane.vivisection.common.preservation.MedicalStorageRules;
import com.wurtzitane.vivisection.common.preservation.MedicalStorageTier;
import com.wurtzitane.vivisection.common.preservation.PreservationReconciler;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ContainerChest;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.EnumHand;
import net.minecraft.util.NonNullList;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.IInteractionObject;

public final class OrganBoxInventory extends InventoryBasic implements IInteractionObject, IMedicalStorageInventory {

    private final EntityPlayer player;
    private final EnumHand hand;
    private final ItemStack boundStack;
    private int internalMutationDepth;
    private boolean deferredDirtyNotification;

    public OrganBoxInventory(EntityPlayer player, EnumHand hand) {
        super(
            new TextComponentTranslation("container.vivisection.organ_box"),
            sanitizeChestSlotCount(CCConfig.INSTANCE.ORGAN_BOX_SLOTS)
        );
        this.player = player;
        this.hand = hand;
        this.boundStack = player.getHeldItem(hand);
        readFromStack(this.boundStack);
        if (!player.world.isRemote) {
            reconcile();
        }
    }

    @Override
    public String getGuiID() {
        return "minecraft:chest";
    }

    @Override
    public Container createContainer(InventoryPlayer playerInventory, EntityPlayer playerIn) {
        return new ContainerChest(playerInventory, this, playerIn);
    }

    @Override
    public boolean isUsableByPlayer(EntityPlayer player) {
        ItemStack current = player.getHeldItem(this.hand);
        return !current.isEmpty()
            && current == this.boundStack
            && current.getItem() == this.boundStack.getItem();
    }

    @Override
    public boolean isItemValidForSlot(int index, ItemStack stack) {
        return MedicalStorageRules.canStoreInOrganBox(stack);
    }

    @Override
    public int getInventoryStackLimit() {
        return 64;
    }

    @Override
    public void markDirty() {
        if (this.internalMutationDepth > 0) {
            this.deferredDirtyNotification = true;
            return;
        }
        if (!this.player.world.isRemote) {
            reconcile();
            writeToStack(this.player.getHeldItem(this.hand));
        }
        super.markDirty();
    }

    @Override
    public void closeInventory(EntityPlayer player) {
        super.closeInventory(player);
        if (!player.world.isRemote) {
            reconcile();
            writeToStack(player.getHeldItem(this.hand));
        }
    }

    @Override
    public MedicalStorageTier getMedicalStorageTier() {
        return MedicalStorageTier.ORGAN_BOX;
    }

    private void reconcile() {
        NonNullList<ItemStack> stacks = NonNullList.withSize(this.getSizeInventory(), ItemStack.EMPTY);
        float rateModifier = CCEnchantmentUtil.getOrganBoxDecayRateModifier(this.boundStack);
        for (int i = 0; i < stacks.size(); i++) {
            ItemStack reconciled = PreservationReconciler.reconcile(
                this.getStackInSlot(i),
                this.player.world,
                MedicalStorageTier.ORGAN_BOX,
                rateModifier
            );
            stacks.set(
                i,
                CCEnchantmentUtil.stabilizeOrganBoxStack(this.boundStack, reconciled, this.player.getRNG())
            );
        }
        runInternalMutation(new Runnable() {
            @Override
            public void run() {
                for (int i = 0; i < stacks.size(); i++) {
                    ItemStack existing = OrganBoxInventory.this.getStackInSlot(i);
                    ItemStack reconciled = stacks.get(i);
                    if (!ItemStack.areItemStacksEqual(existing, reconciled)) {
                        OrganBoxInventory.super.setInventorySlotContents(i, reconciled);
                    }
                }
            }
        });
    }

    private void readFromStack(ItemStack stack) {
        NBTTagCompound root = getStorageTag(stack);
        NBTTagList items = root.getTagList("Items", 10);
        runInternalMutation(new Runnable() {
            @Override
            public void run() {
                for (int i = 0; i < items.tagCount(); i++) {
                    NBTTagCompound entry = items.getCompoundTagAt(i);
                    int slot = entry.getByte("Slot") & 255;
                    if (slot >= 0 && slot < OrganBoxInventory.this.getSizeInventory()) {
                        OrganBoxInventory.super.setInventorySlotContents(slot, new ItemStack(entry));
                    }
                }
            }
        });
    }

    private void writeToStack(ItemStack stack) {
        if (stack.isEmpty() || stack != this.player.getHeldItem(this.hand)) {
            return;
        }
        NBTTagCompound root = getStorageTag(stack);
        NBTTagList items = new NBTTagList();
        for (int i = 0; i < this.getSizeInventory(); i++) {
            ItemStack slotStack = this.getStackInSlot(i);
            if (slotStack.isEmpty()) {
                continue;
            }
            NBTTagCompound entry = new NBTTagCompound();
            entry.setByte("Slot", (byte) i);
            slotStack.writeToNBT(entry);
            items.appendTag(entry);
        }
        root.setTag("Items", items);
    }

    private static NBTTagCompound getStorageTag(ItemStack stack) {
        NBTTagCompound tag = stack.getTagCompound();
        if (tag == null) {
            tag = new NBTTagCompound();
            stack.setTagCompound(tag);
        }
        if (!tag.hasKey("VivisectionOrganBox", 10)) {
            tag.setTag("VivisectionOrganBox", new NBTTagCompound());
        }
        return tag.getCompoundTag("VivisectionOrganBox");
    }

    private void runInternalMutation(Runnable mutation) {
        this.internalMutationDepth++;
        try {
            mutation.run();
        } finally {
            this.internalMutationDepth--;
            if (this.internalMutationDepth == 0 && this.deferredDirtyNotification) {
                this.deferredDirtyNotification = false;
                super.markDirty();
            }
        }
    }

    private static int sanitizeChestSlotCount(int rawSlots) {
        int clamped = Math.max(9, rawSlots);
        int remainder = clamped % 9;
        return remainder == 0 ? clamped : clamped + (9 - remainder);
    }
}
