package com.wurtzitane.vivisection.compat.gregtech;

import com.wurtzitane.vivisection.Vivisection;
import com.wurtzitane.vivisection.common.config.CCConfig;
import gregtech.api.recipes.ModHandler;
import gregtech.api.unification.material.MarkerMaterials;
import gregtech.api.unification.stack.UnificationEntry;
import gregtech.common.blocks.BlockMetalCasing;
import gregtech.common.blocks.MetaBlocks;
import gregtech.common.items.MetaItems;
import gregtech.common.metatileentities.MetaTileEntities;
import gregtech.loaders.recipe.MetaTileEntityLoader;
import net.minecraftforge.fml.common.Loader;

import static gregtech.api.unification.material.Materials.Darmstadtium;
import static gregtech.api.unification.material.Materials.NaquadahAlloy;
import static gregtech.api.unification.material.Materials.Neutronium;
import static gregtech.api.unification.material.Materials.Platinum;
import static gregtech.api.unification.material.Materials.RhodiumPlatedPalladium;
import static gregtech.api.unification.material.Materials.Steel;
import static gregtech.api.unification.material.Materials.StainlessSteel;
import static gregtech.api.unification.material.Materials.Titanium;
import static gregtech.api.unification.material.Materials.TungstenSteel;
import static gregtech.api.unification.ore.OrePrefix.cableGtSingle;
import static gregtech.api.unification.ore.OrePrefix.plate;
import static gregtech.api.unification.ore.OrePrefix.plateDense;
import static gregtech.loaders.recipe.CraftingComponents.CABLE;
import static gregtech.loaders.recipe.CraftingComponents.CIRCUIT;
import static gregtech.loaders.recipe.CraftingComponents.HULL;
import static gregtech.loaders.recipe.CraftingComponents.PLATE;

public final class GTMachineRecipeGenerator {

    private static boolean registered;

    private GTMachineRecipeGenerator() {
    }

    public static synchronized void registerRecipes() {
        if (registered || !Loader.isModLoaded("gregtech") || !CCConfig.INSTANCE.ENABLE_GREGTECH_COMPAT) {
            return;
        }
        registered = true;

        if (!GTCompatRegistrar.isRegistered()) {
            Vivisection.LOGGER.warn("Skipping Vivisection GregTech machine recipes because MTE registration has not completed yet.");
            return;
        }

        int recipes = 0;
        if (CCConfig.INSTANCE.ENABLE_GT_SUPER_FREEZERS) {
            registerSuperFreezers();
            recipes += GTCompatRegistrar.SUPER_FREEZERS.length;
        }
        if (CCConfig.INSTANCE.ENABLE_GT_QUANTUM_FREEZERS) {
            registerQuantumFreezers();
            recipes += GTCompatRegistrar.QUANTUM_FREEZERS.length;
        }
        if (CCConfig.INSTANCE.ENABLE_CORPSE_EXPANSION
            && CCConfig.INSTANCE.ENABLE_CORPSE_PROCESSING
            && CCConfig.INSTANCE.ENABLE_GT_CORPSE_MACHINES) {
            registerCorpseFreezers();
            registerCorpseDissectionMachine();
            recipes += GTCompatRegistrar.CORPSE_FREEZERS.length + 1;
        }

        Vivisection.LOGGER.info("Registered {} GregTech machine item recipes for Vivisection compat content.", Integer.valueOf(recipes));
    }

    private static void registerSuperFreezers() {
        ModHandler.addShapedRecipe(true, "vivisection_super_freezer_i",
            GTCompatRegistrar.SUPER_FREEZERS[0].getStackForm(),
            "CPC", "PFP", "CHC",
            'C', new UnificationEntry(gregtech.api.unification.ore.OrePrefix.circuit, MarkerMaterials.Tier.LV),
            'P', new UnificationEntry(plate, Steel),
            'F', MetaTileEntities.STEEL_CRATE.getStackForm(),
            'H', MetaBlocks.METAL_CASING.getItemVariant(BlockMetalCasing.MetalCasingType.ALUMINIUM_FROSTPROOF));
        ModHandler.addShapedRecipe(true, "vivisection_super_freezer_ii",
            GTCompatRegistrar.SUPER_FREEZERS[1].getStackForm(),
            "CPC", "PFP", "CHC",
            'C', new UnificationEntry(gregtech.api.unification.ore.OrePrefix.circuit, MarkerMaterials.Tier.MV),
            'P', new UnificationEntry(plate, gregtech.api.unification.material.Materials.Aluminium),
            'F', MetaTileEntities.ALUMINIUM_CRATE.getStackForm(),
            'H', MetaBlocks.METAL_CASING.getItemVariant(BlockMetalCasing.MetalCasingType.ALUMINIUM_FROSTPROOF));
        ModHandler.addShapedRecipe(true, "vivisection_super_freezer_iii",
            GTCompatRegistrar.SUPER_FREEZERS[2].getStackForm(),
            "CGC", "PFP", "CHC",
            'C', new UnificationEntry(gregtech.api.unification.ore.OrePrefix.circuit, MarkerMaterials.Tier.HV),
            'G', MetaItems.FIELD_GENERATOR_LV.getStackForm(),
            'P', new UnificationEntry(plate, StainlessSteel),
            'F', MetaTileEntities.STAINLESS_STEEL_CRATE.getStackForm(),
            'H', MetaBlocks.METAL_CASING.getItemVariant(BlockMetalCasing.MetalCasingType.ALUMINIUM_FROSTPROOF));
        ModHandler.addShapedRecipe(true, "vivisection_super_freezer_iv",
            GTCompatRegistrar.SUPER_FREEZERS[3].getStackForm(),
            "CGC", "PFP", "CHC",
            'C', new UnificationEntry(gregtech.api.unification.ore.OrePrefix.circuit, MarkerMaterials.Tier.EV),
            'G', MetaItems.FIELD_GENERATOR_MV.getStackForm(),
            'P', new UnificationEntry(plate, Titanium),
            'F', MetaTileEntities.TITANIUM_CRATE.getStackForm(),
            'H', MetaBlocks.METAL_CASING.getItemVariant(BlockMetalCasing.MetalCasingType.ALUMINIUM_FROSTPROOF));
        ModHandler.addShapedRecipe(true, "vivisection_super_freezer_v",
            GTCompatRegistrar.SUPER_FREEZERS[4].getStackForm(),
            "CGC", "PFP", "CHC",
            'C', new UnificationEntry(gregtech.api.unification.ore.OrePrefix.circuit, MarkerMaterials.Tier.IV),
            'G', MetaItems.FIELD_GENERATOR_HV.getStackForm(),
            'P', new UnificationEntry(plate, TungstenSteel),
            'F', MetaTileEntities.TUNGSTENSTEEL_CRATE.getStackForm(),
            'H', MetaBlocks.METAL_CASING.getItemVariant(BlockMetalCasing.MetalCasingType.ALUMINIUM_FROSTPROOF));
    }

