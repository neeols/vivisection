Copy this folder into `run/groovy/` to test the Vivisection GroovyScript bridge in a dev runtime.

What it does:

- turns on Groovy bridge debug logging
- disables doctor treasure-book offers
- adds `minecraft:golden_apple` to fridge and freezer acceptance
- adds a sample doctor sell trade for golden apples
- registers a sample preservation profile
- registers a no-op preservation callback so pack authors can see the callback shape

This example is restart-oriented on purpose. Treat Vivisection Groovy changes as startup-time configuration unless you are deliberately experimenting in a dev environment.
