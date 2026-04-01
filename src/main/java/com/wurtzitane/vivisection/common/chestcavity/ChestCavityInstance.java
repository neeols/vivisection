package com.wurtzitane.vivisection.common.chestcavity;

import com.wurtzitane.vivisection.common.data.ChestCavityType;
import com.wurtzitane.vivisection.common.data.EquipmentAugmentDefinition;
import com.wurtzitane.vivisection.common.data.EquipmentAugmentManager;
import com.wurtzitane.vivisection.common.data.OrganPowerDefinition;
import com.wurtzitane.vivisection.common.data.ProjectilePayloadDefinition;
import com.wurtzitane.vivisection.common.event.OrganOnHitContext;
import com.wurtzitane.vivisection.common.inventory.ChestCavityInventory;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityEnderCrystal;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.IInventoryChangedListener;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.function.Consumer;

public final class ChestCavityInstance implements IInventoryChangedListener {

    private static final String ROOT_TAG = "ChestCavity";
    private static final String OPENED_TAG = "opened";
    private static final String INVENTORY_TAG = "Inventory";
    private static final String TYPE_TAG = "ChestCavityType";
    private static final String COMPATIBILITY_ID_TAG = "compatibility_id";
    private static final String HEART_TIMER_TAG = "HeartTimer";
    private static final String KIDNEY_TIMER_TAG = "KidneyTimer";
    private static final String LIVER_TIMER_TAG = "LiverTimer";
    private static final String LUNG_REMAINDER_TAG = "LungRemainder";
    private static final String METABOLISM_REMAINDER_TAG = "MetabolismRemainder";
    private static final String FURNACE_PROGRESS_TAG = "FurnaceProgress";
    private static final String PHOTOSYNTHESIS_PROGRESS_TAG = "PhotosynthesisProgress";

    private final EntityLivingBase owner;
    private final ChestCavityInventory inventory = new ChestCavityInventory();
    private final Map<ResourceLocation, Float> oldOrganScores = new LinkedHashMap<ResourceLocation, Float>();
    private final Map<ResourceLocation, Float> organScores = new LinkedHashMap<ResourceLocation, Float>();
    private final Map<ResourceLocation, Float> oldOrganPowers = new LinkedHashMap<ResourceLocation, Float>();
    private final Map<ResourceLocation, Float> organPowers = new LinkedHashMap<ResourceLocation, Float>();
    private final Map<ResourceLocation, Integer> powerProgress = new HashMap<ResourceLocation, Integer>();
    private final List<OrganOnHitContext> onHitListeners = new ArrayList<OrganOnHitContext>();
    private final List<ResolvedOrganPower> resolvedPowers = new ArrayList<ResolvedOrganPower>();
    private final List<ProjectilePayloadDefinition> projectilePayloads = new ArrayList<ProjectilePayloadDefinition>();
    private final LinkedList<Consumer<EntityLivingBase>> projectileQueue = new LinkedList<Consumer<EntityLivingBase>>();

    private ChestCavityType chestCavityType;
    private ChestCavityResolution resolution;
    private boolean opened;
    private UUID compatibilityId;
    private int heartBleedTimer;
    private int bloodPoisonTimer;
    private int liverTimer;
    private float metabolismRemainder;
    private float lungRemainder;
    private int projectileCooldown;
    private int furnaceProgress;
    private int photosynthesisProgress;
    @Nullable
    private ResourceLocation equipmentAugmentId;
    private int activeSlotCount = ChestCavityInventory.BASE_ACTIVE_SIZE;
    private int dormantOverflowCount;
    private String equipmentSignature = "";
    @Nullable
    private EntityEnderCrystal connectedCrystal;

    public ChestCavityInstance(EntityLivingBase owner, ChestCavityResolution resolution) {
        this.owner = owner;
        this.compatibilityId = owner.getUniqueID();
        this.inventory.setInstance(this);
        this.inventory.addInventoryChangeListener(this);
        setResolution(resolution);
        reconcileEquipmentAugment();
        ChestCavityUtil.evaluateChestCavity(this);
    }

    public EntityLivingBase getOwner() {
        return owner;
    }

    public ChestCavityType getChestCavityType() {
        return chestCavityType;
    }

    public ChestCavityResolution getResolution() {
        return resolution;
    }

    public ResourceLocation getChestCavityTypeId() {
        return chestCavityType.getId();
    }