    private static void registerQuantumFreezers() {
        ModHandler.addShapedRecipe(true, "vivisection_quantum_freezer_i",
            GTCompatRegistrar.QUANTUM_FREEZERS[0].getStackForm(),
            "CPC", "PHP", "CFC",
            'C', new UnificationEntry(gregtech.api.unification.ore.OrePrefix.circuit, MarkerMaterials.Tier.IV),
            'P', new UnificationEntry(plateDense, TungstenSteel),
            'H', GTCompatRegistrar.SUPER_FREEZERS[4].getStackForm(),
            'F', MetaItems.FIELD_GENERATOR_EV.getStackForm());
        ModHandler.addShapedRecipe(true, "vivisection_quantum_freezer_ii",
            GTCompatRegistrar.QUANTUM_FREEZERS[1].getStackForm(),
            "CPC", "PHP", "CFC",
            'C', new UnificationEntry(gregtech.api.unification.ore.OrePrefix.circuit, MarkerMaterials.Tier.LuV),
            'P', new UnificationEntry(plateDense, RhodiumPlatedPalladium),
            'H', GTCompatRegistrar.QUANTUM_FREEZERS[0].getStackForm(),
            'F', MetaItems.FIELD_GENERATOR_IV.getStackForm());
        ModHandler.addShapedRecipe(true, "vivisection_quantum_freezer_iii",
            GTCompatRegistrar.QUANTUM_FREEZERS[2].getStackForm(),
            "CPC", "PHP", "CFC",
            'C', new UnificationEntry(gregtech.api.unification.ore.OrePrefix.circuit, MarkerMaterials.Tier.ZPM),
            'P', new UnificationEntry(plateDense, NaquadahAlloy),
            'H', GTCompatRegistrar.QUANTUM_FREEZERS[1].getStackForm(),
            'F', MetaItems.FIELD_GENERATOR_LuV.getStackForm());
        ModHandler.addShapedRecipe(true, "vivisection_quantum_freezer_iv",
            GTCompatRegistrar.QUANTUM_FREEZERS[3].getStackForm(),
            "CPC", "PHP", "CFC",
            'C', new UnificationEntry(gregtech.api.unification.ore.OrePrefix.circuit, MarkerMaterials.Tier.UV),
            'P', new UnificationEntry(plateDense, Darmstadtium),
            'H', GTCompatRegistrar.QUANTUM_FREEZERS[2].getStackForm(),
            'F', MetaItems.FIELD_GENERATOR_ZPM.getStackForm());
        ModHandler.addShapedRecipe(true, "vivisection_quantum_freezer_v",
            GTCompatRegistrar.QUANTUM_FREEZERS[4].getStackForm(),
            "CPC", "PHP", "CFC",
            'C', new UnificationEntry(gregtech.api.unification.ore.OrePrefix.circuit, MarkerMaterials.Tier.UEV),
            'P', new UnificationEntry(plateDense, Neutronium),
            'H', GTCompatRegistrar.QUANTUM_FREEZERS[3].getStackForm(),
            'F', MetaItems.FIELD_GENERATOR_UHV.getStackForm());
    }

    private static void registerCorpseFreezers() {
        MetaTileEntityLoader.registerMachineRecipe(
            GTCompatRegistrar.CORPSE_FREEZERS,
            "PCP", "FHF", "WCW",
            'P', PLATE,
            'C', CIRCUIT,
            'H', HULL,
            'W', CABLE,
            'F', MetaBlocks.METAL_CASING.getItemVariant(BlockMetalCasing.MetalCasingType.ALUMINIUM_FROSTPROOF)
        );
    }

    private static void registerCorpseDissectionMachine() {
        ModHandler.addShapedRecipe(true, "vivisection_corpse_dissection_machine",
            GTCompatRegistrar.CORPSE_DISSECTION_MACHINE.getStackForm(),
            "RCR", "SFS", "PWP",
            'R', MetaItems.ROBOT_ARM_IV.getStackForm(),
            'C', new UnificationEntry(gregtech.api.unification.ore.OrePrefix.circuit, MarkerMaterials.Tier.IV),
            'S', GTCompatRegistrar.CORPSE_FREEZERS[5].getStackForm(),
            'F', MetaBlocks.METAL_CASING.getItemVariant(BlockMetalCasing.MetalCasingType.STAINLESS_CLEAN),
            'P', MetaItems.CONVEYOR_MODULE_IV.getStackForm(),
            'W', new UnificationEntry(cableGtSingle, Platinum));
    }
}
