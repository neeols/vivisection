package com.wurtzitane.vivisection.common.parasite;

import com.wurtzitane.vivisection.common.advancement.CCAdvancements;
import com.wurtzitane.vivisection.common.chestcavity.ChestCavityInstance;
import com.wurtzitane.vivisection.common.config.CCConfig;
import com.wurtzitane.vivisection.common.data.CCStaticData;
import com.wurtzitane.vivisection.common.data.OrganData;
import com.wurtzitane.vivisection.common.data.OrganManager;
import com.wurtzitane.vivisection.common.data.ParasiteBehavior;
import com.wurtzitane.vivisection.common.data.ParasiteDefinition;
import com.wurtzitane.vivisection.common.data.ParasiteManager;
import com.wurtzitane.vivisection.common.inventory.ChestCavityInventory;
import com.wurtzitane.vivisection.common.preservation.FreshnessBand;
import com.wurtzitane.vivisection.common.preservation.MedicalStorageTier;
import com.wurtzitane.vivisection.common.preservation.PreservationReconciler;
import com.wurtzitane.vivisection.common.preservation.PreservationState;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.MobEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextComponentTranslation;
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
    private static final String ENTRIES_TAG = "Entries";
    private static final String INITIALIZED_TAG = "Initialized";
    private static final String ID_TAG = "Id";
    private static final String PROGRESS_TAG = "Progress";
    private static final String STAGE_TAG = "Stage";
    private static final String HIDDEN_TAG = "Hidden";
    private static final String SUPPRESSED_TICKS_TAG = "SuppressedTicks";
    private static final String SUSPENDED_TAG = "Suspended";
    private static final String PAYLOAD_TAG = "Payload";

    private static final ResourceLocation ROTTEN_FOOD = new ResourceLocation("chestcavity", "rotten_food");

    private ParasiteUtil() {
    }

    public static final class ParasiteEntry {

        private final ResourceLocation id;
        private float progress;
        private int stage;
        private boolean hidden;
        private int suppressedTicks;
        private boolean suspended;
        private final NBTTagCompound payload;

        public ParasiteEntry(ResourceLocation id) {
            this(id, 0.0F, 0, false, 0, false, new NBTTagCompound());
        }

        private ParasiteEntry(
            ResourceLocation id,
            float progress,
            int stage,
            boolean hidden,
            int suppressedTicks,
            boolean suspended,
            NBTTagCompound payload
        ) {
            this.id = id;
            this.progress = progress;
            this.stage = stage;
            this.hidden = hidden;
            this.suppressedTicks = suppressedTicks;
            this.suspended = suspended;
            this.payload = payload == null ? new NBTTagCompound() : payload;
        }

        public ResourceLocation getId() {
            return id;
        }

        public float getProgress() {
            return progress;
        }

        public int getStage() {
            return stage;
        }

        public boolean isHidden() {
            return hidden;
        }

        public int getSuppressedTicks() {
            return suppressedTicks;
        }

        public boolean isSuspended() {
            return suspended;
        }

        public NBTTagCompound getPayload() {
            return payload;
        }

        public ParasiteEntry copy() {
            return new ParasiteEntry(
                this.id,
                this.progress,
                this.stage,
                this.hidden,
                this.suppressedTicks,
                this.suspended,
                this.payload.copy()
            );
        }

        private NBTTagCompound write() {
            NBTTagCompound tag = new NBTTagCompound();
            tag.setString(ID_TAG, this.id.toString());
            tag.setFloat(PROGRESS_TAG, this.progress);
            tag.setInteger(STAGE_TAG, this.stage);
            tag.setBoolean(HIDDEN_TAG, this.hidden);
            tag.setInteger(SUPPRESSED_TICKS_TAG, this.suppressedTicks);
            tag.setBoolean(SUSPENDED_TAG, this.suspended);
            if (!this.payload.isEmpty()) {
                tag.setTag(PAYLOAD_TAG, this.payload.copy());
            }
            return tag;
        }

        @Nullable
        private static ParasiteEntry read(NBTTagCompound tag) {
            if (!tag.hasKey(ID_TAG, 8)) {
                return null;
            }
            return new ParasiteEntry(
                new ResourceLocation(tag.getString(ID_TAG)),
                tag.getFloat(PROGRESS_TAG),
                tag.getInteger(STAGE_TAG),
                tag.getBoolean(HIDDEN_TAG),
                tag.getInteger(SUPPRESSED_TICKS_TAG),
                tag.getBoolean(SUSPENDED_TAG),
                tag.hasKey(PAYLOAD_TAG, 10) ? tag.getCompoundTag(PAYLOAD_TAG).copy() : new NBTTagCompound()
            );
        }
    }

    public static boolean initializeInventoryHosts(ChestCavityInstance chestCavity) {
        if (!CCConfig.INSTANCE.ENABLE_PARASITES || chestCavity == null || !canAffect(chestCavity.getOwner())) {
            return false;
        }
        ChestCavityInventory inventory = chestCavity.getInventory();
        Random random = chestCavity.getOwner().getRNG();
        boolean changed = false;
        for (int slot = 0; slot < inventory.physicalSize(); slot++) {
            ItemStack stack = inventory.getPhysicalStack(slot);
            OrganData organData = OrganManager.getEntry(stack);
            if (organData == null) {
                continue;
            }
            changed |= initializeStack(stack, organData, random, false);
            changed |= trimParasitesToCapacity(stack, organData);
        }
        return changed;
    }

    public static void onDecayConversion(ItemStack decayedStack, World world) {
        if (!CCConfig.INSTANCE.ENABLE_PARASITES || world == null || world.isRemote || decayedStack.isEmpty()) {
            return;
        }
        OrganData organData = OrganManager.getEntry(decayedStack);
        if (organData == null) {
            return;
        }
        PreservationReconciler.setContaminated(decayedStack, true);
        initializeStack(decayedStack, organData, world.rand, true);
        trimParasitesToCapacity(decayedStack, organData);
    }

    public static ItemStack onPreservationReconcile(
        ItemStack originalStack,
        ItemStack reconciledStack,
        World world,
        MedicalStorageTier storageTier
    ) {
        if (!CCConfig.INSTANCE.ENABLE_PARASITES || reconciledStack.isEmpty()) {
            return reconciledStack;
        }
        OrganData organData = OrganManager.getEntry(reconciledStack);
        if (organData == null) {
            return reconciledStack;
        }

        boolean changed = false;
        List<ParasiteEntry> entries = getParasiteEntriesMutable(reconciledStack);
        boolean suspended = PreservationReconciler.isBiologySuspended(reconciledStack);
        for (ParasiteEntry entry : entries) {
            ParasiteDefinition definition = ParasiteManager.get(entry.id);
            if (definition == null) {
                continue;
            }
            boolean shouldSuspend = suspended && definition.isSuspendInFreezer();
            if (entry.suspended != shouldSuspend) {
                entry.suspended = shouldSuspend;
                changed = true;
            }
        }

        PreservationState state = PreservationReconciler.getState(reconciledStack);
        if (CCConfig.INSTANCE.ENABLE_STORAGE_BORNE_INFECTION
            && storageTier != MedicalStorageTier.FREEZER
            && storageTier != MedicalStorageTier.GT_SUPER_FREEZER
            && storageTier != MedicalStorageTier.GT_QUANTUM_FREEZER) {
            if ((state.getFreshnessBand() == FreshnessBand.SPOILING || state.getFreshnessBand() == FreshnessBand.NECROTIC)
                && !PreservationReconciler.isContaminated(reconciledStack)
                && world.rand.nextFloat() < CCConfig.INSTANCE.STORAGE_CONTAMINATION_CHANCE) {
                PreservationReconciler.setContaminated(reconciledStack, true);
                changed = true;
            }
            if ((PreservationReconciler.isContaminated(reconciledStack) || state.getFreshnessBand() == FreshnessBand.NECROTIC)
                && trySeedStorageParasite(reconciledStack, organData, world.rand, ParasiteBehavior.FROST_MOLD)) {
                changed = true;
            }
        }

        if (trimParasitesToCapacity(reconciledStack, organData)) {
            changed = true;
        }
        if (changed) {
            setParasiteEntries(reconciledStack, entries);
        }
        return reconciledStack;
    }

    public static boolean infectFromSource(ChestCavityInstance chestCavity, ItemStack sourceStack, float chanceMultiplier) {
        if (!CCConfig.INSTANCE.ENABLE_PARASITES
            || !CCConfig.INSTANCE.ENABLE_NATURAL_PARASITE_INFECTION
            || chestCavity == null
            || sourceStack.isEmpty()
            || !canAffect(chestCavity.getOwner())) {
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
            if (infectChestCavityWith(chestCavity, parasite, random, 0.15F)) {
                CCAdvancements.triggerAction(chestCavity.getOwner(), CCAdvancements.ACTION_PARASITE_ENCOUNTERED);
                return true;
            }
        }
        return false;
    }

    public static int clearParasites(ChestCavityInstance chestCavity) {
        int cleared = 0;
        if (chestCavity == null) {
            return 0;
        }
        ChestCavityInventory inventory = chestCavity.getInventory();
        for (int i = 0; i < inventory.physicalSize(); i++) {
            ItemStack stack = inventory.getPhysicalStack(i);
            List<ParasiteEntry> entries = getParasiteEntries(stack);
            if (entries.isEmpty()) {
                continue;
            }
            cleared += entries.size();
            setParasiteEntries(stack, Collections.<ParasiteEntry>emptyList());
        }
        return cleared;
    }

    public static int treatWithNeedle(ChestCavityInstance chestCavity) {
        return applyNeedleTreatment(chestCavity);
    }

    public static boolean applyDetoxTea(ChestCavityInstance chestCavity) {
        return applyTreatment(chestCavity, TreatmentKind.DETOX);
    }

    public static boolean applyImmunosuppressant(ChestCavityInstance chestCavity) {
        return applyTreatment(chestCavity, TreatmentKind.IMMUNOSUPPRESSANT);
    }

    public static List<ParasiteEntry> getParasiteEntries(ItemStack stack) {
        List<ParasiteEntry> entries = getParasiteEntriesMutable(stack);
        if (entries.isEmpty()) {
            return Collections.emptyList();
        }
        List<ParasiteEntry> copies = new ArrayList<ParasiteEntry>(entries.size());
        for (ParasiteEntry entry : entries) {
            copies.add(entry.copy());
        }
        return Collections.unmodifiableList(copies);
    }

    public static List<ResourceLocation> getParasites(ItemStack stack) {
        List<ParasiteEntry> entries = getParasiteEntries(stack);
        if (entries.isEmpty()) {
            return Collections.emptyList();
        }
        List<ResourceLocation> ids = new ArrayList<ResourceLocation>(entries.size());
        for (ParasiteEntry entry : entries) {
            ids.add(entry.getId());
        }
        return ids;
    }

    public static int countParasites(ItemStack stack) {
        return getParasites(stack).size();
    }

    public static boolean sanitizeRecoveredOrgan(
        ItemStack stack,
        Random random,
        float removalChance,
        float progressMultiplier
    ) {
        if (stack.isEmpty()) {
            return false;
        }
        List<ParasiteEntry> entries = getParasiteEntriesMutable(stack);
        if (entries.isEmpty()) {
            return false;
        }

        boolean changed = false;
        for (int i = entries.size() - 1; i >= 0; i--) {
            ParasiteEntry entry = entries.get(i);
            ParasiteDefinition definition = ParasiteManager.get(entry.id);
            if (definition == null) {
                continue;
            }
            if (random.nextFloat() < removalChance) {
                entries.remove(i);
                changed = true;
                continue;
            }
            float updatedProgress = definition.clampProgress(entry.progress * Math.max(0.0F, progressMultiplier));
            if (updatedProgress != entry.progress) {
                entry.progress = updatedProgress;
                entry.stage = definition.resolveStage(entry.progress);
                entry.hidden = CCConfig.INSTANCE.ENABLE_HIDDEN_PARASITES && entry.stage < definition.getHiddenUntilStage();
                changed = true;
            }
        }

        if (changed) {
            setParasiteEntries(stack, entries);
        }
        return changed;
    }

    public static boolean foulRecoveredOrgan(
        ItemStack stack,
        Random random,
        float progressBonus,
        float seedChance
    ) {
        if (stack.isEmpty()) {
            return false;
        }
        OrganData organData = OrganManager.getEntry(stack);
        if (organData == null) {
            return false;
        }

        boolean changed = false;
        List<ParasiteEntry> entries = getParasiteEntriesMutable(stack);
        for (ParasiteEntry entry : entries) {
            ParasiteDefinition definition = ParasiteManager.get(entry.id);
            if (definition == null) {
                continue;
            }
            float updatedProgress = definition.clampProgress(entry.progress + Math.max(0.0F, progressBonus));
            if (updatedProgress != entry.progress) {
                entry.progress = updatedProgress;
                entry.stage = definition.resolveStage(entry.progress);
                entry.hidden = CCConfig.INSTANCE.ENABLE_HIDDEN_PARASITES && entry.stage < definition.getHiddenUntilStage();
                changed = true;
            }
        }

        if (random.nextFloat() < Math.max(0.0F, seedChance) && trySeedRecoveredParasite(stack, organData, entries, random)) {
            changed = true;
        }

        if (changed) {
            setParasiteEntries(stack, entries);
        }
        return changed;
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
        Map<ResourceLocation, Integer> counts = new LinkedHashMap<ResourceLocation, Integer>();
        if (inventory == null) {
            return counts;
        }
        int slotLimit = includeDormant ? inventory.physicalSize() : inventory.size();
        for (int i = 0; i < slotLimit; i++) {
            for (ParasiteEntry entry : getParasiteEntries(inventory.getPhysicalStack(i))) {
                counts.put(entry.getId(), Integer.valueOf(counts.getOrDefault(entry.getId(), Integer.valueOf(0)).intValue() + 1));
            }
        }
        return counts;
    }

    public static List<String> summarizeParasites(ChestCavityInventory inventory, boolean includeDormant) {
        if (inventory == null) {
            return Collections.emptyList();
        }
        Map<ResourceLocation, Integer> counts = new LinkedHashMap<ResourceLocation, Integer>();
        int concealed = 0;
        int slotLimit = includeDormant ? inventory.physicalSize() : inventory.size();
        for (int i = 0; i < slotLimit; i++) {
            for (ParasiteEntry entry : getParasiteEntries(inventory.getPhysicalStack(i))) {
                if (CCConfig.INSTANCE.ENABLE_HIDDEN_PARASITES && entry.isHidden()) {
                    concealed++;
                    continue;
                }
                counts.put(entry.getId(), Integer.valueOf(counts.getOrDefault(entry.getId(), Integer.valueOf(0)).intValue() + 1));
            }
        }
        if (counts.isEmpty() && concealed == 0) {
            return Collections.emptyList();
        }
        List<Map.Entry<ResourceLocation, Integer>> entries = new ArrayList<Map.Entry<ResourceLocation, Integer>>(counts.entrySet());
        entries.sort(Comparator.comparing(entry -> entry.getKey().toString()));
        List<String> summary = new ArrayList<String>();
        for (Map.Entry<ResourceLocation, Integer> entry : entries) {
            summary.add(entry.getKey().getPath() + " x" + entry.getValue().intValue());
        }
        if (concealed > 0) {
            summary.add("concealed x" + concealed);
        }
        return summary;
    }

    public static int getCapacityPressureSlots(ChestCavityInventory inventory) {
        if (!CCConfig.INSTANCE.ENABLE_PARASITES || !CCConfig.INSTANCE.ENABLE_CAPACITY_PRESSURE_PARASITES || inventory == null) {
            return 0;
        }
        for (int i = 0; i < inventory.physicalSize(); i++) {
            for (ParasiteEntry entry : getParasiteEntries(inventory.getPhysicalStack(i))) {
                ParasiteDefinition definition = ParasiteManager.get(entry.id);
                if (definition != null
                    && definition.getBehavior() == ParasiteBehavior.BROOD_CYST
                    && entry.stage >= 1
                    && inventory.getVisibleSlotCount() > ChestCavityInventory.BASE_ACTIVE_SIZE) {
                    return ChestCavityInventory.ROW_WIDTH;
                }
            }
        }
        return 0;
    }

    public static float applyHealingInterference(EntityLivingBase entity, ChestCavityInstance chestCavity, float healing) {
        if (!CCConfig.INSTANCE.ENABLE_PARASITES || chestCavity == null || healing <= 0.0F) {
            return healing;
        }
        float adjustedHealing = healing;
        ChestCavityInventory inventory = chestCavity.getInventory();
        for (int i = 0; i < inventory.physicalSize(); i++) {
            ItemStack stack = inventory.getPhysicalStack(i);
            List<ParasiteEntry> entries = getParasiteEntriesMutable(stack);
            boolean changed = false;
            for (ParasiteEntry entry : entries) {
                ParasiteDefinition definition = ParasiteManager.get(entry.id);
                if (definition == null) {
                    continue;
                }
                if (definition.getBehavior() == ParasiteBehavior.LEECHHEART) {
                    float siphon = 0.08F + (0.08F * entry.stage);
                    adjustedHealing *= Math.max(0.0F, 1.0F - siphon);
                    entry.progress = definition.clampProgress(entry.progress + (healing * 0.03F));
                    entry.stage = definition.resolveStage(entry.progress);
                    changed = true;
                } else if (definition.getBehavior() == ParasiteBehavior.CROWN_PARASITE && entry.stage >= 2) {
                    adjustedHealing *= 0.9F;
                }
            }
            if (changed) {
                setParasiteEntries(stack, entries);
            }
        }
        return adjustedHealing;
    }

    public static void onNutritionConsumed(EntityPlayer player, ChestCavityInstance chestCavity, ItemStack consumedStack) {
        if (!CCConfig.INSTANCE.ENABLE_PARASITES || chestCavity == null || consumedStack.isEmpty()) {
            return;
        }
        ChestCavityInventory inventory = chestCavity.getInventory();
        for (int i = 0; i < inventory.physicalSize(); i++) {
            ItemStack stack = inventory.getPhysicalStack(i);
            List<ParasiteEntry> entries = getParasiteEntriesMutable(stack);
            boolean changed = false;
            for (ParasiteEntry entry : entries) {
                ParasiteDefinition definition = ParasiteManager.get(entry.id);
                if (definition == null || entry.suspended) {
                    continue;
                }
                if (definition.getBehavior() == ParasiteBehavior.LEECHHEART) {
                    entry.progress = definition.clampProgress(entry.progress + 0.04F);
                    entry.stage = definition.resolveStage(entry.progress);
                    changed = true;
                } else if (definition.getBehavior() == ParasiteBehavior.GALL_TICKER
                    && CCStaticData.getItemTagManager().matches(ROTTEN_FOOD, consumedStack)) {
                    entry.progress = definition.clampProgress(entry.progress + 0.02F);
                    entry.stage = definition.resolveStage(entry.progress);
                    changed = true;
                }
            }
            if (changed) {
                setParasiteEntries(stack, entries);
            }
        }
    }

    public static boolean beforeAbilityActivation(ResourceLocation scoreId, ChestCavityInstance chestCavity) {
        if (!CCConfig.INSTANCE.ENABLE_PARASITES || chestCavity == null) {
            return true;
        }
        EntityLivingBase owner = chestCavity.getOwner();
        ChestCavityInventory inventory = chestCavity.getInventory();
        int strongestStage = -1;
        for (int i = 0; i < inventory.physicalSize(); i++) {
            for (ParasiteEntry entry : getParasiteEntries(inventory.getPhysicalStack(i))) {
                ParasiteDefinition definition = ParasiteManager.get(entry.id);
                if (definition != null && definition.getBehavior() == ParasiteBehavior.NERVE_MITE) {
                    strongestStage = Math.max(strongestStage, entry.stage);
                }
            }
        }
        if (strongestStage < 0) {
            return true;
        }

        float jamChance = 0.15F + (0.12F * strongestStage);
        if (owner.getRNG().nextFloat() > jamChance) {
            return true;
        }
        owner.addPotionEffect(new net.minecraft.potion.PotionEffect(MobEffects.NAUSEA, 30 + strongestStage * 20, 0, false, true));
        owner.addPotionEffect(new net.minecraft.potion.PotionEffect(MobEffects.MINING_FATIGUE, 40 + strongestStage * 20, 0, false, true));
        if (owner instanceof EntityPlayerMP) {
            ((EntityPlayerMP) owner).sendStatusMessage(
                new TextComponentTranslation("message.vivisection.parasite.nerve_mite.jam", prettify(scoreId)),
                true
            );
        }
        return false;
    }

    public static boolean tickParasites(EntityLivingBase entity, ChestCavityInstance chestCavity) {
        if (!CCConfig.INSTANCE.ENABLE_PARASITES
            || entity == null
            || chestCavity == null
            || entity.world.isRemote
            || !chestCavity.isOpened()
            || !canAffect(entity)) {
            return false;
        }

        ChestCavityInventory inventory = chestCavity.getInventory();
        boolean changed = false;
        boolean symptomsTick = entity.ticksExisted % 20 == 0;

        for (int slot = 0; slot < inventory.physicalSize(); slot++) {
            ItemStack stack = inventory.getPhysicalStack(slot);
            OrganData organData = OrganManager.getEntry(stack);
            if (organData == null) {
                continue;
            }

            List<ParasiteEntry> entries = getParasiteEntriesMutable(stack);
            if (entries.isEmpty()) {
                changed |= initializeStack(stack, organData, entity.getRNG(), false);
                continue;
            }

            boolean entryChanged = false;
            for (int i = entries.size() - 1; i >= 0; i--) {
                ParasiteEntry entry = entries.get(i);
                ParasiteDefinition definition = ParasiteManager.get(entry.id);
                if (definition == null || !CCConfig.INSTANCE.isParasiteEnabled(entry.id)) {
                    entries.remove(i);
                    entryChanged = true;
                    continue;
                }
                if (!canHostParasite(definition, organData, stack)) {
                    entries.remove(i);
                    entryChanged = true;
                    continue;
                }

                if (entry.suspended) {
                    entry.suspended = false;
                    entryChanged = true;
                }
                if (entry.suppressedTicks > 0) {
                    entry.suppressedTicks = Math.max(0, entry.suppressedTicks - 20);
                    entryChanged = true;
                } else if (symptomsTick) {
                    float oldProgress = entry.progress;
                    int oldStage = entry.stage;
                    entry.progress = definition.clampProgress(entry.progress + computeGrowth(definition, stack));
                    entry.stage = definition.resolveStage(entry.progress);
                    entry.hidden = CCConfig.INSTANCE.ENABLE_HIDDEN_PARASITES && entry.stage < definition.getHiddenUntilStage();
                    entryChanged |= oldStage != entry.stage || Math.abs(oldProgress - entry.progress) > 0.0001F;
                }

                if (symptomsTick) {
                    applySymptoms(entity, stack, slot, definition, entry);
                }
            }

            if (entryChanged) {
                setParasiteEntries(stack, entries);
                changed = true;
            }
        }

        if (CCConfig.INSTANCE.ENABLE_PARASITE_MIGRATION) {
            for (ParasiteDefinition definition : ParasiteManager.getAll().values()) {
                if (!CCConfig.INSTANCE.isParasiteEnabled(definition.getId())
                    || definition.getMoveInterval() <= 0
                    || entity.ticksExisted % definition.getMoveInterval() != 0) {
                    continue;
                }
                changed |= migrateParasite(inventory, definition);
            }
        }

        chestCavity.reconcileEquipmentAugment();
        return changed;
    }

    public static void applyParasiteModifiers(
        OrganData organData,
        ItemStack stack,
        Map<ResourceLocation, Float> organScores,
        Map<ResourceLocation, Float> organPowers,
        float stackScale
    ) {
        if (!CCConfig.INSTANCE.ENABLE_PARASITES || organData == null || stack.isEmpty()) {
            return;
        }
        for (ParasiteEntry entry : getParasiteEntries(stack)) {
            ParasiteDefinition definition = ParasiteManager.get(entry.id);
            if (definition == null || !CCConfig.INSTANCE.isParasiteEnabled(entry.id)) {
                continue;
            }
            float severity = 0.35F + (entry.stage * 0.3F);
            if (entry.suppressedTicks > 0) {
                severity *= 0.45F;
            }
            if (entry.suspended) {
                severity = 0.0F;
            }
            for (Map.Entry<ResourceLocation, Float> modifier : definition.getScoreModifiers().entrySet()) {
                addValue(organScores, modifier.getKey(), modifier.getValue().floatValue() * stackScale * severity);
            }
            for (Map.Entry<ResourceLocation, Float> modifier : definition.getPowerModifiers().entrySet()) {
                addValue(organPowers, modifier.getKey(), modifier.getValue().floatValue() * stackScale * severity);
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
            if (matchesHostTag(organData, stack, hostTag)) {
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

    private static boolean initializeStack(ItemStack stack, OrganData organData, Random random, boolean forceRottenSeeding) {
        if (stack.isEmpty()) {
            return false;
        }
        NBTTagCompound root = getRoot(stack, true);
        migrateLegacyParasites(root);
        boolean changed = false;
        if (!root.getBoolean(INITIALIZED_TAG)) {
            root.setBoolean(INITIALIZED_TAG, true);
            changed = true;
        }
        if (CCConfig.INSTANCE.ENABLE_SURGERY_TRANSFER_INFECTION
            && (forceRottenSeeding || isRottenHost(stack) || PreservationReconciler.isContaminated(stack))
            && !hasAnyParasites(stack)) {
            changed |= seedRottenOrgan(stack, organData, random);
        }
        return changed;
    }

    private static boolean seedRottenOrgan(ItemStack stack, OrganData organData, Random random) {
        List<ParasiteDefinition> candidates = new ArrayList<ParasiteDefinition>();
        for (ParasiteDefinition definition : ParasiteManager.getAll().values()) {
            if (CCConfig.INSTANCE.isParasiteEnabled(definition.getId()) && canHostParasite(definition, organData, stack)) {
                candidates.add(definition);
            }
        }
        if (candidates.isEmpty()) {
            return false;
        }

        int seedCount = Math.min(2, Math.max(1, organData.parasiteCapacity));
        List<ParasiteEntry> entries = getParasiteEntriesMutable(stack);
        for (int i = 0; i < seedCount; i++) {
            ParasiteDefinition definition = candidates.get(random.nextInt(candidates.size()));
            if (count(entries, definition.getId()) >= getHostCapacity(definition, organData, stack)) {
                continue;
            }
            ParasiteEntry entry = new ParasiteEntry(definition.getId());
            entry.progress = definition.getBehavior() == ParasiteBehavior.FROST_MOLD ? 0.35F : 0.15F;
            entry.stage = definition.resolveStage(entry.progress);
            entry.hidden = CCConfig.INSTANCE.ENABLE_HIDDEN_PARASITES && entry.stage < definition.getHiddenUntilStage();
            entries.add(entry);
        }
        setParasiteEntries(stack, entries);
        return true;
    }

    private static boolean trimParasitesToCapacity(ItemStack stack, OrganData organData) {
        List<ParasiteEntry> parasites = getParasiteEntriesMutable(stack);
        if (parasites.isEmpty()) {
            return false;
        }
        List<ParasiteEntry> trimmed = new ArrayList<ParasiteEntry>();
        for (ParasiteEntry parasite : parasites) {
            ParasiteDefinition definition = ParasiteManager.get(parasite.id);
            if (definition == null || !CCConfig.INSTANCE.isParasiteEnabled(parasite.id)) {
                continue;
            }
            if (!canHostParasite(definition, organData, stack)) {
                continue;
            }
            if (count(trimmed, parasite.id) >= getHostCapacity(definition, organData, stack)) {
                continue;
            }
            parasite.stage = definition.resolveStage(parasite.progress);
            parasite.hidden = CCConfig.INSTANCE.ENABLE_HIDDEN_PARASITES && parasite.stage < definition.getHiddenUntilStage();
            trimmed.add(parasite);
        }
        if (!sameEntries(trimmed, parasites)) {
            setParasiteEntries(stack, trimmed);
            return true;
        }
        return false;
    }

    private static boolean hasAnyParasites(ItemStack stack) {
        return !getParasiteEntriesMutable(stack).isEmpty();
    }

    private static int count(List<ParasiteEntry> parasites, ResourceLocation target) {
        int count = 0;
        for (ParasiteEntry parasite : parasites) {
            if (target.equals(parasite.id)) {
                count++;
            }
        }
        return count;
    }

    private static int applyNeedleTreatment(ChestCavityInstance chestCavity) {
        if (chestCavity == null) {
            return 0;
        }
        int removed = 0;
        ChestCavityInventory inventory = chestCavity.getInventory();
        for (int i = 0; i < inventory.physicalSize(); i++) {
            ItemStack stack = inventory.getPhysicalStack(i);
            List<ParasiteEntry> entries = getParasiteEntriesMutable(stack);
            boolean changed = false;
            for (int index = entries.size() - 1; index >= 0; index--) {
                ParasiteEntry entry = entries.get(index);
                ParasiteDefinition definition = ParasiteManager.get(entry.id);
                if (definition == null) {
                    entries.remove(index);
                    changed = true;
                    removed++;
                    continue;
                }
                if (definition.getBehavior() == ParasiteBehavior.GALL_TICKER && entry.progress > definition.getNeedleCureThreshold()) {
                    entry.progress = Math.max(0.0F, entry.progress - definition.getNeedleReduction());
                    entry.stage = definition.resolveStage(entry.progress);
                    entry.suppressedTicks = Math.max(entry.suppressedTicks, 20 * 20);
                    changed = true;
                    continue;
                }
                if (entry.progress <= definition.getNeedleCureThreshold() || definition.getBehavior() == ParasiteBehavior.LEGACY) {
                    entries.remove(index);
                    changed = true;
                    removed++;
                } else {
                    entry.progress = Math.max(0.0F, entry.progress - definition.getNeedleReduction());
                    entry.stage = definition.resolveStage(entry.progress);
                    entry.suppressedTicks = Math.max(entry.suppressedTicks, 20 * 12);
                    changed = true;
                }
            }
            if (changed) {
                setParasiteEntries(stack, entries);
            }
        }
        return removed;
    }

    private static boolean applyTreatment(ChestCavityInstance chestCavity, TreatmentKind kind) {
        if (chestCavity == null) {
            return false;
        }
        boolean changed = false;
        ChestCavityInventory inventory = chestCavity.getInventory();
        for (int i = 0; i < inventory.physicalSize(); i++) {
            ItemStack stack = inventory.getPhysicalStack(i);
            List<ParasiteEntry> entries = getParasiteEntriesMutable(stack);
            boolean slotChanged = false;
            for (ParasiteEntry entry : entries) {
                ParasiteDefinition definition = ParasiteManager.get(entry.id);
                if (definition == null) {
                    continue;
                }
                if (kind == TreatmentKind.DETOX) {
                    if (definition.getBehavior() == ParasiteBehavior.GALL_TICKER) {
                        entry.progress = Math.max(0.0F, entry.progress - definition.getDetoxReduction());
                        entry.suppressedTicks = Math.max(entry.suppressedTicks, definition.getDetoxSuppressionTicks());
                        entry.stage = definition.resolveStage(entry.progress);
                        slotChanged = true;
                    } else if (definition.getBehavior() == ParasiteBehavior.FROST_MOLD) {
                        entry.progress = Math.max(0.0F, entry.progress - (definition.getDetoxReduction() * 0.5F));
                        entry.stage = definition.resolveStage(entry.progress);
                        slotChanged = true;
                    }
                } else if (kind == TreatmentKind.IMMUNOSUPPRESSANT) {
                    entry.suppressedTicks = Math.max(entry.suppressedTicks, definition.getImmunosuppressantSuppressionTicks());
                    if (definition.getBehavior() == ParasiteBehavior.GALL_TICKER
                        || definition.getBehavior() == ParasiteBehavior.LEECHHEART
                        || definition.getBehavior() == ParasiteBehavior.CROWN_PARASITE) {
                        entry.progress = definition.clampProgress(entry.progress + definition.getImmunosuppressantGrowth());
                        entry.stage = definition.resolveStage(entry.progress);
                    }
                    slotChanged = true;
                }
                entry.hidden = CCConfig.INSTANCE.ENABLE_HIDDEN_PARASITES && entry.stage < definition.getHiddenUntilStage();
            }
            if (slotChanged) {
                setParasiteEntries(stack, entries);
                changed = true;
            }
        }
        return changed;
    }

    private static boolean infectChestCavityWith(
        ChestCavityInstance chestCavity,
        ParasiteDefinition definition,
        Random random,
        float initialProgress
    ) {
        ChestCavityInventory inventory = chestCavity.getInventory();
        List<Integer> candidateSlots = new ArrayList<Integer>();
        for (int slot = 0; slot < inventory.size(); slot++) {
            ItemStack stack = inventory.getPhysicalStack(slot);
            OrganData organData = OrganManager.getEntry(stack);
            if (organData == null || !canHostParasite(definition, organData, stack)) {
                continue;
            }
            if (count(getParasiteEntriesMutable(stack), definition.getId()) >= getHostCapacity(definition, organData, stack)) {
                continue;
            }
            candidateSlots.add(Integer.valueOf(slot));
        }
        if (candidateSlots.isEmpty()) {
            return false;
        }
        int slot = candidateSlots.get(random.nextInt(candidateSlots.size())).intValue();
        ItemStack host = inventory.getPhysicalStack(slot);
        List<ParasiteEntry> entries = getParasiteEntriesMutable(host);
        ParasiteEntry entry = new ParasiteEntry(definition.getId());
        entry.progress = definition.clampProgress(initialProgress);
        entry.stage = definition.resolveStage(entry.progress);
        entry.hidden = CCConfig.INSTANCE.ENABLE_HIDDEN_PARASITES && entry.stage < definition.getHiddenUntilStage();
        entries.add(entry);
        setParasiteEntries(host, entries);
        return true;
    }

    private static boolean trySeedStorageParasite(
        ItemStack stack,
        OrganData organData,
        Random random,
        ParasiteBehavior targetBehavior
    ) {
        for (ParasiteEntry entry : getParasiteEntriesMutable(stack)) {
            ParasiteDefinition definition = ParasiteManager.get(entry.id);
            if (definition != null && definition.getBehavior() == targetBehavior) {
                return false;
            }
        }
        for (ParasiteDefinition definition : ParasiteManager.getAll().values()) {
            if (definition.getBehavior() == targetBehavior
                && definition.isStorageBorne()
                && CCConfig.INSTANCE.isParasiteEnabled(definition.getId())
                && canHostParasite(definition, organData, stack)
                && random.nextFloat() < CCConfig.INSTANCE.STORAGE_CONTAMINATION_CHANCE) {
                List<ParasiteEntry> entries = getParasiteEntriesMutable(stack);
                ParasiteEntry entry = new ParasiteEntry(definition.getId());
                entry.progress = 0.25F;
                entry.stage = definition.resolveStage(entry.progress);
                entry.hidden = CCConfig.INSTANCE.ENABLE_HIDDEN_PARASITES && entry.stage < definition.getHiddenUntilStage();
                entries.add(entry);
                setParasiteEntries(stack, entries);
                return true;
            }
        }
        return false;
    }

    private static boolean trySeedRecoveredParasite(
        ItemStack stack,
        OrganData organData,
        List<ParasiteEntry> entries,
        Random random
    ) {
        List<ParasiteDefinition> candidates = new ArrayList<ParasiteDefinition>();
        for (ParasiteDefinition definition : ParasiteManager.getAll().values()) {
            if (!CCConfig.INSTANCE.isParasiteEnabled(definition.getId())
                || !canHostParasite(definition, organData, stack)
                || count(entries, definition.getId()) >= getHostCapacity(definition, organData, stack)) {
                continue;
            }
            candidates.add(definition);
        }
        if (candidates.isEmpty()) {
            return false;
        }

        ParasiteDefinition chosen = candidates.get(random.nextInt(candidates.size()));
        ParasiteEntry entry = new ParasiteEntry(chosen.getId());
        entry.progress = chosen.clampProgress(Math.max(0.15F, chosen.getStageOneProgress() * 0.75F));
        entry.stage = chosen.resolveStage(entry.progress);
        entry.hidden = CCConfig.INSTANCE.ENABLE_HIDDEN_PARASITES && entry.stage < chosen.getHiddenUntilStage();
        entries.add(entry);
        return true;
    }

    private static boolean migrateParasite(ChestCavityInventory inventory, ParasiteDefinition definition) {
        for (int slot = 0; slot < inventory.size(); slot++) {
            ItemStack sourceStack = inventory.getPhysicalStack(slot);
            List<ParasiteEntry> parasites = getParasiteEntriesMutable(sourceStack);
            ParasiteEntry moved = removeFirstById(parasites, definition.getId());
            if (moved == null || moved.stage <= 0) {
                continue;
            }

            int bestDestination = findBestDestination(inventory, definition, slot);
            if (bestDestination < 0 || bestDestination == slot) {
                return false;
            }

            setParasiteEntries(sourceStack, parasites);
            ItemStack destinationStack = inventory.getPhysicalStack(bestDestination);
            List<ParasiteEntry> destinationParasites = getParasiteEntriesMutable(destinationStack);
            destinationParasites.add(moved);
            setParasiteEntries(destinationStack, destinationParasites);
            return true;
        }
        return false;
    }

    private static int findBestDestination(ChestCavityInventory inventory, ParasiteDefinition definition, int sourceSlot) {
        int bestSlot = sourceSlot;
        int bestParasiteCount = Integer.MAX_VALUE;
        boolean bestPreferred = false;
        for (int slot = 0; slot < inventory.size(); slot++) {
            ItemStack stack = inventory.getPhysicalStack(slot);
            OrganData organData = OrganManager.getEntry(stack);
            if (organData == null || !canHostParasite(definition, organData, stack)) {
                continue;
            }
            int matchingCount = count(getParasiteEntriesMutable(stack), definition.getId());
            if (matchingCount >= getHostCapacity(definition, organData, stack)) {
                continue;
            }
            boolean preferred = isPreferredHost(definition, organData, stack);
            int totalParasites = countParasites(stack);
            if (slot == sourceSlot) {
                totalParasites = Math.max(0, totalParasites - 1);
            }
            if ((preferred && !bestPreferred)
                || (preferred == bestPreferred && totalParasites < bestParasiteCount)
                || (preferred == bestPreferred && totalParasites == bestParasiteCount && slot < bestSlot)) {
                bestPreferred = preferred;
                bestParasiteCount = totalParasites;
                bestSlot = slot;
            }
        }
        return bestSlot;
    }

    private static boolean isPreferredHost(ParasiteDefinition definition, OrganData organData, ItemStack stack) {
        if (definition.getPreferredHostTags().isEmpty()) {
            return false;
        }
        for (ResourceLocation tagId : definition.getPreferredHostTags()) {
            if (matchesHostTag(organData, stack, tagId)) {
                return true;
            }
        }
        return false;
    }

    private static boolean matchesHostTag(OrganData organData, ItemStack stack, ResourceLocation hostTag) {
        if (organData == null || hostTag == null) {
            return false;
        }
        if (organData.hasOrganTag(hostTag) || organData.organScores.containsKey(hostTag) || organData.powers.containsKey(hostTag)) {
            return true;
        }
        String path = hostTag.getPath();
        ResourceLocation itemId = stack.isEmpty() || stack.getItem().getRegistryName() == null
            ? null
            : stack.getItem().getRegistryName();
        String itemPath = itemId == null ? "" : itemId.getPath();
        if (itemPath.equals(path) || itemPath.endsWith("_" + path) || itemPath.contains(path + "_")) {
            return true;
        }
        switch (path) {
            case "soft_tissue":
                return matchesAnyItemPath(itemPath, "appendix", "muscle", "spleen", "liver", "kidney", "stomach", "intestine");
            case "respiratory":
            case "chest_support":
                return hasAnyScore(organData, "breath_capacity", "breath_recovery", "endurance")
                    || matchesAnyItemPath(itemPath, "lung", "gills", "funnel");
            case "aquatic":
                return hasAnyScore(organData, "water_breath", "swim_speed")
                    || organData.hasOrganTag(new ResourceLocation("chestcavity", "aquatic"))
                    || organData.hasOrganTag(new ResourceLocation("chestcavity", "guardian"))
                    || organData.hasOrganTag(new ResourceLocation("chestcavity", "cephalopod"))
                    || matchesAnyItemPath(itemPath, "gills", "squid", "guardian", "siphon", "saltwater");
            case "circulatory":
            case "blood":
                return hasAnyScore(organData, "health")
                    || matchesAnyItemPath(itemPath, "heart", "spleen", "kidney");
            case "digestive":
                return hasAnyScore(organData, "digestion", "nutrition", "metabolism")
                    || matchesAnyItemPath(itemPath, "stomach", "intestine", "caeca", "appendix");
            case "detox":
            case "detoxification":
                return hasAnyScore(organData, "detoxification", "filtration")
                    || matchesAnyItemPath(itemPath, "liver", "kidney", "filter");
            case "nervous":
            case "neural":
            case "precision":
                return hasAnyScore(organData, "nerves")
                    || !organData.powers.isEmpty()
                    || matchesAnyItemPath(itemPath, "spine", "lens", "cable", "core");
            case "muscle":
                return hasAnyScore(organData, "strength", "speed", "leaping", "swim_speed")
                    || matchesAnyItemPath(itemPath, "muscle");
            default:
                return false;
        }
    }

    private static boolean hasAnyScore(OrganData organData, String... scorePaths) {
        for (String scorePath : scorePaths) {
            if (organData.organScores.containsKey(new ResourceLocation("chestcavity", scorePath))) {
                return true;
            }
        }
        return false;
    }

    private static boolean matchesAnyItemPath(String itemPath, String... needles) {
        if (itemPath == null || itemPath.isEmpty()) {
            return false;
        }
        for (String needle : needles) {
            if (itemPath.equals(needle) || itemPath.endsWith("_" + needle) || itemPath.contains(needle + "_")) {
                return true;
            }
        }
        return false;
    }

    private static void applySymptoms(
        EntityLivingBase entity,
        ItemStack stack,
        int slot,
        ParasiteDefinition definition,
        ParasiteEntry entry
    ) {
        if (entry.suspended || entry.suppressedTicks > 0) {
            return;
        }
        switch (definition.getBehavior()) {
            case THREADWORM:
                if (entry.stage >= 1 && entity.ticksExisted % 80 == slot % 8) {
                    entity.addPotionEffect(new net.minecraft.potion.PotionEffect(MobEffects.WEAKNESS, 40, Math.max(0, entry.stage - 1), false, true));
                }
                break;
            case HOOKLUNG:
                if (entry.stage >= 1) {
                    if (entity.isInWater()) {
                        entity.setAir(Math.max(0, entity.getAir() - 6 - (entry.stage * 4)));
                    }
                    if ((entity.isSprinting() || entity.isInWater()) && entity.ticksExisted % 60 == slot % 6) {
                        entity.setSprinting(false);
                        entity.addPotionEffect(new net.minecraft.potion.PotionEffect(MobEffects.SLOWNESS, 30 + entry.stage * 10, 0, false, true));
                    }
                }
                break;
            case GALL_TICKER:
                if (entity.ticksExisted % 100 == slot % 10) {
                    entity.addPotionEffect(new net.minecraft.potion.PotionEffect(MobEffects.NAUSEA, 30 + entry.stage * 15, 0, false, true));
                    if (entry.stage >= 2) {
                        entity.addPotionEffect(new net.minecraft.potion.PotionEffect(MobEffects.POISON, 40, 0, false, true));
                    }
                }
                break;
            case FROST_MOLD:
                if (PreservationReconciler.isContaminated(stack) && entity.ticksExisted % 120 == slot % 12) {
                    entity.addPotionEffect(new net.minecraft.potion.PotionEffect(MobEffects.SLOWNESS, 30 + entry.stage * 10, 0, false, true));
                }
                break;
            case CROWN_PARASITE:
                if (entry.stage >= 1 && entity.ticksExisted % 100 == slot % 10) {
                    entity.addPotionEffect(new net.minecraft.potion.PotionEffect(MobEffects.HASTE, 60, 0, false, true));
                }
                if (entry.stage >= 3 && entity.ticksExisted % 120 == slot % 12) {
                    entity.addPotionEffect(new net.minecraft.potion.PotionEffect(MobEffects.WITHER, 40, 0, false, true));
                }
                break;
            default:
                break;
        }
    }

    private static float computeGrowth(ParasiteDefinition definition, ItemStack stack) {
        float growth = definition.getBaseGrowth();
        PreservationState state = PreservationReconciler.getState(stack);
        if (state.getFreshnessBand() == FreshnessBand.SPOILING) {
            growth *= 1.2F;
        } else if (state.getFreshnessBand() == FreshnessBand.NECROTIC || state.getFreshnessBand() == FreshnessBand.RUINED) {
            growth *= 1.45F;
        }
        if (PreservationReconciler.isContaminated(stack)) {
            growth *= 1.2F;
        }
        return growth;
    }

    private static List<ParasiteDefinition> getSourceMatchedParasites(ItemStack sourceStack) {
        List<ParasiteDefinition> matches = new ArrayList<ParasiteDefinition>();
        for (ParasiteDefinition definition : ParasiteManager.getAll().values()) {
            if (!CCConfig.INSTANCE.isParasiteEnabled(definition.getId())) {
                continue;
            }
            for (ResourceLocation sourceTag : definition.getInfectionSourceTags()) {
                if (CCStaticData.getItemTagManager().matches(sourceTag, sourceStack)) {
                    matches.add(definition);
                    break;
                }
            }
        }
        return matches;
    }

    private static boolean sameEntries(List<ParasiteEntry> left, List<ParasiteEntry> right) {
        if (left.size() != right.size()) {
            return false;
        }
        for (int i = 0; i < left.size(); i++) {
            ParasiteEntry leftEntry = left.get(i);
            ParasiteEntry rightEntry = right.get(i);
            if (!leftEntry.id.equals(rightEntry.id)
                || leftEntry.stage != rightEntry.stage
                || leftEntry.hidden != rightEntry.hidden
                || leftEntry.suppressedTicks != rightEntry.suppressedTicks
                || leftEntry.suspended != rightEntry.suspended
                || Math.abs(leftEntry.progress - rightEntry.progress) > 0.0001F
                || !leftEntry.payload.equals(rightEntry.payload)) {
                return false;
            }
        }
        return true;
    }

    private static ParasiteEntry removeFirstById(List<ParasiteEntry> parasites, ResourceLocation parasiteId) {
        for (int i = 0; i < parasites.size(); i++) {
            ParasiteEntry entry = parasites.get(i);
            if (parasiteId.equals(entry.id)) {
                parasites.remove(i);
                return entry;
            }
        }
        return null;
    }

    private static List<ParasiteEntry> getParasiteEntriesMutable(ItemStack stack) {
        if (stack.isEmpty()) {
            return Collections.emptyList();
        }
        NBTTagCompound root = getRoot(stack, true);
        migrateLegacyParasites(root);
        if (!root.hasKey(ENTRIES_TAG, 9)) {
            return new ArrayList<ParasiteEntry>();
        }
        NBTTagList entriesTag = root.getTagList(ENTRIES_TAG, 10);
        List<ParasiteEntry> entries = new ArrayList<ParasiteEntry>(entriesTag.tagCount());
        for (int i = 0; i < entriesTag.tagCount(); i++) {
            ParasiteEntry entry = ParasiteEntry.read(entriesTag.getCompoundTagAt(i));
            if (entry != null) {
                entries.add(entry);
            }
        }
        return entries;
    }

    private static void setParasiteEntries(ItemStack stack, List<ParasiteEntry> parasites) {
        if (stack.isEmpty()) {
            return;
        }
        NBTTagCompound root = getRoot(stack, true);
        setRootEntries(root, parasites);
        root.setBoolean(INITIALIZED_TAG, true);
    }

    private static void migrateLegacyParasites(NBTTagCompound root) {
        if (root.hasKey(ENTRIES_TAG, 9)) {
            return;
        }
        List<ParasiteEntry> migrated = new ArrayList<ParasiteEntry>();
        if (root.hasKey(IDS_TAG, 9)) {
            NBTTagList ids = root.getTagList(IDS_TAG, 8);
            for (int i = 0; i < ids.tagCount(); i++) {
                ParasiteEntry entry = new ParasiteEntry(new ResourceLocation(ids.getStringTagAt(i)));
                ParasiteDefinition definition = ParasiteManager.get(entry.id);
                if (definition != null) {
                    entry.stage = definition.resolveStage(entry.progress);
                    entry.hidden = CCConfig.INSTANCE.ENABLE_HIDDEN_PARASITES && entry.stage < definition.getHiddenUntilStage();
                }
                migrated.add(entry);
            }
        }
        setRootEntries(root, migrated);
    }

    private static void setRootEntries(NBTTagCompound root, List<ParasiteEntry> entries) {
        NBTTagList entriesTag = new NBTTagList();
        NBTTagList ids = new NBTTagList();
        for (ParasiteEntry entry : entries) {
            entriesTag.appendTag(entry.write());
            ids.appendTag(new NBTTagString(entry.id.toString()));
        }
        root.setTag(ENTRIES_TAG, entriesTag);
        root.setTag(IDS_TAG, ids);
    }

    private static boolean isRottenHost(ItemStack stack) {
        if (stack.isEmpty() || stack.getItem().getRegistryName() == null) {
            return false;
        }
        return stack.getItem().getRegistryName().getPath().startsWith("rotten_");
    }

    private static boolean canAffect(EntityLivingBase entity) {
        if (entity == null) {
            return false;
        }
        ResourceLocation entityId = EntityList.getKey(entity);
        if (entityId == null) {
            return true;
        }
        String fullId = entityId.toString();
        if (!CCConfig.INSTANCE.PARASITE_ENTITY_ALLOWLIST.isEmpty()
            && !CCConfig.INSTANCE.PARASITE_ENTITY_ALLOWLIST.contains(fullId)
            && !CCConfig.INSTANCE.PARASITE_ENTITY_ALLOWLIST.contains(entityId.getPath())) {
            return false;
        }
        return !CCConfig.INSTANCE.PARASITE_ENTITY_BLOCKLIST.contains(fullId)
            && !CCConfig.INSTANCE.PARASITE_ENTITY_BLOCKLIST.contains(entityId.getPath());
    }

    private static String prettify(ResourceLocation id) {
        String path = id == null ? "parasite" : id.getPath();
        StringBuilder builder = new StringBuilder(path.length());
        boolean uppercase = true;
        for (int i = 0; i < path.length(); i++) {
            char character = path.charAt(i);
            if (character == '_') {
                builder.append(' ');
                uppercase = true;
            } else if (uppercase) {
                builder.append(Character.toUpperCase(character));
                uppercase = false;
            } else {
                builder.append(character);
            }
        }
        return builder.toString();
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

    private enum TreatmentKind {
        DETOX,
        IMMUNOSUPPRESSANT
    }
}
