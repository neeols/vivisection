package com.wurtzitane.vivisection.common.data;

import com.wurtzitane.vivisection.Vivisection;
import net.minecraft.util.ResourceLocation;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class CCExternalDataPacks {

    private final List<ResourceFile> organs;
    private final List<ResourceFile> types;
    private final List<ResourceFile> entityAssignments;
    private final List<ResourceFile> itemTags;
    private final List<ResourceFile> organPowers;
    private final List<ResourceFile> projectilePayloads;
    private final List<ResourceFile> parasites;
    private final List<ResourceFile> organSynergies;
    private final List<ResourceFile> equipmentAugments;
    private final List<ResourceFile> preservationProfiles;
    private final List<ResourceFile> doctorTrades;
    private final List<ResourceFile> corpses;

    private CCExternalDataPacks(
        List<ResourceFile> organs,
        List<ResourceFile> types,
        List<ResourceFile> entityAssignments,
        List<ResourceFile> itemTags,
        List<ResourceFile> organPowers,
        List<ResourceFile> projectilePayloads,
        List<ResourceFile> parasites,
        List<ResourceFile> organSynergies,
        List<ResourceFile> equipmentAugments,
        List<ResourceFile> preservationProfiles,
        List<ResourceFile> doctorTrades,
        List<ResourceFile> corpses
    ) {
        this.organs = organs;
        this.types = types;
        this.entityAssignments = entityAssignments;
        this.itemTags = itemTags;
        this.organPowers = organPowers;
        this.projectilePayloads = projectilePayloads;
        this.parasites = parasites;
        this.organSynergies = organSynergies;
        this.equipmentAugments = equipmentAugments;
        this.preservationProfiles = preservationProfiles;
        this.doctorTrades = doctorTrades;
        this.corpses = corpses;
    }

    public static CCExternalDataPacks discover(File rootDirectory) {
        if (rootDirectory == null || !rootDirectory.isDirectory()) {
            return empty();
        }

        List<Path> packDirectories;
        try (Stream<Path> stream = Files.list(rootDirectory.toPath())) {
            packDirectories = stream
                .filter(Files::isDirectory)
                .sorted(Comparator.comparing(path -> path.getFileName().toString()))
                .collect(Collectors.toList());
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to list Vivisection data packs in " + rootDirectory, exception);
        }

        Map<String, ResourceFile> organs = new LinkedHashMap<String, ResourceFile>();
        Map<String, ResourceFile> types = new LinkedHashMap<String, ResourceFile>();
        Map<String, ResourceFile> entityAssignments = new LinkedHashMap<String, ResourceFile>();
        Map<String, ResourceFile> itemTags = new LinkedHashMap<String, ResourceFile>();
        Map<String, ResourceFile> organPowers = new LinkedHashMap<String, ResourceFile>();
        Map<String, ResourceFile> projectilePayloads = new LinkedHashMap<String, ResourceFile>();
        Map<String, ResourceFile> parasites = new LinkedHashMap<String, ResourceFile>();
        Map<String, ResourceFile> organSynergies = new LinkedHashMap<String, ResourceFile>();
        Map<String, ResourceFile> equipmentAugments = new LinkedHashMap<String, ResourceFile>();
        Map<String, ResourceFile> preservationProfiles = new LinkedHashMap<String, ResourceFile>();
        Map<String, ResourceFile> doctorTrades = new LinkedHashMap<String, ResourceFile>();
        Map<String, ResourceFile> corpses = new LinkedHashMap<String, ResourceFile>();

        for (Path packDirectory : packDirectories) {
            Path dataRoot = packDirectory.resolve("data").resolve(CCDataIds.RETAINED_NAMESPACE);
            if (!Files.isDirectory(dataRoot)) {
                continue;
            }
            scanCategory(dataRoot, "organs", organs);
            scanCategory(dataRoot, "types", types);
            scanCategory(dataRoot, "entity_assignment", entityAssignments);
            scanCategory(dataRoot, "tags/items", itemTags);
            scanCategory(dataRoot, "organ_powers", organPowers);
            scanCategory(dataRoot, "projectile_payloads", projectilePayloads);
            scanCategory(dataRoot, "parasites", parasites);
            scanCategory(dataRoot, "organ_synergies", organSynergies);
            scanCategory(dataRoot, "equipment_augments", equipmentAugments);
            scanCategory(dataRoot, "preservation_profiles", preservationProfiles);
            scanCategory(dataRoot, "doctor_trades", doctorTrades);
            scanCategory(dataRoot, "corpses", corpses);
        }

        CCExternalDataPacks discovered = new CCExternalDataPacks(
            new ArrayList<ResourceFile>(organs.values()),
            new ArrayList<ResourceFile>(types.values()),
            new ArrayList<ResourceFile>(entityAssignments.values()),
            new ArrayList<ResourceFile>(itemTags.values()),
            new ArrayList<ResourceFile>(organPowers.values()),
            new ArrayList<ResourceFile>(projectilePayloads.values()),
            new ArrayList<ResourceFile>(parasites.values()),
            new ArrayList<ResourceFile>(organSynergies.values()),
            new ArrayList<ResourceFile>(equipmentAugments.values()),
            new ArrayList<ResourceFile>(preservationProfiles.values()),
            new ArrayList<ResourceFile>(doctorTrades.values()),
            new ArrayList<ResourceFile>(corpses.values())
        );
        Vivisection.LOGGER.info(
            "Discovered {} external Vivisection data packs with {} overlaid resources.",
            Integer.valueOf(packDirectories.size()),
            Integer.valueOf(discovered.totalResources())
        );
        return discovered;
    }

    public static CCExternalDataPacks empty() {
        List<ResourceFile> empty = Collections.emptyList();
        return new CCExternalDataPacks(empty, empty, empty, empty, empty, empty, empty, empty, empty, empty, empty, empty);
    }

    public List<ResourceFile> getOrgans() {
        return organs;
    }

    public List<ResourceFile> getTypes() {
        return types;
    }

    public List<ResourceFile> getEntityAssignments() {
        return entityAssignments;
    }

    public List<ResourceFile> getItemTags() {
        return itemTags;
    }

    public List<ResourceFile> getOrganPowers() {
        return organPowers;
    }

    public List<ResourceFile> getProjectilePayloads() {
        return projectilePayloads;
    }

    public List<ResourceFile> getParasites() {
        return parasites;
    }

    public List<ResourceFile> getOrganSynergies() {
        return organSynergies;
    }

    public List<ResourceFile> getEquipmentAugments() {
        return equipmentAugments;
    }

    public List<ResourceFile> getPreservationProfiles() {
        return preservationProfiles;
    }

    public List<ResourceFile> getDoctorTrades() {
        return doctorTrades;
    }

    public List<ResourceFile> getCorpses() {
        return corpses;
    }

    public int totalResources() {
        return organs.size()
            + types.size()
            + entityAssignments.size()
            + itemTags.size()
            + organPowers.size()
            + projectilePayloads.size()
            + parasites.size()
            + organSynergies.size()
            + equipmentAugments.size()
            + preservationProfiles.size()
            + doctorTrades.size()
            + corpses.size();
    }

    private static void scanCategory(Path dataRoot, String category, Map<String, ResourceFile> resources) {
        Path categoryRoot = dataRoot.resolve(category);
        if (!Files.isDirectory(categoryRoot)) {
            return;
        }
        try (Stream<Path> stream = Files.walk(categoryRoot)) {
            List<Path> files = stream
                .filter(Files::isRegularFile)
                .filter(path -> path.getFileName().toString().endsWith(".json"))
                .sorted()
                .collect(Collectors.toList());
            for (Path file : files) {
                String manifestPath =
                    "data/" + CCDataIds.RETAINED_NAMESPACE + "/" + dataRoot.relativize(file).toString().replace('\\', '/');
                resources.put(manifestPath, new ResourceFile(manifestPath, file));
            }
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to scan external Vivisection data category " + categoryRoot, exception);
        }
    }

    public static final class ResourceFile {

        private final String manifestPath;
        private final Path file;

        private ResourceFile(String manifestPath, Path file) {
            this.manifestPath = manifestPath;
            this.file = file;
        }

        public String getManifestPath() {
            return manifestPath;
        }

        public Path getFile() {
            return file;
        }

        public String getDisplayPath() {
            return file.toString();
        }

        public ResourceLocation getResourceId() {
            return CCDataIds.resourceIdFromManifestPath(manifestPath);
        }

        public ResourceLocation getItemTagId() {
            return CCDataIds.itemTagIdFromManifestPath(manifestPath);
        }
    }
}
