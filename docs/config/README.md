# Config

[Install](../setup.md) `rosetta-config` with core. Config bundles [MidnightLib](https://modrinth.com/mod/midnightlib) and exposes the matching API as `midnightlib-<target>` in its Maven POM.

Add [networking](../networking/README.md) explicitly on both sides for server settings. Without it, edits stay local. On disconnect, Config restores the client's previous values.

```java
public class CommonConfig extends MidnightConfig {
    @Entry(min = 1)
    @ServerSetting
    public static volatile int radius = 2;
}
```

Call `MidnightConfig.init(MOD_ID, CommonConfig.class)` during common initialization. Server settings must be mutable static `@Entry` fields.

| `@ServerSetting` option | Default | Effect |
| --- | --- | --- |
| `permissionLevel` | `2` | Minimum vanilla permission level from 0 to 4. Zero allows everyone. |
| `requireCheats` | `false` | When true, require at least level 2 and apply the same check to the singleplayer owner. |
| `disabledDescription` | `""` | Append an explanation to disabled entries. |

Register `ConfigSync.onServerChange(MOD_ID, callback)` after config initialization and `ConfigSync.ClientSync.onChange(MOD_ID, callback)` on the client. Reload with `MidnightConfig.configInstances.get(MOD_ID).loadValuesFromJson()` on the server thread. Changed server values trigger the server callback and a broadcast to clients.
