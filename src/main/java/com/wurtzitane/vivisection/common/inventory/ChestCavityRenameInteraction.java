package com.wurtzitane.vivisection.common.inventory;

import com.wurtzitane.vivisection.common.chestcavity.ChestCavityInstance;
import com.wurtzitane.vivisection.common.item.ChestCavityIdentifierVariant;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.IInteractionObject;

import java.util.UUID;

public final class ChestCavityRenameInteraction implements IInteractionObject {

    private final ChestCavityInstance chestCavity;
    private final UUID targetUuid;
    private final int targetDimension;
    private final boolean selfTarget;
    private final ChestCavityIdentifierVariant variant;
    private final ItemStack reservedStack;
    private final boolean creativeReservation;
    private final int metadataRevision;

    public ChestCavityRenameInteraction(
        ChestCavityInstance chestCavity,
        boolean selfTarget,
        ChestCavityIdentifierVariant variant,
        ItemStack reservedStack,
        boolean creativeReservation,
        int metadataRevision
    ) {
        this.chestCavity = chestCavity;
        this.targetUuid = chestCavity.getOwner().getUniqueID();
        this.targetDimension = chestCavity.getOwner().dimension;
        this.selfTarget = selfTarget;
        this.variant = variant;
        this.reservedStack = reservedStack.copy();
        this.creativeReservation = creativeReservation;
        this.metadataRevision = metadataRevision;
    }

    @Override
    public String getName() {
        return "container.repair";
    }

    @Override
    public boolean hasCustomName() {
        return false;
    }

    @Override
    public ITextComponent getDisplayName() {
        return new TextComponentTranslation(getName());
    }

    @Override
    public Container createContainer(InventoryPlayer playerInventory, EntityPlayer playerIn) {
        if (!(playerIn instanceof EntityPlayerMP)) {
            throw new IllegalStateException("Chest cavity rename sessions require a server player");
        }
        return new ChestCavityRenameContainer(
            playerInventory,
            (EntityPlayerMP) playerIn,
            chestCavity,
            targetUuid,
            targetDimension,
            selfTarget,
            variant,
            reservedStack,
            creativeReservation,
            metadataRevision
        );
    }

    @Override
    public String getGuiID() {
        return "minecraft:anvil";
    }
}
