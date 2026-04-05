package com.wurtzitane.vivisection.common.data;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class CCDataManifest {

    public List<String> organs = new ArrayList<String>();
    public List<String> types = new ArrayList<String>();
    public List<String> entityAssignments = new ArrayList<String>();
    public List<String> itemTags = new ArrayList<String>();
    public List<String> organPowers = new ArrayList<String>();
    public List<String> projectilePayloads = new ArrayList<String>();
    public List<String> parasites = new ArrayList<String>();
    public List<String> organSynergies = new ArrayList<String>();
    public List<String> equipmentAugments = new ArrayList<String>();
    public List<String> preservationProfiles = new ArrayList<String>();
    public List<String> doctorTrades = new ArrayList<String>();
    public List<String> corpses = new ArrayList<String>();
    public Map<String, ItemAlias> itemAliases = new LinkedHashMap<String, ItemAlias>();
    public Map<String, String> entityAliases = new LinkedHashMap<String, String>();
    public Map<String, List<String>> oreDictionaryAliases = new LinkedHashMap<String, List<String>>();
    public Pruning pruning = new Pruning();

    public static final class ItemAlias {
        public String item;
        public int meta;
    }

    public static final class Pruning {
        public Map<String, Integer> keptCounts = new LinkedHashMap<String, Integer>();
        public Map<String, List<String>> categories = new LinkedHashMap<String, List<String>>();
        public List<String> entries = new ArrayList<String>();
    }
}
