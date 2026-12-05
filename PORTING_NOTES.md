# 1.21.11 port — accuracy and remaining gaps

## What is directly established from the supplied Osmium archive

The source archive contains `dev/wisp/osmiumclient/cT.class` (`Compiled from: TriggerBot.java`). Its decoded UI strings and the screenshot establish the 17 setting labels and descriptions. The original `dQ.Pw(Entity, boolean)` helper performs `interactionManager.attackEntity(localPlayer, target)` and calls `swingHand(MAIN_HAND)` only when the boolean is true. The original timer helper is based on `System.nanoTime()` and compares elapsed milliseconds against the supplied delay. The original mouse helper `dF.MN(int)` delegates to `MM(button, 29)`; `MM` runs a press/sleep/release sequence asynchronously.

The original `Same Player` description is “Hits the player that was recently attacked, good for FFA”. This port records attacked player UUIDs with a client interaction-manager mixin and restricts targets to that UUID.

## Implemented in this standalone port

- Fabric client entrypoint for Minecraft 1.21.11 / Java 21.
- G toggles the module; H opens the in-game settings screen.
- Persistent JSON config.
- Work In Screen, While Use, On Left Click, All Items, sword/axe delay ranges, Check Shield, Only Crit Sword, Only Crit Axe, Swing Hand, While Ascending, All Entities, Same Player.
- Separate Shield Time control and offhand shield detection/use attempt.
- Crosshair entity targeting and vanilla interaction-manager attacks.

## Known non-equivalences — not claimed as exact

- **Click Simulation** is exposed in config/UI but the native MouseHandler press/release bridge from Osmium's mixin is not implemented in this standalone port. The original uses a background executor and a 29 ms press interval; this project does not pretend a normal attack-key toggle is equivalent.
- **Stray Bypass** is exposed in config/UI but the original helper's target/entity condition has not been safely translated into a named 1.21.11 class. It currently has no effect.
- **Use Shield** uses the vanilla use-key state as a best-effort attempt; the original uses the asynchronous native mouse helper and may differ in timing/input behavior.
- Exact defaults for every toggle are not recoverable from the supplied JAR alone. The supplied screenshot provides visible slider values (Sword 540–550 ms, Axe 780–800 ms, Shield 350 ms) but not all persisted toggle states. Defaults in `TBotConfig` are provisional.
- Exact GUI layout and module keybind from Osmium are not reconstructed. This standalone port uses G/H as practical keybinds.
- The original `All Entities` target eligibility and all weapon/tool-class edge cases require additional helper mapping; this port currently restricts it to living entities.

## Build environment limitation

The project is configured for Minecraft `1.21.11`, Yarn `1.21.11+build.1`, Fabric Loader `0.18.1`, Fabric API `0.139.4+1.21.11`, Loom `1.14-SNAPSHOT`, and Java 21. This workspace does not have Gradle installed and outbound network/DNS is unavailable, so I could not resolve Loom/Minecraft dependencies or run `gradle build` here. **No compiled JAR is included or claimed.** The source should be treated as a build candidate pending a real Gradle compile and in-game test.
