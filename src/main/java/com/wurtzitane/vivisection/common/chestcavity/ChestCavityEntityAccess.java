package com.wurtzitane.vivisection.common.chestcavity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;

import javax.annotation.Nullable;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;

public final class ChestCavityEntityAccess {

    static final String PERSISTED_DATA_TAG = "VivisectionChestCavityData";
    private static final Map<EntityLivingBase, ChestCavityInstance> FALLBACK_INSTANCES =
        Collections.synchronizedMap(new WeakHashMap<EntityLivingBase, ChestCavityInstance>());

    private ChestCavityEntityAccess() {
    }

    public static Optional<ChestCavityInstance> find(@Nullable Entity entity) {
        if (!(entity instanceof EntityLivingBase)) {
            return Optional.empty();
        }
        return find((EntityLivingBase) entity);
    }

    public static Optional<ChestCavityInstance> find(@Nullable EntityLivingBase entity) {
        if (entity == null) {
            return Optional.empty();
        }

        ChestCavityInstance instance = getInterfaceInstance(entity);
        if (instance == null) {
            instance = getReflectiveInstance(entity);
        }
        if (instance == null) {
            instance = FALLBACK_INSTANCES.get(entity);
        }
        if (instance == null && hasPersistedData(entity)) {
            instance = ChestCavityInstanceFactory.create(entity);
            attach(entity, instance);
            loadPersistentData(entity, instance);
        }
        if (instance != null) {
            FALLBACK_INSTANCES.put(entity, instance);
        }
        return Optional.ofNullable(instance);
    }

    public static ChestCavityInstance getOrCreate(EntityLivingBase entity) {
        ChestCavityInstance instance = find(entity).orElse(null);
        if (instance != null) {
            return instance;
        }

        instance = ChestCavityInstanceFactory.create(entity);
        attach(entity, instance);
        if (!loadPersistentData(entity, instance)) {
            persist(entity, instance);
        }
        return instance;
    }

    public static void attach(EntityLivingBase entity, ChestCavityInstance instance) {
        if (entity instanceof IChestCavityEntity) {
            ((IChestCavityEntity) entity).setChestCavityInstance(instance);
        } else {
            setReflectiveInstance(entity, instance);
        }
        FALLBACK_INSTANCES.put(entity, instance);
    }

    public static boolean hasPersistedData(EntityLivingBase entity) {
        NBTTagCompound root = getPersistentDataRoot(entity, false);
        return root != null && root.hasKey(PERSISTED_DATA_TAG, 10);
    }

    public static void persist(ChestCavityInstance instance) {
        persist(instance.getOwner(), instance);
    }

    public static void persist(EntityLivingBase entity, ChestCavityInstance instance) {
        NBTTagCompound wrapper = new NBTTagCompound();
        instance.writeToNBT(wrapper);
        getPersistentDataRoot(entity, true).setTag(PERSISTED_DATA_TAG, wrapper);
        FALLBACK_INSTANCES.put(entity, instance);
    }

    public static boolean loadPersistedData(EntityLivingBase entity, ChestCavityInstance instance) {
        return loadPersistentData(entity, instance);
    }

    @Nullable
    private static ChestCavityInstance getInterfaceInstance(EntityLivingBase entity) {
        if (!(entity instanceof IChestCavityEntity)) {
            return null;
        }
        return ((IChestCavityEntity) entity).getChestCavityInstance();
    }

    @Nullable
    private static ChestCavityInstance getReflectiveInstance(EntityLivingBase entity) {
        try {
            Method method = entity.getClass().getMethod("getChestCavityInstance");
            Object result = method.invoke(entity);
            return result instanceof ChestCavityInstance ? (ChestCavityInstance) result : null;
        } catch (ReflectiveOperationException ignored) {
            return null;
        }
    }

    private static void setReflectiveInstance(EntityLivingBase entity, ChestCavityInstance instance) {
        try {
            Method method = entity.getClass().getMethod("setChestCavityInstance", ChestCavityInstance.class);
            method.invoke(entity, instance);
        } catch (ReflectiveOperationException ignored) {
        }
    }

    private static boolean loadPersistentData(EntityLivingBase entity, ChestCavityInstance instance) {
        NBTTagCompound root = getPersistentDataRoot(entity, false);
        if (root == null || !root.hasKey(PERSISTED_DATA_TAG, 10)) {
            return false;
        }

        instance.readFromNBT(root.getCompoundTag(PERSISTED_DATA_TAG));
        FALLBACK_INSTANCES.put(entity, instance);
        return true;
    }

    @Nullable
    private static NBTTagCompound getPersistentDataRoot(EntityLivingBase entity, boolean create) {
        NBTTagCompound entityData = entity.getEntityData();
        if (entity instanceof EntityPlayer) {
            if (!entityData.hasKey(EntityPlayer.PERSISTED_NBT_TAG, 10)) {
                if (!create) {
                    return null;
                }
                entityData.setTag(EntityPlayer.PERSISTED_NBT_TAG, new NBTTagCompound());
            }
            return entityData.getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG);
        }
        return entityData;
    }
}