    public ChestCavityInventory getInventory() {
        return inventory;
    }

    public boolean isOpened() {
        return opened;
    }

    public void setOpened(boolean opened) {
        this.opened = opened;
        ChestCavityUtil.evaluateChestCavity(this);
    }

    public UUID getCompatibilityId() {
        return compatibilityId;
    }

    public int getHeartBleedTimer() {
        return heartBleedTimer;
    }

    public int incrementHeartBleedTimer() {
        heartBleedTimer++;
        return heartBleedTimer;
    }

    public void setHeartBleedTimer(int heartBleedTimer) {
        this.heartBleedTimer = Math.max(0, heartBleedTimer);
    }

    public int getBloodPoisonTimer() {
        return bloodPoisonTimer;
    }

    public int incrementBloodPoisonTimer() {
        bloodPoisonTimer++;
        return bloodPoisonTimer;
    }

    public void setBloodPoisonTimer(int bloodPoisonTimer) {
        this.bloodPoisonTimer = Math.max(0, bloodPoisonTimer);
    }

    public int getLiverTimer() {
        return liverTimer;
    }

    public void setLiverTimer(int liverTimer) {
        this.liverTimer = Math.max(0, liverTimer);
    }

    public Map<ResourceLocation, Float> getOrganScores() {
        return Collections.unmodifiableMap(organScores);
    }

    public Map<ResourceLocation, Float> getOldOrganScores() {
        return Collections.unmodifiableMap(oldOrganScores);
    }

    public float getOldOrganScore(ResourceLocation scoreId) {
        Float value = oldOrganScores.get(scoreId);
        return value == null ? 0.0F : value.floatValue();
    }

    public float getOrganScore(ResourceLocation scoreId) {
        Float value = organScores.get(scoreId);
        return value == null ? 0.0F : value.floatValue();
    }

    public Map<ResourceLocation, Float> getOrganPowers() {
        return Collections.unmodifiableMap(organPowers);
    }

    public float getOrganPower(ResourceLocation powerId) {
        Float value = organPowers.get(powerId);
        return value == null ? 0.0F : value.floatValue();
    }

    public Map<ResourceLocation, Float> getOldOrganPowers() {
        return Collections.unmodifiableMap(oldOrganPowers);
    }

    public List<ResolvedOrganPower> getResolvedPowers() {
        return Collections.unmodifiableList(resolvedPowers);
    }

    public List<ProjectilePayloadDefinition> getProjectilePayloads() {
        return Collections.unmodifiableList(projectilePayloads);
    }

    public void resetToDefault() {
        ChestCavityUtil.resetToDefault(this);
    }

    public ChestCavityInventory openChestCavity() {
        return ChestCavityUtil.openChestCavity(this);
    }

    public void clearForbiddenSlots() {
        ChestCavityUtil.clearForbiddenSlots(this);
    }

    public void refreshOrganScores() {
        ChestCavityUtil.evaluateChestCavity(this);
    }

    public int getActiveSlotCount() {
        return activeSlotCount;
    }

    public int getDormantOverflowCount() {
        return dormantOverflowCount;
    }

    @Nullable
    public ResourceLocation getEquipmentAugmentId() {
        return equipmentAugmentId;
    }

    public boolean reconcileEquipmentAugment() {
        ItemStack chestEquipment = owner.getItemStackFromSlot(EntityEquipmentSlot.CHEST);
        String newSignature = buildEquipmentSignature(chestEquipment);
        EquipmentAugmentDefinition augment =
            EquipmentAugmentManager.resolve(chestEquipment, EntityEquipmentSlot.CHEST);
        int newActiveSlotCount = ChestCavityInventory.BASE_ACTIVE_SIZE + (augment == null ? 0 : augment.getExtraActiveSlots());

        boolean changed = !newSignature.equals(this.equipmentSignature) || newActiveSlotCount != this.activeSlotCount;
        this.equipmentSignature = newSignature;
        this.equipmentAugmentId = augment == null ? null : augment.getId();
        this.activeSlotCount = Math.max(ChestCavityInventory.BASE_ACTIVE_SIZE, Math.min(ChestCavityInventory.PHYSICAL_SIZE, newActiveSlotCount));
        this.inventory.setVisibleSlotCount(this.activeSlotCount);
        this.dormantOverflowCount = this.inventory.getDormantSlotCount();
        return changed;
    }

