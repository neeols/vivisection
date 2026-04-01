package com.wurtzitane.vivisection.common;

import com.wurtzitane.vivisection.common.command.CCChestCavityCommand;
import com.wurtzitane.vivisection.common.config.CCConfig;
import com.wurtzitane.vivisection.common.data.CCStaticData;
import com.wurtzitane.vivisection.common.event.CCOrganAddStatusEffectListeners;
import com.wurtzitane.vivisection.common.event.CCOrganActivationListeners;
import com.wurtzitane.vivisection.common.event.CCOrganFoodEffectListeners;
import com.wurtzitane.vivisection.common.event.CCOrganFoodListeners;
import com.wurtzitane.vivisection.common.event.CCOrganOnHitListeners;
import com.wurtzitane.vivisection.common.event.CCOrganTickListeners;
import com.wurtzitane.vivisection.common.event.CCOrganUpdateListeners;
import com.wurtzitane.vivisection.common.network.CCNetwork;
import com.wurtzitane.vivisection.common.recipe.CCRecipeBootstrap;
import com.wurtzitane.vivisection.common.util.CCPotionUtil;
import com.wurtzitane.vivisection.compat.gregtech.GregTechCompatBootstrap;
import com.wurtzitane.vivisection.common.init.CCBlocks;
import com.wurtzitane.vivisection.common.init.CCVillagers;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;

public final class CommonBootstrap {

    private CommonBootstrap() {
    }

    public static void preInit(FMLPreInitializationEvent event) {
        CCConfig.load(event.getSuggestedConfigurationFile());
        GregTechCompatBootstrap.preInit();
        CCBlocks.registerTileEntities();
        CCVillagers.registerProfession();
        CCNetwork.init();
    }

    public static void init(FMLInitializationEvent event) {
        CCStaticData.load();
        CCVillagers.rebuildTrades();
        CCOrganActivationListeners.register();
        CCOrganFoodListeners.register();
        CCOrganFoodEffectListeners.register();
        CCOrganAddStatusEffectListeners.register();
        CCOrganOnHitListeners.register();
        CCOrganTickListeners.register();
        CCOrganUpdateListeners.register();
        CCRecipeBootstrap.registerSmeltingRecipes();
        CCPotionUtil.auditRegisteredFoodDefinitions();
    }

    public static void postInit(FMLPostInitializationEvent event) {
    }

    public static void serverStarting(FMLServerStartingEvent event) {
        event.registerServerCommand(new CCChestCavityCommand());
    }
}
