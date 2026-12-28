# Local dependencies

After [plugin setup](README.md), apply the plugin to each target before dependency resolution.

```kotlin
plugins { id("net.rasanovum.rosetta.local-dependencies") }
```

Keep your Maven coordinates and remapping or bundling declarations. Put each override at `libs/local/<target>/<group>/<artifact>.jar`. For core, use `libs/local/<target>/net.rasanovum.rosetta/rosetta-<target>.jar`.

| Gradle property | Default |
| --- | --- |
| `localDependencies` | `true`. Pass `-PlocalDependencies=false` to disable overrides. |
| `localDependenciesDir` | `libs/local` under the repository root |
| `localDependenciesTarget` | Gradle project name |

Only matching modules use local jars. Use repository `content` filters for these modules because `exclusiveContent` can block the local repository.
