package com.wurtzitane.vivisection.client;

import com.wurtzitane.vivisection.Tags;
import com.wurtzitane.vivisection.common.data.CCStaticData;
import com.wurtzitane.vivisection.common.data.OrganManager;
import com.wurtzitane.vivisection.common.init.CCItems;
import com.wurtzitane.vivisection.common.preservation.OrganDecayUtil;
import com.wurtzitane.vivisection.common.preservation.PreservationReconciler;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.client.event.ColorHandlerEvent;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID, value = Side.CLIENT)
public final class CCOrganDecayVisuals {

    private CCOrganDecayVisuals() {
    }

    @SubscribeEvent
    public static void onModelBake(ModelBakeEvent event) {
        CCStaticData.load();
        for (Item item : CCItems.getAllItems()) {
            if (!OrganManager.hasEntry(new ItemStack(item))) {
                continue;
            }
            ModelResourceLocation modelLocation = new ModelResourceLocation(item.getRegistryName(), "inventory");
            IBakedModel model = event.getModelRegistry().getObject(modelLocation);
            if (model != null && !(model instanceof TintedOrganModel)) {
                event.getModelRegistry().putObject(modelLocation, new TintedOrganModel(model));
            }
        }
    }

    @SubscribeEvent
    public static void onItemColors(ColorHandlerEvent.Item event) {
        event.getItemColors().registerItemColorHandler((stack, tintIndex) -> {
            if (tintIndex != 0 || stack.isEmpty() || !OrganManager.hasEntry(stack)) {
                return 0xFFFFFF;
            }
            return OrganDecayUtil.getStageColor(PreservationReconciler.getState(stack).getFreshnessBand());
        }, CCItems.getAllItems().toArray(new Item[0]));
    }

    private static final class TintedOrganModel implements IBakedModel {

        private final IBakedModel delegate;

        private TintedOrganModel(IBakedModel delegate) {
            this.delegate = delegate;
        }

        @Override
        public List<BakedQuad> getQuads(net.minecraft.block.state.IBlockState state, EnumFacing side, long rand) {
            List<BakedQuad> original = delegate.getQuads(state, side, rand);
            if (original.isEmpty() || side != null) {
                return original;
            }
            List<BakedQuad> tinted = new ArrayList<BakedQuad>(original.size());
            for (BakedQuad quad : original) {
                tinted.add(quad.getTintIndex() >= 0 ? quad : new BakedQuad(
                    quad.getVertexData().clone(),
                    0,
                    quad.getFace(),
                    quad.getSprite(),
                    quad.shouldApplyDiffuseLighting(),
                    quad.getFormat()
                ));
            }
            return tinted;
        }

        @Override
        public boolean isAmbientOcclusion() {
            return delegate.isAmbientOcclusion();
        }

        @Override
        public boolean isGui3d() {
            return delegate.isGui3d();
        }

        @Override
        public boolean isBuiltInRenderer() {
            return delegate.isBuiltInRenderer();
        }

        @Override
        public TextureAtlasSprite getParticleTexture() {
            return delegate.getParticleTexture();
        }

        @Override
        public ItemCameraTransforms getItemCameraTransforms() {
            return delegate.getItemCameraTransforms();
        }

        @Override
        public net.minecraft.client.renderer.block.model.ItemOverrideList getOverrides() {
            return delegate.getOverrides();
        }
    }
}
