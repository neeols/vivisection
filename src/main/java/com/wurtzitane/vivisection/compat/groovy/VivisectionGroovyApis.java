package com.wurtzitane.vivisection.compat.groovy;

import com.cleanroommc.groovyscript.api.GroovyBlacklist;
import com.cleanroommc.groovyscript.api.INamed;
import com.wurtzitane.vivisection.Vivisection;
import com.wurtzitane.vivisection.common.advancement.CCAdvancements;
import com.wurtzitane.vivisection.common.corpse.CorpseDefinition;
import com.wurtzitane.vivisection.common.corpse.CorpseDefinitionManager;
import com.wurtzitane.vivisection.common.corpse.CorpseOutputEntry;
import com.wurtzitane.vivisection.common.corpse.CorpseOutputTier;
import com.wurtzitane.vivisection.common.corpse.CorpseProcessorProfile;
import com.wurtzitane.vivisection.common.corpse.CorpseRenderMode;
import com.wurtzitane.vivisection.common.config.CCConfig;
import com.wurtzitane.vivisection.common.config.VivisectionConfigData;
import com.wurtzitane.vivisection.common.data.CCItemTagManager;
import com.wurtzitane.vivisection.common.data.CCStaticData;
import com.wurtzitane.vivisection.common.data.ChestCavityTypes;
import com.wurtzitane.vivisection.common.data.DoctorTradeDefinition;
import com.wurtzitane.vivisection.common.data.DoctorTradeManager;
import com.wurtzitane.vivisection.common.data.EntityAssignmentManager;
import com.wurtzitane.vivisection.common.data.OrganManager;
import com.wurtzitane.vivisection.common.data.OrganPowerDefinition;
import com.wurtzitane.vivisection.common.data.OrganPowerManager;
import com.wurtzitane.vivisection.common.data.ParasiteDefinition;
import com.wurtzitane.vivisection.common.data.ParasiteManager;
import com.wurtzitane.vivisection.common.data.PreservationProfileManager;
import com.wurtzitane.vivisection.common.data.ProjectilePayloadDefinition;
import com.wurtzitane.vivisection.common.data.ProjectilePayloadManager;
import com.wurtzitane.vivisection.common.event.CCDoctorTradeCallbacks;
import com.wurtzitane.vivisection.common.event.CCOrganActivationListeners;
import com.wurtzitane.vivisection.common.event.CCOrganAddStatusEffectCallbacks;
import com.wurtzitane.vivisection.common.event.CCOrganFoodCallbacks;
import com.wurtzitane.vivisection.common.event.CCOrganFoodEffectCallbacks;
import com.wurtzitane.vivisection.common.event.CCOrganOnHitCallbacks;
import com.wurtzitane.vivisection.common.event.CCOrganTickCallbacks;
import com.wurtzitane.vivisection.common.event.CCOrganUpdateCallbacks;
import com.wurtzitane.vivisection.common.event.CCPreservationCallbacks;
import com.wurtzitane.vivisection.common.event.DoctorTradeListener;
import com.wurtzitane.vivisection.common.event.OrganAddStatusEffectListener;
import com.wurtzitane.vivisection.common.event.OrganFoodEffectListener;
import com.wurtzitane.vivisection.common.event.OrganFoodListener;
import com.wurtzitane.vivisection.common.event.OrganTickListener;
import com.wurtzitane.vivisection.common.event.OrganUpdateListener;
import com.wurtzitane.vivisection.common.event.PreservationListener;
import com.wurtzitane.vivisection.common.init.CCVillagers;
import com.wurtzitane.vivisection.common.preservation.MedicalStorageTier;
import com.wurtzitane.vivisection.common.preservation.PreservationProfile;
import com.wurtzitane.vivisection.common.preservation.ScriptedStorageAcceptance;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityWaterMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.common.registry.EntityEntry;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;

final class VivisectionGroovyApis {

    private VivisectionGroovyApis() {
    }

    static final class ConfigApi extends NamedProperty {

        ConfigApi() {
            super("config");
        }

        public VivisectionConfigData data() {
            return CCConfig.INSTANCE.getData();
        }

        public Object get(String path) {
            return ConfigReflection.get(CCConfig.INSTANCE.getData(), path);
        }

