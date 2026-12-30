# Forge CI acquisition proof (no publication)

The native Forge 1.19.2 (Forge 43.4.0 / ForgeGradle 5.1.77 / Gradle 7.6)
and 1.20.1 (Forge 47.3.0 / ForgeGradle 6.0.54 / Gradle 8.8) builds keep
their original wrappers, dependencies and tasks. The two initial GitHub
verification attempts encountered official Forge Maven artifact-resolution
failures and an official Gradle 8.8 distribution connection refusal before
compilation. Both were independently reproducible in the original acquisition
route, while the equivalent local builds passed.

The read-only verification workflow now prepares only those two native nodes
using `.github/scripts/forge-ci-prefetch.py`. The runner directory
contains a temporary Maven repository (not a committed or attached dependency
bundle). The script downloads reviewed exact bytes from Forge's official
Maven endpoint or its official releases path, with Maven Central as a
checksum-matching fallback. Every tracked artifact is checked for length,
SHA-256 and SHA-1; HTTPS redirects are restricted to official hosts. The
lock `docs/forge-ci-inputs.json` contains hashes and Maven paths, not
third-party binaries.

The lock records the official Forge-family, ModLauncher, Mixin and Typetools
coordinates actually used by each native node's verified compile and
ForgeGradle classpath report. JAR/POM/module hashes were verified against
the content-addressed Gradle cache or official published SHA-1 for metadata
not present in that cache. Existing dynamic selectors additionally use
exact upstream Maven metadata, with no fabricated version lists or forced
dependency substitutions. Repository filters are scoped to the named native
Forge node; other repositories, versions, Java/Gradle pins and all non-Forge
nodes remain unchanged. A future upstream metadata change must be reviewed
and the lock regenerated against a new verified native dependency graph;
do not weaken the checksum or change a version to hide a failure.

Forge 1.20.1 also prefetches the exact official Gradle 8.8 binary archive
(138,039,528 bytes, official SHA-256
`a4b4158601f8636cdeeab09bd76afb640030bb5b144aafe261a5e8af027dc612`,
see [official checksum](https://downloads.gradle.org/distributions/gradle-8.8-bin.zip.sha256)).
The archive is staged at the Gradle Wrapper's canonical URL-derived cache
location; the wrapper still runs from the tracked, unchanged distribution URL.
No Gradle version replacement or execution of unverified distribution bytes
is performed.

Local independent tests with the exact input directory: both native clean
builds and original notice contracts passed; the complete resolved compile
and plugin classpath report trees are identical to the earlier baseline
(245+45 dependency lines for 1.19.2 and 255+45 for 1.20.1). Every class,
resource and mod metadata entry in the resulting production JARs is
byte-identical to the previous runtime-tested JARs. Only the ForgeGradle
manifest's existing build timestamp changes.

This acquisition workaround applies to the two hosted Forge verification
jobs only; normal local development still uses the original Gradle wrappers
and repositories. It is not a release trigger and does not introduce
secrets, deployment, tags, package publishing or CurseForge writes.
