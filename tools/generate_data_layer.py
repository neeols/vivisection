from __future__ import annotations

import json
import re
import shutil
from collections import defaultdict
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
REF_DATA = ROOT / "reference" / "chestcavity-fabric" / "src" / "main" / "resources" / "data" / "chestcavity"
OUT_DATA = ROOT / "src" / "main" / "resources" / "data" / "chestcavity"
OUT_REPORT = ROOT / "PORT_CUT_REPORT.md"
ITEMS_JAVA = ROOT / "src" / "main" / "java" / "com" / "wurtzitane" / "vivisection" / "common" / "init" / "CCItems.java"

ITEM_REGISTER_RE = re.compile(r'register\("([^"]+)",')

ITEM_ALIASES = {
    "minecraft:charcoal": {"item": "minecraft:coal", "meta": 1},
    "minecraft:cod": {"item": "minecraft:fish", "meta": 0},
    "minecraft:cooked_cod": {"item": "minecraft:cooked_fish", "meta": 0},
    "minecraft:cooked_salmon": {"item": "minecraft:cooked_fish", "meta": 1},
    "minecraft:magma_block": {"item": "minecraft:magma", "meta": 0},
    "minecraft:oak_log": {"item": "minecraft:log", "meta": 0},
    "minecraft:pork": {"item": "minecraft:porkchop", "meta": 0},
    "minecraft:pufferfish": {"item": "minecraft:fish", "meta": 3},
    "minecraft:salmon": {"item": "minecraft:fish", "meta": 1},
    "minecraft:snow_block": {"item": "minecraft:snow", "meta": 0},
}

SUPPORTED_DIRECT_ITEMS = {
    "minecraft:beef",
    "minecraft:blaze_rod",
    "minecraft:bone",
    "minecraft:bone_block",
    "minecraft:diamond_block",
    "minecraft:dirt",
    "minecraft:emerald_block",
    "minecraft:glowstone",
    "minecraft:glowstone_dust",
    "minecraft:gold_block",
    "minecraft:gunpowder",
    "minecraft:iron_bars",
    "minecraft:iron_block",
    "minecraft:iron_ingot",
    "minecraft:magma_block",
    "minecraft:mutton",
    "minecraft:nether_star",
    "minecraft:obsidian",
    "minecraft:rotten_flesh",
    "minecraft:slime_ball",
    "minecraft:snow_block",
    "minecraft:snowball",
    "minecraft:stick",
    "minecraft:tnt",
}

ENTITY_ALIASES = {
    "minecraft:evoker": "minecraft:evocation_illager",
    "minecraft:illusioner": "minecraft:illusion_illager",
    "minecraft:iron_golem": "minecraft:villager_golem",
    "minecraft:snow_golem": "minecraft:snowman",
    "minecraft:vindicator": "minecraft:vindication_illager",
    "minecraft:zombified_piglin": "minecraft:zombie_pigman",
}

SUPPORTED_DIRECT_ENTITIES = {
    "minecraft:bat",
    "minecraft:blaze",
    "minecraft:cave_spider",
    "minecraft:chicken",
    "minecraft:cow",
    "minecraft:creeper",
    "minecraft:donkey",
    "minecraft:elder_guardian",
    "minecraft:ender_dragon",
    "minecraft:enderman",
    "minecraft:endermite",
    "minecraft:ghast",
    "minecraft:guardian",
    "minecraft:horse",
    "minecraft:husk",
    "minecraft:llama",
    "minecraft:mule",
    "minecraft:ocelot",
    "minecraft:parrot",
    "minecraft:pig",
    "minecraft:player",
    "minecraft:polar_bear",
    "minecraft:rabbit",
    "minecraft:sheep",
    "minecraft:shulker",
    "minecraft:silverfish",
    "minecraft:skeleton",
    "minecraft:skeleton_horse",
    "minecraft:slime",
    "minecraft:spider",
    "minecraft:squid",
    "minecraft:stray",
    "minecraft:vex",
    "minecraft:villager",
    "minecraft:witch",
    "minecraft:wither",
    "minecraft:wither_skeleton",
    "minecraft:wolf",
    "minecraft:zombie",
    "minecraft:zombie_horse",
    "minecraft:zombie_villager",
}

