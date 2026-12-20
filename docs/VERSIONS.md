# IronAgeFurniture Versioning

IronAgeFurniture releases use `Major.Minor.Bug.Target`. The first three components describe the functional release, and the final numeric component identifies the Minecraft and loader target.

The target is calculated as `MmmppL`: Minecraft major without padding, two-digit minor, two-digit patch, and a one-digit loader code. Forge uses loader code `1`; NeoForge uses `2`.

For Minecraft 26.4 Forge, the target is `2604001`. This Phase 4 port is `0.4.0.2604001` and includes the fixes from the Forge 26.3 branch. Release tags use the complete version.

A first Phase 4 release on a new target starts at `0.4.0`, carrying the applicable fixes from its source branch. A player-visible feature or fix changes Major, Minor, or Bug independently of the target.

The complete version must agree with `minecraft_version`, `loader_name`, and `loader_code` in `gradle.properties`. CI build numbers are never appended.
