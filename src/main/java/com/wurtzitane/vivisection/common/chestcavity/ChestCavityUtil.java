package com.wurtzitane.vivisection.common.chestcavity;

import com.wurtzitane.vivisection.common.advancement.CCAdvancements;
import com.wurtzitane.vivisection.common.config.CCConfig;
import com.wurtzitane.vivisection.common.data.AbstractChestCavityType;
import com.wurtzitane.vivisection.common.data.ChestCavityType;
import com.wurtzitane.vivisection.common.data.EquipmentAugmentDefinition;
import com.wurtzitane.vivisection.common.data.EquipmentAugmentManager;
import com.wurtzitane.vivisection.common.data.OrganData;
import com.wurtzitane.vivisection.common.data.OrganManager;
import com.wurtzitane.vivisection.common.data.OrganPowerDefinition;
import com.wurtzitane.vivisection.common.data.OrganPowerManager;
import com.wurtzitane.vivisection.common.data.OrganSynergyDefinition;
import com.wurtzitane.vivisection.common.data.OrganSynergyManager;
import com.wurtzitane.vivisection.common.data.ProjectilePayloadDefinition;
import com.wurtzitane.vivisection.common.data.ProjectilePayloadManager;
import com.wurtzitane.vivisection.common.event.CCOrganOnHitCallbacks;
import com.wurtzitane.vivisection.common.event.CCOrganAddStatusEffectCallbacks;
import com.wurtzitane.vivisection.common.event.CCOrganTickCallbacks;
import com.wurtzitane.vivisection.common.event.CCOrganUpdateCallbacks;
import com.wurtzitane.vivisection.common.event.OrganOnHitContext;
import com.wurtzitane.vivisection.common.event.OrganOnHitListener;
import com.wurtzitane.vivisection.common.init.CCEnchantments;
import com.wurtzitane.vivisection.common.init.CCItems;
import com.wurtzitane.vivisection.common.init.CCOrganScores;
import com.wurtzitane.vivisection.common.init.CCStatusEffects;
import com.wurtzitane.vivisection.common.inventory.ChestCavityInventory;
import com.wurtzitane.vivisection.common.inventory.ChestCavityContainer;
import com.wurtzitane.vivisection.common.inventory.ChestCavityExtractionContainer;
import com.wurtzitane.vivisection.common.inventory.ChestCavityExtractionInventory;
import com.wurtzitane.vivisection.common.parasite.ParasiteUtil;
import com.wurtzitane.vivisection.common.network.CCNetwork;
import com.wurtzitane.vivisection.common.network.ChestCavityScreenContextMessage;
import com.wurtzitane.vivisection.common.util.CCOrganUtil;
import com.wurtzitane.vivisection.common.preservation.OrganDecayUtil;
import com.wurtzitane.vivisection.common.preservation.PreservationReconciler;
import com.wurtzitane.vivisection.common.preservation.PreservationState;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.translation.I18n;
import net.minecraft.world.WorldServer;
import net.minecraft.server.MinecraftServer;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.regex.Pattern;

import javax.annotation.Nullable;

public final class ChestCavityUtil {

    public static final String COMPATIBILITY_TAG = "chestcavity:organ_compatibility";
    private static final int VANILLA_MAX_AIR = 300;
    private static final int MAX_LABEL_LENGTH = 35;
    private static final Pattern COLLAPSED_WHITESPACE = Pattern.compile("\\s+");
    private static final String LABEL_ERROR_INVALID_CHARACTER =
        "message.vivisection.chest_cavity.rename.invalid_character";
    private static final String LABEL_ERROR_INVALID_WHITESPACE =
        "message.vivisection.chest_cavity.rename.invalid_whitespace";
    private static final String LABEL_ERROR_TOO_LONG =
        "message.vivisection.chest_cavity.rename.too_long";

    private static final DecimalFormat SCORE_FORMAT =
        new DecimalFormat("0.###", DecimalFormatSymbols.getInstance(Locale.US));

    public static final class LabelMutation {

        private final String normalizedInput;
        private final String previewName;
        private final boolean noOp;
        private final boolean clearsLabel;
        private final String resultingCustomLabel;

        private LabelMutation(
            String normalizedInput,
            String previewName,
            boolean noOp,
            boolean clearsLabel,
            String resultingCustomLabel
        ) {
            this.normalizedInput = normalizedInput;
            this.previewName = previewName;
            this.noOp = noOp;
            this.clearsLabel = clearsLabel;
            this.resultingCustomLabel = resultingCustomLabel;
        }

        public String getNormalizedInput() {
            return normalizedInput;
        }

        public String getPreviewName() {
            return previewName;
        }

        public boolean isNoOp() {
            return noOp;
        }

        public boolean clearsLabel() {
            return clearsLabel;
        }

        public boolean setsCustomLabel() {
            return !noOp && !clearsLabel && resultingCustomLabel != null;
        }

        public String getResultingCustomLabel() {
            return resultingCustomLabel;
        }
    }

    public enum LabelActionKind {
        INVALID,
        NO_OP,
        RENAME,
        RESET
    }

    public static final class LabelValidationResult {

        private final String rawInput;
        private final String normalizedInput;
        private final String previewName;
        private final LabelActionKind actionKind;
        private final List<Integer> invalidCharacterIndices;
        @Nullable
        private final String errorTranslationKey;
        private final boolean commitAllowed;
        @Nullable
        private final String resultingCustomLabel;

        private LabelValidationResult(
            String rawInput,
            String normalizedInput,
            String previewName,
            LabelActionKind actionKind,
            List<Integer> invalidCharacterIndices,
            @Nullable String errorTranslationKey,
            boolean commitAllowed,
            @Nullable String resultingCustomLabel
        ) {
            this.rawInput = rawInput;
            this.normalizedInput = normalizedInput;
            this.previewName = previewName;
            this.actionKind = actionKind;
            this.invalidCharacterIndices = invalidCharacterIndices;
            this.errorTranslationKey = errorTranslationKey;
            this.commitAllowed = commitAllowed;
            this.resultingCustomLabel = resultingCustomLabel;
        }

        public String getRawInput() {
            return rawInput;
        }

        public String getNormalizedInput() {
            return normalizedInput;
        }

        public String getPreviewName() {
            return previewName;
        }

        public LabelActionKind getActionKind() {
            return actionKind;
        }

        public List<Integer> getInvalidCharacterIndices() {
            return invalidCharacterIndices;
        }

        @Nullable
        public String getErrorTranslationKey() {
            return errorTranslationKey;
        }

        public boolean isCommitAllowed() {
            return commitAllowed;
        }

        public boolean isNoOp() {
            return actionKind == LabelActionKind.NO_OP;
        }

        public boolean clearsLabel() {
            return actionKind == LabelActionKind.RESET;
        }

        public boolean setsCustomLabel() {
            return actionKind == LabelActionKind.RENAME && resultingCustomLabel != null;
        }

        @Nullable
        public String getResultingCustomLabel() {
            return resultingCustomLabel;
        }
    }

    private ChestCavityUtil() {
    }

    public static boolean isEffectivelyOpened(ChestCavityInstance chestCavity) {
        return chestCavity.isOpened() || !chestCavity.getChestCavityType().isPlayerChestCavity();
    }

    public static boolean isChestObstructed(EntityLivingBase entity) {
        if (entity == null) {
            return false;
        }
        ItemStack chestStack = getChestEquipmentSafely(entity);
        if (chestStack.isEmpty()) {
            return false;
        }
        EquipmentAugmentDefinition augment = EquipmentAugmentManager.resolve(chestStack, EntityEquipmentSlot.CHEST);
        return augment == null || augment.isObstructsOpening();
    }