        public boolean set(String path, Object value) {
            boolean changed = ConfigReflection.set(CCConfig.INSTANCE.getData(), path, value);
            if (changed) {
                CCConfig.INSTANCE.reapplyCurrentData();
                CCConfig.INSTANCE.saveCanonicalJson();
            }
            return changed;
        }

        public void save() {
            CCConfig.INSTANCE.saveCanonicalJson();
        }

        public String jsonPath() {
            return CCConfig.INSTANCE.getJsonConfigFile().getAbsolutePath();
        }
    }

    static final class RegistriesApi extends NamedProperty {

        RegistriesApi() {
            super("registries", "registry");
        }

        public Map<String, ?> organs() {
            return OrganManager.getAll();
        }

        public Map<ResourceLocation, OrganPowerDefinition> organPowers() {
            return OrganPowerManager.getAll();
        }

        public Map<ResourceLocation, ProjectilePayloadDefinition> projectilePayloads() {
            return ProjectilePayloadManager.getAll();
        }

        public Map<ResourceLocation, ?> cavityTypes() {
            return ChestCavityTypes.getAll();
        }

        public Map<ResourceLocation, ResourceLocation> entityAssignments() {
            return CCStaticData.getEntityAssignmentManager().getAll();
        }

        public Map<ResourceLocation, ?> itemTags() {
            return CCStaticData.getItemTagManager().getAll();
        }

        public Map<ResourceLocation, PreservationProfile> preservationProfiles() {
            return PreservationProfileManager.getAll();
        }

        public Map<ResourceLocation, ParasiteDefinition> parasites() {
            return ParasiteManager.getAll();
        }

        public Map<String, List<DoctorTradeDefinition>> doctorTrades() {
            return DoctorTradeManager.getAll();
        }

        public Map<ResourceLocation, CorpseDefinition> corpses() {
            return CorpseDefinitionManager.getAll();
        }

        public void registerOrganPower(
            String id,
            String handler,
            int sortOrder,
            float minDisplayValue,
            float displayScale,
            boolean showWhenZero
        ) {
            ResourceLocation powerId = parseId(id);
            ResourceLocation handlerId = handler == null || handler.isEmpty() ? powerId : parseId(handler);
            OrganPowerManager.registerScripted(
                new OrganPowerDefinition(powerId, handlerId, sortOrder, minDisplayValue, displayScale, showWhenZero)
            );
            log("Registered scripted organ power {}", powerId);
        }

        public void registerProjectileStatusPayload(
            String id,
            String potionId,
            int duration,
            int amplifier,
            float chance,
            boolean allowInstant,
            boolean ambient,
            boolean showParticles
        ) {
            Potion potion = ForgeRegistries.POTIONS.getValue(parseId(potionId));
            if (potion == null) {
                throw new IllegalArgumentException("Unknown potion " + potionId);
            }
            ResourceLocation payloadId = parseId(id);
            ProjectilePayloadManager.registerScripted(
                new ProjectilePayloadDefinition(
                    payloadId,
                    ProjectilePayloadDefinition.Kind.STATUS_EFFECT,
                    potion,
                    Math.max(1, duration),
                    Math.max(0, amplifier),
                    chance,
                    allowInstant,
                    ambient,
                    showParticles
                )
            );
            log("Registered scripted projectile payload {}", payloadId);
        }

        public void registerPreservationProfile(
            String id,
            long decayTicks,
            String decayTarget,
            int decayMeta,
            boolean stable,
            boolean preserveCompatibilityTag,
            boolean preserveOwnerData
        ) {
            ResourceLocation targetId = decayTarget == null || decayTarget.isEmpty() ? null : parseId(decayTarget);
            PreservationProfile profile = new PreservationProfile(
                parseId(id),
                Math.max(0L, decayTicks),
                targetId,
                Math.max(0, decayMeta),
                stable,
                preserveCompatibilityTag,
                preserveOwnerData
            );
            PreservationProfileManager.registerScripted(profile);
            log("Registered scripted preservation profile {}", profile.getId());
        }

        public void registerEntityAssignment(String entityId, String typeId) {
            EntityAssignmentManager manager = CCStaticData.getEntityAssignmentManager();
            manager.registerScripted(parseId(entityId), parseId(typeId));
            log("Registered scripted entity assignment {} -> {}", entityId, typeId);
        }

