# Port notes: 1.21.11 branch -> Minecraft 1.21.1 (Fabric, Yarn)

Based on branch `1.21.11` (mod version 1.0.4). Not compiled/tested in the environment it was written in.

## Build
- Loom `fabric-loom` 1.9-SNAPSHOT, Gradle 8.12, Java 21
- Minecraft 1.21.1, Yarn 1.21.1+build.3, Fabric Loader 0.16.10, Fabric API 0.115.0+1.21.1
  (bump `fabric_api_version` / `loader_version` in gradle.properties if you want newer 1.21.1 builds)

## Source changes
| File | Change |
|---|---|
| ChatHudMixin | `new ClickEvent.RunCommand(cmd)` -> `new ClickEvent(ClickEvent.Action.RUN_COMMAND, cmd)` |
| HandledScreenMixin -> ScreenTooltipMixin | Tooltips come from static `Screen.getTooltipFromItem(MinecraftClient, ItemStack)` in 1.21.1; mixin retargeted, handler is static, `require = 0` |
| TranslatorKeyBinding | `KeyBinding.Category` doesn't exist; category is the String `key.category.translatormod.general` (already in the lang files) |
| TranslatorScreen | `mouseClicked(Click, boolean)` -> `mouseClicked(double, double, int)`; empty `renderBackground` override |
| HypixelFilterScreen | empty `renderBackground` override (panel draws its own backdrop) |
| LanguageSelectScreen | list entry `render(...)` and `mouseClicked(...)` use the 1.21.1 signatures |
| TranslateCommand | `new ChatScreen(String)` (no boolean arg in 1.21.1) |
| TranslatorModClient | `sender.equals(uuid)` compared a GameProfile to a UUID; now `sender.getId().equals(uuid)` |
| fabric.mod.json / mixins | `minecraft ~1.21.1`, loader >=0.16.0, java >=21 |
| CI | JDK 21 |

## Build
    ./gradlew build        # jar in build/libs/
