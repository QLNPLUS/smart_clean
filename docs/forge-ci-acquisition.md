# Forge CI acquisition proof (no publication)

The native Forge 1.19.2 (Forge 43.4.0 / ForgeGradle 5.1.77 / Gradle 7.6)
and 1.20.1 (Forge 47.3.0 / ForgeGradle 6.0.54 / Gradle 8.8) builds keep
their original wrappers, dependencies and tasks. The two initial GitHub
verification attempts encountered official Forge Maven artifact-resolution
failures and an official Gradle 8.8 distribution connection refusal before
compilation. Both were independently reproducible in the original acquisition
route, while the equivalent local builds passed.

The later hosted run also exposed the historical Forge 1.20.1 project's
hardcoded machine-local HTTP/HTTPS proxy (loopback port 7897), which made
all Java dependency requests fail on other computers. The unified workspace
removes those four machine-specific properties. Developers who need a
proxy should configure their own Gradle user home `gradle.properties`
(or explicitly supply the JVM proxy properties); do not commit
workstation-only network settings. The archived version branch remains
unchanged. This does not change dependency coordinates or game behavior.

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
ForgeGradle classpath report. The later Forge 1.19.2 run also reached the
native compile-classpath resolver and exposed four missing Minecraft profile
libraries (OSHI, JNA, JNA-platform and SLF4J). The lock now includes all 88
actual library/classifier artifacts from each independently verified official
Minecraft version JSON, as required by the cold MCP list-libraries step even
on Linux, plus the original MCP function and userdev binary-patcher inputs
and concrete native plugin remapping tools. No generated or mapped game JAR
is stored, fetched as a substitute, or imported into the build.

JAR/POM/module hashes were verified against the content-addressed Gradle
cache, the Minecraft version JSON's official SHA-1/length, or official
published SHA-1 for metadata not present in that cache. Existing dynamic
selectors additionally use exact upstream Maven metadata, with no fabricated
version lists or forced dependency substitutions. Repository filters are scoped
to the named native Forge node; other repositories, versions, Java/Gradle pins
and all non-Forge nodes remain unchanged. The temporary Maven repositories are
regular first-priority, not exclusive: ForgeGradle's native cold downloader
may temporarily clear and restore the project repository list. Mojang's
profile libraries retain their original artifact-only semantics, rather than
introducing extra optional POM edges. The manual downloader's MD5 cache
handshake is derived only after the stronger SHA-256/SHA-1/size check.
A future upstream metadata change must be reviewed and the lock regenerated
against a new verified native dependency graph; do not weaken the checksum
or change a version to hide a failure.

Forge 1.20.1 also prefetches the exact official Gradle 8.8 binary archive
(138,039,528 bytes, official SHA-256
`a4b4158601f8636cdeeab09bd76afb640030bb5b144aafe261a5e8af027dc612`,
see [official checksum](https://downloads.gradle.org/distributions/gradle-8.8-bin.zip.sha256)).
The archive is staged at the Gradle Wrapper's canonical URL-derived cache
location; the wrapper still runs from the tracked, unchanged distribution URL.
No Gradle version replacement or execution of unverified distribution bytes
is performed.

Local independent tests with the exact input directory verify the native
ForgeGradle `manual` and `gradle` downloader paths against each actual
profile library and cold tool SHA-256 (97 inputs × two paths for 1.19.2,
95 × two for 1.20.1), including restoration of the original repository list.
Both native clean builds and original notice contracts pass. The complete
resolved compile and plugin classpath report trees match the earlier
baseline exactly (245+45 dependency lines for 1.19.2 and 255+45 for 1.20.1).
Every class, resource and mod metadata entry in their resulting production
JARs is byte-identical to the previous runtime-tested JARs; only the
pre-existing manifest build timestamp changes. The verified runner lock has
206 files for Forge 1.19.2 and 212 for Forge 1.20.1 (no generated game files).

This acquisition workaround applies to the two hosted Forge verification
jobs only; normal local development still uses the original Gradle wrappers
and repositories. It is not a release trigger and does not introduce
secrets, deployment, tags, package publishing or CurseForge writes.
