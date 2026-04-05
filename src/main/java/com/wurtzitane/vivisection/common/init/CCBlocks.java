package com.wurtzitane.vivisection.common.init;

import com.wurtzitane.vivisection.Tags;
import com.wurtzitane.vivisection.common.block.BlockOrganFreezer;
import com.wurtzitane.vivisection.common.block.BlockOrganFridge;
import com.wurtzitane.vivisection.common.block.BlockDissectingTable;
import com.wurtzitane.vivisection.common.corpse.TileEntityDissectingTable;
import com.wurtzitane.vivisection.common.item.ItemMedicalStorageBlock;
import com.wurtzitane.vivisection.common.storage.TileEntityOrganFreezer;
import com.wurtzitane.vivisection.common.storage.TileEntityOrganFridge;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.common.registry.GameRegistry;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class CCBlocks {

    private static final List<Block> ALL_BLOCKS = new ArrayList<Block>();
    private static final List<Item> BLOCK_ITEMS = new ArrayList<Item>();

    public static final Block ORGAN_FRIDGE = register("organ_fridge", new BlockOrganFridge(), "tooltip.vivisection.organ_fridge");
    public static final Block ORGAN_FREEZER = register("organ_freezer", new BlockOrganFreezer(), "tooltip.vivisection.organ_freezer");
    public static final Block DISSECTING_TABLE = register("dissecting_table", new BlockDissectingTable(), "tooltip.vivisection.dissecting_table");

    private CCBlocks() {
    }

    public static List<Block> getAllBlocks() {
        return Collections.unmodifiableList(ALL_BLOCKS);
    }

    public static List<Item> getBlockItems() {
        return Collections.unmodifiableList(BLOCK_ITEMS);
    }

    public static void registerTileEntities() {
        registerTileEntity("organ_fridge", TileEntityOrganFridge.class);
        registerTileEntity("organ_freezer", TileEntityOrganFreezer.class);
        registerTileEntity("dissecting_table", TileEntityDissectingTable.class);
    }

    public static void registerModels() {
        for (Item item : BLOCK_ITEMS) {
            ModelLoader.setCustomModelResourceLocation(item, 0, new ModelResourceLocation(item.getRegistryName(), "inventory"));
        }
    }

    private static Block register(String name, Block block, String tooltipKey) {
        block.setRegistryName(Tags.MOD_ID, name);
        block.setTranslationKey(Tags.MOD_ID + "." + name);
        ALL_BLOCKS.add(block);

        ItemMedicalStorageBlock itemBlock = new ItemMedicalStorageBlock(block, tooltipKey);
        itemBlock.setRegistryName(block.getRegistryName());
        itemBlock.setCreativeTab(CCCreativeTabs.ORGANS);
        BLOCK_ITEMS.add(itemBlock);
        return block;
    }

    private static void registerTileEntity(String name, Class<? extends TileEntity> tileClass) {
        GameRegistry.registerTileEntity(tileClass, new ResourceLocation(Tags.MOD_ID, name));
    }
}
