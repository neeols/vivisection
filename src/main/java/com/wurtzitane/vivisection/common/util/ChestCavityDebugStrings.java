package com.wurtzitane.vivisection.common.util;

import com.wurtzitane.vivisection.common.chestcavity.ChestCavityInstance;
import com.wurtzitane.vivisection.common.chestcavity.ChestCavityResolution;
import com.wurtzitane.vivisection.common.chestcavity.ChestCavityDisplaySnapshot;
import com.wurtzitane.vivisection.common.chestcavity.ChestCavityUtil;
import com.wurtzitane.vivisection.common.parasite.ParasiteUtil;
import net.minecraft.util.ResourceLocation;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class ChestCavityDebugStrings {

    private static final DecimalFormat SCORE_FORMAT =
        new DecimalFormat("0.###", DecimalFormatSymbols.getInstance(Locale.US));

    private ChestCavityDebugStrings() {
    }

    public static String formatScores(ChestCavityInstance chestCavity) {
        ChestCavityDisplaySnapshot snapshot = ChestCavityUtil.buildDisplaySnapshot(chestCavity);
        StringBuilder builder = new StringBuilder();
        builder.append(chestCavity.getOwner().getName())
            .append(" entity=")
            .append(chestCavity.getResolution().getEntityId())
            .append(" type=")
            .append(chestCavity.getChestCavityTypeId())
            .append(" cavityName=")
            .append(snapshot.getEffectiveDisplayName())
            .append(" label=")
            .append(snapshot.hasCustomLabel() ? "custom" : "default")
            .append(" access=")
            .append(snapshot.isChestLocked() ? "locked" : "editable")
            .append(" lockState=")
            .append(chestCavity.getChestLockState())
            .append(" author=")
            .append(formatAuthor(snapshot))
            .append(" opened=")
            .append(chestCavity.isOpened())
            .append(" activeSlots=")
            .append(chestCavity.getActiveSlotCount())
            .append(" dormantOverflow=")
            .append(chestCavity.getDormantOverflowCount())
            .append(" parasites=")
            .append(ParasiteUtil.countParasites(chestCavity.getInventory(), true))
            .append(" augment=")
            .append(chestCavity.getEquipmentAugmentId() == null ? "<none>" : chestCavity.getEquipmentAugmentId())
            .append(" revision=")
            .append(chestCavity.getMetadataRevision())
            .append(" resolution=")
            .append(chestCavity.getResolution().getKind())
            .append(" scores=");

        List<String> parts = new ArrayList<String>();
        for (Map.Entry<ResourceLocation, Float> entry : chestCavity.getOrganScores().entrySet()) {
            parts.add(entry.getKey().getPath() + "=" + SCORE_FORMAT.format(entry.getValue().floatValue()));
        }
        Collections.sort(parts);
        if (parts.isEmpty()) {
            builder.append("<none>");
        } else {
            builder.append(String.join(", ", parts));
        }
        if (!chestCavity.getOrganPowers().isEmpty()) {
            List<String> powerParts = new ArrayList<String>();
            for (Map.Entry<ResourceLocation, Float> entry : chestCavity.getOrganPowers().entrySet()) {
                powerParts.add(entry.getKey().getPath() + "=" + SCORE_FORMAT.format(entry.getValue().floatValue()));
            }
            Collections.sort(powerParts);
            builder.append(" powers=").append(String.join(", ", powerParts));
        }
        return builder.toString();
    }

    public static String formatDiagnosis(ChestCavityInstance chestCavity) {
        ChestCavityResolution resolution = chestCavity.getResolution();
        ChestCavityDisplaySnapshot snapshot = ChestCavityUtil.buildDisplaySnapshot(chestCavity);
        StringBuilder builder = new StringBuilder();
        builder.append(chestCavity.getOwner().getName())
            .append(" entity=")
            .append(resolution.getEntityId())
            .append(" assignment=")
            .append(resolution.getAssignmentTypeId() == null ? "<none>" : resolution.getAssignmentTypeId())
            .append(" type=")
            .append(chestCavity.getChestCavityTypeId())
            .append(" cavityName=")
            .append(snapshot.getEffectiveDisplayName())
            .append(" label=")
            .append(snapshot.hasCustomLabel() ? "custom" : "default")
            .append(" access=")
            .append(snapshot.isChestLocked() ? "locked" : "editable")
            .append(" lockState=")
            .append(chestCavity.getChestLockState())
            .append(" author=")
            .append(formatAuthor(snapshot))
            .append(" resolution=")
            .append(resolution.getKind())
            .append(" fallbackMode=")
            .append(resolution.getUnsupportedMode())
            .append(" activeSlots=")
            .append(chestCavity.getActiveSlotCount())
            .append(" dormantOverflow=")
            .append(chestCavity.getDormantOverflowCount())
            .append(" augment=")
            .append(chestCavity.getEquipmentAugmentId() == null ? "<none>" : chestCavity.getEquipmentAugmentId())
            .append(" parasites=")
            .append(ParasiteUtil.summarizeParasites(chestCavity.getInventory(), true))
            .append(" opened=")
            .append(chestCavity.isOpened())
            .append(" revision=")
            .append(chestCavity.getMetadataRevision());
        return builder.toString();
    }

    private static String formatAuthor(ChestCavityDisplaySnapshot snapshot) {
        switch (snapshot.getLabelAuthorState()) {
            case REVEALED:
                return snapshot.getLabelAuthorName();
            case CONCEALED:
                return "<concealed>";
            case NONE:
            default:
                return "<none>";
        }
    }
}