    public void copyFrom(ChestCavityInstance other) {
        setResolution(ChestCavityInstanceFactory.resolve(other.getChestCavityTypeId(), owner));
        this.opened = other.opened;
        this.compatibilityId = other.compatibilityId;
        this.heartBleedTimer = other.heartBleedTimer;
        this.bloodPoisonTimer = other.bloodPoisonTimer;
        this.liverTimer = other.liverTimer;
        this.metabolismRemainder = other.metabolismRemainder;
        this.lungRemainder = other.lungRemainder;
        this.projectileCooldown = other.projectileCooldown;
        this.furnaceProgress = other.furnaceProgress;
        this.photosynthesisProgress = other.photosynthesisProgress;
        this.equipmentAugmentId = other.equipmentAugmentId;
        this.activeSlotCount = other.activeSlotCount;
        this.dormantOverflowCount = other.dormantOverflowCount;
        this.equipmentSignature = other.equipmentSignature;
        this.connectedCrystal = null;
        this.projectileQueue.clear();
        this.powerProgress.clear();
        this.powerProgress.putAll(other.powerProgress);
        this.inventory.runWithoutCallbacks(() -> this.inventory.copyFrom(other.inventory));
        this.inventory.setVisibleSlotCount(this.activeSlotCount);
        oldOrganScores.clear();
        organScores.clear();
        oldOrganPowers.clear();
        organPowers.clear();
        resolvedPowers.clear();
        projectilePayloads.clear();
        ChestCavityUtil.evaluateChestCavity(this);
    }

    public void writeToNBT(NBTTagCompound entityTag) {
        NBTTagCompound chestCavityTag = new NBTTagCompound();
        chestCavityTag.setBoolean(OPENED_TAG, opened);
        chestCavityTag.setString(TYPE_TAG, getChestCavityTypeId().toString());
        chestCavityTag.setTag(INVENTORY_TAG, inventory.writeToNbt());
        if (compatibilityId != null) {
            chestCavityTag.setUniqueId(COMPATIBILITY_ID_TAG, compatibilityId);
        }
        chestCavityTag.setInteger(HEART_TIMER_TAG, heartBleedTimer);
        chestCavityTag.setInteger(KIDNEY_TIMER_TAG, bloodPoisonTimer);
        chestCavityTag.setInteger(LIVER_TIMER_TAG, liverTimer);
        chestCavityTag.setFloat(LUNG_REMAINDER_TAG, lungRemainder);
        chestCavityTag.setFloat(METABOLISM_REMAINDER_TAG, metabolismRemainder);
        chestCavityTag.setInteger(FURNACE_PROGRESS_TAG, furnaceProgress);
        chestCavityTag.setInteger(PHOTOSYNTHESIS_PROGRESS_TAG, photosynthesisProgress);
        entityTag.setTag(ROOT_TAG, chestCavityTag);
    }

    public void readFromNBT(NBTTagCompound entityTag) {
        if (!entityTag.hasKey(ROOT_TAG, 10)) {
            ChestCavityUtil.evaluateChestCavity(this);
            return;
        }

        NBTTagCompound chestCavityTag = entityTag.getCompoundTag(ROOT_TAG);
        if (chestCavityTag.hasKey(TYPE_TAG, 8)) {
            setResolution(
                ChestCavityInstanceFactory.resolve(new ResourceLocation(chestCavityTag.getString(TYPE_TAG)), owner)
            );
        }
        this.opened = chestCavityTag.getBoolean(OPENED_TAG);
        this.compatibilityId = chestCavityTag.hasUniqueId(COMPATIBILITY_ID_TAG)
            ? chestCavityTag.getUniqueId(COMPATIBILITY_ID_TAG)
            : owner.getUniqueID();
        this.heartBleedTimer = chestCavityTag.getInteger(HEART_TIMER_TAG);
        this.bloodPoisonTimer = chestCavityTag.getInteger(KIDNEY_TIMER_TAG);
        this.liverTimer = chestCavityTag.getInteger(LIVER_TIMER_TAG);
        this.lungRemainder = chestCavityTag.getFloat(LUNG_REMAINDER_TAG);
        this.metabolismRemainder = chestCavityTag.getFloat(METABOLISM_REMAINDER_TAG);
        this.projectileCooldown = 0;
        this.furnaceProgress = chestCavityTag.getInteger(FURNACE_PROGRESS_TAG);
        this.photosynthesisProgress = chestCavityTag.getInteger(PHOTOSYNTHESIS_PROGRESS_TAG);
        this.connectedCrystal = null;
        this.projectileQueue.clear();
        this.powerProgress.clear();
        if (chestCavityTag.hasKey(INVENTORY_TAG, 9)) {
            inventory.runWithoutCallbacks(() -> inventory.readFromNbt(chestCavityTag.getTagList(INVENTORY_TAG, 10)));
        } else {
            inventory.runWithoutCallbacks(() -> inventory.copyFrom(chestCavityType.getDefaultChestCavity()));
        }
        reconcileEquipmentAugment();
        ChestCavityUtil.evaluateChestCavity(this);
    }