        public void registerItemTagItem(String tagId, String itemId) {
            CCItemTagManager manager = CCStaticData.getItemTagManager();
            manager.registerScriptedExactItem(parseId(tagId), parseId(itemId));
            log("Registered scripted tag item {} += {}", tagId, itemId);
        }
    }

    static final class StorageApi extends NamedProperty {

        StorageApi() {
            super("storage");
        }

        public void allowFridgeItem(String itemId) {
            ScriptedStorageAcceptance.allowFridgeItem(parseId(itemId));
            log("Allowed scripted fridge item {}", itemId);
        }

        public void allowFreezerItem(String itemId) {
            ScriptedStorageAcceptance.allowFreezerItem(parseId(itemId));
            log("Allowed scripted freezer item {}", itemId);
        }

        public void clearScriptedAcceptance() {
            ScriptedStorageAcceptance.clear();
            log("Cleared scripted storage acceptance overrides");
        }

        public List<String> fridgeTags() {
            return CCConfig.INSTANCE.getData().storage.fridgeAcceptedTags;
        }

        public List<String> freezerTags() {
            return CCConfig.INSTANCE.getData().storage.freezerAcceptedTags;
        }

        public void addFridgeTag(String tagId) {
            addUnique(CCConfig.INSTANCE.getData().storage.fridgeAcceptedTags, tagId);
            CCConfig.INSTANCE.reapplyCurrentData();
            CCConfig.INSTANCE.saveCanonicalJson();
        }

        public void addFreezerTag(String tagId) {
            addUnique(CCConfig.INSTANCE.getData().storage.freezerAcceptedTags, tagId);
            CCConfig.INSTANCE.reapplyCurrentData();
            CCConfig.INSTANCE.saveCanonicalJson();
        }
    }

    static final class DoctorApi extends NamedProperty {

        DoctorApi() {
            super("doctor");
        }

        public void clearCareer(String career) {
            DoctorTradeManager.clearCareer(career);
            log("Cleared scripted doctor career {}", career);
        }

        public void registerBuy(
            String career,
            int level,
            String itemId,
            int count,
            int emeralds,
            int maxUses,
            int experience
        ) {
            DoctorTradeManager.registerScripted(
                new DoctorTradeDefinition(
                    career,
                    Math.max(1, level),
                    DoctorTradeDefinition.Kind.BUY,
                    stackOf(itemId, count),
                    Math.max(1, emeralds),
                    Math.max(1, maxUses),
                    Math.max(0, experience),
                    null,
                    0
                )
            );
            log("Registered scripted doctor buy trade {} {}", career, itemId);
        }

        public void registerSell(
            String career,
            int level,
            String itemId,
            int count,
            int emeralds,
            int maxUses,
            int experience
        ) {
            DoctorTradeManager.registerScripted(
                new DoctorTradeDefinition(
                    career,
                    Math.max(1, level),
                    DoctorTradeDefinition.Kind.SELL,
                    stackOf(itemId, count),
                    Math.max(1, emeralds),
                    Math.max(1, maxUses),
                    Math.max(0, experience),
                    null,
                    0
                )
            );
            log("Registered scripted doctor sell trade {} {}", career, itemId);
        }

        public void registerBook(
            String career,
            int level,
            String enchantmentId,
            int enchantmentLevel,
            int emeralds,
            int maxUses,
            int experience
        ) {
            Enchantment enchantment = ForgeRegistries.ENCHANTMENTS.getValue(parseId(enchantmentId));
            if (enchantment == null) {
                throw new IllegalArgumentException("Unknown enchantment " + enchantmentId);
            }
            DoctorTradeManager.registerScripted(
                new DoctorTradeDefinition(
                    career,
                    Math.max(1, level),
                    DoctorTradeDefinition.Kind.SELL_ENCHANTED_BOOK,
                    ItemStack.EMPTY,
                    Math.max(1, emeralds),
                    Math.max(1, maxUses),
                    Math.max(0, experience),
                    enchantment,
                    Math.max(1, enchantmentLevel)
                )
            );
            log("Registered scripted doctor book trade {} {}", career, enchantmentId);
        }

        @GroovyBlacklist
        public void rebuild() {
            CCVillagers.rebuildTrades();
        }
    }

