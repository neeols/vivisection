package com.wurtzitane.vivisection.common.init;

import com.wurtzitane.vivisection.Tags;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.potion.Potion;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import com.wurtzitane.vivisection.common.recipe.CCRecipeBootstrap;

import java.util.List;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class CCRegistries {

    private CCRegistries() {
    }

    @SubscribeEvent
    public static void onBlockRegister(RegistryEvent.Register<Block> event) {
        event.getRegistry().registerAll(CCBlocks.getAllBlocks().toArray(new Block[0]));
    }

    @SubscribeEvent
    public static void onItemRegister(RegistryEvent.Register<Item> event) {
        List<Item> items = new java.util.ArrayList<Item>(CCItems.getAllItems());
        items.addAll(CCBlocks.getBlockItems());
        event.getRegistry().registerAll(items.toArray(new Item[0]));
    }

    @SubscribeEvent
    public static void onEnchantmentRegister(RegistryEvent.Register<Enchantment> event) {
        event.getRegistry().registerAll(CCEnchantments.getAll().toArray(new Enchantment[0]));
    }

    @SubscribeEvent
    public static void onPotionRegister(RegistryEvent.Register<Potion> event) {
        event.getRegistry().registerAll(CCStatusEffects.getAll().toArray(new Potion[0]));
    }

    @SubscribeEvent
    public static void onRecipeRegister(RegistryEvent.Register<IRecipe> event) {
        CCRecipeBootstrap.registerCraftingRecipes(event.getRegistry());
    }
}
