"""Verify the assembled APK against the exact AAR from debugRuntimeClasspath."""
from pathlib import Path
import struct
import sys
import zipfile


def require(condition, message):
    if not condition:
        raise SystemExit(message)


apk_path, aar_path = map(Path, sys.argv[1:])
abi = "arm64-v8a"
with zipfile.ZipFile(apk_path) as apk, zipfile.ZipFile(aar_path) as aar:
    names = apk.namelist()
    require(not any(n.lower().endswith(".litertlm") for n in names), "Bundled model found")
    require("lib/arm64-v8a/libLiteRt.so" in names, "Missing LiteRT runtime")
    import json
    catalog = json.loads(apk.read("assets/model_allowlist.json"))
    require(bool(catalog["models"]), "Missing offline Gallery catalog")
    library = apk.read(f"lib/{abi}/liblitertlm_jni.so")
    require(library == aar.read(f"jni/{abi}/liblitertlm_jni.so"), "LiteRT-LM JNI differs from resolved AAR")
    require(library[:6] == b"\x7fELF\x02\x01" and struct.unpack_from("<H", library, 18)[0] == 183,
            "Expected little-endian 64-bit AArch64 ELF")
report_dir = apk_path.parent
badging = (report_dir / "badging.txt").read_text()
require("package: name='org.medgemma.local'" in badging, "Unexpected application ID")
require("application-label:'MedGemma Local'" in badging, "Unexpected application label")
require("android.permission.INTERNET" not in (report_dir / "permissions.txt").read_text(),
        "Merged APK has INTERNET permission")
print("Verified package, label, offline permission, model exclusion and ARM64 JNI provenance")
