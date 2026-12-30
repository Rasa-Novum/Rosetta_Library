# Building Rosetta

Run `./gradlew buildAllArtifacts` from the repository root with [JDK 25](../gradle/gradle-daemon-jvm.properties). For a [single target](../versions/), use `:1.20.1-forge:build` or `:config:1.20.1-forge:build`. Substitute `test` for `build` to run tests.

| Task | Output |
| --- | --- |
| `buildReleaseArtifacts` | Core JARs in `build/release` |
| `build<Module>Artifacts` | `build/release-<module>`, e.g. `buildResourcesSyncArtifacts` writes to `build/release-resources-sync` |
| `publishMavenArtifacts` | JARs, sources and POMs in `build/maven-repository` |
| `-p rosetta-gradle build` | [Plugin build and tests](gradle/README.md) |
| `-p rosetta-gradle publish` | `rosetta-gradle/build/maven-repository` |

[Property precedence](../gradle/rosetta-common.gradle.kts) · [Maven dependencies](../gradle/rosetta-module.gradle.kts) · [Release checks](gradle/release.md)
