# Building Rosetta

Run the wrapper from the repository root. [`settings.gradle.kts`](../settings.gradle.kts) lists targets and maps `artifacts/<module>` to `:<module>`.

```powershell
.\gradlew.bat buildAllArtifacts
.\gradlew.bat :networking:26.3-fabric:build
.\gradlew.bat :networking:1.21.1-fabric:test :1.21.1-fabric:test
```

| Task | Output |
| --- | --- |
| `buildReleaseArtifacts` | Core jars in `build/release` |
| `buildConfigArtifacts` | `build/release-config` |
| `buildNetworkingArtifacts` | `build/release-networking` |
| `buildAttachmentsArtifacts` | `build/release-attachments` |
| `buildResourcesArtifacts` | `build/release-resources` |
| `buildResourcesSyncArtifacts` | `build/release-resources-sync` |
| `publishMavenArtifacts` | Runtime jars, sources and POMs in `build/maven-repository` |
| `-p rosetta-gradle build` | [Gradle plugins](gradle/README.md) |
| `-p rosetta-gradle publish` | `rosetta-gradle/build/maven-repository` |

[Shared settings](../gradle/rosetta-common.gradle.kts) load root properties, `versions/<target>/gradle.properties`, module properties and per-target module overrides in that order. [Publication settings](../gradle/rosetta-publishing.gradle.kts) define the Maven coordinates and dependencies.
