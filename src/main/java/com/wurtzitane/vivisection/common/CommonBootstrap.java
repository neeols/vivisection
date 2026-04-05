package com.wurtzitane.vivisection.common;

import com.wurtzitane.vivisection.Vivisection;
import com.wurtzitane.vivisection.common.advancement.CCAdvancements;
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
import com.wurtzitane.vivisection.common.event.CCPreservationCallbacks;
import com.wurtzitane.vivisection.common.gui.CCGuiHandler;
import com.wurtzitane.vivisection.common.network.CCNetwork;
import com.wurtzitane.vivisection.common.parasite.ParasiteUtil;
import com.wurtzitane.vivisection.common.recipe.CCRecipeBootstrap;
import com.wurtzitane.vivisection.common.util.CCPotionUtil;
import com.wurtzitane.vivisection.compat.gregtech.GregTechCompatBootstrap;
import com.wurtzitane.vivisection.common.init.CCBlocks;
import com.wurtzitane.vivisection.common.init.CCEntities;
import com.wurtzitane.vivisection.common.init.CCVillagers;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartedEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;

public final class CommonBootstrap {

    private CommonBootstrap() {
    }

    public static void preInit(FMLPreInitializationEvent event) {
        CCConfig.load(event.getSuggestedConfigurationFile());
        GregTechCompatBootstrap.preInit();
        CCEntities.registerEntities();
        CCBlocks.registerTileEntities();
        CCVillagers.registerProfession();
        NetworkRegistry.INSTANCE.registerGuiHandler(Vivisection.INSTANCE, CCGuiHandler.INSTANCE);
        CCNetwork.init();
    }

    public static void init(FMLInitializationEvent event) {
        CCAdvancements.init();
        CCStaticData.load();
        GregTechCompatBootstrap.init();
        CCVillagers.rebuildTrades();
        CCOrganActivationListeners.register();
        CCOrganFoodListeners.register();
        CCOrganFoodEffectListeners.register();
        CCOrganAddStatusEffectListeners.register();
        CCOrganOnHitListeners.register();
        CCOrganTickListeners.register();
        CCOrganUpdateListeners.register();
        CCPreservationCallbacks.register(ParasiteUtil::onPreservationReconcile);
        CCRecipeBootstrap.registerSmeltingRecipes();
        CCPotionUtil.auditRegisteredFoodDefinitions();
    }

    public static void postInit(FMLPostInitializationEvent event) {
        CCAdvancements.buildRuntimeOverlayPack();
    }

    public static void serverStarting(FMLServerStartingEvent event) {
        event.registerServerCommand(new CCChestCavityCommand());
    }

    public static void serverStarted(FMLServerStartedEvent event) {
        if (FMLCommonHandler.instance().getMinecraftServerInstance() != null) {
            CCAdvancements.installServerOverlays(FMLCommonHandler.instance().getMinecraftServerInstance());
        }
    }
}
