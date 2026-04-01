package com.wurtzitane.vivisection.common.data;

import com.wurtzitane.vivisection.common.chestcavity.ChestCavityInstance;
import com.wurtzitane.vivisection.common.chestcavity.ChestCavityUtil;
import com.wurtzitane.vivisection.common.config.CCConfig;
import com.wurtzitane.vivisection.common.init.CCOrganScores;
import com.wurtzitane.vivisection.common.inventory.ChestCavityInventory;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Random;

public abstract class AbstractChestCavityType implements ChestCavityType {

    private ResourceLocation id;
    private final Map<ResourceLocation, Float> defaultOrganScores = new LinkedHashMap<ResourceLocation, Float>();
    private final Map<ResourceLocation, Float> defaultOrganPowers = new LinkedHashMap<ResourceLocation, Float>();
    private ChestCavityInventory defaultChestCavity = new ChestCavityInventory();
    private final Map<ResourceLocation, Float> baseOrganScores = new LinkedHashMap<ResourceLocation, Float>();
    private final List<ExceptionalOrganEntry> exceptionalOrganEntries = new ArrayList<ExceptionalOrganEntry>();
    private final List<Integer> forbiddenSlots = new ArrayList<Integer>();
    private final List<ItemStack> droppableOrgans = new ArrayList<ItemStack>();
    private boolean bossChestCavity;
    private boolean playerChestCavity;
    private float dropRateMultiplier = 1.0F;

    @Override
    public ResourceLocation getId() {
        return id;
    }

    public void setId(ResourceLocation id) {
        this.id = id;
    }

    @Override
    public Map<ResourceLocation, Float> getDefaultOrganScores() {
        return Collections.unmodifiableMap(defaultOrganScores);
    }

    @Override
    public float getDefaultOrganScore(ResourceLocation scoreId) {
        Float value = defaultOrganScores.get(scoreId);
        return value == null ? 0.0F : value.floatValue();
    }

    @Override
    public Map<ResourceLocation, Float> getDefaultOrganPowers() {
        return Collections.unmodifiableMap(defaultOrganPowers);
    }

    @Override
    public float getDefaultOrganPower(ResourceLocation powerId) {
        Float value = defaultOrganPowers.get(powerId);
        return value == null ? 0.0F : value.floatValue();
    }

    @Override
    public ChestCavityInventory getDefaultChestCavity() {
        return defaultChestCavity;
    }

    public void setDefaultChestCavity(ChestCavityInventory defaultChestCavity) {
        this.defaultChestCavity = defaultChestCavity;
        refreshDroppableOrgans();
    }

    public void setBaseOrganScores(Map<ResourceLocation, Float> organScores) {
        baseOrganScores.clear();
        baseOrganScores.putAll(organScores);
    }

    public void setExceptionalOrganEntries(List<ExceptionalOrganEntry> entries) {
        exceptionalOrganEntries.clear();
        exceptionalOrganEntries.addAll(entries);
    }

    public void setForbiddenSlots(List<Integer> forbiddenSlotList) {
        forbiddenSlots.clear();
        forbiddenSlots.addAll(forbiddenSlotList);
    }

    public void setBossChestCavity(boolean bossChestCavity) {
        this.bossChestCavity = bossChestCavity;
    }

    public void setPlayerChestCavity(boolean playerChestCavity) {
        this.playerChestCavity = playerChestCavity;
    }

    public void setDropRateMultiplier(float dropRateMultiplier) {
        this.dropRateMultiplier = dropRateMultiplier;
    }

    @Override
    public boolean isSlotForbidden(int index) {
        return forbiddenSlots.contains(Integer.valueOf(index));
    }

    @Override
    public void fillChestCavityInventory(ChestCavityInventory chestCavity) {
        chestCavity.copyFrom(defaultChestCavity);
    }

    @Override
    public void setOrganCompatibility(ChestCavityInstance instance) {
        ChestCavityUtil.applyPersonalCompatibility(instance);
    }

    @Override
    public boolean isOpenable(ChestCavityInstance instance) {
        boolean weakEnough = instance.getOwner().getHealth() <= CCConfig.INSTANCE.CHEST_OPENER_ABSOLUTE_HEALTH_THRESHOLD
            || instance.getOwner().getHealth()
            <= instance.getOwner().getMaxHealth() * CCConfig.INSTANCE.CHEST_OPENER_FRACTIONAL_HEALTH_THRESHOLD;
        boolean chestVulnerable = !ChestCavityUtil.isChestObstructed(instance.getOwner());
        boolean easeOfAccess = instance.getOrganScore(CCOrganScores.EASE_OF_ACCESS) > 0.0F;
        return chestVulnerable && (easeOfAccess || weakEnough);
    }

