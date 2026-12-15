# Development plan

Keep one continuous Gradle project. Do not create phase-specific project copies or deliver intermediate JARs. Compile checks may be run when dependencies are available; deliver one final JAR only after the complete requested feature set is implemented and verified.

1. Foundation and local-only safety boundary.
2. Fake spawner simulation and GUI (current development milestone).
3. Spawner stacking, local mining simulation, mob profiles, prices, and presets.
4. Item disguises, fake worth, and local-only HUD.
5. Premium Christmas ClickGUI.
6. Requested visual modules.
7. Custom main menu, custom skies, and emote wheel.
8. Final audit, performance pass, documentation, and one final JAR.

The current spawner GUI is a simulator. It does not register a placeable block/item and does not modify world state. Implementing a genuinely placeable local block would require additional rendering/interaction work and must be reviewed to ensure it cannot trigger server-side actions.
