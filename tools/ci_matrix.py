"""Produce the CI matrix from the same tracked registry used by Gradle."""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
m = json.loads((ROOT / "targets.json").read_text("utf8"))
nodes = m["nodes"]
families = m["families"]
assert m["schema"] == 2
members = [node for f in families.values() for node in f["nodes"]]
assert len(members) == len(set(members)) and set(members) == set(nodes)
for name, row in nodes.items():
    assert row["family"] in families and name in families[row["family"]]["nodes"]
    assert row["loader"] in ("fabric", "forge", "neoforge")
    assert row["artifact"] == f"smartclean-{row['mc']}-{row['loader']}-{row['modVersion']}.jar"
    assert row["java"] in (17, 21, 25) and row["nativeDaemonJava"] in (17, 21)
    assert (ROOT / "platforms" / name / "gradlew").is_file()
print("matrix=" + json.dumps({"include": [
    {"node": name, "family": row["family"], "minecraft": row["mc"], "modVersion": row["modVersion"], "artifact": row["artifact"]}
    for name, row in nodes.items()
]}, separators=(",", ":")))