ORE_DICT_ALIASES = {
    "minecraft:bones": ["bone"],
    "minecraft:leaves": ["treeLeaves"],
    "minecraft:logs": ["logWood"],
    "minecraft:planks": ["plankWood"],
    "minecraft:raw_meats": ["listAllfishraw", "listAllmeatraw"],
    "minecraft:stone_tool_materials": ["stone"],
}

ALWAYS_KEEP_TYPE_IDS = {
    "chestcavity:types/default.json",
    "chestcavity:types/example.json",
    "chestcavity:types/null.json",
}

REPORT_CATEGORY_ORDER = [
    "dropped_files",
    "dropped_items",
    "dropped_entities",
    "dropped_tags",
    "unresolved_kept_references",
]


def load_active_item_paths() -> set[str]:
    text = ITEMS_JAVA.read_text(encoding="utf-8")
    return {match for match in ITEM_REGISTER_RE.findall(text)}


def is_supported_item_id(item_id: str, active_items: set[str]) -> bool:
    if item_id.startswith("chestcavity:"):
        return item_id.split(":", 1)[1] in active_items
    return item_id in SUPPORTED_DIRECT_ITEMS or item_id in ITEM_ALIASES


def is_supported_entity_id(entity_id: str) -> bool:
    if not entity_id.startswith("minecraft:"):
        return False
    return entity_id in SUPPORTED_DIRECT_ENTITIES or entity_id in ENTITY_ALIASES


def as_posix(path: Path) -> str:
    return path.as_posix()


def retained_resource_id(kind: str, relative_path: Path) -> str:
    return "chestcavity:{}/{}".format(kind, as_posix(relative_path))


def retained_tag_id(relative_path: Path) -> str:
    return "chestcavity:{}".format(as_posix(relative_path.with_suffix("")))


def write_json(path: Path, data: object) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2, sort_keys=False) + "\n", encoding="utf-8")


def build_pruning() -> dict[str, set[str]]:
    return defaultdict(set, {key: set() for key in REPORT_CATEGORY_ORDER})


def copy_organs(active_items: set[str], pruning: dict[str, set[str]]) -> list[str]:
    kept_paths: list[str] = []
    organs_root = REF_DATA / "organs"
    for source in sorted(organs_root.rglob("*.json")):
        relative = source.relative_to(REF_DATA)
        organ = json.loads(source.read_text(encoding="utf-8"))
        item_id = organ.get("itemID", "")
        if not is_supported_item_id(item_id, active_items):
            pruning["dropped_files"].add(as_posix(relative))
            pruning["dropped_items"].add("{} -> itemID {}".format(as_posix(relative), item_id))
            continue
        destination = OUT_DATA / relative
        destination.parent.mkdir(parents=True, exist_ok=True)
        shutil.copy2(source, destination)
        kept_paths.append(as_posix(relative))
    return kept_paths


def normalize_tag_values(
    tag_entries: dict[str, dict[str, object]],
    pruning: dict[str, set[str]],
) -> dict[str, dict[str, object]]:
    changed = True
    dropped_tags: set[str] = set()
    while changed:
        changed = False
        active_ids = {tag_id for tag_id, entry in tag_entries.items() if entry["values"]}
        for tag_id, entry in list(tag_entries.items()):
            original_values = list(entry["values"])
            new_values: list[str] = []
            for value in original_values:
                if isinstance(value, str) and value.startswith("#"):
                    target = value[1:]
                    if target.startswith("chestcavity:"):
                        if target in active_ids:
                            new_values.append(value)
                        else:
                            pruning["dropped_tags"].add(
                                "{} -> missing internal tag {}".format(entry["path"], target)
                            )
                    elif target in ORE_DICT_ALIASES:
                        new_values.append(value)
                    else:
                        pruning["dropped_tags"].add(
                            "{} -> unsupported external tag {}".format(entry["path"], target)
                        )
                else:
                    new_values.append(value)
            if new_values != original_values:
                changed = True
                entry["values"] = new_values
            if not entry["values"]:
                changed = True
                if tag_id not in dropped_tags:
                    pruning["dropped_files"].add(entry["path"])
                    pruning["dropped_tags"].add("{} -> empty after pruning".format(entry["path"]))
                    dropped_tags.add(tag_id)
                del tag_entries[tag_id]
                break
    return tag_entries


