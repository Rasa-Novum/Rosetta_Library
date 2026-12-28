# Building Rosetta

Run the wrapper from the repository root with [JDK 25](../gradle/gradle-daemon-jvm.properties).

```powershell
.\gradlew.bat buildAllArtifacts
```

For one [target](../versions/), use `:<target>:build` for core or `:<module>:<target>:build` for an optional module. Substitute `test` for `build` to run tests.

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
