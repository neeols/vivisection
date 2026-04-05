package com.wurtzitane.vivisection.common.init;

import com.wurtzitane.vivisection.Tags;
import com.wurtzitane.vivisection.common.item.CCBaseItem;
import com.wurtzitane.vivisection.common.item.CCCleaverItem;
import com.wurtzitane.vivisection.common.item.CCFoodDefinition;
import com.wurtzitane.vivisection.common.item.CCFoodItem;
import com.wurtzitane.vivisection.common.item.ChestAugmentItem;
import com.wurtzitane.vivisection.common.item.ChestCavityIdentifierItem;
import com.wurtzitane.vivisection.common.item.ChestCavityIdentifierVariant;
import com.wurtzitane.vivisection.common.item.ChestKeyItem;
import com.wurtzitane.vivisection.common.item.ChestOpenerItem;
import com.wurtzitane.vivisection.common.item.ClavicleItem;
import com.wurtzitane.vivisection.common.item.CreeperAppendixItem;
import com.wurtzitane.vivisection.common.item.CorpseItem;
import com.wurtzitane.vivisection.common.item.DetoxTeaItem;
import com.wurtzitane.vivisection.common.item.ImmunosuppressantItem;
import com.wurtzitane.vivisection.common.item.AnesthesiaNeedleItem;
import com.wurtzitane.vivisection.common.item.AntiparasiticNeedleItem;
import com.wurtzitane.vivisection.common.item.OrganBoxItem;
import com.wurtzitane.vivisection.common.item.StatusDrinkItem;
import com.wurtzitane.vivisection.common.item.VenomGlandItem;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemSword;
import net.minecraftforge.client.model.ModelLoader;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class CCItems {

    private static final List<Item> ALL_ITEMS = new ArrayList<Item>();

    public static final ChestOpenerItem CHEST_OPENER = register(
        "chest_opener",
        configure(new ChestOpenerItem(), CCCreativeTabs.ORGANS)
    );
    public static final Item CHEST_CAVITY_IDENTIFIER = register(
        "chest_cavity_identifier",
        configure(new ChestCavityIdentifierItem(ChestCavityIdentifierVariant.NORMAL), CCCreativeTabs.ORGANS)
    );
    public static final Item LUMINOUS_CHEST_CAVITY_IDENTIFIER = register(
        "luminous_chest_cavity_identifier",
        configure(new ChestCavityIdentifierItem(ChestCavityIdentifierVariant.LUMINOUS), CCCreativeTabs.ORGANS)
    );
    public static final Item CHEST_KEY = register(
        "chest_lock",
        configure(new ChestKeyItem(), CCCreativeTabs.ORGANS)
    );
    public static final Item CORPSE = register(
        "corpse",
        configure(new CorpseItem(), CCCreativeTabs.ORGANS)
    );
    public static final Item CLAVICLE = register(
        "clavicle",
        configure(new ClavicleItem(), CCCreativeTabs.ORGANS)
    );
    public static final ItemSword WOODEN_CLEAVER = register(
        "wooden_cleaver",
        configure(new CCCleaverItem(Item.ToolMaterial.WOOD), net.minecraft.creativetab.CreativeTabs.COMBAT)
    );
    public static final ItemSword STONE_CLEAVER = register(
        "stone_cleaver",
        configure(new CCCleaverItem(Item.ToolMaterial.STONE), net.minecraft.creativetab.CreativeTabs.COMBAT)
    );
    public static final ItemSword GOLD_CLEAVER = register(
        "gold_cleaver",
        configure(new CCCleaverItem(Item.ToolMaterial.GOLD), net.minecraft.creativetab.CreativeTabs.COMBAT)
    );
    public static final ItemSword IRON_CLEAVER = register(
        "iron_cleaver",
        configure(new CCCleaverItem(Item.ToolMaterial.IRON), net.minecraft.creativetab.CreativeTabs.COMBAT)
    );
    public static final ItemSword DIAMOND_CLEAVER = register(
        "diamond_cleaver",
        configure(new CCCleaverItem(Item.ToolMaterial.DIAMOND), net.minecraft.creativetab.CreativeTabs.COMBAT)
    );
    public static final Item HUMAN_APPENDIX = register("appendix", foodItem(CCFoodComponents.RAW_HUMAN_ORGAN_MEAT_FOOD_COMPONENT, 1, CCCreativeTabs.ORGANS));
    public static final Item HUMAN_HEART = register("heart", foodItem(CCFoodComponents.RAW_HUMAN_ORGAN_MEAT_FOOD_COMPONENT, 1, CCCreativeTabs.ORGANS));
    public static final Item HUMAN_INTESTINE = register("intestine", foodItem(CCFoodComponents.RAW_HUMAN_ORGAN_MEAT_FOOD_COMPONENT, 1, CCCreativeTabs.ORGANS));
    public static final Item HUMAN_KIDNEY = register("kidney", foodItem(CCFoodComponents.RAW_HUMAN_ORGAN_MEAT_FOOD_COMPONENT, 1, CCCreativeTabs.ORGANS));
    public static final Item HUMAN_LIVER = register("liver", foodItem(CCFoodComponents.RAW_HUMAN_ORGAN_MEAT_FOOD_COMPONENT, 1, CCCreativeTabs.ORGANS));
    public static final Item HUMAN_LUNG = register("lung", foodItem(CCFoodComponents.RAW_HUMAN_ORGAN_MEAT_FOOD_COMPONENT, 1, CCCreativeTabs.ORGANS));
    public static final Item HUMAN_MUSCLE = register("muscle", foodItem(CCFoodComponents.HUMAN_MUSCLE_FOOD_COMPONENT, 16, CCCreativeTabs.ORGANS));
    public static final Item HUMAN_RIB = register("rib", item(4, CCCreativeTabs.ORGANS));
    public static final Item HUMAN_SPINE = register("spine", item(1, CCCreativeTabs.ORGANS));
    public static final Item HUMAN_SPLEEN = register("spleen", foodItem(CCFoodComponents.RAW_HUMAN_ORGAN_MEAT_FOOD_COMPONENT, 1, CCCreativeTabs.ORGANS));
    public static final Item HUMAN_STOMACH = register("stomach", foodItem(CCFoodComponents.RAW_HUMAN_ORGAN_MEAT_FOOD_COMPONENT, 1, CCCreativeTabs.ORGANS));
    public static final Item ROTTEN_APPENDIX = register("rotten_appendix", foodItem(CCFoodComponents.VANILLA_ROTTEN_FLESH, 1, CCCreativeTabs.ORGANS));
    public static final Item ROTTEN_HEART = register("rotten_heart", foodItem(CCFoodComponents.VANILLA_ROTTEN_FLESH, 1, CCCreativeTabs.ORGANS));
    public static final Item ROTTEN_INTESTINE = register("rotten_intestine", foodItem(CCFoodComponents.VANILLA_ROTTEN_FLESH, 1, CCCreativeTabs.ORGANS));
    public static final Item ROTTEN_KIDNEY = register("rotten_kidney", foodItem(CCFoodComponents.VANILLA_ROTTEN_FLESH, 1, CCCreativeTabs.ORGANS));
    public static final Item ROTTEN_LIVER = register("rotten_liver", foodItem(CCFoodComponents.VANILLA_ROTTEN_FLESH, 1, CCCreativeTabs.ORGANS));
    public static final Item ROTTEN_LUNG = register("rotten_lung", foodItem(CCFoodComponents.VANILLA_ROTTEN_FLESH, 1, CCCreativeTabs.ORGANS));
    public static final Item ROTTEN_MUSCLE = register("rotten_muscle", foodItem(CCFoodComponents.ROTTEN_MUSCLE_FOOD_COMPONENT, 16, CCCreativeTabs.ORGANS));
    public static final Item ROTTEN_RIB = register("rotten_rib", item(4, CCCreativeTabs.ORGANS));
    public static final Item ROTTEN_SPINE = register("rotten_spine", item(1, CCCreativeTabs.ORGANS));
    public static final Item ROTTEN_SPLEEN = register("rotten_spleen", foodItem(CCFoodComponents.VANILLA_ROTTEN_FLESH, 1, CCCreativeTabs.ORGANS));
    public static final Item ROTTEN_STOMACH = register("rotten_stomach", foodItem(CCFoodComponents.VANILLA_ROTTEN_FLESH, 1, CCCreativeTabs.ORGANS));
    public static final Item WITHERED_RIB = register("withered_rib", item(4, CCCreativeTabs.ORGANS));
    public static final Item WITHERED_SPINE = register("withered_spine", item(1, CCCreativeTabs.ORGANS));
    public static final Item WRITHING_SOULSAND = register("writhing_soulsand", item(16, CCCreativeTabs.ORGANS));
    public static final Item ANIMAL_APPENDIX = register("animal_appendix", foodItem(CCFoodComponents.RAW_ORGAN_MEAT_FOOD_COMPONENT, 1, CCCreativeTabs.ORGANS));
    public static final Item ANIMAL_HEART = register("animal_heart", foodItem(CCFoodComponents.RAW_ORGAN_MEAT_FOOD_COMPONENT, 1, CCCreativeTabs.ORGANS));
    public static final Item ANIMAL_INTESTINE = register("animal_intestine", foodItem(CCFoodComponents.RAW_ORGAN_MEAT_FOOD_COMPONENT, 1, CCCreativeTabs.ORGANS));
    public static final Item ANIMAL_KIDNEY = register("animal_kidney", foodItem(CCFoodComponents.RAW_ORGAN_MEAT_FOOD_COMPONENT, 1, CCCreativeTabs.ORGANS));
    public static final Item ANIMAL_LIVER = register("animal_liver", foodItem(CCFoodComponents.RAW_ORGAN_MEAT_FOOD_COMPONENT, 1, CCCreativeTabs.ORGANS));
    public static final Item ANIMAL_LUNG = register("animal_lung", foodItem(CCFoodComponents.RAW_ORGAN_MEAT_FOOD_COMPONENT, 1, CCCreativeTabs.ORGANS));
    public static final Item ANIMAL_MUSCLE = register("animal_muscle", foodItem(CCFoodComponents.ANIMAL_MUSCLE_FOOD_COMPONENT, 16, CCCreativeTabs.ORGANS));
    public static final Item ANIMAL_RIB = register("animal_rib", item(4, CCCreativeTabs.ORGANS));
    public static final Item ANIMAL_SPINE = register("animal_spine", item(1, CCCreativeTabs.ORGANS));
    public static final Item ANIMAL_SPLEEN = register("animal_spleen", foodItem(CCFoodComponents.RAW_ORGAN_MEAT_FOOD_COMPONENT, 1, CCCreativeTabs.ORGANS));
    public static final Item ANIMAL_STOMACH = register("animal_stomach", foodItem(CCFoodComponents.RAW_ORGAN_MEAT_FOOD_COMPONENT, 1, CCCreativeTabs.ORGANS));
    public static final Item AQUATIC_MUSCLE = register("aquatic_muscle", foodItem(CCFoodComponents.ANIMAL_MUSCLE_FOOD_COMPONENT, 16, CCCreativeTabs.ORGANS));
    public static final Item FISH_MUSCLE = register("fish_muscle", foodItem(CCFoodComponents.ANIMAL_MUSCLE_FOOD_COMPONENT, 16, CCCreativeTabs.ORGANS));
    public static final Item GILLS = register("gills", foodItem(CCFoodComponents.RAW_ORGAN_MEAT_FOOD_COMPONENT, 1, CCCreativeTabs.ORGANS));
    public static final Item LLAMA_LUNG = register("llama_lung", foodItem(CCFoodComponents.RAW_ORGAN_MEAT_FOOD_COMPONENT, 1, CCCreativeTabs.ORGANS));
    public static final Item CARNIVORE_STOMACH = register("carnivore_stomach", foodItem(CCFoodComponents.RAW_ORGAN_MEAT_FOOD_COMPONENT, 1, CCCreativeTabs.ORGANS));
    public static final Item CARNIVORE_INTESTINE = register("carnivore_intestine", foodItem(CCFoodComponents.RAW_ORGAN_MEAT_FOOD_COMPONENT, 1, CCCreativeTabs.ORGANS));
    public static final Item HERBIVORE_RUMEN = register("herbivore_rumen", foodItem(CCFoodComponents.RAW_ORGAN_MEAT_FOOD_COMPONENT, 1, CCCreativeTabs.ORGANS));
    public static final Item HERBIVORE_STOMACH = register("herbivore_stomach", foodItem(CCFoodComponents.RAW_ORGAN_MEAT_FOOD_COMPONENT, 1, CCCreativeTabs.ORGANS));
    public static final Item HERBIVORE_INTESTINE = register("herbivore_intestine", foodItem(CCFoodComponents.RAW_ORGAN_MEAT_FOOD_COMPONENT, 1, CCCreativeTabs.ORGANS));
    public static final Item BRUTISH_MUSCLE = register("brutish_muscle", foodItem(CCFoodComponents.ANIMAL_MUSCLE_FOOD_COMPONENT, 16, CCCreativeTabs.ORGANS));
    public static final Item SWIFT_MUSCLE = register("swift_muscle", foodItem(CCFoodComponents.ANIMAL_MUSCLE_FOOD_COMPONENT, 16, CCCreativeTabs.ORGANS));
    public static final Item SPRINGY_MUSCLE = register("springy_muscle", foodItem(CCFoodComponents.ANIMAL_MUSCLE_FOOD_COMPONENT, 16, CCCreativeTabs.ORGANS));
    public static final Item FIREPROOF_APPENDIX = register("fireproof_appendix", foodItem(CCFoodComponents.RAW_ORGAN_MEAT_FOOD_COMPONENT, 1, CCCreativeTabs.ORGANS));
    public static final Item FIREPROOF_HEART = register("fireproof_heart", foodItem(CCFoodComponents.RAW_ORGAN_MEAT_FOOD_COMPONENT, 1, CCCreativeTabs.ORGANS));
    public static final Item FIREPROOF_INTESTINE = register("fireproof_intestine", foodItem(CCFoodComponents.RAW_ORGAN_MEAT_FOOD_COMPONENT, 1, CCCreativeTabs.ORGANS));
    public static final Item FIREPROOF_KIDNEY = register("fireproof_kidney", foodItem(CCFoodComponents.RAW_ORGAN_MEAT_FOOD_COMPONENT, 1, CCCreativeTabs.ORGANS));
    public static final Item FIREPROOF_LIVER = register("fireproof_liver", foodItem(CCFoodComponents.RAW_ORGAN_MEAT_FOOD_COMPONENT, 1, CCCreativeTabs.ORGANS));
    public static final Item FIREPROOF_LUNG = register("fireproof_lung", foodItem(CCFoodComponents.RAW_ORGAN_MEAT_FOOD_COMPONENT, 1, CCCreativeTabs.ORGANS));
    public static final Item FIREPROOF_MUSCLE = register("fireproof_muscle", foodItem(CCFoodComponents.ANIMAL_MUSCLE_FOOD_COMPONENT, 16, CCCreativeTabs.ORGANS));
    public static final Item FIREPROOF_RIB = register("fireproof_rib", item(4, CCCreativeTabs.ORGANS));
    public static final Item FIREPROOF_SPINE = register("fireproof_spine", item(1, CCCreativeTabs.ORGANS));
    public static final Item FIREPROOF_SPLEEN = register("fireproof_spleen", foodItem(CCFoodComponents.RAW_ORGAN_MEAT_FOOD_COMPONENT, 1, CCCreativeTabs.ORGANS));
    public static final Item FIREPROOF_STOMACH = register("fireproof_stomach", foodItem(CCFoodComponents.RAW_ORGAN_MEAT_FOOD_COMPONENT, 1, CCCreativeTabs.ORGANS));
    public static final Item SMALL_ANIMAL_APPENDIX = register("small_animal_appendix", foodItem(CCFoodComponents.SMALL_ANIMAL_MUSCLE_FOOD_COMPONENT, 1, CCCreativeTabs.ORGANS));
    public static final Item SMALL_ANIMAL_HEART = register("small_animal_heart", foodItem(CCFoodComponents.SMALL_ANIMAL_MUSCLE_FOOD_COMPONENT, 1, CCCreativeTabs.ORGANS));
    public static final Item SMALL_ANIMAL_INTESTINE = register("small_animal_intestine", foodItem(CCFoodComponents.SMALL_ANIMAL_MUSCLE_FOOD_COMPONENT, 1, CCCreativeTabs.ORGANS));
    public static final Item SMALL_ANIMAL_KIDNEY = register("small_animal_kidney", foodItem(CCFoodComponents.SMALL_ANIMAL_MUSCLE_FOOD_COMPONENT, 1, CCCreativeTabs.ORGANS));
    public static final Item SMALL_ANIMAL_LIVER = register("small_animal_liver", foodItem(CCFoodComponents.SMALL_ANIMAL_MUSCLE_FOOD_COMPONENT, 1, CCCreativeTabs.ORGANS));
    public static final Item SMALL_ANIMAL_LUNG = register("small_animal_lung", foodItem(CCFoodComponents.SMALL_ANIMAL_MUSCLE_FOOD_COMPONENT, 1, CCCreativeTabs.ORGANS));
    public static final Item SMALL_ANIMAL_MUSCLE = register("small_animal_muscle", foodItem(CCFoodComponents.SMALL_ANIMAL_MUSCLE_FOOD_COMPONENT, 16, CCCreativeTabs.ORGANS));
    public static final Item SMALL_ANIMAL_RIB = register("small_animal_rib", item(4, CCCreativeTabs.ORGANS));
    public static final Item SMALL_ANIMAL_SPINE = register("small_animal_spine", item(1, CCCreativeTabs.ORGANS));
    public static final Item SMALL_ANIMAL_SPLEEN = register("small_animal_spleen", foodItem(CCFoodComponents.SMALL_ANIMAL_MUSCLE_FOOD_COMPONENT, 1, CCCreativeTabs.ORGANS));
    public static final Item SMALL_ANIMAL_STOMACH = register("small_animal_stomach", foodItem(CCFoodComponents.SMALL_ANIMAL_MUSCLE_FOOD_COMPONENT, 1, CCCreativeTabs.ORGANS));
    public static final Item RABBIT_HEART = register("rabbit_heart", foodItem(CCFoodComponents.SMALL_ANIMAL_MUSCLE_FOOD_COMPONENT, 1, CCCreativeTabs.ORGANS));
    public static final Item SMALL_AQUATIC_MUSCLE = register("small_aquatic_muscle", foodItem(CCFoodComponents.SMALL_ANIMAL_MUSCLE_FOOD_COMPONENT, 16, CCCreativeTabs.ORGANS));
    public static final Item SMALL_FISH_MUSCLE = register("small_fish_muscle", foodItem(CCFoodComponents.SMALL_ANIMAL_MUSCLE_FOOD_COMPONENT, 16, CCCreativeTabs.ORGANS));
    public static final Item SMALL_SPRINGY_MUSCLE = register("small_springy_muscle", foodItem(CCFoodComponents.SMALL_ANIMAL_MUSCLE_FOOD_COMPONENT, 16, CCCreativeTabs.ORGANS));
    public static final Item SMALL_GILLS = register("small_gills", foodItem(CCFoodComponents.SMALL_ANIMAL_MUSCLE_FOOD_COMPONENT, 1, CCCreativeTabs.ORGANS));
    public static final Item SMALL_CARNIVORE_STOMACH = register("small_carnivore_stomach", foodItem(CCFoodComponents.SMALL_ANIMAL_MUSCLE_FOOD_COMPONENT, 1, CCCreativeTabs.ORGANS));
    public static final Item SMALL_CARNIVORE_INTESTINE = register("small_carnivore_intestine", foodItem(CCFoodComponents.SMALL_ANIMAL_MUSCLE_FOOD_COMPONENT, 1, CCCreativeTabs.ORGANS));
    public static final Item SMALL_HERBIVORE_STOMACH = register("small_herbivore_stomach", foodItem(CCFoodComponents.SMALL_ANIMAL_MUSCLE_FOOD_COMPONENT, 1, CCCreativeTabs.ORGANS));
    public static final Item SMALL_HERBIVORE_INTESTINE = register("small_herbivore_intestine", foodItem(CCFoodComponents.SMALL_ANIMAL_MUSCLE_FOOD_COMPONENT, 1, CCCreativeTabs.ORGANS));
    public static final Item INSECT_HEART = register("insect_heart", foodItem(CCFoodComponents.RAW_TOXIC_ORGAN_MEAT_FOOD_COMPONENT, 1, CCCreativeTabs.ORGANS));
    public static final Item INSECT_INTESTINE = register("insect_intestine", foodItem(CCFoodComponents.RAW_TOXIC_ORGAN_MEAT_FOOD_COMPONENT, 1, CCCreativeTabs.ORGANS));
    public static final Item INSECT_LUNG = register("insect_lung", foodItem(CCFoodComponents.RAW_TOXIC_ORGAN_MEAT_FOOD_COMPONENT, 1, CCCreativeTabs.ORGANS));
    public static final Item INSECT_MUSCLE = register("insect_muscle", foodItem(CCFoodComponents.INSECT_MUSCLE_FOOD_COMPONENT, 16, CCCreativeTabs.ORGANS));
    public static final Item INSECT_STOMACH = register("insect_stomach", foodItem(CCFoodComponents.RAW_TOXIC_ORGAN_MEAT_FOOD_COMPONENT, 1, CCCreativeTabs.ORGANS));
    public static final Item INSECT_CAECA = register("insect_caeca", foodItem(CCFoodComponents.RAW_TOXIC_ORGAN_MEAT_FOOD_COMPONENT, 1, CCCreativeTabs.ORGANS));
    public static final Item SILK_GLAND = register("silk_gland", foodItem(CCFoodComponents.RAW_TOXIC_ORGAN_MEAT_FOOD_COMPONENT, 1, CCCreativeTabs.ORGANS));
    public static final VenomGlandItem VENOM_GLAND = register(
        "venom_gland",
        configure(new VenomGlandItem(), CCCreativeTabs.ORGANS)
    );
    public static final Item ENDER_APPENDIX = register("ender_appendix", foodItem(CCFoodComponents.RAW_ALIEN_ORGAN_MEAT_FOOD_COMPONENT, 1, CCCreativeTabs.ORGANS));
    public static final Item ENDER_HEART = register("ender_heart", foodItem(CCFoodComponents.RAW_ALIEN_ORGAN_MEAT_FOOD_COMPONENT, 1, CCCreativeTabs.ORGANS));
    public static final Item ENDER_INTESTINE = register("ender_intestine", foodItem(CCFoodComponents.RAW_ALIEN_ORGAN_MEAT_FOOD_COMPONENT, 1, CCCreativeTabs.ORGANS));
    public static final Item ENDER_KIDNEY = register("ender_kidney", foodItem(CCFoodComponents.RAW_ALIEN_ORGAN_MEAT_FOOD_COMPONENT, 1, CCCreativeTabs.ORGANS));
    public static final Item ENDER_LIVER = register("ender_liver", foodItem(CCFoodComponents.RAW_ALIEN_ORGAN_MEAT_FOOD_COMPONENT, 1, CCCreativeTabs.ORGANS));
    public static final Item ENDER_LUNG = register("ender_lung", foodItem(CCFoodComponents.RAW_ALIEN_ORGAN_MEAT_FOOD_COMPONENT, 1, CCCreativeTabs.ORGANS));
    public static final Item ENDER_MUSCLE = register("ender_muscle", foodItem(CCFoodComponents.ALIEN_MUSCLE_FOOD_COMPONENT, 16, CCCreativeTabs.ORGANS));
    public static final Item ENDER_RIB = register("ender_rib", item(4, CCCreativeTabs.ORGANS));
    public static final Item ENDER_SPINE = register("ender_spine", item(1, CCCreativeTabs.ORGANS));
    public static final Item ENDER_SPLEEN = register("ender_spleen", foodItem(CCFoodComponents.RAW_ALIEN_ORGAN_MEAT_FOOD_COMPONENT, 1, CCCreativeTabs.ORGANS));
    public static final Item ENDER_STOMACH = register("ender_stomach", foodItem(CCFoodComponents.RAW_ALIEN_ORGAN_MEAT_FOOD_COMPONENT, 1, CCCreativeTabs.ORGANS));
    public static final Item DRAGON_APPENDIX = register("dragon_appendix", foodItem(CCFoodComponents.RAW_DRAGON_ORGAN_MEAT_FOOD_COMPONENT, 1, CCCreativeTabs.ORGANS));
    public static final Item DRAGON_HEART = register("dragon_heart", foodItem(CCFoodComponents.DRAGON_HEART_FOOD_COMPONENT, 1, CCCreativeTabs.ORGANS));
    public static final Item DRAGON_KIDNEY = register("dragon_kidney", foodItem(CCFoodComponents.RAW_DRAGON_ORGAN_MEAT_FOOD_COMPONENT, 1, CCCreativeTabs.ORGANS));
    public static final Item DRAGON_LIVER = register("dragon_liver", foodItem(CCFoodComponents.RAW_DRAGON_ORGAN_MEAT_FOOD_COMPONENT, 1, CCCreativeTabs.ORGANS));
    public static final Item DRAGON_LUNG = register("dragon_lung", foodItem(CCFoodComponents.RAW_DRAGON_ORGAN_MEAT_FOOD_COMPONENT, 1, CCCreativeTabs.ORGANS));
    public static final Item DRAGON_MUSCLE = register("dragon_muscle", foodItem(CCFoodComponents.DRAGON_MUSCLE_FOOD_COMPONENT, 16, CCCreativeTabs.ORGANS));
    public static final Item DRAGON_RIB = register("dragon_rib", item(4, CCCreativeTabs.ORGANS));
    public static final Item DRAGON_SPINE = register("dragon_spine", item(1, CCCreativeTabs.ORGANS));
    public static final Item DRAGON_SPLEEN = register("dragon_spleen", foodItem(CCFoodComponents.RAW_DRAGON_ORGAN_MEAT_FOOD_COMPONENT, 1, CCCreativeTabs.ORGANS));
    public static final Item MANA_REACTOR = register("mana_reactor", foodItem(CCFoodComponents.RAW_DRAGON_ORGAN_MEAT_FOOD_COMPONENT, 1, CCCreativeTabs.ORGANS));
    public static final Item ACTIVE_BLAZE_ROD = register("active_blaze_rod", item(3, CCCreativeTabs.ORGANS));
    public static final Item BLAZE_SHELL = register("blaze_shell", item(4, CCCreativeTabs.ORGANS));
    public static final Item BLAZE_CORE = register("blaze_core", item(1, CCCreativeTabs.ORGANS));
    public static final Item GAS_BLADDER = register("gas_bladder", item(1, CCCreativeTabs.ORGANS));
    public static final Item VOLATILE_STOMACH = register("volatile_stomach", item(1, CCCreativeTabs.ORGANS));
    public static final Item GOLEM_CABLE = register("golem_cable", item(1, CCCreativeTabs.ORGANS));
    public static final Item GOLEM_PLATING = register("golem_plating", item(4, CCCreativeTabs.ORGANS));
    public static final Item GOLEM_CORE = register("golem_core", item(1, CCCreativeTabs.ORGANS));
    public static final Item INNER_FURNACE = register("inner_furnace", item(1, CCCreativeTabs.ORGANS));
    public static final Item PISTON_MUSCLE = register("piston_muscle", item(16, CCCreativeTabs.ORGANS));
    public static final Item IRON_SCRAP = register("iron_scrap", item(64, net.minecraft.creativetab.CreativeTabs.MATERIALS));
    public static final Item SALTWATER_HEART = register("saltwater_heart", item(1, CCCreativeTabs.ORGANS));
    public static final Item SALTWATER_LUNG = register("saltwater_lung", item(1, CCCreativeTabs.ORGANS));
    public static final Item SALTWATER_MUSCLE = register("saltwater_muscle", item(16, CCCreativeTabs.ORGANS));
    public static final CreeperAppendixItem CREEPER_APPENDIX = register(
        "creeper_appendix",
        configure(new CreeperAppendixItem(), CCCreativeTabs.ORGANS)
    );
    public static final Item SHIFTING_LEAVES = register("shifting_leaves", item(16, CCCreativeTabs.ORGANS));
    public static final Item SHULKER_SPLEEN = register("shulker_spleen", item(1, CCCreativeTabs.ORGANS));
    public static final Item SAUSAGE_SKIN = register("sausage_skin", item(64, net.minecraft.creativetab.CreativeTabs.MISC));
    public static final Item MINI_SAUSAGE_SKIN = register("mini_sausage_skin", item(64, null));
    public static final Item BURNT_MEAT_CHUNK = register("burnt_meat_chunk", foodItem(CCFoodComponents.BURNT_MEAT_CHUNK_COMPONENT, 64, null));
    public static final Item RAW_ORGAN_MEAT = register("raw_organ_meat", foodItem(CCFoodComponents.RAW_ORGAN_MEAT_FOOD_COMPONENT, 64, null));
    public static final Item COOKED_ORGAN_MEAT = register("cooked_organ_meat", foodItem(CCFoodComponents.COOKED_ORGAN_MEAT_FOOD_COMPONENT, 64, null));
    public static final Item RAW_BUTCHERED_MEAT = register("raw_butchered_meat", foodItem(CCFoodComponents.RAW_BUTCHERED_MEAT_FOOD_COMPONENT, 64, null));
    public static final Item COOKED_BUTCHERED_MEAT = register("cooked_butchered_meat", foodItem(CCFoodComponents.COOKED_BUTCHERED_MEAT_FOOD_COMPONENT, 64, null));
    public static final Item RAW_SAUSAGE = register("raw_sausage", foodItem(CCFoodComponents.RAW_SAUSAGE_FOOD_COMPONENT, 64, null));
    public static final Item COOKED_SAUSAGE = register("sausage", foodItem(CCFoodComponents.COOKED_SAUSAGE_FOOD_COMPONENT, 64, null));
    public static final Item RAW_RICH_SAUSAGE = register("raw_rich_sausage", foodItem(CCFoodComponents.RAW_RICH_SAUSAGE_FOOD_COMPONENT, 64, null));
    public static final Item COOKED_RICH_SAUSAGE = register("rich_sausage", foodItem(CCFoodComponents.COOKED_RICH_SAUSAGE_FOOD_COMPONENT, 64, null));
    public static final Item RAW_MINI_SAUSAGE = register("raw_mini_sausage", foodItem(CCFoodComponents.RAW_MINI_SAUSAGE_FOOD_COMPONENT, 64, null));
    public static final Item COOKED_MINI_SAUSAGE = register("mini_sausage", foodItem(CCFoodComponents.COOKED_MINI_SAUSAGE_FOOD_COMPONENT, 64, null));
    public static final Item RAW_RICH_MINI_SAUSAGE = register("raw_rich_mini_sausage", foodItem(CCFoodComponents.RAW_RICH_MINI_SAUSAGE_FOOD_COMPONENT, 64, null));
    public static final Item COOKED_RICH_MINI_SAUSAGE = register("rich_mini_sausage", foodItem(CCFoodComponents.COOKED_RICH_MINI_SAUSAGE_FOOD_COMPONENT, 64, null));
    public static final Item ROTTEN_SAUSAGE = register("rotten_sausage", foodItem(CCFoodComponents.ROTTEN_SAUSAGE_FOOD_COMPONENT, 64, null));
    public static final Item RAW_TOXIC_ORGAN_MEAT = register("raw_toxic_organ_meat", foodItem(CCFoodComponents.RAW_TOXIC_ORGAN_MEAT_FOOD_COMPONENT, 64, null));
    public static final Item COOKED_TOXIC_ORGAN_MEAT = register("cooked_toxic_organ_meat", foodItem(CCFoodComponents.COOKED_TOXIC_ORGAN_MEAT_FOOD_COMPONENT, 64, null));
    public static final Item RAW_TOXIC_MEAT = register("raw_toxic_meat", foodItem(CCFoodComponents.RAW_TOXIC_MEAT_FOOD_COMPONENT, 64, null));
    public static final Item COOKED_TOXIC_MEAT = register("cooked_toxic_meat", foodItem(CCFoodComponents.COOKED_TOXIC_MEAT_FOOD_COMPONENT, 64, null));
    public static final Item RAW_TOXIC_SAUSAGE = register("raw_toxic_sausage", foodItem(CCFoodComponents.RAW_TOXIC_SAUSAGE_FOOD_COMPONENT, 64, null));
    public static final Item COOKED_TOXIC_SAUSAGE = register("toxic_sausage", foodItem(CCFoodComponents.COOKED_TOXIC_SAUSAGE_FOOD_COMPONENT, 64, null));
    public static final Item RAW_RICH_TOXIC_SAUSAGE = register("raw_rich_toxic_sausage", foodItem(CCFoodComponents.RAW_RICH_TOXIC_SAUSAGE_FOOD_COMPONENT, 64, null));
    public static final Item COOKED_RICH_TOXIC_SAUSAGE = register("rich_toxic_sausage", foodItem(CCFoodComponents.COOKED_RICH_TOXIC_SAUSAGE_FOOD_COMPONENT, 64, null));
    public static final Item RAW_HUMAN_ORGAN_MEAT = register("raw_human_organ_meat", foodItem(CCFoodComponents.RAW_HUMAN_ORGAN_MEAT_FOOD_COMPONENT, 64, null));
    public static final Item COOKED_HUMAN_ORGAN_MEAT = register("cooked_human_organ_meat", foodItem(CCFoodComponents.COOKED_HUMAN_ORGAN_MEAT_FOOD_COMPONENT, 64, null));
    public static final Item RAW_MAN_MEAT = register("raw_man_meat", foodItem(CCFoodComponents.RAW_MAN_MEAT_FOOD_COMPONENT, 64, null));
    public static final Item COOKED_MAN_MEAT = register("cooked_man_meat", foodItem(CCFoodComponents.COOKED_MAN_MEAT_FOOD_COMPONENT, 64, null));
    public static final Item RAW_HUMAN_SAUSAGE = register("raw_human_sausage", foodItem(CCFoodComponents.RAW_HUMAN_SAUSAGE_FOOD_COMPONENT, 64, null));
    public static final Item COOKED_HUMAN_SAUSAGE = register("human_sausage", foodItem(CCFoodComponents.COOKED_HUMAN_SAUSAGE_FOOD_COMPONENT, 64, null));
    public static final Item RAW_RICH_HUMAN_SAUSAGE = register("raw_rich_human_sausage", foodItem(CCFoodComponents.RAW_RICH_HUMAN_SAUSAGE_FOOD_COMPONENT, 64, null));
    public static final Item COOKED_RICH_HUMAN_SAUSAGE = register("rich_human_sausage", foodItem(CCFoodComponents.COOKED_RICH_HUMAN_SAUSAGE_FOOD_COMPONENT, 64, null));
    public static final Item RAW_ALIEN_ORGAN_MEAT = register("raw_alien_organ_meat", foodItem(CCFoodComponents.RAW_ALIEN_ORGAN_MEAT_FOOD_COMPONENT, 64, null));
    public static final Item COOKED_ALIEN_ORGAN_MEAT = register("cooked_alien_organ_meat", foodItem(CCFoodComponents.COOKED_ALIEN_ORGAN_MEAT_FOOD_COMPONENT, 64, null));
    public static final Item RAW_ALIEN_MEAT = register("raw_alien_meat", foodItem(CCFoodComponents.RAW_ALIEN_MEAT_FOOD_COMPONENT, 64, null));
    public static final Item COOKED_ALIEN_MEAT = register("cooked_alien_meat", foodItem(CCFoodComponents.COOKED_ALIEN_MEAT_FOOD_COMPONENT, 64, null));
    public static final Item RAW_ALIEN_SAUSAGE = register("raw_alien_sausage", foodItem(CCFoodComponents.RAW_ALIEN_SAUSAGE_FOOD_COMPONENT, 64, null));
    public static final Item COOKED_ALIEN_SAUSAGE = register("alien_sausage", foodItem(CCFoodComponents.COOKED_ALIEN_SAUSAGE_FOOD_COMPONENT, 64, null));
    public static final Item RAW_RICH_ALIEN_SAUSAGE = register("raw_rich_alien_sausage", foodItem(CCFoodComponents.RAW_RICH_ALIEN_SAUSAGE_FOOD_COMPONENT, 64, null));
    public static final Item COOKED_RICH_ALIEN_SAUSAGE = register("rich_alien_sausage", foodItem(CCFoodComponents.COOKED_RICH_ALIEN_SAUSAGE_FOOD_COMPONENT, 64, null));
    public static final Item RAW_DRAGON_ORGAN_MEAT = register("raw_dragon_organ_meat", foodItem(CCFoodComponents.RAW_DRAGON_ORGAN_MEAT_FOOD_COMPONENT, 64, null));
    public static final Item COOKED_DRAGON_ORGAN_MEAT = register("cooked_dragon_organ_meat", foodItem(CCFoodComponents.COOKED_DRAGON_ORGAN_MEAT_FOOD_COMPONENT, 64, null));
    public static final Item RAW_DRAGON_MEAT = register("raw_dragon_meat", foodItem(CCFoodComponents.RAW_DRAGON_MEAT_FOOD_COMPONENT, 64, null));
    public static final Item COOKED_DRAGON_MEAT = register("cooked_dragon_meat", foodItem(CCFoodComponents.COOKED_DRAGON_MEAT_FOOD_COMPONENT, 64, null));
    public static final Item RAW_DRAGON_SAUSAGE = register("raw_dragon_sausage", foodItem(CCFoodComponents.RAW_DRAGON_SAUSAGE_FOOD_COMPONENT, 64, null));
    public static final Item COOKED_DRAGON_SAUSAGE = register("dragon_sausage", foodItem(CCFoodComponents.COOKED_DRAGON_SAUSAGE_FOOD_COMPONENT, 64, null));
    public static final Item RAW_RICH_DRAGON_SAUSAGE = register("raw_rich_dragon_sausage", foodItem(CCFoodComponents.RAW_RICH_DRAGON_SAUSAGE_FOOD_COMPONENT, 64, null));
    public static final Item COOKED_RICH_DRAGON_SAUSAGE = register("rich_dragon_sausage", foodItem(CCFoodComponents.COOKED_RICH_DRAGON_SAUSAGE_FOOD_COMPONENT, 64, null));
    public static final Item CUD = register("cud", foodItem(CCFoodComponents.CUD_FOOD_COMPONENT, 64, null));
    public static final Item FURNACE_POWER = register("furnace_power", foodItem(CCFoodComponents.FURNACE_POWER_FOOD_COMPONENT, 64, null));
    public static final Item ANESTHESIA_DRAUGHT = register(
        "anesthesia_draught",
        configure(new StatusDrinkItem(16, CCStatusEffects.ANESTHETIZED, 20 * 45, 0), CCCreativeTabs.ORGANS)
    );
    public static final Item IMMUNOSUPPRESSANT = register(
        "immunosuppressant",
        configure(new ImmunosuppressantItem(), CCCreativeTabs.ORGANS)
    );
    public static final Item DETOX_TEA = register(
        "detox_tea",
        configure(new DetoxTeaItem(), CCCreativeTabs.ORGANS)
    );
    public static final Item ANESTHESIA_NEEDLE = register(
        "anesthesia_needle",
        configure(new AnesthesiaNeedleItem(), CCCreativeTabs.ORGANS)
    );
    public static final Item ORGAN_BOX = register(
        "organ_box",
        configure(new OrganBoxItem(), CCCreativeTabs.ORGANS)
    );
    public static final Item ORGAN_SATCHEL = register(
        "organ_satchel",
        configure(new ChestAugmentItem("tooltip.vivisection.organ_satchel"), CCCreativeTabs.ORGANS)
    );
    public static final Item THORACIC_FRAME = register(
        "thoracic_frame",
        configure(new ChestAugmentItem("tooltip.vivisection.thoracic_frame"), CCCreativeTabs.ORGANS)
    );
    public static final Item ANTIPARASITIC_NEEDLE = register(
        "antiparasitic_needle",
        configure(new AntiparasiticNeedleItem(), CCCreativeTabs.ORGANS)
    );
    public static final Item COMPRESSOR_LUNG = register("compressor_lung", item(1, CCCreativeTabs.ORGANS));
    public static final Item FILTER_CARTRIDGE = register("filter_cartridge", item(1, CCCreativeTabs.ORGANS));
    public static final Item GUARDIAN_PRESSURE_CORE = register("guardian_pressure_core", item(1, CCCreativeTabs.ORGANS));
    public static final Item GUARDIAN_PLATING = register("guardian_plating", item(4, CCCreativeTabs.ORGANS));
    public static final Item SQUID_HEART = register("squid_heart", item(1, CCCreativeTabs.ORGANS));
    public static final Item SIPHON_FUNNEL = register("siphon_funnel", item(1, CCCreativeTabs.ORGANS));
    public static final Item ELDER_LENS_GLAND = register("elder_lens_gland", item(1, CCCreativeTabs.ORGANS));
    public static final Item WATER_GENERATOR = register("water_generator", item(1, CCCreativeTabs.ORGANS));
    public static final Item GAS_TURBINE = register("gas_turbine", item(1, CCCreativeTabs.ORGANS));
    public static final Item MAGNETITE_NODULE = register("magnetite_nodule", item(8, CCCreativeTabs.ORGANS));

    private CCItems() {
    }

    public static List<Item> getAllItems() {
        return Collections.unmodifiableList(ALL_ITEMS);
    }

    public static void registerModels() {
        for (Item item : ALL_ITEMS) {
            ModelLoader.setCustomModelResourceLocation(
                item,
                0,
                item == CHEST_KEY
                    ? new ModelResourceLocation(Tags.MOD_ID + ":chest_key", "inventory")
                    : new ModelResourceLocation(item.getRegistryName(), "inventory")
            );
        }
    }

    private static Item item(int maxStackSize, CreativeTabs creativeTab) {
        return configure(new CCBaseItem(maxStackSize), creativeTab);
    }

    private static Item foodItem(CCFoodDefinition foodDefinition, int maxStackSize, CreativeTabs creativeTab) {
        return configure(new CCFoodItem(foodDefinition, maxStackSize), creativeTab);
    }

    private static <T extends Item> T configure(T item, CreativeTabs creativeTab) {
        if (creativeTab != null) {
            item.setCreativeTab(creativeTab);
        }
        return item;
    }

    private static <T extends Item> T register(String name, T item) {
        item.setRegistryName(Tags.MOD_ID, name);
        item.setTranslationKey(Tags.MOD_ID + "." + name);
        ALL_ITEMS.add(item);
        return item;
    }
}
