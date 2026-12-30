#!/usr/bin/env python3
"""Fetch exact official inputs for the two native Forge CI jobs.

This affects only runner-local caches; native wrapper, Forge/ForgeGradle
versions, source, tasks, and the original Maven coordinates remain intact.
No third-party artifact is committed or included in published output.
"""
import argparse
from concurrent.futures import ThreadPoolExecutor
import hashlib
import json
from pathlib import Path, PurePosixPath
import re
import time
import urllib.parse
import urllib.request

ROOT = Path(__file__).resolve().parents[2]
ORIGINS = {
    "forge": "https://maven.minecraftforge.net/",
    "forge-releases": "https://maven.minecraftforge.net/releases/",
    "central": "https://repo.maven.apache.org/maven2/",
    "mojang": "https://libraries.minecraft.net/",
}
MAVEN_HOSTS = {urllib.parse.urlsplit(url).hostname for url in ORIGINS.values()}
GRADLE_HOSTS = {"services.gradle.org", "downloads.gradle.org", "github.com",
                "release-assets.githubusercontent.com", "objects.githubusercontent.com",
                "github-releases.githubusercontent.com"}
GRADLE_88 = {
    "url": "https://services.gradle.org/distributions/gradle-8.8-bin.zip",
    "urls": (
        "https://downloads.gradle.org/distributions/gradle-8.8-bin.zip",
        "https://github.com/gradle/gradle-distributions/releases/download/v8.8.0/gradle-8.8-bin.zip",
        "https://services.gradle.org/distributions/gradle-8.8-bin.zip",
    ),
    "sha256": "a4b4158601f8636cdeeab09bd76afb640030bb5b144aafe261a5e8af027dc612",
    "size": 138039528,
}

class OfficialRedirect(urllib.request.HTTPRedirectHandler):
    def __init__(self, hosts):
        self.hosts = hosts
    def redirect_request(self, req, fp, code, msg, headers, newurl):
        parsed = urllib.parse.urlsplit(newurl)
        if parsed.scheme != "https" or parsed.hostname not in self.hosts:
            raise RuntimeError("Unexpected non-official artifact redirect")
        return super().redirect_request(req, fp, code, msg, headers, newurl)

def request(url, hosts):
    opener = urllib.request.build_opener(OfficialRedirect(hosts))
    return opener.open(urllib.request.Request(url, headers={
        "User-Agent": "SmartClean-Forge-CI/1.0", "Accept": "*/*",
    }), timeout=60)

def valid(data, entry):
    return (len(data) == entry["size"] and
            hashlib.sha256(data).hexdigest() == entry["sha256"] and
            hashlib.sha1(data).hexdigest() == entry["sha1"])

def coordinate(entry):
    path = PurePosixPath(entry["path"])
    parts = path.parts
    if path.is_absolute() or not all(re.fullmatch(r"[A-Za-z0-9._+-]+", x) and x not in (".", "..") for x in parts):
        raise ValueError(entry["path"])
    if entry["kind"] == "metadata":
        if len(parts) < 3 or parts[-1] != "maven-metadata.xml":
            raise ValueError(entry["path"])
        return ".".join(parts[:-2]), parts[-2], None, parts[-1]
    if entry["kind"] != "artifact" or len(parts) < 4:
        raise ValueError(entry["path"])
    group = ".".join(parts[:-3])
    name, version, filename = parts[-3:]
    if not filename.startswith(f"{name}-{version}") or not filename.endswith((".pom", ".module", ".jar")):
        raise ValueError(entry["path"])
    return group, name, version, filename

def fetch(entry):
    errors = []
    for attempt in range(3):
        for origin in (ORIGINS[entry["source"]], *(u for k,u in ORIGINS.items() if k != entry["source"])):
            try:
                with request(origin + entry["path"], MAVEN_HOSTS) as res:
                    data = res.read(entry["size"] + 1)
                if not valid(data, entry):
                    raise ValueError("Official bytes do not match the reviewed lock")
                return data
            except (OSError, RuntimeError, ValueError) as exc:
                errors.append(f"{urllib.parse.urlsplit(origin).hostname}: {exc}")
        time.sleep(1 + attempt)
    raise RuntimeError(f"Cannot fetch exact input {entry['path']}: {errors[-3:]}")

