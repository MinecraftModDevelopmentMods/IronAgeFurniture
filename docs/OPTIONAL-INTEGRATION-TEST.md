# Optional integration status

Iron Age Furniture 0.4.0.2604001 targets Minecraft 26.4 and Forge 67.0.8.

Biomes O' Plenty furniture belongs to the separate Forge 26.4 add-on. The combined profile uses add-on 0.4.0.2604001, BOP 26.3.0.0.31, GlitchCore 26.3.0.0.6 and TerraBlender 26.3.0.0.10. All three upstream jars target Forge 26.4 despite retaining 26.3-based version numbers.

Use `runClientWithBop` or its generated Java launch for combined testing in `run-bop`. `runClientBase` is the core-only profile in `run`. Back up existing worlds and check an upgrade on a complete copy.

Existing optional-provider migration and saved identities remain in the core. They do not establish live compatibility with an untested 26.4 provider or add-on.