    static final class CallbacksApi extends NamedProperty {

        CallbacksApi() {
            super("callbacks", "events");
        }

        public void onTick(OrganTickListener listener) {
            CCOrganTickCallbacks.register(listener);
        }

        public void onUpdate(OrganUpdateListener listener) {
            CCOrganUpdateCallbacks.register(listener);
        }

        public void onFood(OrganFoodListener listener) {
            CCOrganFoodCallbacks.register(listener);
        }

        public void onFoodEffect(OrganFoodEffectListener listener) {
            CCOrganFoodEffectCallbacks.register(listener);
        }

        public void onStatusAdded(OrganAddStatusEffectListener listener) {
            CCOrganAddStatusEffectCallbacks.register(listener);
        }

        public void onHit(CCOrganOnHitCallbacks.OrganOnHitScoreListener listener) {
            CCOrganOnHitCallbacks.register(listener);
        }

        public void onActivation(String scoreId, ActivationListener listener) {
            CCOrganActivationListeners.registerScripted(
                parseId(scoreId),
                (entity, chestCavity) -> listener.onActivate(entity, chestCavity)
            );
        }

        public void onPreservation(PreservationListener listener) {
            CCPreservationCallbacks.register(listener);
        }

        public void onDoctorTrade(DoctorTradeListener listener) {
            CCDoctorTradeCallbacks.register(listener);
        }
    }

    static final class AdvancementsApi extends NamedProperty {

        AdvancementsApi() {
            super("advancements", "advancement");
        }

        public void registerJson(String id, String json) {
            CCAdvancements.registerScriptedAdvancement(id, json);
            log("Registered scripted advancement {}", id);
        }

        public void registerActionAdvancement(
            String id,
            String parentId,
            String iconItemId,
            String title,
            String description,
            String actionId
        ) {
            registerActionAdvancement(id, parentId, iconItemId, title, description, actionId, "task", true, false, false);
        }

        public void registerActionAdvancement(
            String id,
            String parentId,
            String iconItemId,
            String title,
            String description,
            String actionId,
            String frame,
            boolean showToast,
            boolean announceToChat,
            boolean hidden
        ) {
            CCAdvancements.registerActionAdvancement(
                id,
                parentId,
                iconItemId,
                title,
                description,
                actionId,
                frame,
                showToast,
                announceToChat,
                hidden
            );
            log("Registered scripted action advancement {} -> {}", id, actionId);
        }

        public void triggerAction(EntityPlayer player, String actionId) {
            CCAdvancements.triggerAction(player, CCAdvancements.action(actionId));
        }

        public void triggerAction(EntityLivingBase entity, String actionId) {
            CCAdvancements.triggerAction(entity, actionId);
        }
    }

    static final class CorpsesApi extends NamedProperty {

        CorpsesApi() {
            super("corpses", "corpse");
        }

        public CorpseDefinitionBuilder corpse(String entityId) {
            ResourceLocation parsedId = parseId(entityId);
            CorpseDefinition definition = CorpseDefinitionManager.getForEntity(parsedId);
            if (definition == null) {
                definition = CorpseDefinitionManager.createAutoDefinition(parsedId);
                CorpseDefinitionManager.registerScripted(definition);
            }
            return new CorpseDefinitionBuilder(definition);
        }

        public CorpseDefinitionBuilder generateForEntity(String entityId) {
            ResourceLocation parsedId = parseId(entityId);
            CorpseDefinition definition = CorpseDefinitionManager.createAutoDefinition(parsedId);
            CorpseDefinitionManager.registerScripted(definition);
            log("Registered scripted corpse definition for {}", entityId);
            return new CorpseDefinitionBuilder(definition);
        }

        public int generateForClass(String fqcn) {
            try {
                Class<?> targetClass = Class.forName(fqcn);
                int count = 0;
                for (EntityEntry entityEntry : ForgeRegistries.ENTITIES.getValuesCollection()) {
                    if (entityEntry.getEntityClass() != null && targetClass.isAssignableFrom(entityEntry.getEntityClass())) {
                        CorpseDefinitionManager.registerScripted(CorpseDefinitionManager.createAutoDefinition(entityEntry.getRegistryName()));
                        count++;
                    }
                }
                log("Registered {} scripted corpse definitions for class {}", Integer.valueOf(count), fqcn);
                return count;
            } catch (ClassNotFoundException exception) {
                throw new IllegalArgumentException("Unknown entity class " + fqcn, exception);
            }
        }

