package com.wurtzitane.vivisection.common.chestcavity;

import com.wurtzitane.vivisection.common.config.CCConfig;
import com.wurtzitane.vivisection.common.data.ChestCavityType;
import net.minecraft.util.ResourceLocation;

import javax.annotation.Nullable;

public final class ChestCavityResolution {

    private final ResourceLocation entityId;
    @Nullable
    private final ResourceLocation assignmentTypeId;
    private final ChestCavityType type;
    private final ChestCavityResolutionKind kind;
    private final CCConfig.UnsupportedEntityMode unsupportedMode;

    public ChestCavityResolution(
        ResourceLocation entityId,
        @Nullable ResourceLocation assignmentTypeId,
        ChestCavityType type,
        ChestCavityResolutionKind kind,
        CCConfig.UnsupportedEntityMode unsupportedMode
    ) {
        this.entityId = entityId;
        this.assignmentTypeId = assignmentTypeId;
        this.type = type;
        this.kind = kind;
        this.unsupportedMode = unsupportedMode;
    }

    public ResourceLocation getEntityId() {
        return entityId;
    }

    @Nullable
    public ResourceLocation getAssignmentTypeId() {
        return assignmentTypeId;
    }

    public ChestCavityType getType() {
        return type;
    }

    public ChestCavityResolutionKind getKind() {
        return kind;
    }

    public CCConfig.UnsupportedEntityMode getUnsupportedMode() {
        return unsupportedMode;
    }

    public boolean isAssigned() {
        return kind == ChestCavityResolutionKind.ASSIGNED;
    }

    public boolean isUnopenableUnsupported() {
        return kind == ChestCavityResolutionKind.UNSUPPORTED_UNOPENABLE;
    }

    public boolean isFallbackResolved() {
        return kind != ChestCavityResolutionKind.ASSIGNED && kind != ChestCavityResolutionKind.UNSUPPORTED_UNOPENABLE;
    }
}
