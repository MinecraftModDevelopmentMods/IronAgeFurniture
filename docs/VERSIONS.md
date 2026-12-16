# Versioning

Iron Age Furniture uses MMD's four-component version format:

```text
Major.Minor.Bug.Target
```

`Major.Minor.Bug` describes the mod's features, behaviour and compatibility.
`Target` identifies Minecraft and its loader, allowing the same functional
version to be built for different game versions.

The target has the form `MmmppL`: Minecraft major (`M`), two-digit minor (`mm`),
two-digit patch (`pp`) and loader code (`L`). Loader code `1` means Forge.
For Minecraft 1.10.2 on Forge, the result is `110021`.

## Build identity

The current development version is `0.5.0.110021`, declared in
[`gradle.properties`](../gradle.properties). Its Maven coordinate is
`zone.moddev.mc:iron-age-furniture:0.5.0.110021`.

The Java package is `zone.moddev.mc.ironagefurniture`. The persistent mod ID and
resource namespace remain `ironagefurniture`; changing the Maven group or Java
package does not rename blocks or saved-world data.

The build validates the target suffix and keeps the Java version constant,
processed `mcmod.info`, manifest, README and changelog consistent with the
configured version. See [save compatibility](SAVE_COMPATIBILITY.md) before
changing registry names or metadata.

## Release metadata

A development version is not a release announcement. `update.json` continues
to advertise `0.4.0.110021` until release metadata is deliberately updated for
a published build. Building a newer version locally does not promote it to
players or publish artifacts.