    /**
     * Vivisection attaches chest-cavity instances during {@link EntityLivingBase}
     * construction, before {@link net.minecraft.entity.player.EntityPlayer} has its
     * profile-backed display name fully initialized.
     */
    @Nullable
    public static String tryGetEntityDisplayName(EntityLivingBase entity) {
        if (entity == null) {
            return null;
        }
        try {
            ITextComponent displayName = entity.getDisplayName();
            if (displayName == null) {
                return null;
            }
            String unformatted = displayName.getUnformattedText();
            if (unformatted == null) {
                return null;
            }
            String normalized = COLLAPSED_WHITESPACE.matcher(unformatted).replaceAll(" ").trim();
            return normalized.isEmpty() ? null : normalized;
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    @Nullable
    public static String tryBuildDefaultChestCavityDisplayName(EntityLivingBase entity) {
        String entityDisplayName = tryGetEntityDisplayName(entity);
        if (entityDisplayName == null) {
            return null;
        }
        return I18n.translateToLocalFormatted(
            "container.vivisection.chest_cavity.target",
            entityDisplayName
        );
    }

    public static String buildDefaultChestCavityDisplayName(EntityLivingBase entity) {
        String displayName = tryBuildDefaultChestCavityDisplayName(entity);
        return displayName == null
            ? I18n.translateToLocal("container.vivisection.chest_cavity")
            : displayName;
    }

    public static String buildChestCavityTitle(EntityLivingBase entity) {
        return buildDefaultChestCavityDisplayName(entity);
    }

    public static String buildChestCavityExtractionTitle(EntityLivingBase entity) {
        return buildChestCavityExtractionTitle(entity, buildDefaultChestCavityDisplayName(entity), false);
    }

    public static String buildChestCavityExtractionTitle(
        EntityLivingBase entity,
        String effectiveDisplayName,
        boolean customLabel
    ) {
        String entityDisplayName = tryGetEntityDisplayName(entity);
        return customLabel
            ? I18n.translateToLocalFormatted("container.vivisection.chest_cavity_extraction.custom", effectiveDisplayName)
            : I18n.translateToLocalFormatted(
                "container.vivisection.chest_cavity_extraction.target",
                entityDisplayName == null
                    ? I18n.translateToLocal("container.vivisection.chest_cavity")
                    : entityDisplayName
            );
    }

    public static String normalizeCavityLabelInput(String rawInput) {
        if (rawInput == null) {
            return "";
        }
        StringBuilder builder = new StringBuilder(rawInput.length());
        for (int i = 0; i < rawInput.length(); i++) {
            char character = rawInput.charAt(i);
            if (character == '\u00A7') {
                continue;
            }
            if (Character.isISOControl(character)) {
                if (Character.isWhitespace(character)) {
                    builder.append(' ');
                }
                continue;
            }
            if (Character.isWhitespace(character)) {
                builder.append(' ');
            } else {
                builder.append(character);
            }
        }
        String normalized = COLLAPSED_WHITESPACE.matcher(builder.toString()).replaceAll(" ").trim();
        if (normalized.length() > MAX_LABEL_LENGTH) {
            normalized = normalized.substring(0, MAX_LABEL_LENGTH).trim();
        }
        return normalized;
    }

    public static String buildCavityLabelPreview(String rawInput, String fallbackDisplayName) {
        return analyzeLabelInput(rawInput, fallbackDisplayName, null, fallbackDisplayName).getPreviewName();
    }

    public static LabelMutation resolveLabelMutation(ChestCavityInstance chestCavity, String rawInput) {
        LabelValidationResult analysis = analyzeLabelInput(chestCavity, rawInput);
        return new LabelMutation(
            analysis.getNormalizedInput(),
            analysis.getPreviewName(),
            !analysis.isCommitAllowed(),
            analysis.clearsLabel(),
            analysis.getResultingCustomLabel()
        );
    }

    public static LabelValidationResult analyzeLabelInput(ChestCavityInstance chestCavity, String rawInput) {
        return analyzeLabelInput(
            rawInput,
            buildDefaultChestCavityDisplayName(chestCavity.getOwner()),
            chestCavity.getCustomLabel(),
            chestCavity.getEffectiveDisplayName()
        );
    }

    public static LabelValidationResult analyzeLabelInput(
        String rawInput,
        String defaultDisplayName,
        @Nullable String currentCustomLabel,
        String currentEffectiveDisplayName
    ) {
        String safeRawInput = rawInput == null ? "" : rawInput;
        String safeDefaultDisplayName = defaultDisplayName == null ? "" : defaultDisplayName;
        String safeCurrentEffectiveName = currentEffectiveDisplayName == null || currentEffectiveDisplayName.isEmpty()
            ? safeDefaultDisplayName
            : currentEffectiveDisplayName;
        String safeCurrentCustomLabel = currentCustomLabel == null || currentCustomLabel.isEmpty()
            ? null
            : currentCustomLabel;

        if (safeRawInput.equals(safeDefaultDisplayName)) {
            boolean canReset = safeCurrentCustomLabel != null;
            return new LabelValidationResult(
                safeRawInput,
                safeRawInput,
                safeDefaultDisplayName,
                canReset ? LabelActionKind.RESET : LabelActionKind.NO_OP,
                Collections.emptyList(),
                canReset ? null : "message.vivisection.chest_cavity.rename.unchanged",
                canReset,
                null
            );
        }

        LabelNormalizationAnalysis normalization = analyzeLabelNormalization(safeRawInput);
        if (!normalization.invalidCharacterIndices.isEmpty()) {
            return new LabelValidationResult(
                safeRawInput,
                normalization.normalizedInput,
                normalization.normalizedInput.isEmpty()
                    ? safeDefaultDisplayName
                    : normalization.normalizedInput,
                LabelActionKind.INVALID,
                Collections.unmodifiableList(new ArrayList<Integer>(normalization.invalidCharacterIndices)),
                normalization.errorTranslationKey,
                false,
                null
            );
        }

        if (normalization.normalizedInput.isEmpty() || normalization.normalizedInput.equals(safeDefaultDisplayName)) {
            boolean canReset = safeCurrentCustomLabel != null;
            return new LabelValidationResult(
                safeRawInput,
                normalization.normalizedInput,
                safeDefaultDisplayName,
                canReset ? LabelActionKind.RESET : LabelActionKind.NO_OP,
                Collections.emptyList(),
                canReset ? null : "message.vivisection.chest_cavity.rename.unchanged",
                canReset,
                null
            );
        }

        boolean noOp = safeCurrentCustomLabel != null
            ? safeCurrentCustomLabel.equals(normalization.normalizedInput)
            : safeCurrentEffectiveName.equals(normalization.normalizedInput);
        return new LabelValidationResult(
            safeRawInput,
            normalization.normalizedInput,
            normalization.normalizedInput,
            noOp ? LabelActionKind.NO_OP : LabelActionKind.RENAME,
            Collections.emptyList(),
            noOp ? "message.vivisection.chest_cavity.rename.unchanged" : null,
            !noOp,
            noOp ? safeCurrentCustomLabel : normalization.normalizedInput
        );
    }

    public static List<ITextComponent> buildInspectionLines(ChestCavityInstance chestCavity) {
        return buildInspectionLines(buildDisplaySnapshot(chestCavity));
    }

    public static List<ITextComponent> buildIdentifierInspectionLines(ChestCavityInstance chestCavity) {
        return buildIdentifierInspectionLines(buildDisplaySnapshot(chestCavity));
    }

    public static List<ITextComponent> buildInspectionLines(ChestCavityDisplaySnapshot snapshot) {
        List<ITextComponent> lines = new ArrayList<ITextComponent>();
        lines.add(new TextComponentTranslation(
            "message.vivisection.chest_cavity.inspect.cavity",
            snapshot.getEffectiveDisplayName()
        ));
        lines.add(new TextComponentTranslation(
            "message.vivisection.chest_cavity.inspect.label",
            new TextComponentTranslation(
                snapshot.hasCustomLabel()
                    ? "message.vivisection.chest_cavity.inspect.label.custom"
                    : "message.vivisection.chest_cavity.inspect.label.default"
            )
        ));
        lines.add(new TextComponentTranslation(
            "message.vivisection.chest_cavity.inspect.access",
            new TextComponentTranslation(
                snapshot.isChestLocked()
                    ? "message.vivisection.chest_cavity.inspect.access.locked"
                    : "message.vivisection.chest_cavity.inspect.access.editable"
            )
        ));
        appendMarkedByLine(lines, snapshot);
        return lines;
    }

    public static List<ITextComponent> buildIdentifierInspectionLines(ChestCavityDisplaySnapshot snapshot) {
        List<ITextComponent> lines = new ArrayList<ITextComponent>();
        lines.add(new TextComponentTranslation(
            "message.vivisection.chest_cavity.inspect.cavity",
            snapshot.getEffectiveDisplayName()
        ));
        lines.add(new TextComponentTranslation(
            "message.vivisection.chest_cavity.inspect.label",
            new TextComponentTranslation(
                snapshot.hasCustomLabel()
                    ? "message.vivisection.chest_cavity.inspect.label.custom"
                    : "message.vivisection.chest_cavity.inspect.label.default"
            )
        ));
        appendMarkedByLine(lines, snapshot);
        return lines;
    }

    private static void appendMarkedByLine(List<ITextComponent> lines, ChestCavityDisplaySnapshot snapshot) {
        switch (snapshot.getLabelAuthorState()) {
            case REVEALED:
                lines.add(new TextComponentTranslation(
                    "message.vivisection.chest_cavity.inspect.marked_by",
                    snapshot.getLabelAuthorName()
                ));
                break;
            case CONCEALED:
                lines.add(new TextComponentTranslation(
                    "message.vivisection.chest_cavity.inspect.marked_by",
                    new TextComponentTranslation("message.vivisection.chest_cavity.inspect.author.concealed")
                ));
                break;
            case NONE:
            default:
                lines.add(new TextComponentTranslation(
                    "message.vivisection.chest_cavity.inspect.marked_by",
                    new TextComponentTranslation("message.vivisection.chest_cavity.inspect.author.none")
                ));
                break;
        }
    }

    public static ChestCavityDisplaySnapshot buildDisplaySnapshot(ChestCavityInstance chestCavity) {
        return buildDisplaySnapshot(
            chestCavity.getChestCavityType(),
            chestCavity.getCompatibilityId(),
            snapshotInventory(chestCavity.getInventory()),
            chestCavity.getInventory().size(),
            chestCavity.getEquipmentAugmentId(),
            chestCavity.getEffectiveDisplayName(),
            chestCavity.hasCustomLabel(),
            chestCavity.isChestLocked(),
            chestCavity.hasLabelAuthor()
                ? (chestCavity.isLabelAuthorRevealed()
                    ? ChestCavityDisplaySnapshot.LabelAuthorState.REVEALED
                    : ChestCavityDisplaySnapshot.LabelAuthorState.CONCEALED)
                : ChestCavityDisplaySnapshot.LabelAuthorState.NONE,
            chestCavity.isLabelAuthorRevealed() && chestCavity.getLabelAuthorName() != null
                ? chestCavity.getLabelAuthorName()
                : ""
        );
    }

    public static void syncOpenScreenContexts(ChestCavityInstance chestCavity) {
        if (!(chestCavity.getOwner().world instanceof WorldServer)) {
            return;
        }
        MinecraftServer server = ((WorldServer) chestCavity.getOwner().world).getMinecraftServer();
        if (server == null) {
            return;
        }
        for (EntityPlayerMP player : server.getPlayerList().getPlayers()) {
            if (player.openContainer instanceof ChestCavityContainer) {
                ChestCavityContainer container = (ChestCavityContainer) player.openContainer;
                if (container.getInstance() == chestCavity) {
                    CCNetwork.CHANNEL.sendTo(
                        new ChestCavityScreenContextMessage(
                            player.openContainer.windowId,
                            container.getChestInventory().size(),
                            false,
                            container.getChestInventory().getDisplayName().getUnformattedText(),
                            chestCavity.getOwner().getDisplayName().getUnformattedText(),
                            chestCavity
                        ),
                        player
                    );
                }
            } else if (player.openContainer instanceof ChestCavityExtractionContainer) {
                ChestCavityExtractionContainer container = (ChestCavityExtractionContainer) player.openContainer;
                if (container.getExtractionInventory().getInstance() == chestCavity) {
                    CCNetwork.CHANNEL.sendTo(
                        new ChestCavityScreenContextMessage(
                            player.openContainer.windowId,
                            ChestCavityExtractionInventory.SIZE,
                            true,
                            container.getExtractionInventory().getDisplayName().getUnformattedText(),
                            chestCavity.getOwner().getDisplayName().getUnformattedText(),
                            chestCavity
                        ),
                        player
                    );
                }
            }
        }
    }

    /**
     * Some 1.12 subclasses do not initialize their equipment containers until after
     * {@link net.minecraft.entity.EntityLivingBase} construction finishes. Vivisection
     * attaches the chest-cavity instance during that base-class constructor, so any
     * chest-slot lookup must gracefully treat partially constructed entities as having
     * no augment yet instead of crashing fake players or natural mob spawns.
     */
    public static ItemStack getChestEquipmentSafely(EntityLivingBase entity) {
        if (entity == null) {
            return ItemStack.EMPTY;
        }
        try {
            ItemStack stack = entity.getItemStackFromSlot(EntityEquipmentSlot.CHEST);
            return stack == null ? ItemStack.EMPTY : stack;
        } catch (NullPointerException ignored) {
            return ItemStack.EMPTY;
        }
    }

    public static float applyBoneDefense(ChestCavityInstance chestCavity, float damage) {
        float boneDiff =
            (chestCavity.getOrganScore(CCOrganScores.DEFENSE)
                - chestCavity.getChestCavityType().getDefaultOrganScore(CCOrganScores.DEFENSE)) / 4.0F;
        return (float) (damage * Math.pow(1.0F - CCConfig.INSTANCE.BONE_DEFENSE, boneDiff));
    }

    public static int applyBreathInWater(ChestCavityInstance chestCavity, int oldAir, int newAir) {
        if (chestCavity.getOwner() instanceof EntityPlayer && ((EntityPlayer) chestCavity.getOwner()).capabilities.disableDamage) {
            return newAir;
        }
        if (!isEffectivelyOpened(chestCavity)
            || (chestCavity.getChestCavityType().getDefaultOrganScore(CCOrganScores.BREATH_CAPACITY)
                    == chestCavity.getOrganScore(CCOrganScores.BREATH_CAPACITY)
                && chestCavity.getChestCavityType().getDefaultOrganScore(CCOrganScores.WATERBREATH)
                    == chestCavity.getOrganScore(CCOrganScores.WATERBREATH))) {
            return newAir;
        }

        float airLoss = 1.0F;
        float waterBreath = chestCavity.getOrganScore(CCOrganScores.WATERBREATH);
        if (chestCavity.getOwner().isSprinting()) {
            waterBreath /= 4.0F;
        }
        if (waterBreath > 0.0F) {
            airLoss += (-2.0F * waterBreath);
        }

        if (airLoss > 0.0F) {
            if (oldAir == newAir) {
                airLoss = 0.0F;
            } else {
                float capacity = chestCavity.getOrganScore(CCOrganScores.BREATH_CAPACITY);
                airLoss *= (oldAir - newAir);
                if (airLoss > 0.0F) {
                    float lungRatio = 20.0F;
                    if (capacity != 0.0F) {
                        lungRatio = Math.min(2.0F / capacity, 20.0F);
                    }
                    airLoss = (airLoss * lungRatio) + chestCavity.getLungRemainder();
                }
            }
        }

        chestCavity.setLungRemainder(airLoss % 1.0F);
        int airResult = Math.min(oldAir - ((int) airLoss), VANILLA_MAX_AIR);
        if (airResult <= -20) {
            airResult = 0;
            chestCavity.setLungRemainder(0.0F);
            if (!chestCavity.getOwner().world.isRemote) {
                chestCavity.getOwner().attackEntityFrom(DamageSource.DROWN, 2.0F);
            }
        }
        return airResult;
    }

    public static int applyBreathOnLand(ChestCavityInstance chestCavity, int oldAir, int airGain) {
        int vanillaAirResult = Math.min(oldAir + airGain, VANILLA_MAX_AIR);
        if (chestCavity.getOwner() instanceof EntityPlayer && ((EntityPlayer) chestCavity.getOwner()).capabilities.disableDamage) {
            return vanillaAirResult;
        }
        if (!isEffectivelyOpened(chestCavity)
            || (chestCavity.getChestCavityType().getDefaultOrganScore(CCOrganScores.BREATH_RECOVERY)
                    == chestCavity.getOrganScore(CCOrganScores.BREATH_RECOVERY)
                && chestCavity.getChestCavityType().getDefaultOrganScore(CCOrganScores.BREATH_CAPACITY)
                    == chestCavity.getOrganScore(CCOrganScores.BREATH_CAPACITY)
                && chestCavity.getChestCavityType().getDefaultOrganScore(CCOrganScores.WATERBREATH)
                    == chestCavity.getOrganScore(CCOrganScores.WATERBREATH))) {
            return vanillaAirResult;
        }

        float airLoss = chestCavity.getOwner().isPotionActive(net.minecraft.init.MobEffects.WATER_BREATHING) ? 0.0F : 1.0F;
        float breath = chestCavity.getOrganScore(CCOrganScores.BREATH_RECOVERY);
        if (chestCavity.getOwner().isSprinting()) {
            breath /= 4.0F;
        }
        if (chestCavity.getOwner().isWet()) {
            breath += chestCavity.getOrganScore(CCOrganScores.WATERBREATH) / 4.0F;
        }
        if (breath > 0.0F) {
            airLoss += (-airGain * breath / 2.0F);
        }

        if (airLoss > 0.0F) {
            int respiration = EnchantmentHelper.getRespirationModifier(chestCavity.getOwner());
            if (chestCavity.getOwner().getRNG().nextInt(respiration + 1) != 0) {
                airLoss = 0.0F;
            } else {
                float capacity = chestCavity.getOrganScore(CCOrganScores.BREATH_CAPACITY);
                float breathRatio = 20.0F;
                if (capacity != 0.0F) {
                    breathRatio = Math.min(2.0F / capacity, 20.0F);
                }
                airLoss = (airLoss * breathRatio) + chestCavity.getLungRemainder();
            }
        } else if (vanillaAirResult == VANILLA_MAX_AIR) {
            return vanillaAirResult;
        }

        chestCavity.setLungRemainder(airLoss % 1.0F);
        int airResult = Math.min(oldAir + airGain - ((int) airLoss), VANILLA_MAX_AIR);
        if (airResult <= -20) {
            airResult = 0;
            chestCavity.setLungRemainder(0.0F);
            if (!chestCavity.getOwner().world.isRemote) {
                chestCavity.getOwner().attackEntityFrom(DamageSource.DROWN, 2.0F);
            }
        }
        return airResult;
    }

    public static float applyDefenses(ChestCavityInstance chestCavity, DamageSource source, float damage) {
        if (!isEffectivelyOpened(chestCavity)) {
            return damage;
        }
        if (attemptArrowDodging(chestCavity, source)) {
            return 0.0F;
        }
        if (!source.isUnblockable()) {
            damage = applyBoneDefense(chestCavity, damage);
        }
        if (source == DamageSource.FALL) {
            damage = applyLeapingToFallDamage(chestCavity, damage);
        }
        if (source == DamageSource.FALL || source == DamageSource.FLY_INTO_WALL) {
            damage = applyImpactResistant(chestCavity, damage);
        }
        if (source.isFireDamage()) {
            damage = applyFireResistant(chestCavity, damage);
        }
        return damage;
    }

    public static float applyFireResistant(ChestCavityInstance chestCavity, float damage) {
        float fireproof = chestCavity.getOrganScore(CCOrganScores.FIRE_RESISTANT);
        if (fireproof > 0.0F) {
            return (float) (damage * Math.pow(1.0F - CCConfig.INSTANCE.FIREPROOF_DEFENSE, fireproof / 4.0F));
        }
        return damage;
    }

    public static int applyDigestion(ChestCavityInstance chestCavity, float digestion, int hunger) {
        if (digestion == 1.0F) {
            return hunger;
        }
        if (digestion < 0.0F) {
            chestCavity.getOwner().addPotionEffect(
                new PotionEffect(net.minecraft.init.MobEffects.NAUSEA, Math.max(1, (int) (-hunger * digestion * 400.0F)))
            );
            return 0;
        }
        return Math.max((int) (hunger * digestion), 1);
    }

    public static float applyNutrition(ChestCavityInstance chestCavity, float nutrition, float saturationModifier) {
        if (nutrition == 4.0F) {
            return saturationModifier;
        }
        if (nutrition < 0.0F) {
            chestCavity.getOwner().addPotionEffect(
                new PotionEffect(
                    net.minecraft.init.MobEffects.HUNGER,
                    Math.max(1, (int) Math.abs(saturationModifier * nutrition * 800.0F))
                )
            );
            return 0.0F;
        }
        return saturationModifier * nutrition / 4.0F;
    }

    public static float applyImpactResistant(ChestCavityInstance chestCavity, float damage) {
        float impactResistant = chestCavity.getOrganScore(CCOrganScores.IMPACT_RESISTANT);
        if (impactResistant > 0.0F) {
            return (float) (damage * Math.pow(1.0F - CCConfig.INSTANCE.IMPACT_DEFENSE, impactResistant / 4.0F));
        }
        return damage;
    }

    public static float applyLeaping(ChestCavityInstance chestCavity, float velocity) {
        float leaping = chestCavity.getOrganScore(CCOrganScores.LEAPING);
        float defaultLeaping = chestCavity.getChestCavityType().getDefaultOrganScore(CCOrganScores.LEAPING);
        return velocity * Math.max(0.0F, 1.0F + ((leaping - defaultLeaping) * 0.25F));
    }

    public static float applyLeapingToFallDamage(ChestCavityInstance chestCavity, float damage) {
        float leapingDiff =
            chestCavity.getOrganScore(CCOrganScores.LEAPING)
                - chestCavity.getChestCavityType().getDefaultOrganScore(CCOrganScores.LEAPING);
        if (leapingDiff > 0.0F) {
            return Math.max(0.0F, damage - ((leapingDiff * leapingDiff) / 4.0F));
        }
        return damage;
    }

    public static float applyNervesToMining(ChestCavityInstance chestCavity, float miningProgress) {
        float defaultNerves = chestCavity.getChestCavityType().getDefaultOrganScore(CCOrganScores.NERVES);
        if (defaultNerves == 0.0F) {
            return miningProgress;
        }
        float nervesDiff = chestCavity.getOrganScore(CCOrganScores.NERVES) - defaultNerves;
        return miningProgress * (1.0F + (CCConfig.INSTANCE.NERVES_HASTE * nervesDiff));
    }

    public static float applyEnduranceToExhaustion(ChestCavityInstance chestCavity, float exhaustion) {
        float enduranceDiff =
            chestCavity.getOrganScore(CCOrganScores.ENDURANCE)
                - chestCavity.getChestCavityType().getDefaultOrganScore(CCOrganScores.ENDURANCE);
        if (enduranceDiff == 0.0F) {
            return exhaustion;
        }
        if (enduranceDiff > 0.0F) {
            return exhaustion / (1.0F + (enduranceDiff / 2.0F));
        }
        return exhaustion * (1.0F - (enduranceDiff / 2.0F));
    }

    public static int applySpleenMetabolism(ChestCavityInstance chestCavity, int foodTimer) {
        if (!isEffectivelyOpened(chestCavity)) {
            return foodTimer;
        }

        float metabolismDiff =
            chestCavity.getOrganScore(CCOrganScores.METABOLISM)
                - chestCavity.getChestCavityType().getDefaultOrganScore(CCOrganScores.METABOLISM);
        if (metabolismDiff == 0.0F) {
            return foodTimer;
        }

        float remainder = chestCavity.getMetabolismRemainder();
        if (metabolismDiff > 0.0F) {
            remainder += metabolismDiff;
            foodTimer += (int) remainder;
        } else {
            remainder += 1.0F - (1.0F / ((-metabolismDiff) + 1.0F));
            foodTimer -= (int) remainder;
        }
        chestCavity.setMetabolismRemainder(remainder % 1.0F);
        return foodTimer;
    }

    public static float applySwimSpeedMultiplier(ChestCavityInstance chestCavity) {
        if (!isEffectivelyOpened(chestCavity)) {
            return 1.0F;
        }
        float speedDiff =
            chestCavity.getOrganScore(CCOrganScores.SWIM_SPEED)
                - chestCavity.getChestCavityType().getDefaultOrganScore(CCOrganScores.SWIM_SPEED);
        if (speedDiff == 0.0F) {
            return 1.0F;
        }
        return Math.max(0.0F, 1.0F + ((speedDiff * CCConfig.INSTANCE.SWIMSPEED_FACTOR) / 8.0F));
    }

    public static boolean attemptArrowDodging(ChestCavityInstance chestCavity, DamageSource source) {
        float dodge = chestCavity.getOrganScore(CCOrganScores.ARROW_DODGING);
        if (dodge == 0.0F || chestCavity.getOwner().isPotionActive(CCStatusEffects.ARROW_DODGE_COOLDOWN) || !source.isProjectile()) {
            return false;
        }
        if (!CCOrganUtil.teleportRandomly(chestCavity.getOwner(), CCConfig.INSTANCE.ARROW_DODGE_DISTANCE / dodge)) {
            return false;
        }
        if (!chestCavity.getOwner().world.isRemote) {
            chestCavity.getOwner().addPotionEffect(
                new PotionEffect(
                    CCStatusEffects.ARROW_DODGE_COOLDOWN,
                    Math.max(1, (int) (CCConfig.INSTANCE.ARROW_DODGE_COOLDOWN / dodge)),
                    0,
                    false,
                    false
                )
            );
        }
        return true;
    }

    public static void evaluateChestCavity(ChestCavityInstance chestCavity) {
        chestCavity.reconcileEquipmentAugment();
        if (chestCavity.isOpened()) {
            ParasiteUtil.initializeInventoryHosts(chestCavity);
        }
        Map<ResourceLocation, Float> organScores = chestCavity.mutableOrganScores();
        Map<ResourceLocation, Float> organPowers = chestCavity.mutableOrganPowers();
        organScores.clear();
        organPowers.clear();
        chestCavity.mutableOnHitListeners().clear();
        chestCavity.mutableResolvedPowers().clear();
        chestCavity.mutableProjectilePayloads().clear();

        chestCavity.getChestCavityType().loadBaseOrganScores(organScores);
        accumulateInventoryScores(
            chestCavity,
            chestCavity.getChestCavityType(),
            chestCavity.isOpened() ? chestCavity.getInventory() : chestCavity.getChestCavityType().getDefaultChestCavity(),
            organScores,
            organPowers,
            true,
            chestCavity.isOpened()
        );
        applyOrganSynergies(
            chestCavity.getChestCavityType(),
            chestCavity.isOpened() ? chestCavity.getInventory() : chestCavity.getChestCavityType().getDefaultChestCavity(),
            organScores,
            organPowers
        );
        applyEquipmentAugmentSupportFloors(chestCavity, organScores);
        rebuildResolvedPowerCache(chestCavity);
        organUpdate(chestCavity);
        ChestCavityEntityAccess.persist(chestCavity);
    }

    public static void determineDefaultOrganScores(AbstractChestCavityType chestCavityType) {
        Map<ResourceLocation, Float> organScores = chestCavityType.getMutableDefaultOrganScores();
        Map<ResourceLocation, Float> organPowers = chestCavityType.getMutableDefaultOrganPowers();
        organScores.clear();
        organPowers.clear();
        chestCavityType.loadBaseOrganScores(organScores);
        accumulateInventoryScores(
            null,
            chestCavityType,
            chestCavityType.getDefaultChestCavity(),
            organScores,
            organPowers,
            false,
            false
        );
        applyOrganSynergies(chestCavityType, chestCavityType.getDefaultChestCavity(), organScores, organPowers);
    }

    public static OrganData lookupOrgan(ItemStack itemStack, ChestCavityType chestCavityType) {
        if (itemStack.isEmpty()) {
            return null;
        }

        OrganData organData = chestCavityType == null ? null : chestCavityType.catchExceptionalOrgan(itemStack);
        if (organData != null) {
            return organData;
        }

        return OrganManager.getEntry(itemStack);
    }

    public static int getCompatibilityLevel(ChestCavityInstance chestCavity, ItemStack itemStack) {
        return getCompatibilityLevel(chestCavity.getCompatibilityId(), itemStack);
    }

    public static int getCompatibilityLevel(UUID compatibilityId, ItemStack itemStack) {
        if (itemStack.isEmpty()) {
            return 1;
        }
        if (CCConfig.INSTANCE.ENABLE_MALPRACTICE_DEGRADATION_EFFECTS
            && EnchantmentHelper.getEnchantmentLevel(CCEnchantments.MALPRACTICE, itemStack) > 0) {
            return 0;
        }

        int oNegative = CCConfig.INSTANCE.ENABLE_O_NEGATIVE_COMPATIBILITY_EFFECTS
            ? EnchantmentHelper.getEnchantmentLevel(CCEnchantments.O_NEGATIVE, itemStack)
            : 0;
        int ownership = 0;
        NBTTagCompound tag = itemStack.getTagCompound();
        if (tag != null && tag.hasKey(COMPATIBILITY_TAG, 10)) {
            NBTTagCompound compatibilityTag = tag.getCompoundTag(COMPATIBILITY_TAG);
            if (compatibilityTag.hasUniqueId("owner")
                && compatibilityTag.getUniqueId("owner").equals(compatibilityId)) {
                ownership = 2;
            }
        } else {
            ownership = 1;
        }
        return Math.max(oNegative, ownership);
    }

    public static ChestCavityInventory openChestCavity(ChestCavityInstance chestCavity) {
        if (!chestCavity.isOpened()) {
            chestCavity.getInventory().runWithoutCallbacks(() -> {
                chestCavity.setOpenedInternal(true);
                generateChestCavityIfOpened(chestCavity);
            });
        } else {
            evaluateChestCavity(chestCavity);
        }
        return chestCavity.getInventory();
    }

    public static void generateChestCavityIfOpened(ChestCavityInstance chestCavity) {
        if (!chestCavity.isOpened()) {
            return;
        }
        chestCavity.getInventory().runWithoutCallbacks(() ->
            chestCavity.getInventory().copyFrom(chestCavity.getChestCavityType().getDefaultChestCavity())
        );
        chestCavity.getChestCavityType().setOrganCompatibility(chestCavity);
        evaluateChestCavity(chestCavity);
    }

    public static void resetToDefault(ChestCavityInstance chestCavity) {
        if (chestCavity.isOpened()) {
            generateChestCavityIfOpened(chestCavity);
        } else {
            chestCavity.getInventory().runWithoutCallbacks(() ->
                chestCavity.getInventory().copyFrom(chestCavity.getChestCavityType().getDefaultChestCavity())
            );
            evaluateChestCavity(chestCavity);
        }
    }

    public static void clearForbiddenSlots(ChestCavityInstance chestCavity) {
        List<ItemStack> removedStacks = new ArrayList<ItemStack>();
        chestCavity.getInventory().runWithoutCallbacks(() -> {
            for (int i = 0; i < chestCavity.getInventory().physicalSize(); i++) {
                if (!chestCavity.getChestCavityType().isSlotForbidden(i)) {
                    continue;
                }
                ItemStack removedStack = chestCavity.getInventory().removeStack(i);
                if (!removedStack.isEmpty()) {
                    removedStacks.add(removedStack);
                }
            }
        });

        if (!removedStacks.isEmpty() && !chestCavity.getOwner().world.isRemote) {
            for (ItemStack removedStack : removedStacks) {
                chestCavity.getOwner().entityDropItem(removedStack, 0.0F);
            }
        }
        evaluateChestCavity(chestCavity);
    }

    public static void drawOrgansFromPile(
        List<ItemStack> organPile,
        int rolls,
        Random random,
        List<ItemStack> loot
    ) {
        for (int i = 0; i < rolls; i++) {
            if (organPile.isEmpty()) {
                return;
            }

            ItemStack rolledItem = organPile.remove(random.nextInt(organPile.size())).copy();
            int count = 1;
            if (rolledItem.getCount() > 1) {
                count += random.nextInt(rolledItem.getMaxStackSize());
            }
            rolledItem.setCount(count);
            loot.add(rolledItem);
        }
    }

    public static void dropUnboundOrgans(ChestCavityInstance chestCavity) {
        chestCavity.getInventory().runWithoutCallbacks(() -> {
            for (int i = 0; i < chestCavity.getInventory().physicalSize(); i++) {
                ItemStack itemStack = chestCavity.getInventory().getStack(i);
                if (!itemStack.isEmpty() && getCompatibilityLevel(chestCavity, itemStack) < 2) {
                    ItemStack removedStack = chestCavity.getInventory().removeStack(i);
                    if (!removedStack.isEmpty() && !chestCavity.getOwner().world.isRemote) {
                        chestCavity.getOwner().entityDropItem(removedStack, 0.0F);
                    }
                }
            }
        });
        evaluateChestCavity(chestCavity);
    }

    public static void onDeath(ChestCavityInstance chestCavity) {
        chestCavity.getChestCavityType().onDeath(chestCavity);
        if (!(chestCavity.getOwner() instanceof EntityPlayer)) {
            return;
        }

        if (!CCConfig.INSTANCE.KEEP_CHEST_CAVITY) {
            Map<Integer, ItemStack> organsToKeep = new HashMap<Integer, ItemStack>();
            for (int i = 0; i < chestCavity.getInventory().size(); i++) {
                ItemStack organ = chestCavity.getInventory().getStack(i);
                if (CCConfig.INSTANCE.ENABLE_O_NEGATIVE_COMPATIBILITY_EFFECTS
                    && EnchantmentHelper.getEnchantmentLevel(CCEnchantments.O_NEGATIVE, organ) >= 2) {
                    organsToKeep.put(Integer.valueOf(i), organ.copy());
                }
            }

            chestCavity.setCompatibilityId(UUID.randomUUID());
            generateChestCavityIfOpened(chestCavity);
            chestCavity.getInventory().runWithoutCallbacks(() -> {
                for (Map.Entry<Integer, ItemStack> entry : organsToKeep.entrySet()) {
                    chestCavity.getInventory().setStack(entry.getKey().intValue(), entry.getValue());
                }
            });
        }

        insertWelfareOrgans(chestCavity);
        evaluateChestCavity(chestCavity);
    }

    public static void destroyOrgansWithKey(ChestCavityInstance chestCavity, ResourceLocation scoreId) {
        chestCavity.getInventory().runWithoutCallbacks(() -> {
            for (int i = 0; i < chestCavity.getInventory().physicalSize(); i++) {
                ItemStack stack = chestCavity.getInventory().getStack(i);
                if (stack.isEmpty()) {
                    continue;
                }

                OrganData organData = lookupOrgan(stack, chestCavity.getChestCavityType());
                if (organData != null && organData.organScores.containsKey(scoreId)) {
                    chestCavity.getInventory().setStack(i, ItemStack.EMPTY);
                }
            }
        });
        chestCavity.getInventory().markDirty();
    }

    public static void insertWelfareOrgans(ChestCavityInstance chestCavity) {
        if (chestCavity.getOrganScore(CCOrganScores.HEALTH) <= 0.0F) {
            forcefullyAddStack(chestCavity, new ItemStack(CCItems.ROTTEN_HEART), 4);
        }
        if (chestCavity.getOrganScore(CCOrganScores.BREATH_RECOVERY) <= 0.0F) {
            forcefullyAddStack(chestCavity, new ItemStack(CCItems.ROTTEN_LUNG), 3);
        }
        if (chestCavity.getOrganScore(CCOrganScores.NERVES) <= 0.0F) {
            forcefullyAddStack(chestCavity, new ItemStack(CCItems.ROTTEN_SPINE), 13);
        }
        if (chestCavity.getOrganScore(CCOrganScores.STRENGTH) <= 0.0F) {
            forcefullyAddStack(chestCavity, new ItemStack(Items.ROTTEN_FLESH, 16), 0);
        }
    }

    public static float onHit(
        ChestCavityInstance chestCavity,
        DamageSource source,
        EntityLivingBase target,
        float damage
    ) {
        if (!isEffectivelyOpened(chestCavity)) {
            return damage;
        }

        float currentDamage = damage;
        for (OrganOnHitContext context : chestCavity.mutableOnHitListeners()) {
            currentDamage = context.getListener().onHit(
                source,
                chestCavity.getOwner(),
                target,
                chestCavity,
                context.getOrgan(),
                currentDamage
            );
        }
        currentDamage = CCOrganOnHitCallbacks.dispatch(
            source,
            chestCavity.getOwner(),
            target,
            chestCavity,
            currentDamage
        );
        CCOrganPowerRuntime.applyProjectilePayloads(source, chestCavity.getOwner(), target, chestCavity);
        organUpdate(chestCavity);
        return currentDamage;
    }

    public static void onTick(ChestCavityInstance chestCavity) {
        boolean augmentChanged = chestCavity.reconcileEquipmentAugment();
        if (augmentChanged) {
            if (chestCavity.getEquipmentAugmentId() != null) {
                CCAdvancements.triggerAction(chestCavity.getOwner(), CCAdvancements.ACTION_AUGMENT_EQUIPPED);
            }
            evaluateChestCavity(chestCavity);
        }
        if (!isEffectivelyOpened(chestCavity)) {
            return;
        }

        CCOrganTickCallbacks.dispatch(chestCavity.getOwner(), chestCavity);
        CCOrganPowerRuntime.tickPassivePowers(chestCavity.getOwner(), chestCavity);
        if (ParasiteUtil.tickParasites(chestCavity.getOwner(), chestCavity)) {
            evaluateChestCavity(chestCavity);
        }
        applyDecayMaintenance(chestCavity);
        organUpdate(chestCavity);
        ChestCavityEntityAccess.persist(chestCavity);
    }

    private static void applyDecayMaintenance(ChestCavityInstance chestCavity) {
        if (chestCavity == null || chestCavity.getOwner().world.isRemote || chestCavity.getOwner().ticksExisted % 40 != 0) {
            return;
        }
        float complicationPressure = 0.0F;
        for (int i = 0; i < chestCavity.getInventory().physicalSize(); i++) {
            PreservationState state = PreservationReconciler.getState(chestCavity.getInventory().getPhysicalStack(i));
            complicationPressure += OrganDecayUtil.getComplicationPressure(state);
        }
        if (complicationPressure <= 0.0F) {
            return;
        }
        if (complicationPressure >= 0.25F) {
            chestCavity.getOwner().addPotionEffect(
                new PotionEffect(CCStatusEffects.ORGAN_REJECTION, 40 + Math.round(complicationPressure * 30.0F), 0, false, true)
            );
        }
        if (complicationPressure >= 0.6F) {
            chestCavity.getOwner().addPotionEffect(
                new PotionEffect(net.minecraft.init.MobEffects.POISON, 20 + Math.round(complicationPressure * 20.0F), 0, false, true)
            );
        }
    }

    public static void organUpdate(ChestCavityInstance chestCavity) {
        if (chestCavity.mutableOldOrganScores().equals(chestCavity.mutableOrganScores())
            && chestCavity.mutableOldOrganPowers().equals(chestCavity.mutableOrganPowers())) {
            return;
        }

        CCOrganUpdateCallbacks.dispatch(chestCavity.getOwner(), chestCavity);
        chestCavity.mutableOldOrganScores().clear();
        chestCavity.mutableOldOrganScores().putAll(chestCavity.mutableOrganScores());
        chestCavity.mutableOldOrganPowers().clear();
        chestCavity.mutableOldOrganPowers().putAll(chestCavity.mutableOrganPowers());
    }

    public static void outputOrganScoresString(Consumer<String> output, ChestCavityInstance chestCavity) {
        output.accept(chestCavity.getOwner().getDisplayName().getUnformattedText() + " organ scores:");
        output.accept(
            "active_slots=" + chestCavity.getActiveSlotCount()
                + " dormant_overflow=" + chestCavity.getDormantOverflowCount()
                + " parasites=" + ParasiteUtil.countParasites(chestCavity.getInventory(), true)
                + " augment=" + (chestCavity.getEquipmentAugmentId() == null ? "<none>" : chestCavity.getEquipmentAugmentId())
        );
        for (Map.Entry<ResourceLocation, Float> entry : chestCavity.getOrganScores().entrySet()) {
            output.accept(entry.getKey().getPath() + ": " + SCORE_FORMAT.format(entry.getValue().floatValue()));
        }
        if (!chestCavity.getOrganPowers().isEmpty()) {
            output.accept(chestCavity.getOwner().getDisplayName().getUnformattedText() + " organ powers:");
            for (Map.Entry<ResourceLocation, Float> entry : chestCavity.getOrganPowers().entrySet()) {
                output.accept(entry.getKey().getPath() + ": " + SCORE_FORMAT.format(entry.getValue().floatValue()));
            }
        }
    }

    public static PotionEffect onAddStatusEffect(ChestCavityInstance chestCavity, PotionEffect effect) {
        if (effect == null) {
            return null;
        }
        return CCOrganAddStatusEffectCallbacks.dispatch(chestCavity.getOwner(), chestCavity, effect);
    }

    public static ChestCavityDisplaySnapshot buildDisplaySnapshot(
        ChestCavityType chestCavityType,
        UUID compatibilityId,
        List<ItemStack> stacks,
        int visibleSlotCount,
        ResourceLocation equipmentAugmentId,
        String effectiveDisplayName,
        boolean customLabel,
        boolean chestLocked,
        ChestCavityDisplaySnapshot.LabelAuthorState labelAuthorState,
        String labelAuthorName
    ) {
        Map<ResourceLocation, Float> organScores = new LinkedHashMap<ResourceLocation, Float>();
        Map<ResourceLocation, Float> organPowers = new LinkedHashMap<ResourceLocation, Float>();
        chestCavityType.loadBaseOrganScores(organScores);

        ChestCavityInventory temporaryInventory = new ChestCavityInventory();
        temporaryInventory.setVisibleSlotCount(visibleSlotCount);
        for (int i = 0; i < temporaryInventory.physicalSize() && i < stacks.size(); i++) {
            temporaryInventory.setStack(i, stacks.get(i).copy());
        }
        accumulateInventoryScoresForDisplay(chestCavityType, compatibilityId, temporaryInventory, organScores, organPowers);
        applyOrganSynergies(chestCavityType, temporaryInventory, organScores, organPowers);
        applyEquipmentAugmentSupportFloors(equipmentAugmentId, organScores);

        List<ResolvedOrganPower> resolvedPowers = new ArrayList<ResolvedOrganPower>();
        for (Map.Entry<ResourceLocation, Float> entry : organPowers.entrySet()) {
            OrganPowerDefinition definition = OrganPowerManager.get(entry.getKey());
            if (definition == null) {
                continue;
            }
            if (!definition.isShowWhenZero() && Math.abs(entry.getValue().floatValue()) < definition.getMinDisplayValue()) {
                continue;
            }
            resolvedPowers.add(new ResolvedOrganPower(definition, entry.getValue().floatValue()));
        }
        resolvedPowers.sort((left, right) -> {
            int order = Integer.compare(left.getDefinition().getSortOrder(), right.getDefinition().getSortOrder());
            if (order != 0) {
                return order;
            }
            return left.getDefinition().getId().toString().compareTo(right.getDefinition().getId().toString());
        });
        return new ChestCavityDisplaySnapshot(
            Collections.unmodifiableMap(organScores),
            Collections.unmodifiableMap(organPowers),
            Collections.unmodifiableList(resolvedPowers),
            Collections.unmodifiableList(findActiveSynergies(chestCavityType, temporaryInventory)),
            Collections.unmodifiableList(ParasiteUtil.summarizeParasites(temporaryInventory, false)),
            effectiveDisplayName,
            customLabel,
            chestLocked,
            labelAuthorState,
            labelAuthorName == null ? "" : labelAuthorName
        );
    }

    private static List<ItemStack> snapshotInventory(ChestCavityInventory inventory) {
        List<ItemStack> stacks = new ArrayList<ItemStack>(inventory.physicalSize());
        for (int i = 0; i < inventory.physicalSize(); i++) {
            ItemStack stack = inventory.getPhysicalStack(i);
            stacks.add(stack.isEmpty() ? ItemStack.EMPTY : stack.copy());
        }
        return stacks;
    }

    private static void accumulateInventoryScores(
        ChestCavityInstance chestCavity,
        ChestCavityType chestCavityType,
        ChestCavityInventory inventory,
        Map<ResourceLocation, Float> organScores,
        Map<ResourceLocation, Float> organPowers,
        boolean collectLiveEffects,
        boolean applyCompatibility
    ) {
        for (int i = 0; i < inventory.size(); i++) {
            ItemStack itemStack = inventory.getStack(i);
            OrganData data = lookupOrgan(itemStack, chestCavityType);
            if (data == null) {
                continue;
            }

            PreservationState preservationState = PreservationReconciler.getState(itemStack);
            float stackScale = Math.min(((float) itemStack.getCount()) / ((float) itemStack.getMaxStackSize()), 1.0F)
                * OrganDecayUtil.getEffectivenessMultiplier(preservationState);
            for (Map.Entry<ResourceLocation, Float> entry : data.organScores.entrySet()) {
                addOrganScore(entry.getKey(), entry.getValue().floatValue() * stackScale, organScores);
            }
            for (Map.Entry<ResourceLocation, Float> entry : data.powers.entrySet()) {
                addOrganScore(entry.getKey(), entry.getValue().floatValue() * stackScale, organPowers);
            }
            ParasiteUtil.applyParasiteModifiers(data, itemStack, organScores, organPowers, stackScale);
            float decayIncompatibility = OrganDecayUtil.getIncompatibilityPenalty(preservationState);
            if (decayIncompatibility > 0.0F) {
                addOrganScore(CCOrganScores.INCOMPATIBILITY, decayIncompatibility, organScores);
            }

            if (collectLiveEffects && chestCavity != null && itemStack.getItem() instanceof OrganOnHitListener) {
                chestCavity.mutableOnHitListeners().add(
                    new OrganOnHitContext(itemStack, (OrganOnHitListener) itemStack.getItem())
                );
            }
            if (collectLiveEffects && chestCavity != null && !data.projectilePayloadIds.isEmpty()) {
                for (ResourceLocation payloadId : data.projectilePayloadIds) {
                    ProjectilePayloadDefinition payload = ProjectilePayloadManager.get(payloadId);
                    if (payload != null) {
                        chestCavity.mutableProjectilePayloads().add(payload);
                    }
                }
            }

            if (applyCompatibility && !data.pseudoOrgan && chestCavity != null && getCompatibilityLevel(chestCavity, itemStack) < 1) {
                addOrganScore(CCOrganScores.INCOMPATIBILITY, 1.0F, organScores);
            }
        }
    }

    private static void forcefullyAddStack(ChestCavityInstance chestCavity, ItemStack stack, int slot) {
        chestCavity.getInventory().runWithoutCallbacks(() -> {
            ItemStack replacedStack = chestCavity.getInventory().getStack(slot);
            if (!replacedStack.isEmpty() && !chestCavity.getOwner().world.isRemote) {
                if (chestCavity.getOwner() instanceof EntityPlayer
                    && chestCavity.getOwner().world.getGameRules().getBoolean("keepInventory")
                    && !((EntityPlayer) chestCavity.getOwner()).inventory.addItemStackToInventory(replacedStack.copy())) {
                    chestCavity.getOwner().entityDropItem(replacedStack, 0.0F);
                } else if (!(chestCavity.getOwner() instanceof EntityPlayer)
                    || !chestCavity.getOwner().world.getGameRules().getBoolean("keepInventory")) {
                    chestCavity.getOwner().entityDropItem(replacedStack, 0.0F);
                }
            }
            chestCavity.getInventory().setStack(slot, stack);
        });
        evaluateChestCavity(chestCavity);
    }

    private static void addOrganScore(ResourceLocation scoreId, float value, Map<ResourceLocation, Float> organScores) {
        Float current = organScores.get(scoreId);
        organScores.put(scoreId, Float.valueOf((current == null ? 0.0F : current.floatValue()) + value));
    }

    private static LabelNormalizationAnalysis analyzeLabelNormalization(String rawInput) {
        List<NormalizedLabelToken> normalizedTokens = new ArrayList<NormalizedLabelToken>(rawInput.length());
        LinkedHashSet<Integer> invalidCharacterIndices = new LinkedHashSet<Integer>();
        String errorTranslationKey = null;

        for (int i = 0; i < rawInput.length(); i++) {
            char character = rawInput.charAt(i);
            if (character == '\u00A7') {
                invalidCharacterIndices.add(Integer.valueOf(i));
                if (errorTranslationKey == null) {
                    errorTranslationKey = LABEL_ERROR_INVALID_CHARACTER;
                }
                continue;
            }
            if (Character.isISOControl(character)) {
                if (Character.isWhitespace(character)) {
                    invalidCharacterIndices.add(Integer.valueOf(i));
                    if (errorTranslationKey == null) {
                        errorTranslationKey = LABEL_ERROR_INVALID_WHITESPACE;
                    }
                    normalizedTokens.add(new NormalizedLabelToken(i, ' '));
                } else {
                    invalidCharacterIndices.add(Integer.valueOf(i));
                    if (errorTranslationKey == null) {
                        errorTranslationKey = LABEL_ERROR_INVALID_CHARACTER;
                    }
                }
                continue;
            }
            normalizedTokens.add(new NormalizedLabelToken(i, Character.isWhitespace(character) ? ' ' : character));
        }

        List<NormalizedLabelToken> collapsedTokens = new ArrayList<NormalizedLabelToken>(normalizedTokens.size());
        for (NormalizedLabelToken token : normalizedTokens) {
            if (token.character == ' ') {
                if (collapsedTokens.isEmpty() || collapsedTokens.get(collapsedTokens.size() - 1).character == ' ') {
                    invalidCharacterIndices.add(Integer.valueOf(token.sourceIndex));
                    if (errorTranslationKey == null) {
                        errorTranslationKey = LABEL_ERROR_INVALID_WHITESPACE;
                    }
                    continue;
                }
            }
            collapsedTokens.add(token);
        }

        while (!collapsedTokens.isEmpty() && collapsedTokens.get(collapsedTokens.size() - 1).character == ' ') {
            NormalizedLabelToken removed = collapsedTokens.remove(collapsedTokens.size() - 1);
            invalidCharacterIndices.add(Integer.valueOf(removed.sourceIndex));
            if (errorTranslationKey == null) {
                errorTranslationKey = LABEL_ERROR_INVALID_WHITESPACE;
            }
        }

        if (collapsedTokens.size() > MAX_LABEL_LENGTH) {
            for (int i = MAX_LABEL_LENGTH; i < collapsedTokens.size(); i++) {
                invalidCharacterIndices.add(Integer.valueOf(collapsedTokens.get(i).sourceIndex));
            }
            if (errorTranslationKey == null) {
                errorTranslationKey = LABEL_ERROR_TOO_LONG;
            }
            collapsedTokens = new ArrayList<NormalizedLabelToken>(collapsedTokens.subList(0, MAX_LABEL_LENGTH));
        }

        StringBuilder normalizedBuilder = new StringBuilder(collapsedTokens.size());
        for (NormalizedLabelToken token : collapsedTokens) {
            normalizedBuilder.append(token.character);
        }

        return new LabelNormalizationAnalysis(
            normalizedBuilder.toString(),
            new ArrayList<Integer>(invalidCharacterIndices),
            errorTranslationKey
        );
    }

    private static final class NormalizedLabelToken {

        private final int sourceIndex;
        private final char character;

        private NormalizedLabelToken(int sourceIndex, char character) {
            this.sourceIndex = sourceIndex;
            this.character = character;
        }
    }

    private static final class LabelNormalizationAnalysis {

        private final String normalizedInput;
        private final List<Integer> invalidCharacterIndices;
        @Nullable
        private final String errorTranslationKey;

        private LabelNormalizationAnalysis(
            String normalizedInput,
            List<Integer> invalidCharacterIndices,
            @Nullable String errorTranslationKey
        ) {
            this.normalizedInput = normalizedInput;
            this.invalidCharacterIndices = invalidCharacterIndices;
            this.errorTranslationKey = errorTranslationKey;
        }
    }

    private static void applyOrganSynergies(
        ChestCavityType chestCavityType,
        ChestCavityInventory inventory,
        Map<ResourceLocation, Float> organScores,
        Map<ResourceLocation, Float> organPowers
    ) {
        Map<ResourceLocation, Integer> organTagCounts = countOrganTags(chestCavityType, inventory);
        for (OrganSynergyDefinition definition : OrganSynergyManager.getAll().values()) {
            int matchedCount = Integer.MAX_VALUE;
            for (ResourceLocation requiredTag : definition.getRequiredTags()) {
                matchedCount = Math.min(matchedCount, organTagCounts.getOrDefault(requiredTag, Integer.valueOf(0)).intValue());
            }
            if (matchedCount == Integer.MAX_VALUE || matchedCount < definition.getMinCount()) {
                continue;
            }

            int instances = 1 + Math.max(0, Math.min(matchedCount, definition.getMaxCount()) - definition.getMinCount());
            for (Map.Entry<ResourceLocation, Float> entry : definition.getScoreBonuses().entrySet()) {
                addOrganScore(entry.getKey(), entry.getValue().floatValue() * instances, organScores);
            }
            for (Map.Entry<ResourceLocation, Float> entry : definition.getPowerBonuses().entrySet()) {
                addOrganScore(entry.getKey(), entry.getValue().floatValue() * instances, organPowers);
            }
        }
    }

    private static Map<ResourceLocation, Integer> countOrganTags(
        ChestCavityType chestCavityType,
        ChestCavityInventory inventory
    ) {
        Map<ResourceLocation, Integer> counts = new LinkedHashMap<ResourceLocation, Integer>();
        for (int i = 0; i < inventory.size(); i++) {
            ItemStack stack = inventory.getStack(i);
            OrganData organData = lookupOrgan(stack, chestCavityType);
            if (organData == null) {
                continue;
            }
            for (ResourceLocation organTag : organData.getOrganTags()) {
                counts.put(organTag, Integer.valueOf(counts.getOrDefault(organTag, Integer.valueOf(0)).intValue() + 1));
            }
        }
        return counts;
    }

    private static List<ResourceLocation> findActiveSynergies(
        ChestCavityType chestCavityType,
        ChestCavityInventory inventory
    ) {
        Map<ResourceLocation, Integer> organTagCounts = countOrganTags(chestCavityType, inventory);
        List<ResourceLocation> activeSynergies = new ArrayList<ResourceLocation>();
        for (OrganSynergyDefinition definition : OrganSynergyManager.getAll().values()) {
            int matchedCount = Integer.MAX_VALUE;
            for (ResourceLocation requiredTag : definition.getRequiredTags()) {
                matchedCount = Math.min(matchedCount, organTagCounts.getOrDefault(requiredTag, Integer.valueOf(0)).intValue());
            }
            if (matchedCount != Integer.MAX_VALUE && matchedCount >= definition.getMinCount()) {
                activeSynergies.add(definition.getId());
            }
        }
        return activeSynergies;
    }

    private static void applyEquipmentAugmentSupportFloors(
        ChestCavityInstance chestCavity,
        Map<ResourceLocation, Float> organScores
    ) {
        if (chestCavity == null) {
            return;
        }
        EquipmentAugmentDefinition augment = EquipmentAugmentManager.resolve(
            getChestEquipmentSafely(chestCavity.getOwner()),
            EntityEquipmentSlot.CHEST
        );
        applyEquipmentAugmentSupportFloors(augment, organScores);
    }

    private static void applyEquipmentAugmentSupportFloors(
        ResourceLocation equipmentAugmentId,
        Map<ResourceLocation, Float> organScores
    ) {
        applyEquipmentAugmentSupportFloors(
            equipmentAugmentId == null ? null : EquipmentAugmentManager.getAll().get(equipmentAugmentId),
            organScores
        );
    }

    private static void applyEquipmentAugmentSupportFloors(
        EquipmentAugmentDefinition augment,
        Map<ResourceLocation, Float> organScores
    ) {
        if (augment == null) {
            return;
        }
        for (Map.Entry<ResourceLocation, Float> entry : augment.getSupportFloors().entrySet()) {
            Float current = organScores.get(entry.getKey());
            if (current == null || current.floatValue() < entry.getValue().floatValue()) {
                organScores.put(entry.getKey(), Float.valueOf(entry.getValue().floatValue()));
            }
        }
    }

    private static void accumulateInventoryScoresForDisplay(
        ChestCavityType chestCavityType,
        UUID compatibilityId,
        ChestCavityInventory inventory,
        Map<ResourceLocation, Float> organScores,
        Map<ResourceLocation, Float> organPowers
    ) {
        for (int i = 0; i < inventory.size(); i++) {
            ItemStack itemStack = inventory.getStack(i);
            OrganData data = lookupOrgan(itemStack, chestCavityType);
            if (data == null) {
                continue;
            }

            PreservationState preservationState = PreservationReconciler.getState(itemStack);
            float stackScale = Math.min(((float) itemStack.getCount()) / ((float) itemStack.getMaxStackSize()), 1.0F)
                * OrganDecayUtil.getEffectivenessMultiplier(preservationState);
            for (Map.Entry<ResourceLocation, Float> entry : data.organScores.entrySet()) {
                addOrganScore(entry.getKey(), entry.getValue().floatValue() * stackScale, organScores);
            }
            for (Map.Entry<ResourceLocation, Float> entry : data.powers.entrySet()) {
                addOrganScore(entry.getKey(), entry.getValue().floatValue() * stackScale, organPowers);
            }
            ParasiteUtil.applyParasiteModifiers(data, itemStack, organScores, organPowers, stackScale);
            float decayIncompatibility = OrganDecayUtil.getIncompatibilityPenalty(preservationState);
            if (decayIncompatibility > 0.0F) {
                addOrganScore(CCOrganScores.INCOMPATIBILITY, decayIncompatibility, organScores);
            }
            if (!data.pseudoOrgan && getCompatibilityLevel(compatibilityId, itemStack) < 1) {
                addOrganScore(CCOrganScores.INCOMPATIBILITY, 1.0F, organScores);
            }
        }
    }

    private static void rebuildResolvedPowerCache(ChestCavityInstance chestCavity) {
        List<ResolvedOrganPower> resolvedPowers = chestCavity.mutableResolvedPowers();
        resolvedPowers.clear();
        for (Map.Entry<ResourceLocation, Float> entry : chestCavity.getOrganPowers().entrySet()) {
            OrganPowerDefinition definition = OrganPowerManager.get(entry.getKey());
            if (definition == null) {
                continue;
            }
            if (!definition.isShowWhenZero() && Math.abs(entry.getValue().floatValue()) < definition.getMinDisplayValue()) {
                continue;
            }
            resolvedPowers.add(new ResolvedOrganPower(definition, entry.getValue().floatValue()));
        }
        resolvedPowers.sort((left, right) -> {
            int order = Integer.compare(left.getDefinition().getSortOrder(), right.getDefinition().getSortOrder());
            if (order != 0) {
                return order;
            }
            return left.getDefinition().getId().toString().compareTo(right.getDefinition().getId().toString());
        });
    }

    public static void applyPersonalCompatibility(ChestCavityInstance chestCavity) {
        for (int i = 0; i < chestCavity.getInventory().physicalSize(); i++) {
            ItemStack itemStack = chestCavity.getInventory().getStack(i);
            if (itemStack.isEmpty()) {
                continue;
            }
            NBTTagCompound tag = new NBTTagCompound();
            tag.setUniqueId("owner", chestCavity.getCompatibilityId());
            tag.setString("name", chestCavity.getOwner().getDisplayName().getUnformattedText());
            itemStack.setTagInfo(COMPATIBILITY_TAG, tag);
        }
    }

    public static void applyGeneratedCompatibility(ChestCavityInstance chestCavity) {
        applyPersonalCompatibility(chestCavity);
        if (chestCavity.getChestCavityType().isPlayerChestCavity()) {
            return;
        }

        int universalOrgans = 0;
        Random random = chestCavity.getOwner().getRNG();
        if (chestCavity.getChestCavityType().isBossChestCavity()) {
            universalOrgans = 3 + random.nextInt(2) + random.nextInt(2);
        } else if (random.nextFloat() < CCConfig.INSTANCE.UNIVERSAL_DONOR_RATE) {
            universalOrgans = 1 + random.nextInt(3) + random.nextInt(3);
        }

        while (universalOrgans > 0) {
            int index = random.nextInt(chestCavity.getInventory().physicalSize());
            ItemStack itemStack = chestCavity.getInventory().getStack(index);
            if (!itemStack.isEmpty() && OrganManager.isTrueOrgan(itemStack)) {
                NBTTagCompound tag = itemStack.getTagCompound();
                if (tag != null) {
                    tag.removeTag(COMPATIBILITY_TAG);
                    if (tag.isEmpty()) {
                        itemStack.setTagCompound(null);
                    }
                }
            }
            universalOrgans--;
        }
    }
}
