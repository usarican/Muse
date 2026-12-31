# 0011 · Compose tests for states, Maestro for shared flows

Accepted · 31 Dec 2026

## Context
Muse has two native UIs, so each way through the app would be tested twice: once with Compose UI test, once with XCUITest. T20 did that. Maestro drives any app from outside, with one YAML file for both platforms. T32 tried it with one flow: Discover → Detail → favorite → Favorites.

## Decision
- Every state of a screen is a Compose UI test on Robolectric. On iOS the wrappers are tested with Swift Testing.
- A way through the app that is the same on both platforms is a Maestro flow in `.maestro/`. New XCUITests are only written for what Maestro cannot do.
- The two XCUITests of T20 and `MuseAppTest` stay.
- Flows run by hand, with `tools/flow.sh`. They are not in CI.

## Why
- The same file ran on both platforms with no condition for either. It passed 5 of 5 times on each, in 28 to 37 seconds.
- A flow can save pictures of the real app. T30 and T23 need them.
- Compose tests are much faster, need no emulator, and can show states that are hard to reach from outside, such as a failed Guide.
- XCUITest is part of Xcode and already runs in CI. Two tests are too few to be worth removing.
- In CI, flows need an emulator, and a Mac. The Mac runners already have long queues.

## Consequences
- One more tool to install: Maestro, tried with 2.14.0. It needs Java 17.
- Flows find things by their text, so both apps have to use the same words. Where they differ, the flow needs a condition.
- A flow starts with `clearState`, which deletes the data of Muse on that device.
- Maestro runs on simulators, not on a real iPhone.
- Debug builds of both apps take the launch argument `fakeMuseum`. Without it, a flow depends on the network and on what the museum shows that day.
- Nothing runs the flows automatically, so a flow can break without anyone noticing.
