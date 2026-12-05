# Crit + GUI revision

## Changes in this revision

- Replaced the vanilla `ButtonWidget` settings screen with a custom-rendered dark panel, accent bar, hand-drawn toggle switches, value readouts, and scrollable rows.
- Restored the `Same Player` row in the custom screen.
- Removed the previous overly strict crit predicate (attack cooldown + fall-distance 0.5 + velocity + water/climbing/effect checks). The previous predicate was not supported by the original TriggerBot bytecode and could reject valid attacks.
- The sword and axe crit options now use the original class's observed fall-distance gate (`fallDistance > 0`) instead of imposing the generic extra restrictions. The separate `While Ascending` gate remains independent.

## Accuracy note

This is a source-level correction based on the supplied original class's control flow. It is not an in-game verified byte-for-byte behavioral clone. In particular, the obfuscated floating-point constants and native input helper still need runtime verification, and the original helper's exact crit timing may depend on other Osmium modules.
