# TBot — Fabric 1.21.11 port

Standalone Fabric client-side port of the TriggerBot module found in the supplied Osmium Client archive.

## Controls

- **G** — enable/disable TriggerBot
- **H** — open TriggerBot settings
- Settings persist to `.minecraft/config/tbot.json`

## Target version

- Minecraft 1.21.11
- Java 21
- Yarn `1.21.11+build.1`
- Fabric Loader `0.18.1`
- Fabric API `0.139.4+1.21.11`

## Build

With JDK 21 and Gradle available:

```bash
gradle build
```

The resulting mod JAR is written to `build/libs/`.

## Accuracy warning

This is a **standalone port, not a byte-for-byte source recovery**. The supplied archive contains obfuscated bytecode and Osmium-specific helper classes. The port preserves the confirmed attack flow and setting intent where possible, but Click Simulation and Stray Bypass are currently exposed without their original effects; Use Shield is an approximation. See `PORTING_NOTES.md` for the exact scope and limitations. I have not marked it build-verified: this environment has no Gradle installation and cannot reach dependency repositories.
