#!/usr/bin/env python3
"""Preflight check. Prints what is missing and how to fix it."""

import os
import re
import shutil
import subprocess
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
SPY = os.path.join(HERE, "spy")
NEEDED = ["Config.java.tmpl", "Net.java", "Ops.java", "Input.java", "Hide.java",
          "Sweep.java", "Owner.java", "Screen.java", "ConsentActivity.java",
          "AutoGrant.java", "SpyInit.java", "Outbox.java", "Harvest.java",
          "Revive.java", "BootReceiver.java"]
TARGET_SDK = 35

rows = []


def ok(name, good, fix=""):
    rows.append((good, name, fix))
    print(("  PASS  " if good else "  FAIL  ") + name + ("" if good else "\n          -> " + fix))


def sdk():
    for v in ("ANDROID_HOME", "ANDROID_SDK_ROOT"):
        if os.environ.get(v) and os.path.isdir(os.environ[v]):
            return os.environ[v]
    g = os.path.join(os.environ.get("LOCALAPPDATA", ""), "Android", "Sdk")
    return g if os.path.isdir(g) else None


def jdk_major():
    exe = shutil.which("javac")
    if not exe:
        return 0
    r = subprocess.run([exe, "-version"], capture_output=True, text=True)
    m = re.search(r"(\d+)", (r.stderr or "") + (r.stdout or ""))
    return int(m.group(1)) if m else 0


def platforms(root):
    p = os.path.join(root or "", "platforms")
    if not os.path.isdir(p):
        return []
    return sorted(int(m.group(1)) for n in os.listdir(p)
                  for m in [re.match(r"android-(\d+)$", n)] if m)


def main():
    print("venice-spy doctor\n")
    ok("python >= 3.9", sys.version_info >= (3, 9), "install Python 3.11 from python.org")
    ok("python 64-bit", sys.maxsize > 2 ** 32, "install the 64-bit build")

    for mod in ("tkinter", "cryptography", "PIL"):
        try:
            __import__(mod)
            ok("module " + mod, True)
        except Exception as e:
            ok("module " + mod, False, "pip install -r requirements.txt  (%s)" % e)

    for exe in ("git", "java", "javac", "keytool", "adb"):
        ok("tool " + exe, bool(shutil.which(exe)),
           "install Git / JDK 17 / platform-tools and reopen the shell")

    major = jdk_major()
    ok("JDK >= 17 (found %d)" % major, major >= 17,
       "the host app compiles with Java 17; install Adoptium JDK 17")

    root = sdk()
    ok("ANDROID_HOME", bool(root), "install Android Studio once, or set ANDROID_HOME")
    if root:
        ok("build-tools", os.path.isdir(os.path.join(root, "build-tools")),
           "SDK Manager -> build-tools")
        have = platforms(root)
        ok("platform android-%d (have: %s)" % (TARGET_SDK, have or "none"),
           TARGET_SDK in have, "SDK Manager -> Android %d" % TARGET_SDK)
        lic = os.path.join(root, "licenses")
        ok("licenses accepted", os.path.isdir(lic) and bool(os.listdir(lic)),
           "open SDK Manager once and accept, or run: sdkmanager --licenses")
    ok("apktool.jar", os.path.exists(os.path.join(HERE, "tools", "apktool.jar")),
       "auto-downloaded on first build (only needed for the apk route)")

    missing = [n for n in NEEDED if not os.path.exists(os.path.join(SPY, n))]
    ok("spy module complete (%d files)" % len(NEEDED), not missing, "missing: " + ", ".join(missing))

    for py in ("merge.py", "link.py", "VenicePanel.py"):
        p = os.path.join(HERE, py)
        good = False
        if os.path.exists(p):
            good = subprocess.run(
                [sys.executable, "-c",
                 "import ast,sys;ast.parse(open(sys.argv[1],encoding='utf-8').read())", p],
                capture_output=True).returncode == 0
        ok("syntax " + py, good, "file corrupted or truncated, re-download it")

    bad = [r for r in rows if not r[0]]
    print("\n%d checks, %d failed" % (len(rows), len(bad)))
    if bad:
        print("\nFIX THESE FIRST:")
        for _g, n, f in bad:
            print(" - %s: %s" % (n, f))
    else:
        print("\nAll good. Double-click StartSpy.bat.")
    with open(os.path.join(HERE, "doctor.txt"), "w", encoding="utf-8") as fh:
        for g, n, f in rows:
            fh.write(("PASS " if g else "FAIL ") + n + ("\n  " + f if not g else "") + "\n")
    return 1 if bad else 0


if __name__ == "__main__":
    sys.exit(main())