from __future__ import annotations

import json
import re
import shutil
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
REF_JAVA = ROOT / "reference" / "chestcavity-fabric" / "src" / "main" / "java" / "net" / "tigereye" / "chestcavity"
REF_ASSETS = ROOT / "reference" / "chestcavity-fabric" / "src" / "main" / "resources" / "assets" / "chestcavity"
OUT_JAVA = ROOT / "src" / "main" / "java" / "com" / "wurtzitane" / "vivisection" / "common" / "init"
OUT_ASSETS = ROOT / "src" / "main" / "resources" / "assets" / "vivisection"
MODID = "vivisection"

DROPPED_ITEMS = {"netherite_cleaver"}

GROUP_MAP = {
    "ChestCavity.ORGAN_ITEM_GROUP": "CCCreativeTabs.ORGANS",
    "ItemGroup.TOOLS": "CreativeTabs.TOOLS",
    "ItemGroup.COMBAT": "CreativeTabs.COMBAT",
    "ItemGroup.FOOD": "CreativeTabs.FOOD",
    "ItemGroup.MATERIALS": "CreativeTabs.MATERIALS",
    "ItemGroup.MISC": "CreativeTabs.MISC",
}

DECL_RE = re.compile(r"public static final ([^ ]+) ([A-Z0-9_]+) = (.+?);")
REGISTER_RE = re.compile(r'registerItem\("([^"]+)",\s*([A-Z0-9_]+)\);')
FOOD_RE = re.compile(r"public static final FoodComponent ([A-Z0-9_]+) = new FoodComponent\.Builder\(\)(.+?)\.build\(\);", re.S)
ORGAN_SCORE_RE = re.compile(r'public static final Identifier ([A-Z0-9_]+) = new Identifier\(ChestCavity\.MODID,\s*"([^"]+)"\);')
STATUS_EFFECT_RE = re.compile(r'Registry\.register\(Registry\.STATUS_EFFECT,\s*new Identifier\(ChestCavity\.MODID,\s*"([^"]+)"\)')


def java_float(value: str) -> str:
    value = value.strip().replace("f", "F")
    if value.startswith("."):
        value = "0" + value
    if value.startswith("-."):
        value = "-0" + value[1:]
    if value.endswith("F"):
        core = value[:-1]
        if "." not in core and "e" not in core.lower():
            core += ".0"
        return core + "F"
    return value


def normalize_expr(value: str) -> str:
    return re.sub(r"\s*\*\s*", " * ", value.strip())


def parse_group(expr: str) -> str:
    match = re.search(r"\.group\(([^)]+)\)", expr)
    if not match:
        return "null"
    return GROUP_MAP[match.group(1)]


def parse_max_count(expr: str) -> str:
    match = re.search(r"\.maxCount\((\d+)\)", expr)
    return match.group(1) if match else "64"


def parse_food_ref(expr: str) -> str | None:
    custom = re.search(r"\.food\(CCFoodComponents\.([A-Z0-9_]+)\)", expr)
    if custom:
        return custom.group(1)
    if "FoodComponents.ROTTEN_FLESH" in expr:
        return "VANILLA_ROTTEN_FLESH"
    return None


