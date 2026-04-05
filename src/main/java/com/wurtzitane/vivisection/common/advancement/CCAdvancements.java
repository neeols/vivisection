package com.wurtzitane.vivisection.common.advancement;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.wurtzitane.vivisection.Tags;
import com.wurtzitane.vivisection.common.inventory.ChestCavityInventory;
import com.wurtzitane.vivisection.common.preservation.MedicalStorageTier;
import com.wurtzitane.vivisection.common.preservation.PreservationReconciler;
import com.wurtzitane.vivisection.common.preservation.PreservationState;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ResourceLocation;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class CCAdvancements {

    public static final ResourceLocation ACTION_TRIGGER_ID = new ResourceLocation(Tags.MOD_ID, "action");

    public static final ResourceLocation ACTION_CAVITY_OPENED = action("cavity_opened");
    public static final ResourceLocation ACTION_SURGERY_MUTATED = action("surgery_mutated");
    public static final ResourceLocation ACTION_ORGAN_EXTRACTED = action("organ_extracted");
    public static final ResourceLocation ACTION_ORGAN_IMPLANTED = action("organ_implanted");
    public static final ResourceLocation ACTION_LABEL_APPLIED = action("label_applied");
    public static final ResourceLocation ACTION_LABEL_REVEALED = action("label_revealed");
    public static final ResourceLocation ACTION_CHEST_KEY_LOCKED = action("chest_key_locked");
    public static final ResourceLocation ACTION_CHEST_KEY_UNLOCKED = action("chest_key_unlocked");
    public static final ResourceLocation ACTION_CHEST_KEY_SOUL_TIED = action("chest_key_soul_tied");
    public static final ResourceLocation ACTION_TREATMENT_ANESTHESIA = action("treatment_anesthesia");
    public static final ResourceLocation ACTION_PARASITE_ENCOUNTERED = action("parasite_encountered");
    public static final ResourceLocation ACTION_PARASITE_CURED = action("parasite_cured");
    public static final ResourceLocation ACTION_STORAGE_ORGAN_BOX = action("storage_organ_box");
    public static final ResourceLocation ACTION_STORAGE_ORGAN_FRIDGE = action("storage_organ_fridge");
    public static final ResourceLocation ACTION_STORAGE_ORGAN_FREEZER = action("storage_organ_freezer");
    public static final ResourceLocation ACTION_STORAGE_GT_SUPER_FREEZER = action("storage_gt_super_freezer");
    public static final ResourceLocation ACTION_STORAGE_GT_QUANTUM_FREEZER = action("storage_gt_quantum_freezer");
    public static final ResourceLocation ACTION_PRESERVATION_ORGAN_BOX = action("preservation_organ_box");
    public static final ResourceLocation ACTION_PRESERVATION_FRIDGE = action("preservation_fridge");
    public static final ResourceLocation ACTION_PRESERVATION_FREEZER = action("preservation_freezer");
    public static final ResourceLocation ACTION_PRESERVATION_GT_SUPER_FREEZER = action("preservation_gt_super_freezer");
    public static final ResourceLocation ACTION_PRESERVATION_GT_QUANTUM_FREEZER = action("preservation_gt_quantum_freezer");
    public static final ResourceLocation ACTION_ABILITY_ACTIVATED = action("ability_activated");
    public static final ResourceLocation ACTION_AUGMENT_EQUIPPED = action("augment_equipped");

    private static final CCNamedActionTrigger ACTION_TRIGGER = new CCNamedActionTrigger(ACTION_TRIGGER_ID);
    private static final Map<ResourceLocation, String> SCRIPTED_ADVANCEMENTS = new LinkedHashMap<ResourceLocation, String>();

    private static boolean initialized;

    private CCAdvancements() {
    }

    public static synchronized void init() {
        if (initialized) {
            return;
        }
        initialized = true;
        CriteriaTriggers.register(ACTION_TRIGGER);
    }

    public static synchronized CCAdvancementOverlayManager.BuildResult buildRuntimeOverlayPack() {
        return CCAdvancementOverlayManager.buildRuntimePack(new LinkedHashMap<ResourceLocation, String>(SCRIPTED_ADVANCEMENTS));
    }

    public static synchronized CCAdvancementOverlayManager.InstallResult installServerOverlays(MinecraftServer server) {
        buildRuntimeOverlayPack();
        return CCAdvancementOverlayManager.installServerAdvancements(server);
    }

    public static synchronized void registerScriptedAdvancement(String rawId, String json) {
        ResourceLocation id = normalizeAdvancementId(rawId);
        if (json == null || json.trim().isEmpty()) {
            throw new IllegalArgumentException("Scripted Vivisection advancement " + rawId + " cannot be empty");
        }
        SCRIPTED_ADVANCEMENTS.put(id, json.trim());
    }

    public static synchronized void registerActionAdvancement(
        String rawId,
        @Nullable String rawParentId,
        String iconItemId,
        String title,
        String description,
        String rawActionId,
        @Nullable String frame,
        boolean showToast,
        boolean announceToChat,
        boolean hidden
    ) {
        ResourceLocation id = normalizeAdvancementId(rawId);
        JsonObject root = new JsonObject();
        if (rawParentId != null && !rawParentId.trim().isEmpty()) {
            root.addProperty("parent", normalizeAdvancementId(rawParentId).toString());
        }

        JsonObject display = new JsonObject();
        JsonObject icon = new JsonObject();
        icon.addProperty("item", iconItemId);
        display.add("icon", icon);
        display.add("title", literalText(title));
        display.add("description", literalText(description));
        display.addProperty("frame", normalizeFrame(frame));
        display.addProperty("show_toast", showToast);
        display.addProperty("announce_to_chat", announceToChat);
        display.addProperty("hidden", hidden);
        root.add("display", display);

        JsonObject criteria = new JsonObject();
        JsonObject criterion = new JsonObject();
        criterion.addProperty("trigger", ACTION_TRIGGER_ID.toString());
        JsonObject conditions = new JsonObject();
        conditions.addProperty("action", action(rawActionId).toString());
        criterion.add("conditions", conditions);
        criteria.add("trigger", criterion);
        root.add("criteria", criteria);

        JsonArray requirement = new JsonArray();
        requirement.add("trigger");
        JsonArray requirements = new JsonArray();
        requirements.add(requirement);
        root.add("requirements", requirements);

        SCRIPTED_ADVANCEMENTS.put(id, root.toString());
    }

    public static void triggerAction(@Nullable EntityLivingBase entity, String rawAction) {
        if (entity instanceof EntityPlayerMP) {
            triggerAction((EntityPlayerMP) entity, action(rawAction));
        }
    }

    public static void triggerAction(@Nullable EntityLivingBase entity, ResourceLocation actionId) {
        if (entity instanceof EntityPlayerMP) {
            triggerAction((EntityPlayerMP) entity, actionId);
        }
    }

    public static void triggerAction(@Nullable EntityPlayer player, ResourceLocation actionId) {
        if (player instanceof EntityPlayerMP && !player.world.isRemote) {
            triggerAction((EntityPlayerMP) player, actionId);
        }
    }

    public static void triggerAction(@Nullable EntityPlayerMP player, ResourceLocation actionId) {
        if (player == null || actionId == null || player.world.isRemote) {
            return;
        }
        ACTION_TRIGGER.trigger(player, actionId);
    }

    public static void onStorageAccess(EntityPlayer player, MedicalStorageTier tier, Iterable<ItemStack> stacks) {
        ResourceLocation storageAction = storageAction(tier);
        if (storageAction != null) {
            triggerAction(player, storageAction);
        }
        ResourceLocation preservationAction = preservationAction(tier);
        if (preservationAction != null && hasTrackedPreservedOrgan(stacks)) {
            triggerAction(player, preservationAction);
        }
    }

    public static void onStorageAccess(EntityPlayer player, MedicalStorageTier tier, IInventory inventory) {
        List<ItemStack> stacks = new ArrayList<ItemStack>(inventory.getSizeInventory());
        for (int i = 0; i < inventory.getSizeInventory(); i++) {
            stacks.add(inventory.getStackInSlot(i));
        }
        onStorageAccess(player, tier, stacks);
    }

    public static CavityInventorySnapshot capture(ChestCavityInventory inventory) {
        List<String> slotSignatures = new ArrayList<String>(inventory.physicalSize());
        Map<String, Integer> multiset = new LinkedHashMap<String, Integer>();
        for (int i = 0; i < inventory.physicalSize(); i++) {
            ItemStack stack = inventory.getPhysicalStack(i);
            String signature = signature(stack);
            slotSignatures.add(signature);
            if (!signature.isEmpty()) {
                multiset.put(
                    signature,
                    Integer.valueOf(
                        multiset.getOrDefault(signature, Integer.valueOf(0)).intValue() + Math.max(1, stack.getCount())
                    )
                );
            }
        }
        return new CavityInventorySnapshot(slotSignatures, multiset);
    }

    public static void awardCavityMutation(EntityPlayer player, CavityInventorySnapshot openingSnapshot, ChestCavityInventory current) {
        if (!(player instanceof EntityPlayerMP) || player.world.isRemote || openingSnapshot == null) {
            return;
        }
        CavityInventorySnapshot closingSnapshot = capture(current);
        if (!openingSnapshot.slotSignatures.equals(closingSnapshot.slotSignatures)) {
            triggerAction((EntityPlayerMP) player, ACTION_SURGERY_MUTATED);
        }
        if (hasCountDelta(openingSnapshot.multiset, closingSnapshot.multiset)) {
            triggerAction((EntityPlayerMP) player, ACTION_ORGAN_EXTRACTED);
        }
        if (hasCountDelta(closingSnapshot.multiset, openingSnapshot.multiset)) {
            triggerAction((EntityPlayerMP) player, ACTION_ORGAN_IMPLANTED);
        }
    }

    public static ResourceLocation action(String rawAction) {
        if (rawAction == null || rawAction.trim().isEmpty()) {
            throw new IllegalArgumentException("Vivisection advancement action id cannot be empty");
        }
        String trimmed = rawAction.trim();
        return trimmed.indexOf(':') >= 0 ? new ResourceLocation(trimmed) : new ResourceLocation(Tags.MOD_ID, trimmed);
    }

    public static Map<ResourceLocation, String> getScriptedAdvancements() {
        return Collections.unmodifiableMap(SCRIPTED_ADVANCEMENTS);
    }

    public static final class CavityInventorySnapshot {

        private final List<String> slotSignatures;
        private final Map<String, Integer> multiset;

        private CavityInventorySnapshot(List<String> slotSignatures, Map<String, Integer> multiset) {
            this.slotSignatures = slotSignatures;
            this.multiset = multiset;
        }
    }

    private static ResourceLocation normalizeAdvancementId(String rawId) {
        if (rawId == null || rawId.trim().isEmpty()) {
            throw new IllegalArgumentException("Vivisection scripted advancement id cannot be empty");
        }
        String trimmed = rawId.trim().replace('\\', '/');
        ResourceLocation id = trimmed.indexOf(':') >= 0
            ? new ResourceLocation(trimmed)
            : new ResourceLocation(Tags.MOD_ID, trimmed);
        if (id.getPath().endsWith(".json")) {
            throw new IllegalArgumentException("Vivisection scripted advancement id must not include .json: " + rawId);
        }
        return id;
    }

    private static JsonObject literalText(String text) {
        JsonObject component = new JsonObject();
        component.addProperty("text", text == null ? "" : text);
        return component;
    }

    private static String normalizeFrame(@Nullable String frame) {
        if (frame == null || frame.trim().isEmpty()) {
            return "task";
        }
        String normalized = frame.trim().toLowerCase(Locale.ROOT);
        if (!"task".equals(normalized) && !"goal".equals(normalized) && !"challenge".equals(normalized)) {
            return "task";
        }
        return normalized;
    }

    private static boolean hasTrackedPreservedOrgan(Iterable<ItemStack> stacks) {
        if (stacks == null) {
            return false;
        }
        for (ItemStack stack : stacks) {
            if (stack.isEmpty()) {
                continue;
            }
            PreservationState state = PreservationReconciler.getState(stack);
            if (state.isTracked() && state.isPreserved()) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasCountDelta(Map<String, Integer> baseline, Map<String, Integer> current) {
        for (Map.Entry<String, Integer> entry : baseline.entrySet()) {
            int currentCount = current.getOrDefault(entry.getKey(), Integer.valueOf(0)).intValue();
            if (currentCount < entry.getValue().intValue()) {
                return true;
            }
        }
        return false;
    }

    private static String signature(ItemStack stack) {
        if (stack.isEmpty()) {
            return "";
        }
        NBTTagCompound tag = new NBTTagCompound();
        stack.writeToNBT(tag);
        return tag.toString();
    }

    @Nullable
    private static ResourceLocation storageAction(MedicalStorageTier tier) {
        switch (tier) {
            case ORGAN_BOX:
                return ACTION_STORAGE_ORGAN_BOX;
            case FRIDGE:
                return ACTION_STORAGE_ORGAN_FRIDGE;
            case FREEZER:
                return ACTION_STORAGE_ORGAN_FREEZER;
            case GT_SUPER_FREEZER:
                return ACTION_STORAGE_GT_SUPER_FREEZER;
            case GT_QUANTUM_FREEZER:
                return ACTION_STORAGE_GT_QUANTUM_FREEZER;
            case NONE:
            default:
                return null;
        }
    }

    @Nullable
    private static ResourceLocation preservationAction(MedicalStorageTier tier) {
        switch (tier) {
            case ORGAN_BOX:
                return ACTION_PRESERVATION_ORGAN_BOX;
            case FRIDGE:
                return ACTION_PRESERVATION_FRIDGE;
            case FREEZER:
                return ACTION_PRESERVATION_FREEZER;
            case GT_SUPER_FREEZER:
                return ACTION_PRESERVATION_GT_SUPER_FREEZER;
            case GT_QUANTUM_FREEZER:
                return ACTION_PRESERVATION_GT_QUANTUM_FREEZER;
            case NONE:
            default:
                return null;
        }
    }
}
