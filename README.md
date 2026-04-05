# Vivisection

Vivisection is a production-oriented Minecraft 1.12.2 Forge/Cleanroom port and extension of Chest Cavity for packs that want invasive biology, organ-driven gameplay, and data-driven customization.

## Highlights

- Preserves the core Chest Cavity experience on Minecraft 1.12.2 while staying grounded in Forge-era constraints.
- Ships real surgery, organ scores, parasites, preservation, storage, doctor trades, and optional corpse/dissection systems.
- Uses startup-time JSON loading for organs, cavity types, assignments, parasites, doctor trades, recipes, and other gameplay data.
- Supports optional GroovyScript and GregTech integration without hard-requiring either one.
- Includes working example packs for data overlays and Groovy automation under [`examples/`](examples/).
- Tracks runtime validation and port status openly in the repository instead of hand-waving unfinished areas.

## Overview

Vivisection exists for modpack authors, Cleanroom/Forge developers, and Chest Cavity fans who want a serious 1.12.2 port rather than a thin compatibility shim. The project keeps retained content and mechanics where practical, then layers new 1.12-native systems on top: medical storage, staged preservation, richer parasites, cavity labeling and locking, advancements, optional corpse processing, and optional GregTech machinery.

The project is intentionally data-driven. Most gameplay-facing content lives under [`src/main/resources/data/chestcavity/`](src/main/resources/data/chestcavity/), and the repo also supports restart-oriented external overlays and Groovy hooks for pack-level customization.

## Status

Vivisection is actively developed and buildable, but it is still an in-progress port/extension rather than a polished public release line. Some newer systems are build-verified and dedicated-server-verified before they are fully client-smoke-tested. See [`PORT_STATUS.md`](PORT_STATUS.md) for the current runtime truth, and [`PORT_SCOPE.md`](PORT_SCOPE.md) for what this repo is intentionally trying to ship.

TODO: add public release/download instructions once release artifacts are published.

## Requirements

- Minecraft `1.12.2`
- A Forge/Cleanroom-compatible development environment
- Gradle with toolchain downloads enabled, or a locally available Java 8 toolchain

The project uses RetroFuturaGradle and is set up to provision the Java toolchain automatically when supported by your Gradle environment.

## Quick Start

### Build the project

Windows PowerShell:

```powershell
.\gradlew.bat build
```

Linux/macOS:

```bash
./gradlew build
```

### Launch the dev client

Windows PowerShell:

```powershell
.\gradlew.bat runClient
```

### Launch the dev server

Windows PowerShell:

```powershell
.\gradlew.bat runServer
```

## Minimal Examples

### Try an external data-pack overlay

This example adds stock 1.12.2 entity assignments without changing code.

```powershell
New-Item -ItemType Directory -Force -Path .\run\config\vivisection\data_packs | Out-Null
Copy-Item -Recurse .\examples\data_packs\vanilla_assignment_examples .\run\config\vivisection\data_packs\
.\gradlew.bat runClient
```

See [`examples/data_packs/vanilla_assignment_examples/README.md`](examples/data_packs/vanilla_assignment_examples/README.md) for what it changes.

### Try the Groovy medical-storage example

This example mutates storage rules and registers sample doctor/preservation content through the Groovy bridge.

```powershell
New-Item -ItemType Directory -Force -Path .\run\groovy | Out-Null
Copy-Item -Recurse .\examples\groovy\vivisection_medical_storage .\run\groovy\
.\gradlew.bat runClient
```

See [`examples/groovy/vivisection_medical_storage/README.md`](examples/groovy/vivisection_medical_storage/README.md) for details.

## Architecture At A Glance

- [`src/main/java/com/wurtzitane/vivisection/`](src/main/java/com/wurtzitane/vivisection/)  
  Core Forge/Cleanroom code: chest cavities, items, events, networking, storage, preservation, compat, and client hooks.
- [`src/main/resources/data/chestcavity/`](src/main/resources/data/chestcavity/)  
  Shipped gameplay data such as organs, cavity types, assignments, parasites, doctor trades, recipes, and manifests.
- [`examples/data_packs/`](examples/data_packs/)  
  Restart-oriented external overlay examples.
- [`examples/groovy/`](examples/groovy/)  
  GroovyScript examples for storage and corpse/dissection customization.
- Top-level port notes (`PORT_SCOPE.md`, `PORT_STATUS.md`, `PORT_PARITY.md`, `PORT_AUDIT.md`, `PORT_CUT_REPORT.md`)  
  Scope, audit, parity, cut-report, and runtime-status notes for the ongoing port.

## Docs

- [`PORT_SCOPE.md`](PORT_SCOPE.md): what the port is trying to ship
- [`PORT_STATUS.md`](PORT_STATUS.md): current validation status and manual-test gaps
- [`PORT_PARITY.md`](PORT_PARITY.md): retained vs. changed behavior notes
- [`PORT_AUDIT.md`](PORT_AUDIT.md): audit notes and implementation grounding
- [`PORT_CUT_REPORT.md`](PORT_CUT_REPORT.md): intentional cuts and modern-only exclusions
- [`DEVELOPMENT.md`](DEVELOPMENT.md): local development workflow, commands, and optional GT workspace notes
- [`CONTRIBUTING.md`](CONTRIBUTING.md): contribution expectations and PR checklist
- [`CHANGELOG.md`](CHANGELOG.md): current release notes staging

## Optional Integrations

- GroovyScript support is available through `mods.vivisection.*` hooks and example packs in [`examples/groovy/`](examples/groovy/).
- GregTech support is loader-gated and can compile against a local `gtpersistence` workspace or derived coordinates. See [`DEVELOPMENT.md`](DEVELOPMENT.md) for the workspace override path.

## Contributing and Feedback

Issues and pull requests are welcome. If you want to help, start with [`CONTRIBUTING.md`](CONTRIBUTING.md), run the build locally, and keep docs and validation notes aligned with code changes. For gameplay-affecting changes, this repo also expects [`PORT_STATUS.md`](PORT_STATUS.md) to stay current.

## License

This repository includes an Apache 2.0 license: [`LICENSE`](LICENSE).