def parse_items() -> list[dict[str, str]]:
    text = (REF_JAVA / "registration" / "CCItems.java").read_text(encoding="utf-8")
    decls = {field: (type_name, expr) for type_name, field, expr in DECL_RE.findall(text)}
    items: list[dict[str, str]] = []
    for registry_name, field in REGISTER_RE.findall(text):
        if registry_name in DROPPED_ITEMS:
            continue
        type_name, expr = decls[field]
        spec = {
            "field": field,
            "registry_name": registry_name,
            "decl_type": "Item",
            "initializer": "",
        }
        if expr.startswith("new SwordItem("):
            material = re.search(r"ToolMaterials\.([A-Z_]+)", expr).group(1)
            spec["decl_type"] = "ItemSword"
            spec["initializer"] = f'register("{registry_name}", new CCCleaverItem(Item.ToolMaterial.{material}))'
        elif expr.startswith("new ChestOpener()"):
            spec["decl_type"] = "ChestOpenerItem"
            spec["initializer"] = f'register("{registry_name}", new ChestOpenerItem())'
        elif expr.startswith("new CreeperAppendix()"):
            spec["decl_type"] = "CreeperAppendixItem"
            spec["initializer"] = f'register("{registry_name}", new CreeperAppendixItem())'
        elif expr.startswith("new VenomGland()"):
            spec["decl_type"] = "VenomGlandItem"
            spec["initializer"] = f'register("{registry_name}", new VenomGlandItem())'
        elif expr.startswith("new Item("):
            max_count = parse_max_count(expr)
            creative_tab = parse_group(expr)
            food_ref = parse_food_ref(expr)
            if food_ref is None:
                spec["initializer"] = f'register("{registry_name}", item({max_count}, {creative_tab}))'
            else:
                spec["initializer"] = (
                    f'register("{registry_name}", foodItem(CCFoodComponents.{food_ref}, {max_count}, {creative_tab}))'
                )
        else:
            raise ValueError(f"Unsupported item expression for {field}: {expr}")
        items.append(spec)
    return items


def parse_foods() -> list[dict[str, object]]:
    text = (REF_JAVA / "registration" / "CCFoodComponents.java").read_text(encoding="utf-8")
    foods: list[dict[str, object]] = [{
        "name": "VANILLA_ROTTEN_FLESH",
        "hunger": "4",
        "saturation": "0.1F",
        "flags": [],
        "effects": [("minecraft:hunger", "600", "0", "0.8F")],
    }]
    for name, body in FOOD_RE.findall(text):
        hunger = re.search(r"\.hunger\(([^)]+)\)", body).group(1).strip()
        saturation = java_float(re.search(r"\.saturationModifier\(([^)]+)\)", body).group(1))
        flags: list[str] = []
        if ".meat()" in body:
            flags.append("meat")
        if ".snack()" in body:
            flags.append("snack")
        if ".alwaysEdible()" in body:
            flags.append("alwaysEdible")

        effects = []
        for effect_name, duration, amplifier, chance in re.findall(
            r"\.statusEffect\(new StatusEffectInstance\(StatusEffects\.([A-Z_]+),\s*([^,\)]+)(?:,\s*([^\)]+))?\),\s*([^\)]+)\)",
            body,
        ):
            potion_id = f'minecraft:{effect_name.lower()}'
            duration_expr = normalize_expr(duration)
            amplifier_expr = normalize_expr(amplifier or "0")
            chance_expr = chance.strip()
            if chance_expr == "ChestCavity.config.RISK_OF_PRIONS":
                chance_render = "() -> CCConfig.INSTANCE.RISK_OF_PRIONS"
            else:
                chance_render = java_float(chance_expr)
            effects.append((potion_id, duration_expr, amplifier_expr, chance_render))

        foods.append({
            "name": name,
            "hunger": hunger,
            "saturation": saturation,
            "flags": flags,
            "effects": effects,
        })
    return foods


def generate_ccfoodcomponents(foods: list[dict[str, object]]) -> str:
    lines = [
        "package com.wurtzitane.vivisection.common.init;",
        "",
        "import com.wurtzitane.vivisection.common.config.CCConfig;",
        "import com.wurtzitane.vivisection.common.item.CCFoodDefinition;",
        "",
        "public final class CCFoodComponents {",
        "",
    ]
    for food in foods:
        lines.append(f'    public static final CCFoodDefinition {food["name"]} = CCFoodDefinition.builder()')
        lines.append(f'        .hunger({food["hunger"]})')
        lines.append(f'        .saturation({food["saturation"]})')
        for flag in food["flags"]:
            lines.append(f"        .{flag}()")
        for potion_id, duration, amplifier, chance in food["effects"]:
            lines.append(f'        .effect("{potion_id}", {duration}, {amplifier}, {chance})')
        lines.append("        .build();")
        lines.append("")
    lines.extend([
        "    private CCFoodComponents() {",
        "    }",
        "}",
        "",
    ])
    return "\n".join(lines)


