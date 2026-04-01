package com.wurtzitane.vivisection.common.init;

import com.wurtzitane.vivisection.Vivisection;
import com.wurtzitane.vivisection.common.config.CCConfig;
import com.wurtzitane.vivisection.common.data.DoctorTradeDefinition;
import com.wurtzitane.vivisection.common.data.DoctorTradeManager;
import com.wurtzitane.vivisection.common.event.CCDoctorTradeCallbacks;
import net.minecraft.entity.IMerchant;
import net.minecraft.enchantment.EnchantmentData;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.item.ItemEnchantedBook;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.village.MerchantRecipe;
import net.minecraft.village.MerchantRecipeList;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.common.registry.VillagerRegistry;

import java.util.List;
import java.util.Random;

public final class CCVillagers {

    private static final VillagerRegistry.VillagerProfession DOCTOR_PROFESSION =
        new VillagerRegistry.VillagerProfession(
            "vivisection:doctor",
            "vivisection:textures/entity/villager/doctor.png",
            "vivisection:textures/entity/zombie_villager/zombie_doctor.png"
        );

    private static VillagerRegistry.VillagerCareer doctorCareer;
    private static boolean registered;

    private CCVillagers() {
    }

    public static void registerProfession() {
        if (!CCConfig.INSTANCE.DOCTOR_ENABLED || !CCConfig.INSTANCE.ENABLE_DOCTOR_PROFESSION || registered) {
            return;
        }
        ForgeRegistries.VILLAGER_PROFESSIONS.register(DOCTOR_PROFESSION);
        doctorCareer = new VillagerRegistry.VillagerCareer(DOCTOR_PROFESSION, "doctor");
        registered = true;
    }

    public static void rebuildTrades() {
        if (!registered || doctorCareer == null || !CCConfig.INSTANCE.ENABLE_DOCTOR_TRADE_DATA) {
            return;
        }
        List<DoctorTradeDefinition> trades = DoctorTradeManager.getTradesForCareer("doctor");
        for (DoctorTradeDefinition trade : trades) {
            trade = CCDoctorTradeCallbacks.dispatch(trade);
            if (trade == null) {
                continue;
            }
            if (trade.getKind() == DoctorTradeDefinition.Kind.SELL_ENCHANTED_BOOK && !CCConfig.INSTANCE.ENABLE_DOCTOR_TREASURE_BOOKS) {
                continue;
            }
            doctorCareer.addTrade(trade.getLevel(), new DoctorTradeList(trade));
        }
        if (CCConfig.INSTANCE.getData().debug.logDoctorTrades) {
            Vivisection.LOGGER.info("Registered {} doctor villager trades.", Integer.valueOf(trades.size()));
        }
    }

    public static VillagerRegistry.VillagerProfession getDoctorProfession() {
        return DOCTOR_PROFESSION;
    }

    private static final class DoctorTradeList implements EntityVillager.ITradeList {

        private final DoctorTradeDefinition definition;

        private DoctorTradeList(DoctorTradeDefinition definition) {
            this.definition = definition;
        }

        @Override
        public void addMerchantRecipe(IMerchant merchant, MerchantRecipeList recipeList, Random random) {
            switch (definition.getKind()) {
                case BUY:
                    recipeList.add(
                        new MerchantRecipe(
                            definition.getPrimaryItem(),
                            ItemStack.EMPTY,
                            emeraldStack(definition.getEmeralds()),
                            0,
                            definition.getMaxUses()
                        )
                    );
                    break;
                case SELL_ENCHANTED_BOOK:
                    ItemStack book = ItemEnchantedBook.getEnchantedItemStack(
                        new EnchantmentData(definition.getEnchantment(), definition.getEnchantmentLevel())
                    );
                    recipeList.add(
                        new MerchantRecipe(
                            emeraldStack(definition.getEmeralds()),
                            ItemStack.EMPTY,
                            book,
                            0,
                            definition.getMaxUses()
                        )
                    );
                    break;
                case SELL:
                default:
                    recipeList.add(
                        new MerchantRecipe(
                            emeraldStack(definition.getEmeralds()),
                            ItemStack.EMPTY,
                            definition.getPrimaryItem(),
                            0,
                            definition.getMaxUses()
                        )
                    );
                    break;
            }
        }

        private static ItemStack emeraldStack(int count) {
            return new ItemStack(Items.EMERALD, Math.max(1, count));
        }
    }
}
