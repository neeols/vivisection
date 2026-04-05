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
    public static final MetaTileEntityVivisectionSuperFreezer[] SUPER_FREEZERS = new MetaTileEntityVivisectionSuperFreezer[5];
    public static final MetaTileEntityVivisectionQuantumFreezer[] QUANTUM_FREEZERS = new MetaTileEntityVivisectionQuantumFreezer[5];
    public static final MetaTileEntityVivisectionCorpseFreezer[] CORPSE_FREEZERS = new MetaTileEntityVivisectionCorpseFreezer[11];
    public static MetaTileEntityVivisectionDissectionMachine CORPSE_DISSECTION_MACHINE;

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
        registerCorpseMachines();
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

    public static boolean isRegistered() {
        return registered;
    }

    private static void registerSuperFreezers() {
        SUPER_FREEZERS[0] = MetaTileEntities.registerMetaTileEntity(
            32100,
            new MetaTileEntityVivisectionSuperFreezer(
                new ResourceLocation(Tags.MOD_ID, "super_freezer_i"),
                Materials.Steel,
                CCConfig.INSTANCE.GT_SUPER_FREEZER_GRID_SIZES[0],
                CCConfig.INSTANCE.GT_SUPER_FREEZER_SLOT_CAPS[0]
            )
        );
        SUPER_FREEZERS[1] = MetaTileEntities.registerMetaTileEntity(
            32101,
            new MetaTileEntityVivisectionSuperFreezer(
                new ResourceLocation(Tags.MOD_ID, "super_freezer_ii"),
                Materials.Aluminium,
                CCConfig.INSTANCE.GT_SUPER_FREEZER_GRID_SIZES[1],
                CCConfig.INSTANCE.GT_SUPER_FREEZER_SLOT_CAPS[1]
            )
        );
        SUPER_FREEZERS[2] = MetaTileEntities.registerMetaTileEntity(
            32102,
            new MetaTileEntityVivisectionSuperFreezer(
                new ResourceLocation(Tags.MOD_ID, "super_freezer_iii"),
                Materials.StainlessSteel,
                CCConfig.INSTANCE.GT_SUPER_FREEZER_GRID_SIZES[2],
                CCConfig.INSTANCE.GT_SUPER_FREEZER_SLOT_CAPS[2]
            )
        );
        SUPER_FREEZERS[3] = MetaTileEntities.registerMetaTileEntity(
            32103,
            new MetaTileEntityVivisectionSuperFreezer(
                new ResourceLocation(Tags.MOD_ID, "super_freezer_iv"),
                Materials.Titanium,
                CCConfig.INSTANCE.GT_SUPER_FREEZER_GRID_SIZES[3],
                CCConfig.INSTANCE.GT_SUPER_FREEZER_SLOT_CAPS[3]
            )
        );
        SUPER_FREEZERS[4] = MetaTileEntities.registerMetaTileEntity(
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
        QUANTUM_FREEZERS[0] = MetaTileEntities.registerMetaTileEntity(
            32105,
            new MetaTileEntityVivisectionQuantumFreezer(
                new ResourceLocation(Tags.MOD_ID, "quantum_freezer_i"),
                GTValues.LuV,
                CCConfig.INSTANCE.GT_QUANTUM_FREEZER_CAPACITIES[0]
            )
        );
        QUANTUM_FREEZERS[1] = MetaTileEntities.registerMetaTileEntity(
            32106,
            new MetaTileEntityVivisectionQuantumFreezer(
                new ResourceLocation(Tags.MOD_ID, "quantum_freezer_ii"),
                GTValues.ZPM,
                CCConfig.INSTANCE.GT_QUANTUM_FREEZER_CAPACITIES[1]
            )
        );
        QUANTUM_FREEZERS[2] = MetaTileEntities.registerMetaTileEntity(
            32107,
            new MetaTileEntityVivisectionQuantumFreezer(
                new ResourceLocation(Tags.MOD_ID, "quantum_freezer_iii"),
                GTValues.UV,
                CCConfig.INSTANCE.GT_QUANTUM_FREEZER_CAPACITIES[2]
            )
        );
        QUANTUM_FREEZERS[3] = MetaTileEntities.registerMetaTileEntity(
            32108,
            new MetaTileEntityVivisectionQuantumFreezer(
                new ResourceLocation(Tags.MOD_ID, "quantum_freezer_iv"),
                GTValues.UHV,
                CCConfig.INSTANCE.GT_QUANTUM_FREEZER_CAPACITIES[3]
            )
        );
        QUANTUM_FREEZERS[4] = MetaTileEntities.registerMetaTileEntity(
            32109,
            new MetaTileEntityVivisectionQuantumFreezer(
                new ResourceLocation(Tags.MOD_ID, "quantum_freezer_v"),
                GTValues.UEV,
                CCConfig.INSTANCE.GT_QUANTUM_FREEZER_CAPACITIES[4]
            )
        );
    }

    private static void registerCorpseMachines() {
        final int[] tiers = new int[]{
            GTValues.ULV,
            GTValues.LV,
            GTValues.MV,
            GTValues.HV,
            GTValues.EV,
            GTValues.IV,
            GTValues.LuV,
            GTValues.ZPM,
            GTValues.UV,
            GTValues.UHV,
            GTValues.UEV
        };
        final String[] suffixes = new String[]{
            "ulv",
            "lv",
            "mv",
            "hv",
            "ev",
            "iv",
            "luv",
            "zpm",
            "uv",
            "uhv",
            "uev"
        };
        for (int i = 0; i < tiers.length; i++) {
            CORPSE_FREEZERS[i] = MetaTileEntities.registerMetaTileEntity(
                32110 + i,
                new MetaTileEntityVivisectionCorpseFreezer(
                    new ResourceLocation(Tags.MOD_ID, "corpse_freezer_" + suffixes[i]),
                    tiers[i]
                )
            );
        }
        CORPSE_DISSECTION_MACHINE = MetaTileEntities.registerMetaTileEntity(
            32130,
            new MetaTileEntityVivisectionDissectionMachine(
                new ResourceLocation(Tags.MOD_ID, "corpse_dissection_machine")
            )
        );
    }

    private static void log(String message, Object... args) {
        if (CCConfig.INSTANCE.getData().debug.logGregTechCompat) {
            Vivisection.LOGGER.info(message, args);
        }
    }
}
