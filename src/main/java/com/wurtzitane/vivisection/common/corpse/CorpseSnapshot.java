package com.wurtzitane.vivisection.common.corpse;

import com.mojang.authlib.GameProfile;
import com.wurtzitane.vivisection.common.chestcavity.ChestCavityInstance;
import com.wurtzitane.vivisection.common.enchantment.BiologicalOutcomeContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public final class CorpseSnapshot {

    private static final String DEFINITION_ID_TAG = "DefinitionId";
    private static final String ENTITY_ID_TAG = "EntityId";
    private static final String ENTITY_UUID_TAG = "EntityUuid";
    private static final String DISPLAY_NAME_TAG = "DisplayName";
    private static final String CUSTOM_NAME_TAG = "CustomName";
    private static final String CHEST_CAVITY_TYPE_TAG = "ChestCavityType";
    private static final String OPENED_TAG = "Opened";
    private static final String INVENTORY_TAG = "Inventory";
    private static final String ENTITY_DATA_TAG = "EntityData";
    private static final String GAME_PROFILE_TAG = "GameProfile";
    private static final String DEATH_CAUSE_TAG = "DeathCause";
    private static final String DEATH_TIME_TAG = "DeathTime";
    private static final String PROCESSING_SEED_TAG = "ProcessingSeed";
    private static final String CAPTURED_OUTPUTS_TAG = "CapturedOutputs";
    private static final String OUTCOME_CONTEXT_TAG = "OutcomeContext";

    private final ResourceLocation definitionId;
    private final ResourceLocation entityId;
    @Nullable
    private final UUID entityUuid;
    private final String displayName;
    @Nullable
    private final String customName;
    private final ResourceLocation chestCavityTypeId;
    private final boolean opened;
    private final NBTTagList inventoryTag;
    private final NBTTagCompound entityData;
    @Nullable
    private final NBTTagCompound gameProfileTag;
    @Nullable
    private final String deathCause;
    private final long deathTime;
    private final long processingSeed;
    private final List<ItemStack> capturedOutputs;
    private final BiologicalOutcomeContext outcomeContext;

    public CorpseSnapshot(
        ResourceLocation definitionId,
        ResourceLocation entityId,
        @Nullable UUID entityUuid,
        String displayName,
        @Nullable String customName,
        ResourceLocation chestCavityTypeId,
        boolean opened,
        NBTTagList inventoryTag,
        NBTTagCompound entityData,
        @Nullable NBTTagCompound gameProfileTag,
        @Nullable String deathCause,
        long deathTime,
        long processingSeed,
        List<ItemStack> capturedOutputs,
        BiologicalOutcomeContext outcomeContext
    ) {
        this.definitionId = definitionId;
        this.entityId = entityId;
        this.entityUuid = entityUuid;
        this.displayName = displayName == null ? "" : displayName;
        this.customName = customName == null || customName.isEmpty() ? null : customName;
        this.chestCavityTypeId = chestCavityTypeId;
        this.opened = opened;
        this.inventoryTag = inventoryTag == null ? new NBTTagList() : inventoryTag.copy();
        this.entityData = entityData == null ? new NBTTagCompound() : entityData.copy();
        this.gameProfileTag = gameProfileTag == null ? null : gameProfileTag.copy();
        this.deathCause = deathCause == null || deathCause.isEmpty() ? null : deathCause;
        this.deathTime = deathTime;
        this.processingSeed = processingSeed;
        this.capturedOutputs = copyStacks(capturedOutputs);
        this.outcomeContext = outcomeContext == null ? BiologicalOutcomeContext.EMPTY : outcomeContext;
    }

    public static CorpseSnapshot capture(
        EntityLivingBase entity,
        ChestCavityInstance chestCavity,
        CorpseDefinition definition,
        @Nullable DamageSource source
    ) {
        NBTTagCompound entityData = new NBTTagCompound();
        entity.writeToNBT(entityData);
        NBTTagCompound gameProfileTag = null;
        if (entity instanceof EntityPlayer) {
            GameProfile profile = ((EntityPlayer) entity).getGameProfile();
            if (profile != null) {
                gameProfileTag = NBTUtil.writeGameProfile(new NBTTagCompound(), profile);
            }
        }
        long processingSeed = entity.getRNG().nextLong()
            ^ entity.world.getTotalWorldTime()
            ^ entity.getPersistentID().getMostSignificantBits()
            ^ entity.getPersistentID().getLeastSignificantBits();
        return new CorpseSnapshot(
            definition.getId(),
            definition.getEntityId(),
            entity.getPersistentID(),
            entity.getDisplayName().getUnformattedText(),
            entity.hasCustomName() ? entity.getCustomNameTag() : null,
            chestCavity.getChestCavityTypeId(),
            chestCavity.isOpened(),
            chestCavity.getInventory().writeToNbt(),
            entityData,
            gameProfileTag,
            source == null || source.getDamageType() == null ? null : source.getDamageType(),
            entity.world.getTotalWorldTime(),
            processingSeed,
            Collections.<ItemStack>emptyList(),
            BiologicalOutcomeContext.fromDamageSource(source)
        );
    }

    public ResourceLocation getDefinitionId() {
        return definitionId;
    }

    public ResourceLocation getEntityId() {
        return entityId;
    }

    @Nullable
    public UUID getEntityUuid() {
        return entityUuid;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Nullable
    public String getCustomName() {
        return customName;
    }

    public ResourceLocation getChestCavityTypeId() {
        return chestCavityTypeId;
    }

    public boolean isOpened() {
        return opened;
    }

    public NBTTagList getInventoryTag() {
        return inventoryTag.copy();
    }

    public NBTTagCompound getEntityData() {
        return entityData.copy();
    }

    @Nullable
    public NBTTagCompound getGameProfileTag() {
        return gameProfileTag == null ? null : gameProfileTag.copy();
    }

    @Nullable
    public String getDeathCause() {
        return deathCause;
    }

    public long getDeathTime() {
        return deathTime;
    }

    public long getProcessingSeed() {
        return processingSeed;
    }

    public List<ItemStack> getCapturedOutputs() {
        return copyStacks(capturedOutputs);
    }

    public BiologicalOutcomeContext getOutcomeContext() {
        return outcomeContext;
    }

    public CorpseSnapshot withCapturedOutputs(List<ItemStack> outputs) {
        return new CorpseSnapshot(
            definitionId,
            entityId,
            entityUuid,
            displayName,
            customName,
            chestCavityTypeId,
            opened,
            inventoryTag,
            entityData,
            gameProfileTag,
            deathCause,
            deathTime,
            processingSeed,
            outputs,
            outcomeContext
        );
    }

    public NBTTagCompound writeToNBT() {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setString(DEFINITION_ID_TAG, definitionId.toString());
        tag.setString(ENTITY_ID_TAG, entityId.toString());
        if (entityUuid != null) {
            tag.setUniqueId(ENTITY_UUID_TAG, entityUuid);
        }
        tag.setString(DISPLAY_NAME_TAG, displayName);
        if (customName != null) {
            tag.setString(CUSTOM_NAME_TAG, customName);
        }
        tag.setString(CHEST_CAVITY_TYPE_TAG, chestCavityTypeId.toString());
        tag.setBoolean(OPENED_TAG, opened);
        tag.setTag(INVENTORY_TAG, inventoryTag.copy());
        tag.setTag(ENTITY_DATA_TAG, entityData.copy());
        if (gameProfileTag != null) {
            tag.setTag(GAME_PROFILE_TAG, gameProfileTag.copy());
        }
        if (deathCause != null) {
            tag.setString(DEATH_CAUSE_TAG, deathCause);
        }
        tag.setLong(DEATH_TIME_TAG, deathTime);
        tag.setLong(PROCESSING_SEED_TAG, processingSeed);
        tag.setTag(CAPTURED_OUTPUTS_TAG, writeStacks(capturedOutputs));
        NBTTagCompound outcomeTag = outcomeContext.write();
        if (outcomeTag != null) {
            tag.setTag(OUTCOME_CONTEXT_TAG, outcomeTag);
        }
        return tag;
    }

    public static CorpseSnapshot readFromNBT(NBTTagCompound tag) {
        ResourceLocation definitionId = new ResourceLocation(tag.getString(DEFINITION_ID_TAG));
        ResourceLocation entityId = new ResourceLocation(tag.getString(ENTITY_ID_TAG));
        UUID entityUuid = tag.hasUniqueId(ENTITY_UUID_TAG) ? tag.getUniqueId(ENTITY_UUID_TAG) : null;
        String displayName = tag.getString(DISPLAY_NAME_TAG);
        String customName = tag.hasKey(CUSTOM_NAME_TAG, 8) ? tag.getString(CUSTOM_NAME_TAG) : null;
        ResourceLocation chestCavityTypeId = new ResourceLocation(tag.getString(CHEST_CAVITY_TYPE_TAG));
        boolean opened = tag.getBoolean(OPENED_TAG);
        NBTTagList inventoryTag = tag.getTagList(INVENTORY_TAG, 10);
        NBTTagCompound entityData = tag.hasKey(ENTITY_DATA_TAG, 10) ? tag.getCompoundTag(ENTITY_DATA_TAG) : new NBTTagCompound();
        NBTTagCompound gameProfileTag = tag.hasKey(GAME_PROFILE_TAG, 10) ? tag.getCompoundTag(GAME_PROFILE_TAG) : null;
        String deathCause = tag.hasKey(DEATH_CAUSE_TAG, 8) ? tag.getString(DEATH_CAUSE_TAG) : null;
        long deathTime = tag.getLong(DEATH_TIME_TAG);
        long processingSeed = tag.getLong(PROCESSING_SEED_TAG);
        List<ItemStack> outputs = readStacks(tag.getTagList(CAPTURED_OUTPUTS_TAG, 10));
        BiologicalOutcomeContext outcomeContext =
            BiologicalOutcomeContext.read(tag.hasKey(OUTCOME_CONTEXT_TAG, 10) ? tag.getCompoundTag(OUTCOME_CONTEXT_TAG) : null);
        return new CorpseSnapshot(
            definitionId,
            entityId,
            entityUuid,
            displayName,
            customName,
            chestCavityTypeId,
            opened,
            inventoryTag,
            entityData,
            gameProfileTag,
            deathCause,
            deathTime,
            processingSeed,
            outputs,
            outcomeContext
        );
    }

    private static NBTTagList writeStacks(List<ItemStack> stacks) {
        NBTTagList tagList = new NBTTagList();
        if (stacks == null) {
            return tagList;
        }
        for (ItemStack stack : stacks) {
            if (stack == null || stack.isEmpty()) {
                continue;
            }
            NBTTagCompound stackTag = new NBTTagCompound();
            stack.writeToNBT(stackTag);
            tagList.appendTag(stackTag);
        }
        return tagList;
    }

    private static List<ItemStack> readStacks(NBTTagList tagList) {
        List<ItemStack> stacks = new ArrayList<ItemStack>(tagList.tagCount());
        for (int i = 0; i < tagList.tagCount(); i++) {
            stacks.add(new ItemStack(tagList.getCompoundTagAt(i)));
        }
        return stacks;
    }

    private static List<ItemStack> copyStacks(List<ItemStack> stacks) {
        if (stacks == null || stacks.isEmpty()) {
            return Collections.emptyList();
        }
        List<ItemStack> copies = new ArrayList<ItemStack>(stacks.size());
        for (ItemStack stack : stacks) {
            copies.add(stack == null || stack.isEmpty() ? ItemStack.EMPTY : stack.copy());
        }
        return Collections.unmodifiableList(copies);
    }
}
