# Port Cut Report

for the retained 1.12.2 data layer.

## Advancement Clarification

- Advancements are no longer a retired feature category in this port.
- Vivisection now ships a real 1.12 asset-backed advancement tree from `src/main/resources/assets/vivisection/advancements/**`.
- What remains intentionally cut is modern datapack-style live-reload advancement handling, not the concept of player progression itself.

## Kept counts

- organs: 142
- types: 31
- entity assignments: 28
- item tags: 26

## Dropped Files

- entity_assignment/animals/brutes.json
- entity_assignment/animals/dolphins.json
- entity_assignment/animals/fireproof_animals.json
- entity_assignment/animals/goat.json
- entity_assignment/animals/pufferfish.json
- entity_assignment/animals/small_aquatic_carnivores.json
- entity_assignment/animals/small_fish.json
- entity_assignment/animals/small_herbivores.json
- entity_assignment/animals/turtles.json
- entity_assignment/compatibility/adventurez/blazes.json
- entity_assignment/compatibility/adventurez/brutes.json
- entity_assignment/compatibility/adventurez/dragons.json
- entity_assignment/compatibility/adventurez/ender_whale.json
- entity_assignment/compatibility/adventurez/fireproof_animals.json
- entity_assignment/compatibility/adventurez/herbivores.json
- entity_assignment/compatibility/adventurez/humans.json
- entity_assignment/compatibility/adventurez/nulls.json
- entity_assignment/compatibility/adventurez/skeletons.json
- entity_assignment/compatibility/adventurez/wither_skeletons.json
- entity_assignment/compatibility/ageofexile/chickens.json
- entity_assignment/compatibility/ageofexile/magi.json
- entity_assignment/compatibility/ageofexile/skeletons.json
- entity_assignment/compatibility/ageofexile/slimes.json
- entity_assignment/compatibility/ageofexile/spiders.json
- entity_assignment/compatibility/ageofexile/zombies.json
- entity_assignment/compatibility/anthropophagy/pigluttons.json
- entity_assignment/compatibility/aqupd/carnivores.json
- entity_assignment/compatibility/aqupd/small_carnivores.json
- entity_assignment/compatibility/azurejarjar/jarjars.json
- entity_assignment/compatibility/besmirchment/cave_spiders.json
- entity_assignment/compatibility/besmirchment/werewolves.json
- entity_assignment/compatibility/betteranimalsplus/aquatic_mammals.json
- entity_assignment/compatibility/betteranimalsplus/carnivores.json
- entity_assignment/compatibility/betteranimalsplus/crabs.json
- entity_assignment/compatibility/betteranimalsplus/herbivores.json
- entity_assignment/compatibility/betteranimalsplus/insects.json
- entity_assignment/compatibility/betteranimalsplus/large_fish.json
- entity_assignment/compatibility/betteranimalsplus/omnivores.json
- entity_assignment/compatibility/betteranimalsplus/slimes.json
- entity_assignment/compatibility/betteranimalsplus/small_carnivores.json
- entity_assignment/compatibility/betteranimalsplus/small_fish.json
- entity_assignment/compatibility/betteranimalsplus/small_herbivores.json
- entity_assignment/compatibility/betteranimalsplus/small_omnivores.json
- entity_assignment/compatibility/betteranimalsplus/spiders.json
- entity_assignment/compatibility/bewitchment/carnivores.json
- entity_assignment/compatibility/bewitchment/ghosts.json
- entity_assignment/compatibility/bewitchment/humans.json
- entity_assignment/compatibility/bewitchment/small_carnivores.json
- entity_assignment/compatibility/bewitchment/small_omnivores.json
- entity_assignment/compatibility/bewitchment/werewolves.json
- entity_assignment/compatibility/biomemakeover/ghosts.json
- entity_assignment/compatibility/biomemakeover/humans.json
- entity_assignment/compatibility/biomemakeover/slimes.json
- entity_assignment/compatibility/biomemakeover/small_carnivores.json
- entity_assignment/compatibility/biomemakeover/small_fish.json
- entity_assignment/compatibility/biomemakeover/small_herbivores.json
- entity_assignment/compatibility/biomemakeover/small_omnivores.json
- entity_assignment/compatibility/biomemakeover/zombies.json
- entity_assignment/compatibility/capybara/herbivores.json
- entity_assignment/compatibility/creatures_of_the_snow/aquatic_mammals.json
- entity_assignment/compatibility/creatures_of_the_snow/omnivores.json
- entity_assignment/compatibility/creatures_of_the_snow/small_aquatic_carnivores.json
- entity_assignment/compatibility/creeperspores/creepers.json
- entity_assignment/compatibility/direbats/direbats.json
- entity_assignment/compatibility/earth/insects.json
- entity_assignment/compatibility/earth/small_omnivores.json
- entity_assignment/compatibility/earthtojavamobs/humans.json
- entity_assignment/compatibility/earthtojavamobs/iron_golems.json
- entity_assignment/compatibility/earthtojavamobs/large_fish.json
- entity_assignment/compatibility/earthtojavamobs/llamas.json
- entity_assignment/compatibility/earthtojavamobs/omnivores.json
- entity_assignment/compatibility/earthtojavamobs/rabbits.json
- entity_assignment/compatibility/earthtojavamobs/ruminants.json
- entity_assignment/compatibility/earthtojavamobs/skeletons.json
- entity_assignment/compatibility/earthtojavamobs/snow_golems.json
- entity_assignment/compatibility/earthtojavamobs/zombies.json
- entity_assignment/compatibility/friendsandfoes/copper_golems.json
- entity_assignment/compatibility/friendsandfoes/glare.json
- entity_assignment/compatibility/friendsandfoes/ruminants.json
- entity_assignment/compatibility/goblintraders/humans.json
- entity_assignment/compatibility/graveyard/humans.json
- entity_assignment/compatibility/graveyard/skeletons.json
- entity_assignment/compatibility/graveyard/zombies.json
- entity_assignment/compatibility/guardvillager/humans.json
- entity_assignment/compatibility/lovely_snails/small_omnivores.json
- entity_assignment/compatibility/ottercraft/carnivores.json
- entity_assignment/compatibility/platypus/omnivores.json
- entity_assignment/compatibility/ratsmischief/rats.json
- entity_assignment/compatibility/smallendermen/endermen.json
- entity_assignment/compatibility/snowmercy/snow_golems.json
- entity_assignment/compatibility/snowpig/omnivores.json
- entity_assignment/compatibility/twm/brutes.json
- entity_assignment/compatibility/twm/insects.json
- entity_assignment/compatibility/twm/small_carnivores.json
- entity_assignment/compatibility/vanilla_degus/small_herbivores.json
- entity_assignment/example.json
- entity_assignment/insects/bees.json
- organs/pseudoorgans/crying_obsidian.json
- organs/pseudoorgans/netherite_block.json
- types/animals/brutish.json
- types/animals/dolphin.json
- types/animals/fireproof.json
- types/animals/goat.json
- types/animals/pufferfish.json
- types/animals/small_aquatic_carnivore.json
- types/animals/small_fish.json
- types/animals/small_herbivore.json
- types/animals/turtle.json
- types/compatibility/adventurez/ender_whale.json
- types/compatibility/betteranimalsplus/crab.json
- types/compatibility/bewitchment/werewolf.json
- types/insects/bee.json

