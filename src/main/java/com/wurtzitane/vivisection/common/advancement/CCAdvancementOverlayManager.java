package com.wurtzitane.vivisection.common.advancement;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.wurtzitane.vivisection.Vivisection;
import com.wurtzitane.vivisection.common.config.CCConfig;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementManager;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.ResourceLocation;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class CCAdvancementOverlayManager {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final Type STRING_LIST = new TypeToken<List<String>>() { }.getType();
    private static final String PACK_META =
        "{\"pack\":{\"pack_format\":3,\"description\":\"Vivisection runtime advancement overlays\"}}";
    private static final String ADVANCEMENT_ROOT = "advancements";
    private static final String GENERATED_PACK_DIR = "generated_advancement_overlay_pack";
    private static final String MANIFEST_FILE = "vivisection_generated_advancements_manifest.json";

    private CCAdvancementOverlayManager() {
    }

    public static synchronized BuildResult buildRuntimePack(Map<ResourceLocation, String> scriptedAdvancements) {
        File runtimePackRoot = getRuntimePackRoot();
        deleteRecursively(runtimePackRoot.toPath());
        int copiedAssetCount = 0;
        int copiedAdvancementCount = 0;
        int scriptedCount = 0;
        try {
            Files.createDirectories(runtimePackRoot.toPath());
            ExternalAssets externalAssets = discoverExternalAssets(CCConfig.INSTANCE.getDataPackRoot().toPath());
            for (Map.Entry<String, Path> entry : externalAssets.assets.entrySet()) {
                Path target = runtimePackRoot.toPath().resolve(entry.getKey());
                Files.createDirectories(target.getParent());
                Files.copy(entry.getValue(), target, StandardCopyOption.REPLACE_EXISTING);
                copiedAssetCount++;
            }
            copiedAdvancementCount = externalAssets.advancementCount;

            for (Map.Entry<ResourceLocation, String> entry : scriptedAdvancements.entrySet()) {
                ResourceLocation id = entry.getKey();
                Path target = runtimePackRoot.toPath()
                    .resolve("assets")
                    .resolve(id.getNamespace())
                    .resolve(ADVANCEMENT_ROOT)
                    .resolve(id.getPath() + ".json");
                Files.createDirectories(target.getParent());
                Files.write(target, entry.getValue().getBytes(StandardCharsets.UTF_8));
                scriptedCount++;
            }

            if (copiedAssetCount > 0 || scriptedCount > 0) {
                Files.write(
                    runtimePackRoot.toPath().resolve("pack.mcmeta"),
                    PACK_META.getBytes(StandardCharsets.UTF_8)
                );
            }
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to build Vivisection runtime advancement overlay pack", exception);
        }

        if (copiedAssetCount > 0 || scriptedCount > 0) {
            Vivisection.LOGGER.info(
                "Built Vivisection runtime advancement overlay pack: external_assets={}, external_advancements={}, scripted_advancements={}",
                Integer.valueOf(copiedAssetCount),
                Integer.valueOf(copiedAdvancementCount),
                Integer.valueOf(scriptedCount)
            );
        }
        return new BuildResult(runtimePackRoot, copiedAssetCount, copiedAdvancementCount, scriptedCount);
    }

    public static synchronized InstallResult installServerAdvancements(MinecraftServer server) {
        File runtimePackRoot = getRuntimePackRoot();
        File runtimeAssetsRoot = new File(runtimePackRoot, "assets");
        File worldRoot = new File(server.getDataDirectory(), server.getFolderName());
        File worldDataDir = new File(worldRoot, "data");
        File worldAdvancementDir = new File(worldDataDir, ADVANCEMENT_ROOT);
        File manifestFile = new File(worldDataDir, MANIFEST_FILE);
        List<String> previous = readManifest(manifestFile.toPath());
        for (String relativePath : previous) {
            deleteRecursively(worldAdvancementDir.toPath().resolve(relativePath));
        }

        List<String> written = new ArrayList<String>();
        int installedCount = 0;
        if (runtimeAssetsRoot.isDirectory()) {
            List<Path> advancementFiles = findAdvancementFiles(runtimeAssetsRoot.toPath());
            for (Path file : advancementFiles) {
                Path relative = runtimeAssetsRoot.toPath().relativize(file);
                if (relative.getNameCount() < 3 || !"advancements".equals(relative.getName(1).toString())) {
                    continue;
                }
                Path target = worldAdvancementDir.toPath()
                    .resolve(relative.getName(0).toString())
                    .resolve(relative.subpath(2, relative.getNameCount()).toString());
                try {
                    String json = readString(file);
                    validateAdvancementJson(relative.toString().replace('\\', '/'), json);
                    Files.createDirectories(target.getParent());
                    Files.write(target, json.getBytes(StandardCharsets.UTF_8));
                    written.add(worldAdvancementDir.toPath().relativize(target).toString().replace('\\', '/'));
                    installedCount++;
                } catch (IOException exception) {
                    throw new IllegalStateException("Failed to install runtime advancement overlay " + relative, exception);
                }
            }
        }

        writeManifest(manifestFile.toPath(), written);
        server.getAdvancementManager().reload();
        server.getPlayerList().getPlayers().forEach(player -> {
            player.getAdvancements().reload();
            player.getAdvancements().flushDirty(player);
        });
        Vivisection.LOGGER.info(
            "Installed {} runtime advancement overlay files into {}",
            Integer.valueOf(installedCount),
            worldAdvancementDir
        );
        return new InstallResult(installedCount, written.size());
    }

    public static File getRuntimePackRoot() {
        return new File(CCConfig.INSTANCE.getConfigDirectory(), GENERATED_PACK_DIR);
    }

    public static boolean hasRuntimeAssets() {
        File assetsRoot = new File(getRuntimePackRoot(), "assets");
        return assetsRoot.isDirectory();
    }

    private static ExternalAssets discoverExternalAssets(Path dataPackRoot) throws IOException {
        if (dataPackRoot == null || !Files.isDirectory(dataPackRoot)) {
            return ExternalAssets.empty();
        }

        List<Path> packDirectories;
        try (Stream<Path> stream = Files.list(dataPackRoot)) {
            packDirectories = stream
                .filter(Files::isDirectory)
                .sorted(Comparator.comparing(path -> path.getFileName().toString()))
                .collect(Collectors.toList());
        }

        Map<String, Path> assets = new LinkedHashMap<String, Path>();
        int advancementCount = 0;
        for (Path packDirectory : packDirectories) {
            Path assetsRoot = packDirectory.resolve("assets");
            if (!Files.isDirectory(assetsRoot)) {
                continue;
            }
            try (Stream<Path> stream = Files.walk(assetsRoot)) {
                List<Path> files = stream
                    .filter(Files::isRegularFile)
                    .sorted()
                    .collect(Collectors.toList());
                for (Path file : files) {
                    String relative = assetsRoot.relativize(file).toString().replace('\\', '/');
                    if (!isSupportedAsset(relative)) {
                        continue;
                    }
                    if (relative.contains("/advancements/") && relative.endsWith(".json")) {
                        advancementCount++;
                    }
                    assets.put("assets/" + relative, file);
                }
            }
        }
        return new ExternalAssets(assets, advancementCount);
    }

    private static boolean isSupportedAsset(String relative) {
        if (relative.endsWith(".lang") && relative.contains("/lang/")) {
            return true;
        }
        if (relative.endsWith(".json") && relative.contains("/advancements/")) {
            return true;
        }
        return relative.contains("/textures/gui/advancements/") && relative.endsWith(".png");
    }

    private static List<Path> findAdvancementFiles(Path assetsRoot) {
        if (!Files.isDirectory(assetsRoot)) {
            return Collections.emptyList();
        }
        try (Stream<Path> stream = Files.walk(assetsRoot)) {
            return stream
                .filter(Files::isRegularFile)
                .filter(path -> path.toString().endsWith(".json"))
                .filter(path -> path.toString().replace('\\', '/').contains("/advancements/"))
                .sorted()
                .collect(Collectors.toList());
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to scan runtime advancement overlay assets", exception);
        }
    }

    private static void validateAdvancementJson(String displayPath, String json) {
        try {
            JsonUtils.gsonDeserialize(AdvancementManager.GSON, json, Advancement.Builder.class);
        } catch (RuntimeException exception) {
            throw new IllegalStateException("Invalid runtime advancement overlay " + displayPath, exception);
        }
    }

    private static List<String> readManifest(Path manifestPath) {
        if (!Files.isRegularFile(manifestPath)) {
            return Collections.emptyList();
        }
        try {
            String json = readString(manifestPath);
            List<String> entries = GSON.fromJson(json, STRING_LIST);
            return entries == null ? Collections.emptyList() : entries;
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to read Vivisection advancement overlay manifest", exception);
        }
    }

    private static void writeManifest(Path manifestPath, List<String> entries) {
        try {
            Files.createDirectories(manifestPath.getParent());
            Files.write(manifestPath, GSON.toJson(entries).getBytes(StandardCharsets.UTF_8));
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to write Vivisection advancement overlay manifest", exception);
        }
    }

    private static String readString(Path path) throws IOException {
        return new String(Files.readAllBytes(path), StandardCharsets.UTF_8);
    }

    private static void deleteRecursively(Path path) {
        if (path == null || !Files.exists(path)) {
            return;
        }
        try (Stream<Path> stream = Files.walk(path)) {
            List<Path> paths = stream.sorted(Comparator.reverseOrder()).collect(Collectors.toList());
            for (Path candidate : paths) {
                Files.deleteIfExists(candidate);
            }
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to clear path " + path, exception);
        }
    }

    public static final class BuildResult {

        private final File runtimePackRoot;
        private final int externalAssetCount;
        private final int externalAdvancementCount;
        private final int scriptedAdvancementCount;

        private BuildResult(
            File runtimePackRoot,
            int externalAssetCount,
            int externalAdvancementCount,
            int scriptedAdvancementCount
        ) {
            this.runtimePackRoot = runtimePackRoot;
            this.externalAssetCount = externalAssetCount;
            this.externalAdvancementCount = externalAdvancementCount;
            this.scriptedAdvancementCount = scriptedAdvancementCount;
        }

        public File getRuntimePackRoot() {
            return runtimePackRoot;
        }

        public int getExternalAssetCount() {
            return externalAssetCount;
        }

        public int getExternalAdvancementCount() {
            return externalAdvancementCount;
        }

        public int getScriptedAdvancementCount() {
            return scriptedAdvancementCount;
        }
    }

    public static final class InstallResult {

        private final int installedAdvancementCount;
        private final int manifestCount;

        private InstallResult(int installedAdvancementCount, int manifestCount) {
            this.installedAdvancementCount = installedAdvancementCount;
            this.manifestCount = manifestCount;
        }

        public int getInstalledAdvancementCount() {
            return installedAdvancementCount;
        }

        public int getManifestCount() {
            return manifestCount;
        }
    }

    private static final class ExternalAssets {

        private final Map<String, Path> assets;
        private final int advancementCount;

        private ExternalAssets(Map<String, Path> assets, int advancementCount) {
            this.assets = assets;
            this.advancementCount = advancementCount;
        }

        private static ExternalAssets empty() {
            return new ExternalAssets(Collections.emptyMap(), 0);
        }
    }
}