    @Override
    public void loadBaseOrganScores(Map<ResourceLocation, Float> organScores) {
        organScores.clear();
        organScores.putAll(baseOrganScores);
    }

    @Override
    public OrganData catchExceptionalOrgan(ItemStack slot) {
        for (ExceptionalOrganEntry entry : exceptionalOrganEntries) {
            if (entry.matches(slot)) {
                OrganData organData = new OrganData();
                organData.pseudoOrgan = true;
                organData.organScores.putAll(entry.organScores);
                return organData;
            }
        }
        return null;
    }

    @Override
    public boolean isBossChestCavity() {
        return bossChestCavity;
    }

    @Override
    public boolean isPlayerChestCavity() {
        return playerChestCavity;
    }

    @Override
    public float getDropRateMultiplier() {
        return dropRateMultiplier;
    }

    @Override
    public float getHeartBleedCap() {
        return bossChestCavity ? 5.0F : Float.MAX_VALUE;
    }

    @Override
    public List<ItemStack> generateLootDrops(Random random, int looting) {
        List<ItemStack> loot = new ArrayList<ItemStack>();
        if (playerChestCavity) {
            return loot;
        }
        if (bossChestCavity) {
            generateGuaranteedOrganDrops(random, looting, loot);
            return loot;
        }
        float chance =
            (CCConfig.INSTANCE.UNIVERSAL_DONOR_RATE + (CCConfig.INSTANCE.ORGAN_BUNDLE_LOOTING_BOOST * looting))
                * dropRateMultiplier;
        if (random.nextFloat() < chance) {
            generateRareOrganDrops(random, looting, loot);
        }
        return loot;
    }

    @Override
    public void onDeath(ChestCavityInstance instance) {
        instance.getProjectileQueue().clear();
        if (instance.getConnectedCrystal() != null) {
            instance.getConnectedCrystal().setBeamTarget(null);
            instance.setConnectedCrystal(null);
        }
        if (instance.isOpened() && !(playerChestCavity && CCConfig.INSTANCE.KEEP_CHEST_CAVITY)) {
            ChestCavityUtil.dropUnboundOrgans(instance);
        }
    }

    public void refreshDefaultOrganScores() {
        ChestCavityUtil.determineDefaultOrganScores(this);
    }

    public Map<ResourceLocation, Float> getMutableDefaultOrganScores() {
        return defaultOrganScores;
    }

    public Map<ResourceLocation, Float> getMutableDefaultOrganPowers() {
        return defaultOrganPowers;
    }

    private void refreshDroppableOrgans() {
        droppableOrgans.clear();
        for (int i = 0; i < defaultChestCavity.size(); i++) {
            ItemStack stack = defaultChestCavity.getStack(i);
            if (!stack.isEmpty() && OrganManager.isTrueOrgan(stack)) {
                droppableOrgans.add(stack.copy());
            }
        }
    }

    private void generateRareOrganDrops(Random random, int looting, List<ItemStack> loot) {
        LinkedList<ItemStack> organPile = new LinkedList<ItemStack>(droppableOrgans);
        int rolls = 1 + random.nextInt(3) + random.nextInt(3);
        ChestCavityUtil.drawOrgansFromPile(organPile, rolls, random, loot);
    }

    private void generateGuaranteedOrganDrops(Random random, int looting, List<ItemStack> loot) {
        LinkedList<ItemStack> organPile = new LinkedList<ItemStack>(droppableOrgans);
        int rolls = 3 + random.nextInt(2 + looting) + random.nextInt(2 + looting);
        ChestCavityUtil.drawOrgansFromPile(organPile, rolls, random, loot);
    }

    static final class ExceptionalOrganEntry {

        private final CCDataIngredient ingredient;
        private final Map<ResourceLocation, Float> organScores;

        ExceptionalOrganEntry(CCDataIngredient ingredient, Map<ResourceLocation, Float> organScores) {
            this.ingredient = ingredient;
            this.organScores = organScores;
        }

        private boolean matches(ItemStack stack) {
            return ingredient.matches(
                stack,
                CCStaticData.getItemTagManager(),
                CCStaticData.getCompatibilityResolver(),
                new HashSet<ResourceLocation>()
            );
        }
    }
}
