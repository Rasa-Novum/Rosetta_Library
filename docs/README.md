# Rosetta API guides

[Setup](setup.md) · [Build from source](building.md) · [Gradle plugins](gradle/README.md)

| Guide | Maven artifact | Loader mod ID | Requires |
| --- | --- | --- | --- |
| [Core](core/README.md) | `rosetta` | `rosetta_library` | — |
| [Networking](networking/README.md) | `rosetta-networking` | `rosetta_networking` | Core |
| [Attachments](attachments/README.md) | `rosetta-attachments` | `rosetta_attachments` | Core, networking |
| [Config](config/README.md) | `rosetta-config` | `rosetta_config` | Core, bundled MidnightLib, networking for sync |
| [Resources](resources/README.md) | `rosetta-resources` | `rosetta_resources` | Core |
| [Resources Sync](resources-sync/README.md) | `rosetta-resources-sync` | `rosetta_resources_sync` | Core, networking, resources |
