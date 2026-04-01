package com.wurtzitane.vivisection.common.data;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.oredict.OreDictionary;

import java.util.Collections;
import java.util.List;
import java.util.Map;

public final class CCCompatibilityResolver {

    private final CCDataManifest manifest;

    public CCCompatibilityResolver(CCDataManifest manifest) {
        this.manifest = manifest;
    }

    public ItemReference resolveItem(ResourceLocation retainedId) {
        ResourceLocation runtimeId = CCDataIds.normalizeRuntimeNamespace(retainedId);
        Item direct = ForgeRegistries.ITEMS.getValue(runtimeId);
        if (direct != null) {
            return new ItemReference(retainedId, direct, 0);
        }
        CCDataManifest.ItemAlias alias = manifest.itemAliases.get(retainedId.toString());
        if (alias == null || alias.item == null) {
            return null;
        }
        Item aliasedItem = ForgeRegistries.ITEMS.getValue(new ResourceLocation(alias.item));
        if (aliasedItem == null) {
            return null;
        }
        return new ItemReference(retainedId, aliasedItem, alias.meta);
    }

    public ResourceLocation normalizeEntityId(ResourceLocation retainedEntityId) {
        String aliased = manifest.entityAliases.get(retainedEntityId.toString());
        if (aliased != null) {
            return new ResourceLocation(aliased);
        }
        return retainedEntityId;
    }

    public boolean supportsExternalTag(ResourceLocation tagId) {
        return manifest.oreDictionaryAliases.containsKey(tagId.toString());
    }

    public boolean matchesExternalTag(ResourceLocation tagId, ItemStack stack) {
        List<String> oreNames = manifest.oreDictionaryAliases.get(tagId.toString());
        if (oreNames == null || oreNames.isEmpty()) {
            return false;
        }
        int[] stackOreIds = OreDictionary.getOreIDs(stack);
        for (String oreName : oreNames) {
            if (!OreDictionary.doesOreNameExist(oreName)) {
                continue;
            }
            int targetId = OreDictionary.getOreID(oreName);
            for (int stackOreId : stackOreIds) {
                if (stackOreId == targetId) {
                    return true;
                }
            }
        }
        return false;
    }

    public Map<String, List<String>> getOreDictionaryAliases() {
        return Collections.unmodifiableMap(manifest.oreDictionaryAliases);
    }

    public static final class ItemReference {

        private final ResourceLocation retainedId;
        private final Item item;
        private final int meta;

        private ItemReference(ResourceLocation retainedId, Item item, int meta) {
            this.retainedId = retainedId;
            this.item = item;
            this.meta = meta;
        }

        public Item getItem() {
            return item;
        }

        public int getMeta() {
            return meta;
        }

        public ResourceLocation getRegistryName() {
            return item.getRegistryName();
        }

        public ItemStack createStack(int count) {
            return new ItemStack(item, count, meta);
        }

        public ItemStack createDefaultStack() {
            ItemStack stack = createStack(1);
            stack.setCount(stack.getMaxStackSize());
            return stack;
        }

        public boolean matches(ItemStack stack) {
            return !stack.isEmpty() && stack.getItem() == item && stack.getMetadata() == meta;
        }

        public String asKey() {
            ResourceLocation registryName = item.getRegistryName();
            String itemId = registryName == null ? retainedId.toString() : registryName.toString();
            return itemId + "#" + meta;
        }
    }
}
