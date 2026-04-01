package com.wurtzitane.vivisection.common.chestcavity;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.util.Constants;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

public final class ChestCavityPlayerFileStorage {

    private static final String FORGE_DATA_TAG = "ForgeData";
    private static final String BACKUP_SUFFIX = "vivisection";

    private ChestCavityPlayerFileStorage() {
    }

    public static boolean loadFromPlayerDataFile(File playerDirectory, String playerUuid, ChestCavityInstance instance)
        throws IOException {
        File playerDataFile = getPlayerDataFile(playerDirectory, playerUuid);
        if (!playerDataFile.isFile()) {
            return false;
        }

        NBTTagCompound tag;
        try (FileInputStream inputStream = new FileInputStream(playerDataFile)) {
            tag = CompressedStreamTools.readCompressed(inputStream);
        }
        if (tag == null) {
            return false;
        }

        if (tag.hasKey(FORGE_DATA_TAG, Constants.NBT.TAG_COMPOUND)) {
            NBTTagCompound forgeData = tag.getCompoundTag(FORGE_DATA_TAG);
            if (forgeData.hasKey(EntityPlayer.PERSISTED_NBT_TAG, Constants.NBT.TAG_COMPOUND)) {
                NBTTagCompound persisted = forgeData.getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG);
                if (persisted.hasKey(ChestCavityEntityAccess.PERSISTED_DATA_TAG, Constants.NBT.TAG_COMPOUND)) {
                    instance.readFromNBT(persisted.getCompoundTag(ChestCavityEntityAccess.PERSISTED_DATA_TAG));
                    return true;
                }
            }
        }

        if (tag.hasKey("ChestCavity", Constants.NBT.TAG_COMPOUND)) {
            instance.readFromNBT(tag);
            return true;
        }
        return false;
    }

    public static boolean loadFromBackupFile(File playerDirectory, String playerUuid, ChestCavityInstance instance)
        throws IOException {
        File backupFile = getBackupFile(playerDirectory, playerUuid);
        if (!backupFile.isFile()) {
            return false;
        }

        NBTTagCompound tag = CompressedStreamTools.read(backupFile);
        if (tag == null) {
            return false;
        }
        instance.readFromNBT(tag);
        return true;
    }

    public static void saveBackupFile(File playerDirectory, String playerUuid, ChestCavityInstance instance) throws IOException {
        NBTTagCompound tag = new NBTTagCompound();
        instance.writeToNBT(tag);
        CompressedStreamTools.safeWrite(tag, getBackupFile(playerDirectory, playerUuid));
    }

    public static void patchPlayerDataFile(File playerDirectory, String playerUuid, ChestCavityInstance instance)
        throws IOException {
        File playerDataFile = getPlayerDataFile(playerDirectory, playerUuid);
        NBTTagCompound playerTag = new NBTTagCompound();

        if (playerDataFile.isFile()) {
            try (FileInputStream inputStream = new FileInputStream(playerDataFile)) {
                NBTTagCompound loadedTag = CompressedStreamTools.readCompressed(inputStream);
                if (loadedTag != null) {
                    playerTag = loadedTag;
                }
            }
        }

        NBTTagCompound chestCavityWrapper = new NBTTagCompound();
        instance.writeToNBT(chestCavityWrapper);

        NBTTagCompound forgeData = playerTag.hasKey(FORGE_DATA_TAG, Constants.NBT.TAG_COMPOUND)
            ? playerTag.getCompoundTag(FORGE_DATA_TAG)
            : new NBTTagCompound();
        NBTTagCompound persisted = forgeData.hasKey(EntityPlayer.PERSISTED_NBT_TAG, Constants.NBT.TAG_COMPOUND)
            ? forgeData.getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG)
            : new NBTTagCompound();
        persisted.setTag(ChestCavityEntityAccess.PERSISTED_DATA_TAG, chestCavityWrapper);
        forgeData.setTag(EntityPlayer.PERSISTED_NBT_TAG, persisted);
        playerTag.setTag(FORGE_DATA_TAG, forgeData);
        instance.writeToNBT(playerTag);

        File tempFile = new File(playerDataFile.getAbsolutePath() + ".vivisection_tmp");
        if (tempFile.exists() && !tempFile.delete()) {
            throw new IOException("Failed to delete " + tempFile);
        }

        try (FileOutputStream outputStream = new FileOutputStream(tempFile)) {
            CompressedStreamTools.writeCompressed(playerTag, outputStream);
        }

        if (playerDataFile.exists() && !playerDataFile.delete()) {
            throw new IOException("Failed to delete " + playerDataFile);
        }
        if (!tempFile.renameTo(playerDataFile)) {
            throw new IOException("Failed to rename " + tempFile + " to " + playerDataFile);
        }
    }

    private static File getBackupFile(File playerDirectory, String playerUuid) {
        return new File(playerDirectory, playerUuid + "." + BACKUP_SUFFIX);
    }

    private static File getPlayerDataFile(File playerDirectory, String playerUuid) {
        return new File(playerDirectory, playerUuid + ".dat");
    }
}