        public int generateForNamespace(String namespace) {
            int count = 0;
            for (EntityEntry entityEntry : ForgeRegistries.ENTITIES.getValuesCollection()) {
                ResourceLocation registryName = entityEntry.getRegistryName();
                if (registryName != null && namespace.equals(registryName.getNamespace())) {
                    CorpseDefinitionManager.registerScripted(CorpseDefinitionManager.createAutoDefinition(registryName));
                    count++;
                }
            }
            log("Registered {} scripted corpse definitions for namespace {}", Integer.valueOf(count), namespace);
            return count;
        }

        public int generateForTag(String tag) {
            if (tag == null || tag.trim().isEmpty()) {
                return 0;
            }
            String normalized = tag.trim().toLowerCase(Locale.ROOT);
            if (normalized.startsWith("namespace:")) {
                return generateForNamespace(normalized.substring("namespace:".length()));
            }
            int count = 0;
            for (EntityEntry entityEntry : ForgeRegistries.ENTITIES.getValuesCollection()) {
                ResourceLocation registryName = entityEntry.getRegistryName();
                Class<? extends net.minecraft.entity.Entity> entityClass = entityEntry.getEntityClass();
                if (registryName == null || entityClass == null || !matchesTag(normalized, registryName, entityClass)) {
                    continue;
                }
                CorpseDefinitionManager.registerScripted(CorpseDefinitionManager.createAutoDefinition(registryName));
                count++;
            }
            log("Registered {} scripted corpse definitions for tag {}", Integer.valueOf(count), tag);
            return count;
        }
    }

    public static final class CorpseDefinitionBuilder {

        private ResourceLocation id;
        private ResourceLocation entityId;
        private CorpseRenderMode renderMode;
        private List<ItemStack> deterministicOutputs;
        private List<CorpseOutputEntry> rareOutputs;
        private CorpseProcessorProfile processorProfile;
        private boolean autoGenerated;

        private CorpseDefinitionBuilder(CorpseDefinition definition) {
            this.id = definition.getId();
            this.entityId = definition.getEntityId();
            this.renderMode = definition.getRenderMode();
            this.deterministicOutputs = new ArrayList<ItemStack>(definition.getDeterministicOutputs());
            this.rareOutputs = new ArrayList<CorpseOutputEntry>(definition.getRareOutputs());
            this.processorProfile = definition.getProcessorProfile();
            this.autoGenerated = definition.isAutoGenerated();
        }

        public CorpseDefinitionBuilder renderMode(String renderMode) {
            this.renderMode = renderMode == null ? this.renderMode : CorpseRenderMode.valueOf(renderMode.trim().toUpperCase(Locale.ROOT));
            return commit();
        }

        public CorpseDefinitionBuilder clearDeterministicOutputs() {
            this.deterministicOutputs.clear();
            return commit();
        }

        public CorpseDefinitionBuilder clearByproducts() {
            return clearDeterministicOutputs();
        }

        public CorpseDefinitionBuilder addDeterministicOutput(String itemId, int count) {
            this.deterministicOutputs.add(stackOf(itemId, count));
            return commit();
        }

        public CorpseDefinitionBuilder addByproduct(String itemId, int count) {
            return addDeterministicOutput(itemId, count);
        }

        public CorpseDefinitionBuilder clearRareOutputs() {
            this.rareOutputs.clear();
            return commit();
        }

        public CorpseDefinitionBuilder addRareOutput(
            String itemId,
            int count,
            int numerator,
            int denominator
        ) {
            return addRareOutput(itemId, count, numerator, denominator, false);
        }

        public CorpseDefinitionBuilder addRareOutput(
            String itemId,
            int count,
            int numerator,
            int denominator,
            boolean ultraRare
        ) {
            this.rareOutputs.add(
                new CorpseOutputEntry(
                    stackOf(itemId, count),
                    Math.max(0, numerator),
                    Math.max(1, denominator),
                    ultraRare ? CorpseOutputTier.ULTRA_RARE : CorpseOutputTier.RARE
                )
            );
            return commit();
        }