def generate_ccitems(items: list[dict[str, str]]) -> str:
    lines = [
        "package com.wurtzitane.vivisection.common.init;",
        "",
        "import com.wurtzitane.vivisection.Tags;",
        "import com.wurtzitane.vivisection.common.item.CCBaseItem;",
        "import com.wurtzitane.vivisection.common.item.CCCleaverItem;",
        "import com.wurtzitane.vivisection.common.item.CCFoodDefinition;",
        "import com.wurtzitane.vivisection.common.item.CCFoodItem;",
        "import com.wurtzitane.vivisection.common.item.ChestOpenerItem;",
        "import com.wurtzitane.vivisection.common.item.CreeperAppendixItem;",
        "import com.wurtzitane.vivisection.common.item.VenomGlandItem;",
        "import net.minecraft.client.renderer.block.model.ModelResourceLocation;",
        "import net.minecraft.creativetab.CreativeTabs;",
        "import net.minecraft.item.Item;",
        "import net.minecraft.item.ItemSword;",
        "import net.minecraftforge.client.model.ModelLoader;",
        "",
        "import java.util.ArrayList;",
        "import java.util.Collections;",
        "import java.util.List;",
        "",
        "public final class CCItems {",
        "",
        "    private static final List<Item> ALL_ITEMS = new ArrayList<Item>();",
        "",
    ]
    for item in items:
        lines.append(f'    public static final {item["decl_type"]} {item["field"]} = {item["initializer"]};')
    lines.extend([
        "",
        "    private CCItems() {",
        "    }",
        "",
        "    public static List<Item> getAllItems() {",
        "        return Collections.unmodifiableList(ALL_ITEMS);",
        "    }",
        "",
        "    public static void registerModels() {",
        "        for (Item item : ALL_ITEMS) {",
        "            ModelLoader.setCustomModelResourceLocation(item, 0, new ModelResourceLocation(item.getRegistryName(), \"inventory\"));",
        "        }",
        "    }",
        "",
        "    private static Item item(int maxStackSize, CreativeTabs creativeTab) {",
        "        return configure(new CCBaseItem(maxStackSize), creativeTab);",
        "    }",
        "",
        "    private static Item foodItem(CCFoodDefinition foodDefinition, int maxStackSize, CreativeTabs creativeTab) {",
        "        return configure(new CCFoodItem(foodDefinition, maxStackSize), creativeTab);",
        "    }",
        "",
        "    private static <T extends Item> T configure(T item, CreativeTabs creativeTab) {",
        "        if (creativeTab != null) {",
        "            item.setCreativeTab(creativeTab);",
        "        }",
        "        return item;",
        "    }",
        "",
        "    private static <T extends Item> T register(String name, T item) {",
        "        item.setRegistryName(Tags.MOD_ID, name);",
        "        item.setTranslationKey(Tags.MOD_ID + \".\" + name);",
        "        ALL_ITEMS.add(item);",
        "        return item;",
        "    }",
        "}",
        "",
    ])
    return "\n".join(lines)


def generate_ccorganscores() -> str:
    text = (REF_JAVA / "registration" / "CCOrganScores.java").read_text(encoding="utf-8")
    lines = [
        "package com.wurtzitane.vivisection.common.init;",
        "",
        "import net.minecraft.util.ResourceLocation;",
        "",
        "public final class CCOrganScores {",
        "",
    ]
    for constant, path in ORGAN_SCORE_RE.findall(text):
        lines.append(f'    public static final ResourceLocation {constant} = id("{path}");')
    lines.extend([
        "",
        "    private CCOrganScores() {",
        "    }",
        "",
        "    private static ResourceLocation id(String path) {",
        f'        return new ResourceLocation("{MODID}", path);',
        "    }",
        "}",
        "",
    ])
    return "\n".join(lines)


