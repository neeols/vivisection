package com.wurtzitane.vivisection.common.corpse;

import com.wurtzitane.vivisection.common.chestcavity.ChestCavityEntityAccess;
import com.wurtzitane.vivisection.common.chestcavity.ChestCavityInstance;
import com.wurtzitane.vivisection.common.chestcavity.ChestCavityInstanceFactory;
import com.wurtzitane.vivisection.common.config.CCConfig;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;

import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class CorpseDeathTracker {

    private static final Map<UUID, CorpseSnapshot> PENDING_SNAPSHOTS =
        Collections.synchronizedMap(new LinkedHashMap<UUID, CorpseSnapshot>());
    private static final Set<UUID> AUTHORITATIVE_PLAYER_CORPSES =
        Collections.synchronizedSet(new HashSet<UUID>());

    private CorpseDeathTracker() {
    }

    public static boolean shouldCapture(EntityLivingBase entity) {
        if (entity == null || entity.world.isRemote || !CCConfig.INSTANCE.ENABLE_CORPSE_EXPANSION || !CCConfig.INSTANCE.ENABLE_CORPSE_SPAWNING) {
            return false;
        }
        ResourceLocation entityId = ChestCavityInstanceFactory.getEntityId(entity);
        return entityId != null && CorpseDefinitionManager.hasCorpseForEntity(entityId);
    }

    public static void capture(EntityLivingBase entity, DamageSource source) {
        if (!shouldCapture(entity)) {
            return;
        }
        ChestCavityInstance chestCavity = ChestCavityEntityAccess.getOrCreate(entity);
        CorpseDefinition definition = CorpseDefinitionManager.getForEntity(ChestCavityInstanceFactory.getEntityId(entity));
        if (definition == null) {
            return;
        }
        PENDING_SNAPSHOTS.put(entity.getPersistentID(), CorpseSnapshot.capture(entity, chestCavity, definition, source));
        if (entity instanceof EntityPlayer) {
            AUTHORITATIVE_PLAYER_CORPSES.add(entity.getPersistentID());
        }
        clearTransientState(chestCavity);
    }

    public static CorpseSnapshot consume(EntityLivingBase entity) {
        return entity == null ? null : PENDING_SNAPSHOTS.remove(entity.getPersistentID());
    }

    public static CorpseSnapshot peek(EntityLivingBase entity) {
        return entity == null ? null : PENDING_SNAPSHOTS.get(entity.getPersistentID());
    }

    public static boolean consumeAuthoritativePlayerClone(UUID playerId) {
        return playerId != null && AUTHORITATIVE_PLAYER_CORPSES.remove(playerId);
    }

    private static void clearTransientState(ChestCavityInstance chestCavity) {
        chestCavity.getProjectileQueue().clear();
        if (chestCavity.getConnectedCrystal() != null) {
            chestCavity.getConnectedCrystal().setBeamTarget(null);
            chestCavity.setConnectedCrystal(null);
        }
    }
}
