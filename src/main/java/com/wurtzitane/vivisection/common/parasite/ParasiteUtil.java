package com.wurtzitane.vivisection.common.parasite;

import com.wurtzitane.vivisection.common.chestcavity.ChestCavityInstance;
import com.wurtzitane.vivisection.common.data.CCStaticData;
import com.wurtzitane.vivisection.common.data.OrganData;
import com.wurtzitane.vivisection.common.data.OrganManager;
import com.wurtzitane.vivisection.common.data.ParasiteDefinition;
import com.wurtzitane.vivisection.common.data.ParasiteManager;
import com.wurtzitane.vivisection.common.inventory.ChestCavityInventory;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public final class ParasiteUtil {

    public static final String ROOT_TAG = "VivisectionParasites";
    private static final String IDS_TAG = "Ids";
    private static final String INITIALIZED_TAG = "Initialized";

    private static final ResourceLocation ROTTEN_FOOD = new ResourceLocation("chestcavity", "rotten_food");

    private ParasiteUtil() {
    }

    public static boolean initializeInventoryHosts(ChestCavityInstance chestCavity) {
        ChestCavityInventory inventory = chestCavity.getInventory();
        Random random = chestCavity.getOwner().getRNG();
        boolean changed = false;
        for (int slot = 0; slot < inventory.physicalSize(); slot++) {
            ItemStack stack = inventory.getPhysicalStack(slot);
            OrganData organData = OrganManager.getEntry(stack);
            if (organData == null) {
                continue;
            }
            changed |= seedRottenOrgan(stack, organData, random);
            changed |= trimParasitesToCapacity(stack, organData);
        }
        return changed;
    }

    public static void onDecayConversion(ItemStack decayedStack, World world) {
        if (world == null || world.isRemote || decayedStack.isEmpty()) {
            return;
        }
        OrganData organData = OrganManager.getEntry(decayedStack);
        if (organData == null) {
            return;
        }
        seedRottenOrgan(decayedStack, organData, world.rand);
        trimParasitesToCapacity(decayedStack, organData);
    }

    public static boolean infectFromSource(ChestCavityInstance chestCavity, ItemStack sourceStack, float chanceMultiplier) {
        if (chestCavity == null || sourceStack.isEmpty()) {
            return false;
        }
        List<ParasiteDefinition> candidates = getSourceMatchedParasites(sourceStack);
        if (candidates.isEmpty()) {
            return false;
        }

        Random random = chestCavity.getOwner().getRNG();
        if (random.nextFloat() > chanceMultiplier) {
            return false;
        }

        Collections.shuffle(candidates, random);
        for (ParasiteDefinition parasite : candidates) {
            if (infectChestCavityWith(chestCavity, parasite, random)) {
                return true;
            }
        }
        return false;
    }

    public static boolean tickParasites(EntityLivingBase entity, ChestCavityInstance chestCavity) {
        if (entity == null || chestCavity == null || entity.world.isRemote || !chestCavity.isOpened()) {
            return false;
        }
        ChestCavityInventory inventory = chestCavity.getInventory();
        boolean changed = false;
        for (ParasiteDefinition definition : ParasiteManager.getAll().values()) {
            if (definition.getMoveInterval() <= 0 || entity.ticksExisted % definition.getMoveInterval() != 0) {
                continue;
            }
            changed |= migrateParasite(inventory, definition);
        }
        chestCavity.reconcileEquipmentAugment();
        return changed;
    }

    public static int clearParasites(ChestCavityInstance chestCavity) {
        int cleared = 0;
        if (chestCavity == null) {
            return 0;
        }
        ChestCavityInventory inventory = chestCavity.getInventory();
        for (int i = 0; i < inventory.physicalSize(); i++) {
            ItemStack stack = inventory.getPhysicalStack(i);
            List<ResourceLocation> parasites = getParasites(stack);
            if (parasites.isEmpty()) {
                continue;
            }
            cleared += parasites.size();
            setParasites(stack, Collections.<ResourceLocation>emptyList());
        }
        return cleared;
    }

    public static List<ResourceLocation> getParasites(ItemStack stack) {
        if (stack.isEmpty()) {
            return Collections.emptyList();
        }
        NBTTagCompound root = getRoot(stack, false);
        if (root == null || !root.hasKey(IDS_TAG, 9)) {
            return Collections.emptyList();
        }
        List<ResourceLocation> parasites = new ArrayList<ResourceLocation>();
        NBTTagList ids = root.getTagList(IDS_TAG, 8);
        for (int i = 0; i < ids.tagCount(); i++) {
            parasites.add(new ResourceLocation(ids.getStringTagAt(i)));
        }
        return parasites;
    }

    public static int countParasites(ItemStack stack) {
        return getParasites(stack).size();
    }

    public static int countParasites(ChestCavityInventory inventory, boolean includeDormant) {
        if (inventory == null) {
            return 0;
        }
        int parasiteCount = 0;
        int slotLimit = includeDormant ? inventory.physicalSize() : inventory.size();
        for (int i = 0; i < slotLimit; i++) {
            parasiteCount += countParasites(inventory.getPhysicalStack(i));
        }
        return parasiteCount;
    }

    public static Map<ResourceLocation, Integer> countParasitesByType(ChestCavityInventory inventory, boolean includeDormant) {
        if (inventory == null) {
            return Collections.emptyMap();
        }
        Map<ResourceLocation, Integer> counts = new LinkedHashMap<ResourceLocation, Integer>();
        int slotLimit = includeDormant ? inventory.physicalSize() : inventory.size();
        for (int i = 0; i < slotLimit; i++) {
            for (ResourceLocation parasiteId : getParasites(inventory.getPhysicalStack(i))) {
                counts.put(parasiteId, Integer.valueOf(counts.getOrDefault(parasiteId, Integer.valueOf(0)).intValue() + 1));
            }
        }
        return counts;
    }

    public static List<String> summarizeParasites(ChestCavityInventory inventory, boolean includeDormant) {
        Map<ResourceLocation, Integer> counts = countParasitesByType(inventory, includeDormant);
        if (counts.isEmpty()) {
            return Collections.emptyList();
        }
        List<Map.Entry<ResourceLocation, Integer>> entries = new ArrayList<Map.Entry<ResourceLocation, Integer>>(counts.entrySet());
        entries.sort(Comparator.comparing(entry -> entry.getKey().toString()));
        List<String> summary = new ArrayList<String>();
        for (Map.Entry<ResourceLocation, Integer> entry : entries) {
            summary.add(entry.getKey().getPath() + " x" + entry.getValue().intValue());
        }
        return summary;
    }

    public static void applyParasiteModifiers(
        OrganData organData,
        ItemStack stack,
        Map<ResourceLocation, Float> organScores,
        Map<ResourceLocation, Float> organPowers,
        float stackScale
    ) {
        if (organData == null || stack.isEmpty()) {
            return;
        }
        for (ResourceLocation parasiteId : getParasites(stack)) {
            ParasiteDefinition definition = ParasiteManager.get(parasiteId);
            if (definition == null) {
                continue;
            }
            for (Map.Entry<ResourceLocation, Float> entry : definition.getScoreModifiers().entrySet()) {
                addValue(organScores, entry.getKey(), entry.getValue().floatValue() * stackScale);
            }
            for (Map.Entry<ResourceLocation, Float> entry : definition.getPowerModifiers().entrySet()) {
                addValue(organPowers, entry.getKey(), entry.getValue().floatValue() * stackScale);
            }
        }
    }

    public static boolean canHostParasite(ParasiteDefinition definition, OrganData organData, ItemStack stack) {
        if (definition == null || organData == null || stack.isEmpty()) {
            return false;
        }
        if (!isRottenHost(stack) && (!organData.parasiteHost || organData.parasiteCapacity <= 0)) {
            return false;
        }
        if (definition.getHostTags().isEmpty()) {
            return true;
        }
        for (ResourceLocation hostTag : definition.getHostTags()) {
            if (organData.hasOrganTag(hostTag)) {
                return true;
            }
        }
        return false;
    }

    public static int getHostCapacity(ParasiteDefinition definition, OrganData organData, ItemStack stack) {
        if (!canHostParasite(definition, organData, stack)) {
            return 0;
        }
        if (isRottenHost(stack)) {
            return Math.max(2, Math.max(organData.parasiteCapacity, definition.getPerHostLimit()));
        }
        return Math.min(Math.max(1, organData.parasiteCapacity), Math.max(1, definition.getPerHostLimit()));
    }

    public static boolean isRottenSource(ItemStack stack) {
        return !stack.isEmpty() && CCStaticData.getItemTagManager().matches(ROTTEN_FOOD, stack);
    }

    private static boolean seedRottenOrgan(ItemStack stack, OrganData organData, Random random) {
        if (stack.isEmpty()) {
            return false;
        }
        NBTTagCompound root = getRoot(stack, true);
        if (root.getBoolean(INITIALIZED_TAG)) {
            return false;
        }
        root.setBoolean(INITIALIZED_TAG, true);
        if (!isRottenHost(stack)) {
            return true;
        }

        List<ParasiteDefinition> candidates = new ArrayList<ParasiteDefinition>();
        for (ParasiteDefinition definition : ParasiteManager.getAll().values()) {
            if (canHostParasite(definition, organData, stack)) {
                candidates.add(definition);
            }
        }
        if (candidates.isEmpty()) {
            return true;
        }

        int seedCount = Math.min(getHostCapacity(candidates.get(0), organData, stack), 2);
        List<ResourceLocation> parasites = new ArrayList<ResourceLocation>();
        for (int i = 0; i < seedCount; i++) {
            ParasiteDefinition definition = candidates.get(random.nextInt(candidates.size()));
            if (parasites.size() >= getHostCapacity(definition, organData, stack)) {
                break;
            }
            parasites.add(definition.getId());
        }
        setParasites(stack, parasites);
        return true;
    }

    private static boolean trimParasitesToCapacity(ItemStack stack, OrganData organData) {
        List<ResourceLocation> parasites = getParasites(stack);
        if (parasites.isEmpty()) {
            return false;
        }
        List<ResourceLocation> trimmed = new ArrayList<ResourceLocation>();
        for (ResourceLocation parasiteId : parasites) {
            ParasiteDefinition definition = ParasiteManager.get(parasiteId);
            if (definition == null) {
                continue;
            }
            if (!canHostParasite(definition, organData, stack)) {
                continue;
            }
            if (count(trimmed, parasiteId) >= getHostCapacity(definition, organData, stack)) {
                continue;
            }
            trimmed.add(parasiteId);
        }
        if (!trimmed.equals(parasites)) {
            setParasites(stack, trimmed);
            return true;
        }
        return false;
    }

    private static int count(List<ResourceLocation> parasites, ResourceLocation target) {
        int count = 0;
        for (ResourceLocation parasite : parasites) {
            if (target.equals(parasite)) {
                count++;
            }
        }
        return count;
    }

    private static boolean infectChestCavityWith(ChestCavityInstance chestCavity, ParasiteDefinition definition, Random random) {
        ChestCavityInventory inventory = chestCavity.getInventory();
        List<Integer> candidateSlots = new ArrayList<Integer>();
        for (int slot = 0; slot < inventory.size(); slot++) {
            ItemStack stack = inventory.getPhysicalStack(slot);
            OrganData organData = OrganManager.getEntry(stack);
            if (organData == null || !canHostParasite(definition, organData, stack)) {
                continue;
            }
            if (count(getParasites(stack), definition.getId()) >= getHostCapacity(definition, organData, stack)) {
                continue;
            }
            candidateSlots.add(Integer.valueOf(slot));
        }
        if (candidateSlots.isEmpty()) {
            return false;
        }
        int slot = candidateSlots.get(random.nextInt(candidateSlots.size())).intValue();
        ItemStack host = inventory.getPhysicalStack(slot);
        List<ResourceLocation> parasites = new ArrayList<ResourceLocation>(getParasites(host));
        parasites.add(definition.getId());
        setParasites(host, parasites);
        return true;
    }

    private static boolean migrateParasite(ChestCavityInventory inventory, ParasiteDefinition definition) {
        for (int slot = 0; slot < inventory.size(); slot++) {
            ItemStack sourceStack = inventory.getPhysicalStack(slot);
            List<ResourceLocation> parasites = new ArrayList<ResourceLocation>(getParasites(sourceStack));
            if (!parasites.remove(definition.getId())) {
                continue;
            }

            int bestDestination = findBestDestination(inventory, definition, slot);
            if (bestDestination < 0 || bestDestination == slot) {
                return false;
            }

            setParasites(sourceStack, parasites);
            ItemStack destinationStack = inventory.getPhysicalStack(bestDestination);
            List<ResourceLocation> destinationParasites = new ArrayList<ResourceLocation>(getParasites(destinationStack));
            destinationParasites.add(definition.getId());
            setParasites(destinationStack, destinationParasites);
            return true;
        }
        return false;
    }

    private static int findBestDestination(ChestCavityInventory inventory, ParasiteDefinition definition, int sourceSlot) {
        int bestSlot = sourceSlot;
        int bestParasiteCount = Integer.MAX_VALUE;
        boolean bestRotten = true;
        for (int slot = 0; slot < inventory.size(); slot++) {
            ItemStack stack = inventory.getPhysicalStack(slot);
            OrganData organData = OrganManager.getEntry(stack);
            if (organData == null || !canHostParasite(definition, organData, stack)) {
                continue;
            }
            int matchingCount = count(getParasites(stack), definition.getId());
            if (matchingCount >= getHostCapacity(definition, organData, stack)) {
                continue;
            }
            boolean rotten = isRottenHost(stack);
            int totalParasites = countParasites(stack);
            if (slot == sourceSlot) {
                totalParasites--;
                matchingCount--;
            }
            if ((bestRotten && !rotten)
                || (bestRotten == rotten && totalParasites < bestParasiteCount)
                || (bestRotten == rotten && totalParasites == bestParasiteCount && slot < bestSlot)) {
                bestRotten = rotten;
                bestParasiteCount = totalParasites;
                bestSlot = slot;
            }
        }
        return bestSlot;
    }

    private static List<ParasiteDefinition> getSourceMatchedParasites(ItemStack sourceStack) {
        List<ParasiteDefinition> matches = new ArrayList<ParasiteDefinition>();
        for (ParasiteDefinition definition : ParasiteManager.getAll().values()) {
            for (ResourceLocation sourceTag : definition.getInfectionSourceTags()) {
                if (CCStaticData.getItemTagManager().matches(sourceTag, sourceStack)) {
                    matches.add(definition);
                    break;
                }
            }
        }
        return matches;
    }

    private static void setParasites(ItemStack stack, List<ResourceLocation> parasites) {
        NBTTagCompound root = getRoot(stack, true);
        NBTTagList ids = new NBTTagList();
        for (ResourceLocation parasiteId : parasites) {
            ids.appendTag(new net.minecraft.nbt.NBTTagString(parasiteId.toString()));
        }
        root.setTag(IDS_TAG, ids);
        root.setBoolean(INITIALIZED_TAG, true);
    }

    private static boolean isRottenHost(ItemStack stack) {
        if (stack.isEmpty() || stack.getItem().getRegistryName() == null) {
            return false;
        }
        return stack.getItem().getRegistryName().getPath().startsWith("rotten_");
    }

    @Nullable
    private static NBTTagCompound getRoot(ItemStack stack, boolean create) {
        if (stack.isEmpty()) {
            return null;
        }
        NBTTagCompound tag = stack.getTagCompound();
        if (tag == null) {
            if (!create) {
                return null;
            }
            tag = new NBTTagCompound();
            stack.setTagCompound(tag);
        }
        if (!tag.hasKey(ROOT_TAG, 10)) {
            if (!create) {
                return null;
            }
            tag.setTag(ROOT_TAG, new NBTTagCompound());
        }
        return tag.getCompoundTag(ROOT_TAG);
    }

    private static void addValue(Map<ResourceLocation, Float> values, ResourceLocation id, float amount) {
        Float current = values.get(id);
        values.put(id, Float.valueOf((current == null ? 0.0F : current.floatValue()) + amount));
    }
}