def base36(n):
    digits = "0123456789abcdefghijklmnopqrstuvwxyz"
    result = ""
    while n:
        n, rem = divmod(n, 36)
        result = digits[rem] + result
    return result or "0"

def distribution_valid(path, spec):
    if not path.is_file() or path.stat().st_size != spec["size"]:
        return False
    with path.open("rb") as src:
        return hashlib.file_digest(src, "sha256").hexdigest() == spec["sha256"]

def prefetch_gradle88(home):
    # Gradle Wrapper uses MD5(url), encoded base36, to address the distribution
    # cache. Keep the canonical distributionUrl unchanged; only pre-fetch the
    # exact official ZIP expected by the native wrapper when it starts.
    spec = GRADLE_88
    key = base36(int.from_bytes(hashlib.md5(spec["url"].encode("utf-8")).digest(), "big"))
    folder = home / "wrapper" / "dists" / "gradle-8.8-bin" / key
    folder.mkdir(parents=True, exist_ok=True)
    dest = folder / "gradle-8.8-bin.zip"
    if dest.exists():
        if not distribution_valid(dest, spec):
            raise ValueError("Existing Gradle 8.8 ZIP does not match the official SHA-256")
        return
    errors = []
    tmp = dest.with_name(dest.name + ".smartclean-tmp")
    for attempt in range(3):
        for url in spec["urls"]:
            try:
                total = 0
                with request(url, GRADLE_HOSTS) as res, tmp.open("wb") as out:
                    while chunk := res.read(1024 * 1024):
                        total += len(chunk)
                        if total > spec["size"]:
                            raise ValueError("Gradle distribution exceeded official size")
                        out.write(chunk)
                if not distribution_valid(tmp, spec):
                    raise ValueError("Gradle distribution SHA-256/length did not match")
                tmp.replace(dest)
                print(f"Verified exact Gradle 8.8 archive, {total} bytes")
                return
            except (OSError, RuntimeError, ValueError) as exc:
                tmp.unlink(missing_ok=True)
                errors.append(f"{urllib.parse.urlsplit(url).hostname}: {exc}")
        time.sleep(1 + attempt)
    raise RuntimeError(f"Cannot retrieve exact official Gradle 8.8 ZIP: {errors[-3:]}")

