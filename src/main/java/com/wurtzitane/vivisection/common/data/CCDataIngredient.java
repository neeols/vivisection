package com.wurtzitane.vivisection.common.data;

import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import java.util.Set;

interface CCDataIngredient {

    boolean matches(
        ItemStack stack,
        CCItemTagManager itemTagManager,
        CCCompatibilityResolver resolver,
        Set<ResourceLocation> visiting
    );
}

final class CCIngredientSerializer {

    private final CCCompatibilityResolver resolver;
    private final CCItemTagManager itemTagManager;

    CCIngredientSerializer(CCCompatibilityResolver resolver, CCItemTagManager itemTagManager) {
        this.resolver = resolver;
        this.itemTagManager = itemTagManager;
    }

    CCDataIngredient read(ResourceLocation sourceId, JsonObject ingredientJson) {
        if (ingredientJson.has("item")) {
            ResourceLocation retainedId = CCDataIds.parse(ingredientJson.get("item").getAsString());
            CCCompatibilityResolver.ItemReference itemReference = resolver.resolveItem(retainedId);
            if (itemReference == null) {
                throw new JsonSyntaxException("Unsupported item ingredient " + retainedId + " in " + sourceId);
            }
            return new ExactItemIngredient(itemReference);
        }
        if (ingredientJson.has("tag")) {
            ResourceLocation tagId = CCDataIds.parse(ingredientJson.get("tag").getAsString());
            if (CCDataIds.RETAINED_NAMESPACE.equals(tagId.getNamespace())) {
                if (!itemTagManager.hasTag(tagId)) {
                    throw new JsonSyntaxException("Unknown internal tag " + tagId + " in " + sourceId);
                }
                return new InternalTagIngredient(tagId);
            }
            if (!resolver.supportsExternalTag(tagId)) {
                throw new JsonSyntaxException("Unsupported external tag " + tagId + " in " + sourceId);
            }
            return new ExternalTagIngredient(tagId);
        }
        throw new JsonSyntaxException("Ingredient in " + sourceId + " must define either item or tag");
    }

    private static final class ExactItemIngredient implements CCDataIngredient {

        private final CCCompatibilityResolver.ItemReference itemReference;

        private ExactItemIngredient(CCCompatibilityResolver.ItemReference itemReference) {
            this.itemReference = itemReference;
        }

        @Override
        public boolean matches(
            ItemStack stack,
            CCItemTagManager itemTagManager,
            CCCompatibilityResolver resolver,
            Set<ResourceLocation> visiting
        ) {
            return itemReference.matches(stack);
        }
    }

    private static final class InternalTagIngredient implements CCDataIngredient {

        private final ResourceLocation tagId;

        private InternalTagIngredient(ResourceLocation tagId) {
            this.tagId = tagId;
        }

        @Override
        public boolean matches(
            ItemStack stack,
            CCItemTagManager itemTagManager,
            CCCompatibilityResolver resolver,
            Set<ResourceLocation> visiting
        ) {
            return itemTagManager.matches(tagId, stack, visiting);
        }
    }

    private static final class ExternalTagIngredient implements CCDataIngredient {

        private final ResourceLocation tagId;

        private ExternalTagIngredient(ResourceLocation tagId) {
            this.tagId = tagId;
        }

        @Override
        public boolean matches(
            ItemStack stack,
            CCItemTagManager itemTagManager,
            CCCompatibilityResolver resolver,
            Set<ResourceLocation> visiting
        ) {
            return resolver.matchesExternalTag(tagId, stack);
        }
    }
}