        public CorpseDefinitionBuilder processorProfile(
            int tableProcessTicks,
            int gtFreezerProcessTicks,
            int gtDissectionProcessTicks,
            int gtFreezerEuT,
            int gtDissectionEuT
        ) {
            this.processorProfile = new CorpseProcessorProfile(
                tableProcessTicks,
                gtFreezerProcessTicks,
                gtDissectionProcessTicks,
                gtFreezerEuT,
                gtDissectionEuT
            );
            return commit();
        }

        public CorpseDefinitionBuilder tableProcessTicks(int tableProcessTicks) {
            this.processorProfile = new CorpseProcessorProfile(
                Math.max(1, tableProcessTicks),
                this.processorProfile.getGtFreezerProcessTicks(),
                this.processorProfile.getGtDissectionProcessTicks(),
                this.processorProfile.getGtFreezerEuT(),
                this.processorProfile.getGtDissectionEuT()
            );
            return commit();
        }

        public CorpseDefinitionBuilder gtFreezerProfile(int processTicks, int euT) {
            this.processorProfile = new CorpseProcessorProfile(
                this.processorProfile.getTableProcessTicks(),
                Math.max(1, processTicks),
                this.processorProfile.getGtDissectionProcessTicks(),
                Math.max(1, euT),
                this.processorProfile.getGtDissectionEuT()
            );
            return commit();
        }

        public CorpseDefinitionBuilder gtDissectionProfile(int processTicks, int euT) {
            this.processorProfile = new CorpseProcessorProfile(
                this.processorProfile.getTableProcessTicks(),
                this.processorProfile.getGtFreezerProcessTicks(),
                Math.max(1, processTicks),
                this.processorProfile.getGtFreezerEuT(),
                Math.max(1, euT)
            );
            return commit();
        }

        public CorpseDefinitionBuilder resetToAuto() {
            CorpseDefinition definition = CorpseDefinitionManager.createAutoDefinition(entityId);
            this.id = definition.getId();
            this.renderMode = definition.getRenderMode();
            this.deterministicOutputs = new ArrayList<ItemStack>(definition.getDeterministicOutputs());
            this.rareOutputs = new ArrayList<CorpseOutputEntry>(definition.getRareOutputs());
            this.processorProfile = definition.getProcessorProfile();
            this.autoGenerated = true;
            return commit();
        }

        private CorpseDefinitionBuilder commit() {
            CorpseDefinitionManager.registerScripted(
                new CorpseDefinition(
                    id,
                    entityId,
                    renderMode,
                    deterministicOutputs,
                    rareOutputs,
                    processorProfile,
                    autoGenerated
                )
            );
            return this;
        }
    }

    private static boolean matchesTag(
        String normalizedTag,
        ResourceLocation registryName,
        Class<? extends net.minecraft.entity.Entity> entityClass
    ) {
        switch (normalizedTag) {
            case "player":
                return "minecraft:player".equals(registryName.toString()) || EntityPlayer.class.isAssignableFrom(entityClass);
            case "animal":
                return EntityAnimal.class.isAssignableFrom(entityClass);
            case "water":
            case "aquatic":
                return EntityWaterMob.class.isAssignableFrom(entityClass);
            case "mob":
            case "hostile":
                return EntityMob.class.isAssignableFrom(entityClass);
            case "creature":
                return EntityLivingBase.class.isAssignableFrom(entityClass)
                    && EnumCreatureType.CREATURE.getCreatureClass().isAssignableFrom(entityClass);
            case "ambient":
                return EnumCreatureType.AMBIENT.getCreatureClass().isAssignableFrom(entityClass);
            case "monster":
            case "undead":
                return EntityMob.class.isAssignableFrom(entityClass);
            default:
                return normalizedTag.equals(registryName.getNamespace()) || normalizedTag.equals(registryName.toString());
        }
    }

    private abstract static class NamedProperty implements INamed {

        private final List<String> aliases;

        private NamedProperty(String... aliases) {
            this.aliases = Collections.unmodifiableList(Arrays.asList(aliases));
        }

        @Override
        public Collection<String> getAliases() {
            return aliases;
        }
    }