def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument("--node", required=True, choices=("1.19.2-forge", "1.20.1-forge"))
    p.add_argument("--repo", required=True, type=Path)
    p.add_argument("--init", required=True, type=Path)
    p.add_argument("--wrapper-home", type=Path, help="Prefetch the original 8.8 wrapper ZIP into this Gradle home")
    p.add_argument("--local-gradle-cache", type=Path, help="For local verification only: reuse exact pinned cached files")
    p.add_argument("--local-metadata", type=Path, help="For local verification only: reuse the exact pinned official XML")
    a = p.parse_args()
    lock = json.loads((ROOT / "docs/forge-ci-inputs.json").read_text("utf-8"))
    assert lock["schema"] == 1
    node = lock["nodes"][a.node]
    entries = node["artifacts"]
    assert len({e["path"] for e in entries}) == len(entries)
    repo = a.repo.resolve()
    repo.mkdir(parents=True, exist_ok=True)
    coords, dynamics, profile_artifacts = set(), set(), set()
    for e in entries:
        g,n,v,_ = coordinate(e)
        assert e["source"] in ORIGINS and 0 < e["size"] <= 64 * 1024 * 1024
        assert re.fullmatch(r"[0-9a-f]{64}", e["sha256"]) and re.fullmatch(r"[0-9a-f]{40}", e["sha1"])
        if v is None:
            dynamics.add((g,n))
        elif e["path"].endswith((".pom", ".module")):
            coords.add((g,n,v))
        elif g == "com.mojang" and e["path"].endswith(".jar"):
            profile_artifacts.add((g,n,v))
    assert set(node["dynamicModules"]) == {f"{g}:{n}" for g,n in dynamics}
    def obtain(e):
        g,n,v,fn = coordinate(e)
        dest = repo.joinpath(*PurePosixPath(e["path"]).parts)
        dest.parent.mkdir(parents=True, exist_ok=True)
        if dest.exists():
            if not valid(dest.read_bytes(), e):
                raise ValueError(f"Incorrect existing official input {dest}")
            return
        data = None
        if v is None and a.local_metadata:
            local = a.local_metadata / e["path"]
            if local.is_file() and valid(local.read_bytes(), e):
                data = local.read_bytes()
        if v is not None and a.local_gradle_cache:
            for local in (a.local_gradle_cache/g/n/v).glob("*/" + fn):
                b = local.read_bytes()
                if valid(b, e):
                    data = b
                    break
        if data is None:
            data = fetch(e)
        assert valid(data, e)
        tmp = dest.with_name(dest.name + ".tmp")
        tmp.write_bytes(data)
        tmp.replace(dest)
    with ThreadPoolExecutor(max_workers=6) as pool:
        list(pool.map(obtain, entries))
    for e in entries:
        dest = repo/e["path"]
        data = dest.read_bytes()
        assert valid(data, e)
        # ForgeGradle's separate manual downloader recognizes the MD5 cache
        # handshake. It is derived only after all stronger pinned SHA checks.
        dest.with_name(dest.name + ".md5").write_text(hashlib.md5(data).hexdigest(), encoding="ascii")
    # Scope the repository to the native Forge project only. The root
    # Stonecutter and other loader projects remain untouched. Both the plugin
    # and project repositories are regular first-priority Maven repositories.
    # ForgeGradle's cold MavenArtifactDownloader temporarily clears/restores
    # the project repositories; exclusiveContent can break that fallback.
    # Filter genuine POM/module coordinates only; raw classifier/tools remain
    # available for the manual downloader without any fabricated metadata.
    # Existing dynamic selectors get the exact official version metadata.
    filters = [f"includeVersion('{g}', '{n}', '{v}')" for g,n,v in sorted(coords) if (g,n) not in dynamics]
    filters += [f"includeModule('{g}', '{n}')" for g,n in sorted(dynamics)]
    uri = repo.as_uri()
    def indent(lines, level):
        return [" " * level + l for l in lines]
    common = ["name = 'smartcleanVerifiedForgeInputs'", f"url = uri('{uri}')",
              "metadataSources { gradleMetadata(); mavenPom() }"]
    # ForgeGradle's normal Minecraft profile library repo uses artifact-only
    # semantics for Mojang libraries. Do not introduce their optional POM
    # dependencies; the official Minecraft version manifest already provides
    # the actual complete selection. The exact local JAR is sufficient.
    profile = ["name = 'smartcleanVerifiedMojangProfile'", f"url = uri('{uri}')",
               "metadataSources { artifact() }"]
    profile_filters = [f"includeVersion('{g}', '{n}', '{v}')" for g,n,v in sorted(profile_artifacts)]
    lines = [
        "gradle.beforeSettings { settings ->",
        f"    if (settings.settingsDir.name != '{a.node}') return",
        "    settings.pluginManagement.repositories.maven {",
        *indent(common, 8), "        content {",
        *indent(filters, 12), "        }", "    }", "}",
        "gradle.beforeProject { project ->",
        f"    if (project.rootDir.name != '{a.node}') return",
        "    project.repositories.maven {",
        *indent(common, 8), "        content {",
        *indent(filters, 12), "        }", "    }",
        "    project.repositories.maven {",
        *indent(profile, 8), "        content {",
        *indent(profile_filters, 12), "        }", "    }", "}",
    ]
    a.init.parent.mkdir(parents=True, exist_ok=True)
    a.init.write_text("\n".join(lines)+"\n", encoding="utf-8")
    print(f"Verified {len(entries)} official files for {len(coords)} exact input coordinates and {len(dynamics)} existing dynamic modules")
    if a.wrapper_home and a.node == "1.20.1-forge":
        prefetch_gradle88(a.wrapper_home)

if __name__ == "__main__":
    main()
