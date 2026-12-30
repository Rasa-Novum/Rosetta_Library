# Local dependencies

Apply `net.rasanovum.rosetta.local-dependencies` before dependency resolution. Keep existing coordinates and place overrides in `libs/local/<target>/<group>/<artifact>.jar`.

For `com.example:tools:1.0`, use `libs/local/1.20.1-forge/com.example/tools.jar` on Forge 1.20.1.

| Gradle property | Default |
| --- | --- |
| `localDependencies` | `true` |
| `localDependenciesDir` | `libs/local` under the repository root |
| `localDependenciesTarget` | Project name |

`exclusiveContent` can block overrides. For [Rosetta builds](targets.md), use `rosetta.maven=local` to resolve Rosetta itself from [local Maven](../building.md).
