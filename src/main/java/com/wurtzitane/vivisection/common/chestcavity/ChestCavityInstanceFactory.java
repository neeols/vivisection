package com.wurtzitane.vivisection.common.chestcavity;

import com.wurtzitane.vivisection.common.data.CCStaticData;
import com.wurtzitane.vivisection.common.data.ChestCavityType;
import com.wurtzitane.vivisection.common.data.ChestCavityTypes;
import com.wurtzitane.vivisection.common.config.CCConfig;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;

public final class ChestCavityInstanceFactory {

    public static final ResourceLocation PLAYER_ENTITY_ID = new ResourceLocation("minecraft", "player");
    private static final ResourceLocation DEFAULT_TYPE_ID = new ResourceLocation("chestcavity", "types/default.json");
    private static final ResourceLocation NULL_TYPE_ID = new ResourceLocation("chestcavity", "types/null.json");
    private static final ResourceLocation PSEUDO_UNSUPPORTED_TYPE_ID =
        new ResourceLocation("chestcavity", "types/unsupported/pseudo_organs.json");

    private ChestCavityInstanceFactory() {
    }

    public static ChestCavityInstance create(EntityLivingBase owner) {
        return new ChestCavityInstance(owner, resolve(owner));
    }

    public static ChestCavityType resolveType(EntityLivingBase owner) {
        return resolve(owner).getType();
    }

    public static ChestCavityType resolveType(ResourceLocation typeId, EntityLivingBase owner) {
        return resolve(typeId, owner).getType();
    }

    public static ResourceLocation getEntityId(EntityLivingBase owner) {
        if (owner instanceof EntityPlayer) {
            return PLAYER_ENTITY_ID;
        }
        return EntityList.getKey(owner);
    }

    public static ChestCavityResolution resolve(EntityLivingBase owner) {
        return resolve(null, owner);
    }

    public static ChestCavityResolution resolve(ResourceLocation persistedTypeId, EntityLivingBase owner) {
        ResourceLocation entityId = getEntityId(owner);
        ResourceLocation assignedTypeId = entityId == null
            ? null
            : CCStaticData.getEntityAssignmentManager().getAssignedType(entityId);
        CCConfig.UnsupportedEntityMode mode = CCConfig.INSTANCE.UNSUPPORTED_ENTITY_MODE;

        if (assignedTypeId != null) {
            ChestCavityType assignedType = ChestCavityTypes.getType(assignedTypeId);
            if (assignedType != null) {
                return new ChestCavityResolution(
                    entityId == null ? PLAYER_ENTITY_ID : entityId,
                    assignedTypeId,
                    assignedType,
                    ChestCavityResolutionKind.ASSIGNED,
                    mode
                );
            }
        }

        if (persistedTypeId != null && !isFallbackType(persistedTypeId)) {
            ChestCavityType persistedType = ChestCavityTypes.getType(persistedTypeId);
            if (persistedType != null) {
                return new ChestCavityResolution(
                    entityId == null ? PLAYER_ENTITY_ID : entityId,
                    null,
                    persistedType,
                    ChestCavityResolutionKind.PERSISTED_CUSTOM,
                    mode
                );
            }
        }

        return fallbackResolution(entityId == null ? PLAYER_ENTITY_ID : entityId, mode);
    }

    private static ChestCavityResolution fallbackResolution(
        ResourceLocation entityId,
        CCConfig.UnsupportedEntityMode mode
    ) {
        if (mode == CCConfig.UnsupportedEntityMode.PSEUDO_ORGAN) {
            ChestCavityType pseudoType = ChestCavityTypes.getType(PSEUDO_UNSUPPORTED_TYPE_ID);
            if (pseudoType != null) {
                return new ChestCavityResolution(
                    entityId,
                    null,
                    pseudoType,
                    ChestCavityResolutionKind.FALLBACK_PSEUDO_ORGAN,
                    mode
                );
            }
        }
        if (mode == CCConfig.UnsupportedEntityMode.DIRT) {
            ChestCavityType dirtType = ChestCavityTypes.getType(DEFAULT_TYPE_ID);
            if (dirtType != null) {
                return new ChestCavityResolution(
                    entityId,
                    null,
                    dirtType,
                    ChestCavityResolutionKind.FALLBACK_DIRT,
                    mode
                );
            }
        }

        ChestCavityType nullType = ChestCavityTypes.getType(NULL_TYPE_ID);
        if (nullType != null) {
            return new ChestCavityResolution(
                entityId,
                null,
                nullType,
                ChestCavityResolutionKind.UNSUPPORTED_UNOPENABLE,
                mode
            );
        }

        ChestCavityType dirtType = ChestCavityTypes.getType(DEFAULT_TYPE_ID);
        if (dirtType != null) {
            return new ChestCavityResolution(
                entityId,
                null,
                dirtType,
                ChestCavityResolutionKind.FALLBACK_DIRT,
                mode
            );
        }
        throw new IllegalStateException("No fallback chest cavity types are available.");
    }

    private static boolean isFallbackType(ResourceLocation typeId) {
        return DEFAULT_TYPE_ID.equals(typeId) || NULL_TYPE_ID.equals(typeId) || PSEUDO_UNSUPPORTED_TYPE_ID.equals(typeId);
    }
}
