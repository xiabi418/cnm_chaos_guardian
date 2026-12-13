# CNM Chaos Guardian

A tiny add-on for **Draconic Evolution** that does exactly two things, in two separate builds:

| Minecraft | Loader | Jar |
|---|---|---|
| 1.20.1 | Forge 47.x | `cnm_chaos_guardian-1.20.1-1.0.0.jar` |
| 1.21.1 | NeoForge 21.1.x | `cnm_chaos_guardian-1.21.1-1.0.0.jar` |

Both jars live in [`release/`](release/).

## What it does

### 1. The Chaos Guardian becomes a harmless statue

The Chaos Guardian (`DraconicGuardianEntity`) can no longer move, fly, ram, bite, break
blocks, or run any of its attack phases - no fireballs, no laser, no shockwave, no charge.
It simply hovers where it is.

The guardian's whole brain lives in `aiStep()`, which ticks the current phase and then steers
toward `phase.getTargetLocation()`. Rather than cancelling `aiStep()` outright - that would also
freeze the wing animation and the part hitboxes you need to aim at - the mod pins the guardian
to `PhaseType.HOVER` every tick. `HoverPhase.serverTick()` only ever sets its target location to
the guardian's own position, so the steering maths resolves to zero delta and the statue stays put.

Wing ramming, head/neck biting and terrain destruction run outside the phase system, so those are
cancelled separately as a backstop.

The `DYING` phase is deliberately left alone: the guardian is still killable once its crystals
are gone.

### 2. Guardian crystals break from any damage

The crystals on the obsidian pillars (`GuardianCrystalEntity`) can now be destroyed by **any**
damage source - melee, arrows, explosions, magic, even a bare hand - instead of only while
destabilised.

In stock Draconic Evolution, `hurt()` only deals real damage while the crystal is destabilised.
With its shield up, `GuardianFightManager.getCrystalDamageModifier` returns `0` for ordinary
attacks and `hurt()` just plays the shield-charge animation and returns `false`, making the
crystal immune to everything except the chaotic-damage path.

This mod drops the crystal's shield to zero and clears its spawn-time invulnerability right
before the original `hurt()` body runs. The vanilla code then takes its own "shield already gone"
branch: it discards the crystal, spawns the explosion, and notifies the fight manager with
`destroyed = true`. All of Draconic Evolution's own death effects are preserved.

## Requirements

Install the matching Draconic Evolution build and its two hard dependencies, or the mod will
refuse to load:

| | 1.20.1 | 1.21.1 |
|---|---|---|
| Draconic Evolution | 3.1.2+ | 3.1.4+ |
| BrandonsCore | 3.2.1+ | 3.2.1+ |
| CodeChickenLib | 4.4.0 - 4.x | 4.6.1 - 4.x |

The mod is required on **both** client and server. On a dedicated server, install it server-side
and it will be sent to clients automatically.

## Building from source

The two versions are independent Gradle projects; build each one separately.

```bash
cd 1.20.1 && ./gradlew build     # needs JDK 17
cd 1.21.1 && ./gradlew build     # needs JDK 21
```

Output lands in `<version>/build/libs/`.

### Dependency jars

Draconic Evolution, BrandonsCore and CodeChickenLib are **not** redistributed in this repository.
Place the universal jars into `1.20.1/libs/` and `1.21.1/libs/` respectively before building;
the exact filenames are listed in each `build.gradle`.

## How it works

Both versions use Mixin, but they target differently-named methods because the two Draconic
Evolution releases are compiled against different mapping sets:

- **1.20.1** ships as a SRG-named universal jar, so the mixins inject against SRG names
  (`m_8107_`, `m_6469_`) with `remap = false`.
- **1.21.1** ships official-mapped, so the mixins use the source names (`aiStep`, `hurt`).

Mixins are declared in `META-INF/mods.toml` / `META-INF/neoforge.mods.toml` via `[[mixins]]`,
which works in both development and production environments.

## License

MIT.
