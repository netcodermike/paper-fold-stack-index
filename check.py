from pathlib import Path
import json
import subprocess

ROOT = Path(__file__).resolve().parent
SPEC = json.loads((ROOT / "check.json").read_text(encoding="utf-8"))

import os


def java(binary):
    home = os.environ.get("SURFINGCODER_JAVA_HOME") or os.environ.get("JAVA_HOME")
    if not home:
        return binary
    name = binary + (".exe" if os.name == "nt" else "")
    return str(Path(home) / "bin" / name)


def prepare():
    (ROOT / "bin").mkdir(exist_ok=True)
    subprocess.run([java("javac"), "-Xlint:all", "-Werror", "-d", "bin", "Main.java"],
                   cwd=ROOT, check=True, timeout=60)


def command():
    return [java("java"), "-cp", "bin", "Main"]


def run(fixture):
    return subprocess.run([*command(), fixture], cwd=ROOT, capture_output=True,
                          text=True, encoding="utf-8", timeout=45)


if __name__ == "__main__":
    prepare()
    sample = run(SPEC["sample"])
    assert sample.returncode == 0, sample.stderr
    assert sample.stdout == SPEC['expected'], sample.stdout
    invalid = run(SPEC["invalid"])
    assert invalid.returncode == 2 and invalid.stderr, (invalid.stdout, invalid.stderr)
    print("Sample and invalid-input checks passed.")
