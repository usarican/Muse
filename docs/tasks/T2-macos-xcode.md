# T2 · macOS 26.6 and Xcode 27 ⏸
Waits for a better connection. Until then no iOS UI work: macOS 15.3 stops at Xcode 16.4, which has no Liquid Glass.

Done when:
- [ ] Xcode 27 opens `iosApp` and runs it in the simulator
- [ ] Apple Intelligence is on, so the simulator can use the real model
- [ ] `./gradlew :sharedLogic:iosSimulatorArm64Test` passes