def generate_lang(items: list[dict[str, str]]) -> str:
    lang_data = json.loads((REF_ASSETS / "lang" / "en_us.json").read_text(encoding="utf-8"))
    retained_item_names = {item["registry_name"] for item in items}
    retained_effects = set(STATUS_EFFECT_RE.findall((REF_JAVA / "registration" / "CCStatusEffects.java").read_text(encoding="utf-8")))
    retained_enchantments = {"o_negative", "surgical", "malpractice", "tomophobia"}

    converted = {"itemGroup." + MODID + ".organs": "Vivisection Organs"}
    for key, value in lang_data.items():
        if key.startswith("death.attack."):
            converted[key] = value
        elif key.startswith("effect.chestcavity."):
            effect_name = key.split(".")[-1]
            if effect_name in retained_effects:
                converted[f"effect.{MODID}.{effect_name}"] = value
        elif key.startswith("enchantment.chestcavity."):
            enchant_name = key.split(".")[2]
            if enchant_name in retained_enchantments:
                suffix = ".desc" if key.endswith(".desc") else ""
                converted[f"enchantment.{MODID}.{enchant_name}{suffix}"] = value
        elif key.startswith("item.chestcavity."):
            item_name = key.split(".")[-1]
            if item_name in retained_item_names:
                converted[f"item.{MODID}.{item_name}.name"] = value

    lines = [f"{key}={converted[key]}" for key in sorted(converted)]
    lines.append("")
    return "\n".join(lines)


def copy_icon() -> None:
    (OUT_ASSETS).mkdir(parents=True, exist_ok=True)
    shutil.copy2(REF_ASSETS / "icon.png", OUT_ASSETS / "icon.png")


def clear_generated_assets() -> None:
    for relative in ["models/item", "textures/item", "textures/mob_effect", "lang"]:
        target = OUT_ASSETS / relative
        if target.exists():
            shutil.rmtree(target)


def copy_models_and_textures(items: list[dict[str, str]]) -> None:
    model_dir = OUT_ASSETS / "models" / "item"
    texture_root = OUT_ASSETS / "textures"
    texture_ids: set[str] = set()
    model_dir.mkdir(parents=True, exist_ok=True)

    for item in items:
        src_model = REF_ASSETS / "models" / "item" / f'{item["registry_name"]}.json'
        if not src_model.exists():
            continue
        model_json = json.loads(src_model.read_text(encoding="utf-8"))
        textures = model_json.get("textures", {})
        for texture_path in textures.values():
            if texture_path.startswith("chestcavity:"):
                texture_ids.add(texture_path.split(":", 1)[1])
        rewritten = src_model.read_text(encoding="utf-8").replace("chestcavity:", f"{MODID}:")
        (model_dir / src_model.name).write_text(rewritten, encoding="utf-8")

    for texture_id in sorted(texture_ids):
        src_texture = REF_ASSETS / "textures" / f"{texture_id}.png"
        if not src_texture.exists():
            raise FileNotFoundError(src_texture)
        dest_texture = texture_root / f"{texture_id}.png"
        dest_texture.parent.mkdir(parents=True, exist_ok=True)
        shutil.copy2(src_texture, dest_texture)

    mob_effect_dir = OUT_ASSETS / "textures" / "mob_effect"
    mob_effect_dir.mkdir(parents=True, exist_ok=True)
    for effect_name in STATUS_EFFECT_RE.findall((REF_JAVA / "registration" / "CCStatusEffects.java").read_text(encoding="utf-8")):
        src = REF_ASSETS / "textures" / "mob_effect" / f"{effect_name}.png"
        if src.exists():
            shutil.copy2(src, mob_effect_dir / src.name)


def main() -> None:
    items = parse_items()
    foods = parse_foods()
    OUT_JAVA.mkdir(parents=True, exist_ok=True)
    clear_generated_assets()
    copy_icon()
    copy_models_and_textures(items)

    (OUT_JAVA / "CCFoodComponents.java").write_text(generate_ccfoodcomponents(foods), encoding="utf-8")
    (OUT_JAVA / "CCItems.java").write_text(generate_ccitems(items), encoding="utf-8")
    (OUT_JAVA / "CCOrganScores.java").write_text(generate_ccorganscores(), encoding="utf-8")

    lang_dir = OUT_ASSETS / "lang"
    lang_dir.mkdir(parents=True, exist_ok=True)
    (lang_dir / "en_us.lang").write_text(generate_lang(items), encoding="utf-8")


if __name__ == "__main__":
    main()
