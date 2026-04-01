package com.wurtzitane.vivisection.compat.gregtech;

import com.wurtzitane.vivisection.Tags;
import com.wurtzitane.vivisection.Vivisection;
import com.wurtzitane.vivisection.common.config.CCConfig;
import gregtech.api.GTValues;
import gregtech.api.GregTechAPI;
import gregtech.api.unification.material.Materials;
import gregtech.common.metatileentities.MetaTileEntities;
import net.minecraft.util.ResourceLocation;

public final class GTCompatRegistrar {

    private static boolean registered;

    private GTCompatRegistrar() {
    }

    public static void register() {
        if (registered) {
            return;
        }
        registered = true;

        ensureRegistry();
        log("Registering Vivisection GregTech freezers into the live GregTech MTE registry.");

        if (CCConfig.INSTANCE.ENABLE_GT_SUPER_FREEZERS) {
            registerSuperFreezers();
        }
        if (CCConfig.INSTANCE.ENABLE_GT_QUANTUM_FREEZERS) {
            registerQuantumFreezers();
        }
    }

    public static void ensureRegistry() {
        if (GregTechAPI.mteManager == null) {
            throw new IllegalStateException("GregTech MTE manager is not ready yet");
        }
        try {
            GregTechAPI.mteManager.getRegistry(Tags.MOD_ID);
        } catch (IllegalArgumentException ignored) {
            GregTechAPI.mteManager.createRegistry(Tags.MOD_ID);
        }
    }

    private static void registerSuperFreezers() {
        MetaTileEntities.registerMetaTileEntity(
            32100,
            new MetaTileEntityVivisectionSuperFreezer(
                new ResourceLocation(Tags.MOD_ID, "super_freezer_i"),
                Materials.Steel,
                CCConfig.INSTANCE.GT_SUPER_FREEZER_GRID_SIZES[0],
                CCConfig.INSTANCE.GT_SUPER_FREEZER_SLOT_CAPS[0]
            )
        );
        MetaTileEntities.registerMetaTileEntity(
            32101,
            new MetaTileEntityVivisectionSuperFreezer(
                new ResourceLocation(Tags.MOD_ID, "super_freezer_ii"),
                Materials.Aluminium,
                CCConfig.INSTANCE.GT_SUPER_FREEZER_GRID_SIZES[1],
                CCConfig.INSTANCE.GT_SUPER_FREEZER_SLOT_CAPS[1]
            )
        );
        MetaTileEntities.registerMetaTileEntity(
            32102,
            new MetaTileEntityVivisectionSuperFreezer(
                new ResourceLocation(Tags.MOD_ID, "super_freezer_iii"),
                Materials.StainlessSteel,
                CCConfig.INSTANCE.GT_SUPER_FREEZER_GRID_SIZES[2],
                CCConfig.INSTANCE.GT_SUPER_FREEZER_SLOT_CAPS[2]
            )
        );
        MetaTileEntities.registerMetaTileEntity(
            32103,
            new MetaTileEntityVivisectionSuperFreezer(
                new ResourceLocation(Tags.MOD_ID, "super_freezer_iv"),
                Materials.Titanium,
                CCConfig.INSTANCE.GT_SUPER_FREEZER_GRID_SIZES[3],
                CCConfig.INSTANCE.GT_SUPER_FREEZER_SLOT_CAPS[3]
            )
        );
        MetaTileEntities.registerMetaTileEntity(
            32104,
            new MetaTileEntityVivisectionSuperFreezer(
                new ResourceLocation(Tags.MOD_ID, "super_freezer_v"),
                Materials.TungstenSteel,
                CCConfig.INSTANCE.GT_SUPER_FREEZER_GRID_SIZES[4],
                CCConfig.INSTANCE.GT_SUPER_FREEZER_SLOT_CAPS[4]
            )
        );
    }

    private static void registerQuantumFreezers() {
        MetaTileEntities.registerMetaTileEntity(
            32105,
            new MetaTileEntityVivisectionQuantumFreezer(
                new ResourceLocation(Tags.MOD_ID, "quantum_freezer_i"),
                GTValues.LuV,
                CCConfig.INSTANCE.GT_QUANTUM_FREEZER_CAPACITIES[0]
            )
        );
        MetaTileEntities.registerMetaTileEntity(
            32106,
            new MetaTileEntityVivisectionQuantumFreezer(
                new ResourceLocation(Tags.MOD_ID, "quantum_freezer_ii"),
                GTValues.ZPM,
                CCConfig.INSTANCE.GT_QUANTUM_FREEZER_CAPACITIES[1]
            )
        );
        MetaTileEntities.registerMetaTileEntity(
            32107,
            new MetaTileEntityVivisectionQuantumFreezer(
                new ResourceLocation(Tags.MOD_ID, "quantum_freezer_iii"),
                GTValues.UV,
                CCConfig.INSTANCE.GT_QUANTUM_FREEZER_CAPACITIES[2]
            )
        );
        MetaTileEntities.registerMetaTileEntity(
            32108,
            new MetaTileEntityVivisectionQuantumFreezer(
                new ResourceLocation(Tags.MOD_ID, "quantum_freezer_iv"),
                GTValues.UHV,
                CCConfig.INSTANCE.GT_QUANTUM_FREEZER_CAPACITIES[3]
            )
        );
        MetaTileEntities.registerMetaTileEntity(
            32109,
            new MetaTileEntityVivisectionQuantumFreezer(
                new ResourceLocation(Tags.MOD_ID, "quantum_freezer_v"),
                GTValues.UEV,
                CCConfig.INSTANCE.GT_QUANTUM_FREEZER_CAPACITIES[4]
            )
        );
    }

    private static void log(String message, Object... args) {
        if (CCConfig.INSTANCE.getData().debug.logGregTechCompat) {
            Vivisection.LOGGER.info(message, args);
        }
    }
}