def copy_tags(active_items: set[str], pruning: dict[str, set[str]]) -> tuple[list[str], set[str]]:
    tag_entries: dict[str, dict[str, object]] = {}
    tags_root = REF_DATA / "tags" / "items"
    for source in sorted(tags_root.rglob("*.json")):
        relative = source.relative_to(REF_DATA)
        resource_id = retained_tag_id(source.relative_to(tags_root))
        tag_json = json.loads(source.read_text(encoding="utf-8"))
        values: list[str] = []
        for raw_value in tag_json.get("values", []):
            if not isinstance(raw_value, str):
                pruning["dropped_tags"].add("{} -> non-string value {}".format(as_posix(relative), raw_value))
                continue
            if raw_value.startswith("#"):
                target = raw_value[1:]
                if target.startswith("chestcavity:") or target in ORE_DICT_ALIASES:
                    values.append(raw_value)
                else:
                    pruning["dropped_tags"].add(
                        "{} -> unsupported external tag {}".format(as_posix(relative), target)
                    )
                continue
            if is_supported_item_id(raw_value, active_items):
                values.append(raw_value)
            else:
                pruning["dropped_items"].add("{} -> tag value {}".format(as_posix(relative), raw_value))
        tag_entries[resource_id] = {
            "path": as_posix(relative),
            "replace": bool(tag_json.get("replace", False)),
            "values": values,
        }
    normalized = normalize_tag_values(tag_entries, pruning)
    kept_paths: list[str] = []
    for resource_id, entry in sorted(normalized.items()):
        relative = Path(entry["path"])
        write_json(
            OUT_DATA / relative,
            {
                "replace": entry["replace"],
                "values": entry["values"],
            },
        )
        kept_paths.append(entry["path"])
    return kept_paths, set(normalized.keys())


def copy_assignments(pruning: dict[str, set[str]]) -> tuple[list[str], set[str]]:
    kept_paths: list[str] = []
    kept_type_ids: set[str] = set()
    assignments_root = REF_DATA / "entity_assignment"
    for source in sorted(assignments_root.rglob("*.json")):
        relative = source.relative_to(REF_DATA)
        path_text = as_posix(relative)
        if "compatibility/" in path_text:
            pruning["dropped_files"].add(path_text)
            continue
        assignment = json.loads(source.read_text(encoding="utf-8"))
        kept_entities: list[str] = []
        for entity_id in assignment.get("entities", []):
            if is_supported_entity_id(entity_id):
                kept_entities.append(entity_id)
            else:
                pruning["dropped_entities"].add("{} -> {}".format(path_text, entity_id))
        if not kept_entities:
            pruning["dropped_files"].add(path_text)
            continue
        kept_type_ids.add(assignment["chestcavity"])
        assignment["entities"] = kept_entities
        write_json(OUT_DATA / relative, assignment)
        kept_paths.append(path_text)
    return kept_paths, kept_type_ids


def ingredient_supported(ingredient: dict[str, object], active_items: set[str], kept_tags: set[str]) -> bool:
    item_id = ingredient.get("item")
    if isinstance(item_id, str):
        return is_supported_item_id(item_id, active_items)
    tag_id = ingredient.get("tag")
    if isinstance(tag_id, str):
        if tag_id.startswith("chestcavity:"):
            return tag_id in kept_tags
        return tag_id in ORE_DICT_ALIASES
    return False