    @Override
    public void onInventoryChanged(IInventory ignoredInventory) {
        ChestCavityUtil.clearForbiddenSlots(this);
        ChestCavityUtil.evaluateChestCavity(this);
    }

    private void setResolution(ChestCavityResolution resolution) {
        this.resolution = resolution;
        this.chestCavityType = resolution.getType();
    }

    void setOpenedInternal(boolean opened) {
        this.opened = opened;
    }

    Map<ResourceLocation, Float> mutableOldOrganScores() {
        return oldOrganScores;
    }

    Map<ResourceLocation, Float> mutableOrganScores() {
        return organScores;
    }

    Map<ResourceLocation, Float> mutableOldOrganPowers() {
        return oldOrganPowers;
    }

    Map<ResourceLocation, Float> mutableOrganPowers() {
        return organPowers;
    }

    List<OrganOnHitContext> mutableOnHitListeners() {
        return onHitListeners;
    }

    List<ResolvedOrganPower> mutableResolvedPowers() {
        return resolvedPowers;
    }

    List<ProjectilePayloadDefinition> mutableProjectilePayloads() {
        return projectilePayloads;
    }

    int getPowerProgress(ResourceLocation powerId) {
        Integer value = powerProgress.get(powerId);
        return value == null ? 0 : value.intValue();
    }

    int addPowerProgress(ResourceLocation powerId, int amount) {
        int updated = getPowerProgress(powerId) + amount;
        powerProgress.put(powerId, Integer.valueOf(updated));
        return updated;
    }

    void setPowerProgress(ResourceLocation powerId, int value) {
        if (value <= 0) {
            powerProgress.remove(powerId);
        } else {
            powerProgress.put(powerId, Integer.valueOf(value));
        }
    }

    float getLungRemainder() {
        return lungRemainder;
    }

    float getMetabolismRemainder() {
        return metabolismRemainder;
    }

    public int getProjectileCooldown() {
        return projectileCooldown;
    }

    public void setProjectileCooldown(int projectileCooldown) {
        this.projectileCooldown = Math.max(0, projectileCooldown);
    }

    public int getFurnaceProgress() {
        return furnaceProgress;
    }

    public int incrementFurnaceProgress() {
        furnaceProgress++;
        return furnaceProgress;
    }

    public void setFurnaceProgress(int furnaceProgress) {
        this.furnaceProgress = Math.max(0, furnaceProgress);
    }

    public int getPhotosynthesisProgress() {
        return photosynthesisProgress;
    }

    public void addPhotosynthesisProgress(float photosynthesisProgress) {
        this.photosynthesisProgress += (int) photosynthesisProgress;
    }

    public void setPhotosynthesisProgress(int photosynthesisProgress) {
        this.photosynthesisProgress = Math.max(0, photosynthesisProgress);
    }

    @Nullable
    public EntityEnderCrystal getConnectedCrystal() {
        return connectedCrystal;
    }

    public void setConnectedCrystal(@Nullable EntityEnderCrystal connectedCrystal) {
        this.connectedCrystal = connectedCrystal;
    }

    public LinkedList<Consumer<EntityLivingBase>> getProjectileQueue() {
        return projectileQueue;
    }

    void setLungRemainder(float lungRemainder) {
        this.lungRemainder = lungRemainder;
    }

    void setMetabolismRemainder(float metabolismRemainder) {
        this.metabolismRemainder = metabolismRemainder;
    }

    void setCompatibilityId(UUID compatibilityId) {
        this.compatibilityId = compatibilityId;
    }

    private static String buildEquipmentSignature(ItemStack stack) {
        if (stack.isEmpty() || stack.getItem().getRegistryName() == null) {
            return "";
        }
        return stack.getItem().getRegistryName().toString() + "#" + stack.getMetadata();
    }
}
