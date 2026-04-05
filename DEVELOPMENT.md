# Development

This repository is a Minecraft 1.12.2 Forge/Cleanroom project built with RetroFuturaGradle.

## Tooling

- Java 8 toolchain for compilation
- Gradle wrapper for all supported build and run tasks
- Forge/Cleanroom 1.12.2 dev runtime

The Gradle build is already configured to provision the Java toolchain automatically when your environment supports toolchain downloads.

## Common Commands

Windows PowerShell:

```powershell
.\gradlew.bat build
.\gradlew.bat runClient
.\gradlew.bat runServer
```

Linux/macOS:

```bash
./gradlew build
./gradlew runClient
./gradlew runServer
```

Useful additional commands:

- `clean build`: full rebuild
- `compileJava`: quick compile-only smoke test
- `runObfClient` / `runObfServer`: obfuscated runtime checks when needed

## Repository Layout

- [`src/main/java/com/wurtzitane/vivisection/`](src/main/java/com/wurtzitane/vivisection/)  
  Java source for gameplay systems, compat, networking, and client/server bootstrap.
- [`src/main/resources/assets/vivisection/`](src/main/resources/assets/vivisection/)  
  Lang, models, textures, advancements, and loot tables.
- [`src/main/resources/data/chestcavity/`](src/main/resources/data/chestcavity/)  
  Data-driven organs, cavity types, assignments, parasites, doctor trades, recipes, manifests, and other gameplay content.
- [`examples/`](examples/)  
  Example data packs and Groovy packs for local testing.

## Local Testing

Typical workflow:

1. Run `build`.
2. Launch `runClient` for UI/content checks or `runServer` for server-side smoke tests.
3. Copy an example pack into `run/config/vivisection/data_packs/` or `run/groovy/` if you need to test overlays or Groovy hooks.

Example packs:

- [`examples/data_packs/vanilla_assignment_examples`](examples/data_packs/vanilla_assignment_examples)
- [`examples/data_packs/parasite_decay_examples`](examples/data_packs/parasite_decay_examples)
- [`examples/groovy/vivisection_medical_storage`](examples/groovy/vivisection_medical_storage)
- [`examples/groovy/vivisection_corpses`](examples/groovy/vivisection_corpses)

## GregTech Workspace Override

GregTech support is optional and compile-time loader-gated. By default, the build looks for a local `gtpersistence` workspace first.

If your workspace lives somewhere else, point the build at it with either:

Windows PowerShell:

```powershell
$env:GTPERSISTENCE_WORKSPACE = 'C:\path\to\gtpersistence'
.\gradlew.bat build
```

Or a Gradle property:

```powershell
.\gradlew.bat build -PgtPersistenceWorkspace=C:\path\to\gtpersistence
```

If you use the same local Prism stack as this repo's current workflow, [`deployToGTPersistencePrismAndRun.ps1`](deployToGTPersistencePrismAndRun.ps1) is the grounded combined deploy helper.

## Validation Expectations

- Keep `build` green before finishing work.
- Run narrower checks during development when possible.
- Keep [`PORT_STATUS.md`](PORT_STATUS.md) honest when runtime behavior or validation coverage changes.
- When you touch user-facing docs or examples, verify commands, file paths, and links against the actual repo.
