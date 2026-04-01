package com.wurtzitane.vivisection.common.data;

import com.google.gson.JsonSyntaxException;
import com.wurtzitane.vivisection.Vivisection;
import com.wurtzitane.vivisection.common.data.CCExternalDataPacks.ResourceFile;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class DoctorTradeManager {

    private static final Map<String, List<DoctorTradeDefinition>> TRADES_BY_CAREER =
        new LinkedHashMap<String, List<DoctorTradeDefinition>>();
    private static final Map<String, List<DoctorTradeDefinition>> SCRIPTED_TRADES_BY_CAREER =
        new LinkedHashMap<String, List<DoctorTradeDefinition>>();

    private DoctorTradeManager() {
    }

    public static void load(
        CCDataManifest manifest,
        CCCompatibilityResolver resolver,
        List<ResourceFile> externalResources
    ) throws IOException {
        TRADES_BY_CAREER.clear();
        for (String resourcePath : manifest.doctorTrades) {
            DoctorTradeJsonFormat json = CCClasspathResources.readJson(resourcePath, DoctorTradeJsonFormat.class);
            register(json, resolver, resourcePath);
        }
        for (ResourceFile resourceFile : externalResources) {
            DoctorTradeJsonFormat json =
                CCClasspathResources.readJson(resourceFile.getFile(), DoctorTradeJsonFormat.class);
            register(json, resolver, resourceFile.getDisplayPath());
        }
        applyScriptedOverrides();
        int tradeCount = 0;
        for (List<DoctorTradeDefinition> definitions : TRADES_BY_CAREER.values()) {
            tradeCount += definitions.size();
        }
        Vivisection.LOGGER.info(
            "Loaded {} doctor trades across {} careers ({} external overlays).",
            Integer.valueOf(tradeCount),
            Integer.valueOf(TRADES_BY_CAREER.size()),
            Integer.valueOf(externalResources.size())
        );
    }

    public static List<DoctorTradeDefinition> getTradesForCareer(String career) {
        List<DoctorTradeDefinition> definitions = TRADES_BY_CAREER.get(career);
        return definitions == null ? Collections.<DoctorTradeDefinition>emptyList() : Collections.unmodifiableList(definitions);
    }

    public static Map<String, List<DoctorTradeDefinition>> getAll() {
        Map<String, List<DoctorTradeDefinition>> snapshot = new LinkedHashMap<String, List<DoctorTradeDefinition>>();
        for (Map.Entry<String, List<DoctorTradeDefinition>> entry : TRADES_BY_CAREER.entrySet()) {
            snapshot.put(entry.getKey(), Collections.unmodifiableList(entry.getValue()));
        }
        return Collections.unmodifiableMap(snapshot);
    }

    public static void registerScripted(DoctorTradeDefinition definition) {
        List<DoctorTradeDefinition> scriptedTrades = SCRIPTED_TRADES_BY_CAREER.get(definition.getCareer());
        if (scriptedTrades == null) {
            scriptedTrades = new ArrayList<DoctorTradeDefinition>();
            SCRIPTED_TRADES_BY_CAREER.put(definition.getCareer(), scriptedTrades);
        }
        scriptedTrades.add(definition);

        List<DoctorTradeDefinition> trades = TRADES_BY_CAREER.get(definition.getCareer());
        if (trades == null) {
            trades = new ArrayList<DoctorTradeDefinition>();
            TRADES_BY_CAREER.put(definition.getCareer(), trades);
        }
        trades.add(definition);
    }

    public static void clearCareer(String career) {
        SCRIPTED_TRADES_BY_CAREER.put(career, new ArrayList<DoctorTradeDefinition>());
        TRADES_BY_CAREER.remove(career);
    }

    public static void clearScripted() {
        SCRIPTED_TRADES_BY_CAREER.clear();
    }

    private static void applyScriptedOverrides() {
        for (Map.Entry<String, List<DoctorTradeDefinition>> entry : SCRIPTED_TRADES_BY_CAREER.entrySet()) {
            String career = entry.getKey();
            List<DoctorTradeDefinition> scripted = entry.getValue();
            if (scripted.isEmpty()) {
                TRADES_BY_CAREER.remove(career);
                continue;
            }
            List<DoctorTradeDefinition> trades = TRADES_BY_CAREER.get(career);
            if (trades == null) {
                trades = new ArrayList<DoctorTradeDefinition>();
                TRADES_BY_CAREER.put(career, trades);
            }
            trades.addAll(scripted);
        }
    }

    private static void register(
        DoctorTradeJsonFormat json,
        CCCompatibilityResolver resolver,
        String displayPath
    ) {
        if (json == null || json.career == null || json.kind == null) {
            throw new JsonSyntaxException("Doctor trade " + displayPath + " must define career and kind");
        }
        DoctorTradeDefinition.Kind kind;
        try {
            kind = DoctorTradeDefinition.Kind.valueOf(json.kind.trim().toUpperCase(java.util.Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new JsonSyntaxException("Unsupported doctor trade kind " + json.kind + " in " + displayPath);
        }

        ItemStack itemStack = ItemStack.EMPTY;
        if (kind != DoctorTradeDefinition.Kind.SELL_ENCHANTED_BOOK) {
            if (json.item == null) {
                throw new JsonSyntaxException("Doctor trade " + displayPath + " must define item");
            }
            CCCompatibilityResolver.ItemReference itemReference = resolver.resolveItem(CCDataIds.parse(json.item));
            if (itemReference == null) {
                Vivisection.LOGGER.warn("Skipping unsupported doctor trade item {} in {}", json.item, displayPath);
                return;
            }
            itemStack = itemReference.createStack(Math.max(1, json.count));
        }

        Enchantment enchantment = null;
        if (kind == DoctorTradeDefinition.Kind.SELL_ENCHANTED_BOOK) {
            if (json.enchantment == null) {
                throw new JsonSyntaxException("Doctor book trade " + displayPath + " must define enchantment");
            }
            enchantment = ForgeRegistries.ENCHANTMENTS.getValue(new ResourceLocation(json.enchantment));
            if (enchantment == null) {
                Vivisection.LOGGER.warn("Skipping unknown enchantment {} in {}", json.enchantment, displayPath);
                return;
            }
            itemStack = new ItemStack(Items.ENCHANTED_BOOK, 1);
        }

        List<DoctorTradeDefinition> trades = TRADES_BY_CAREER.get(json.career);
        if (trades == null) {
            trades = new ArrayList<DoctorTradeDefinition>();
            TRADES_BY_CAREER.put(json.career, trades);
        }
        trades.add(
            new DoctorTradeDefinition(
                json.career,
                Math.max(1, json.level),
                kind,
                itemStack,
                Math.max(1, json.emeralds),
                Math.max(1, json.maxUses),
                Math.max(0, json.experience),
                enchantment,
                Math.max(1, json.enchantmentLevel)
            )
        );
    }
}

final class DoctorTradeJsonFormat {
    public String career;
    public int level = 1;
    public String kind;
    public String item;
    public int count = 1;
    public int emeralds = 1;
    public int maxUses = 12;
    public int experience = 1;
    public String enchantment;
    public int enchantmentLevel = 1;
}