def copy_types(
    active_items: set[str],
    kept_tags: set[str],
    kept_type_ids: set[str],
    pruning: dict[str, set[str]],
) -> list[str]:
    kept_paths: list[str] = []
    types_root = REF_DATA / "types"
    retained_keep = set(kept_type_ids) | ALWAYS_KEEP_TYPE_IDS
    for source in sorted(types_root.rglob("*.json")):
        relative = source.relative_to(REF_DATA)
        path_text = as_posix(relative)
        if "compatibility/" in path_text:
            pruning["dropped_files"].add(path_text)
            continue
        retained_id = retained_resource_id("types", source.relative_to(types_root))
        if retained_id not in retained_keep:
            pruning["dropped_files"].add(path_text)
            continue
        data = json.loads(source.read_text(encoding="utf-8"))
        kept_default_chest_cavity = []
        for entry in data.get("defaultChestCavity", []):
            item_id = entry.get("item", "")
            if is_supported_item_id(item_id, active_items):
                kept_default_chest_cavity.append(entry)
            else:
                pruning["dropped_items"].add("{} -> defaultChestCavity {}".format(path_text, item_id))
        kept_exceptional_organs = []
        for entry in data.get("exceptionalOrgans", []):
            ingredient = entry.get("ingredient", {})
            if ingredient_supported(ingredient, active_items, kept_tags):
                kept_exceptional_organs.append(entry)
            else:
                pruning["dropped_tags"].add("{} -> exceptional ingredient {}".format(path_text, ingredient))
        data["defaultChestCavity"] = kept_default_chest_cavity
        if "exceptionalOrgans" in data:
            data["exceptionalOrgans"] = kept_exceptional_organs
        write_json(OUT_DATA / relative, data)
        kept_paths.append(path_text)
    return kept_paths


def validate_tag_value(
    source_path: str,
    raw_value: object,
    active_items: set[str],
    kept_tags: set[str],
    issues: set[str],
) -> None:
    if not isinstance(raw_value, str):
        issues.add("{} -> non-string tag value {}".format(source_path, raw_value))
        return
    if raw_value.startswith("#"):
        tag_id = raw_value[1:]
        if tag_id.startswith("chestcavity:"):
            if tag_id not in kept_tags:
                issues.add("{} -> missing internal tag {}".format(source_path, tag_id))
            return
        if tag_id not in ORE_DICT_ALIASES:
            issues.add("{} -> unsupported external tag {}".format(source_path, tag_id))
        return
    if not is_supported_item_id(raw_value, active_items):
        issues.add("{} -> unsupported tag value {}".format(source_path, raw_value))


def validate_kept_outputs(
    organ_paths: list[str],
    type_paths: list[str],
    assignment_paths: list[str],
    tag_paths: list[str],
    active_items: set[str],
    kept_tags: set[str],
) -> list[str]:
    issues: set[str] = set()
    kept_type_ids = {
        retained_resource_id("types", Path(path).relative_to("types"))
        for path in type_paths
    }

    for path_text in organ_paths:
        organ = json.loads((OUT_DATA / path_text).read_text(encoding="utf-8"))
        item_id = organ.get("itemID")
        if not isinstance(item_id, str) or not is_supported_item_id(item_id, active_items):
            issues.add("{} -> unresolved organ itemID {}".format(path_text, item_id))

    for path_text in tag_paths:
        tag_json = json.loads((OUT_DATA / path_text).read_text(encoding="utf-8"))
        for raw_value in tag_json.get("values", []):
            validate_tag_value(path_text, raw_value, active_items, kept_tags, issues)

    for path_text in assignment_paths:
        assignment = json.loads((OUT_DATA / path_text).read_text(encoding="utf-8"))
        chest_cavity_id = assignment.get("chestcavity")
        if chest_cavity_id not in kept_type_ids:
            issues.add("{} -> missing retained type {}".format(path_text, chest_cavity_id))
        for entity_id in assignment.get("entities", []):
            if not is_supported_entity_id(entity_id):
                issues.add("{} -> unresolved entity {}".format(path_text, entity_id))

    for path_text in type_paths:
        type_json = json.loads((OUT_DATA / path_text).read_text(encoding="utf-8"))
        for entry in type_json.get("defaultChestCavity", []):
            item_id = entry.get("item")
            if not isinstance(item_id, str) or not is_supported_item_id(item_id, active_items):
                issues.add("{} -> unresolved defaultChestCavity {}".format(path_text, item_id))
        for entry in type_json.get("exceptionalOrgans", []):
            ingredient = entry.get("ingredient")
            if not isinstance(ingredient, dict) or not ingredient_supported(ingredient, active_items, kept_tags):
                issues.add("{} -> unresolved exceptional ingredient {}".format(path_text, ingredient))

    return sorted(issues)


