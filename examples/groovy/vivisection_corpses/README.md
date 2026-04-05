Copy this folder into `run/groovy/` to test the Vivisection corpse/dissection Groovy bridge in a dev runtime.

What it does:

- enables corpse expansion and the Dissecting Table through config mutation
- generates a corpse definition for `minecraft:witch`
- replaces its default byproducts with a bottle-heavy autopsy profile
- adds a rare `minecraft:ghast_tear` recovery roll
- overrides the table and GregTech processor timing profile for that corpse

This example is restart-oriented on purpose. Treat Vivisection corpse definitions as startup-time configuration so recipe generation, GT integration, and corpse registry freezing all stay authoritative.
