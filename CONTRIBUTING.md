# Contributing

Thanks for taking an interest in Vivisection.

This project is a Forge/Cleanroom Minecraft 1.12.2 port and extension of Chest Cavity, so contributions work best when they stay grounded in that reality: retained IDs where practical, startup-time data loading, server-authoritative behavior, and loader-safe optional integrations.

## Before You Start

- Read [`README.md`](README.md) for the project overview.
- Read [`DEVELOPMENT.md`](DEVELOPMENT.md) for build and runtime commands.
- Check [`PORT_SCOPE.md`](PORT_SCOPE.md) and [`PORT_STATUS.md`](PORT_STATUS.md) so new work matches the repo's actual direction and validation expectations.

## Good Contribution Targets

- bug fixes
- Forge/Cleanroom 1.12.2 hardening
- data/content additions that fit the existing architecture
- documentation and example improvements
- validation and test coverage

## Contribution Guidelines

- Extend existing systems instead of duplicating registries, loaders, or event hooks.
- Preserve retained registry IDs and save compatibility where practical.
- Keep GregTech and Groovy integration loader-gated.
- Prefer Forge events over invasive runtime patching when a stable hook already exists.
- Do not add claims to docs or examples that are not backed by the repository.

## Development Workflow

1. Build the project locally.
2. Run the narrowest relevant validation for your change.
3. Update docs and examples if the user-facing behavior changed.
4. Update [`PORT_STATUS.md`](PORT_STATUS.md) when runtime behavior, validation status, or known gaps change.
5. Open a focused pull request with a concise summary and validation notes.

## Pull Request Checklist

- [ ] The project still builds with `.\gradlew.bat build` or `./gradlew build`.
- [ ] Any changed commands, examples, or docs match the real repository layout.
- [ ] Optional integration boundaries still hold when GroovyScript or GregTech are absent.
- [ ] Gameplay-facing changes are reflected in [`PORT_STATUS.md`](PORT_STATUS.md) when appropriate.
- [ ] New assets, lang, and data files are wired completely and do not leave obvious missing-resource gaps.

## Feedback

If you are unsure whether a change fits the project, open an issue or draft PR with the concrete problem you want to solve. Small, reviewable changes are much easier to land than broad speculative rewrites.