## Dropped Items

- organs/pseudoorgans/crying_obsidian.json -> itemID minecraft:crying_obsidian
- organs/pseudoorgans/netherite_block.json -> itemID minecraft:netherite_block
- tags/items/butchering_tool.json -> tag value chestcavity:netherite_cleaver
- tags/items/carnivore_food.json -> tag value minecraft:tropical_fish

## Dropped Entities

- entity_assignment/animals/brutes.json -> minecraft:hoglin
- entity_assignment/animals/brutes.json -> minecraft:piglin_brute
- entity_assignment/animals/brutes.json -> minecraft:ravager
- entity_assignment/animals/brutes.json -> minecraft:warden
- entity_assignment/animals/carnivores.json -> minecraft:panda
- entity_assignment/animals/dolphins.json -> minecraft:dolphin
- entity_assignment/animals/fireproof_animals.json -> minecraft:strider
- entity_assignment/animals/goat.json -> minecraft:goat
- entity_assignment/animals/large_fish.json -> minecraft:glow_squid
- entity_assignment/animals/llamas.json -> minecraft:trader_llama
- entity_assignment/animals/omnivores.json -> minecraft:piglin
- entity_assignment/animals/pufferfish.json -> minecraft:pufferfish
- entity_assignment/animals/ruminants.json -> minecraft:mooshroom
- entity_assignment/animals/small_aquatic_carnivores.json -> minecraft:axolotl
- entity_assignment/animals/small_aquatic_carnivores.json -> minecraft:frog
- entity_assignment/animals/small_aquatic_carnivores.json -> minecraft:tadpole
- entity_assignment/animals/small_carnivores.json -> minecraft:cat
- entity_assignment/animals/small_carnivores.json -> minecraft:fox
- entity_assignment/animals/small_fish.json -> minecraft:cod
- entity_assignment/animals/small_fish.json -> minecraft:salmon
- entity_assignment/animals/small_fish.json -> minecraft:tropical_fish
- entity_assignment/animals/small_omnivores.json -> minecraft:allay
- entity_assignment/animals/turtles.json -> minecraft:turtle
- entity_assignment/humanoids/humans.json -> minecraft:pillager
- entity_assignment/humanoids/humans.json -> minecraft:wandering_trader
- entity_assignment/insects/bees.json -> minecraft:bee
- entity_assignment/magical_beasts/slimes.json -> minecraft:magma_cube
- entity_assignment/undead/zombies.json -> minecraft:drowned
- entity_assignment/undead/zombies.json -> minecraft:phantom
- entity_assignment/undead/zombies.json -> minecraft:zoglin

## Dropped Tags

- tags/items/butchering_tool.json -> non-string value {'id': 'chestcavity:batet_cleaver', 'required': False}
- tags/items/butchering_tool.json -> non-string value {'id': 'chestcavity:luss_cleaver', 'required': False}
- tags/items/butchering_tool.json -> non-string value {'id': 'chestcavity:vuld_cleaver', 'required': False}

## Unresolved Kept References

- none