    @FunctionalInterface
    interface ActivationListener {
        void onActivate(net.minecraft.entity.EntityLivingBase entity, com.wurtzitane.vivisection.common.chestcavity.ChestCavityInstance chestCavity);
    }

    private static final class ConfigReflection {

        private ConfigReflection() {
        }

        private static Object get(Object root, String path) {
            Object current = root;
            for (String segment : path.split("\\.")) {
                if (current == null) {
                    return null;
                }
                current = readField(current, segment);
            }
            return current;
        }

        private static boolean set(Object root, String path, Object value) {
            String[] segments = path.split("\\.");
            Object current = root;
            for (int i = 0; i < segments.length - 1; i++) {
                current = readField(current, segments[i]);
                if (current == null) {
                    return false;
                }
            }
            Field field = resolveField(current.getClass(), segments[segments.length - 1]);
            if (field == null) {
                return false;
            }
            try {
                field.set(current, convertValue(value, field.getType()));
                return true;
            } catch (IllegalAccessException exception) {
                throw new IllegalStateException("Failed to set Vivisection config path " + path, exception);
            }
        }

        private static Object readField(Object owner, String name) {
            Field field = resolveField(owner.getClass(), name);
            if (field == null) {
                return null;
            }
            try {
                return field.get(owner);
            } catch (IllegalAccessException exception) {
                throw new IllegalStateException("Failed to read Vivisection config field " + name, exception);
            }
        }

        private static Field resolveField(Class<?> type, String name) {
            try {
                Field field = type.getField(name);
                if (!field.isAccessible()) {
                    field.setAccessible(true);
                }
                return field;
            } catch (NoSuchFieldException exception) {
                return null;
            }
        }

        private static Object convertValue(Object value, Class<?> targetType) {
            if (value == null) {
                return null;
            }
            if (targetType.isInstance(value)) {
                return value;
            }
            if (targetType == String.class) {
                return String.valueOf(value);
            }
            if (targetType == boolean.class || targetType == Boolean.class) {
                return value instanceof Boolean ? value : Boolean.valueOf(String.valueOf(value));
            }
            if (Number.class.isAssignableFrom(targetType) || targetType.isPrimitive()) {
                Number number = value instanceof Number ? (Number) value : Double.valueOf(String.valueOf(value));
                if (targetType == int.class || targetType == Integer.class) return Integer.valueOf(number.intValue());
                if (targetType == long.class || targetType == Long.class) return Long.valueOf(number.longValue());
                if (targetType == float.class || targetType == Float.class) return Float.valueOf(number.floatValue());
                if (targetType == double.class || targetType == Double.class) return Double.valueOf(number.doubleValue());
                if (targetType == short.class || targetType == Short.class) return Short.valueOf(number.shortValue());
                if (targetType == byte.class || targetType == Byte.class) return Byte.valueOf(number.byteValue());
            }
            if (targetType.isArray()) {
                Class<?> componentType = targetType.getComponentType();
                if (value instanceof List<?>) {
                    List<?> list = (List<?>) value;
                    Object array = Array.newInstance(componentType, list.size());
                    for (int i = 0; i < list.size(); i++) {
                        Array.set(array, i, convertValue(list.get(i), componentType));
                    }
                    return array;
                }
                if (value.getClass().isArray()) {
                    int length = Array.getLength(value);
                    Object array = Array.newInstance(componentType, length);
                    for (int i = 0; i < length; i++) {
                        Array.set(array, i, convertValue(Array.get(value, i), componentType));
                    }
                    return array;
                }
            }
            return value;
        }
    }

    private static ResourceLocation parseId(String rawId) {
        return new ResourceLocation(rawId);
    }

    private static ItemStack stackOf(String itemId, int count) {
        Item item = ForgeRegistries.ITEMS.getValue(parseId(itemId));
        if (item == null) {
            throw new IllegalArgumentException("Unknown item " + itemId);
        }
        return new ItemStack(item, Math.max(1, count));
    }

    private static void addUnique(List<String> list, String value) {
        if (!list.contains(value)) {
            list.add(value);
            log("Added scripted storage tag {}", value);
        }
    }

    private static void log(String message, Object... args) {
        if (CCConfig.INSTANCE.getData().debug.logGroovyBridge) {
            Vivisection.LOGGER.info(message, args);
        }
    }
}