def render_report(manifest: dict[str, object]) -> str:
    pruning = manifest["pruning"]
    kept_counts = pruning["keptCounts"]
    categories = pruning["categories"]
    lines = [
        "# Port Cut Report",
        "",
        "Generated on 2026-03-31 for the retained 1.12.2 data layer.",
        "",
        "## Kept counts",
        "",
        "- organs: {}".format(kept_counts["organs"]),
        "- types: {}".format(kept_counts["types"]),
        "- entity assignments: {}".format(kept_counts["entityAssignments"]),
        "- item tags: {}".format(kept_counts["itemTags"]),
        "",
    ]
    for category in REPORT_CATEGORY_ORDER:
        entries = categories.get(category, [])
        lines.append("## {}".format(category.replace("_", " ").title()))
        lines.append("")
        if entries:
            for entry in entries:
                lines.append("- {}".format(entry))
        else:
            lines.append("- none")
        lines.append("")
    return "\n".join(lines)


def main() -> None:
    active_items = load_active_item_paths()
    if OUT_DATA.exists():
        shutil.rmtree(OUT_DATA)
    pruning = build_pruning()

    tag_paths, kept_tags = copy_tags(active_items, pruning)
    organ_paths = copy_organs(active_items, pruning)
    assignment_paths, kept_type_ids = copy_assignments(pruning)
    type_paths = copy_types(active_items, kept_tags, kept_type_ids, pruning)
    validation_issues = validate_kept_outputs(
        organ_paths,
        type_paths,
        assignment_paths,
        tag_paths,
        active_items,
        kept_tags,
    )
    pruning["unresolved_kept_references"].update(validation_issues)

    categories = {
        key: sorted(pruning.get(key, set()))
        for key in REPORT_CATEGORY_ORDER
    }
    manifest = {
        "organs": sorted("data/chestcavity/{}".format(path) for path in organ_paths),
        "types": sorted("data/chestcavity/{}".format(path) for path in type_paths),
        "entityAssignments": sorted("data/chestcavity/{}".format(path) for path in assignment_paths),
        "itemTags": sorted("data/chestcavity/{}".format(path) for path in tag_paths),
        "itemAliases": ITEM_ALIASES,
        "entityAliases": ENTITY_ALIASES,
        "oreDictionaryAliases": ORE_DICT_ALIASES,
        "pruning": {
            "keptCounts": {
                "organs": len(organ_paths),
                "types": len(type_paths),
                "entityAssignments": len(assignment_paths),
                "itemTags": len(tag_paths),
            },
            "categories": categories,
            "entries": sorted({entry for values in categories.values() for entry in values}),
        },
    }
    write_json(OUT_DATA / "port_manifest.json", manifest)
    OUT_REPORT.write_text(render_report(manifest), encoding="utf-8")
    if validation_issues:
        raise RuntimeError(
            "Generated retained data still contains unresolved kept references:\n{}".format(
                "\n".join(validation_issues)
            )
        )


if __name__ == "__main__":
    main()
