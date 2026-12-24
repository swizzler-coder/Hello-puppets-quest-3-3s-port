# BONEWORKS → Meta Quest — Project Status

Updated: 2026-12-23
Source install: `C:\Program Files (x86)\Steam\steamapps\common\BONEWORKS\BONEWORKS`
Workspace: `C:\Users\aiden\OneDrive\Documents\Default Project\boneworks-quest`
Heavy exports (ripped assets, Unity project): `D:\boneworks-quest\` (keeps OneDrive from syncing tens of GB)

---

## 1. What the build actually is

| Property | Value |
|---|---|
| Engine | Unity **2018.4.10f1**, 64-bit Windows |
| Scripting backend | **IL2CPP 24.1** (`GameAssembly.dll` 33.9 MB + `global-metadata.dat` 11.4 MB) |
| Managed C# assemblies | **None** (`Managed/` does not exist) |
| Code size | 103,434 methods with native RVA total; **27,521** game methods in `Assembly-CSharp` across **3,031** types |
| Data size | 15.34 GB, 23,241 files, 26 scenes (`level0`–`level25`) |
| XR stack in build | SteamVR (`SteamVR.dll`, `openvr_api.dll`) + **Oculus.VR.dll + OVRPlugin.dll already present** |
| Native plugins | Resonance Audio, Steam Audio (Phonon), ConvexDecompositionDll, ProRes Toolbox/Wrapper, Steam API |
| Scripting defines | `Oculus.Platform` (154 types), `Valve.VRRenderingPackage` (111), `StressLevelZero.*`, `Boneworks.*`, `PuppetMasta`, `Chronos`, `RootMotion.FinalIK`, `ProBuilder`, `Decal` |

### Scene list (build order from `globalgamemanagers`)
1. `Assets/Scenes/AlexScenes/scene_introStart`
2. `scene_mainMenu`
3. `scene_theatrigon_movie01`
4. `scene_breakroom`
5. `scene_museum`
6. `scene_streets`
7. `scene_runoff`
8. `scene_sewerStation`
9. `scene_warehouse`
10. `scene_subwayStation`
11. `scene_tower`
12. `scene_towerBoss`
13. `scene_theatrigon_movie02`
14. `scene_dungeon`
15. `scene_arena`
16. `scene_throneRoom`
17. `Construction/Construction_Cameron/arena_fantasy`
18. `scene_Tuscany`
19. `scene_redactedChamber`
20. `SandboxScenes/sandbox_handgunBox`
21. `sandbox_museumBasement`
22. `sandbox_blankBox`
23. `scene_hoverJunkers`
24. `Construction/Construction_Cameron/zombie_warehouse`
25. `empty_scene`
26. `loadingScene`

### Game code namespaces (top)
`StressLevelZero.DuckSeason` (74 types), `StressLevelZero.Interaction` (65), `StressLevelZero.Combat` (37), `Boneworks` (36), `StressLevelZero.Pool` (36), `StressLevelZero` (28), `StressLevelZero.Arena` (24), `StressLevelZero.Props.Weapons` (23), `StressLevelZero.Rig` (20), `StressLevelZero.UI` (18), `StressLevelZero.Zones` (18), `StressLevelZero.Player` (13), `StressLevelZero.AI` (10), `StressLevelZero.VRMK` (14)

---

## 2. Done so far

### Stage A — IL2CPP metadata dump (Il2CppDumper v6.7.46) ✅
Output in `dump/`:
- `dump.cs` — 16.6 MB: every type, field, method signature, RVA/offset, attribute
- `il2cpp.h` — 25.1 MB: C struct layout of every IL2CPP type (used for Ghidra/IDA)
- `script.json` — 43.2 MB: symbol names/addresses for Ghidra/IDA import
- `stringliteral.json` — 1.1 MB
- `DummyDll/` — 57 reference assemblies with correct signatures

### Stage B — Cpp2IL (2022.1.0-pre-release.21) ✅ (metadata only)
- `dump/cpp2il/` — reconstructed DLLs; `Assembly-CSharp.dll` 1.17 MB
- `dump/cpp2il_isil/` — per-type x86-64 disassembly text (e.g. `Grip.txt` = 18,150 lines)
- **Finding:** IL recovery in this Cpp2IL build produced `throw null` placeholders, not method bodies. Signatures are good; bodies are not. Do not treat this as decompiled code.

### Stage C — ILSpy pass on reconstructed DLLs ✅ (skeleton only)
- `decomp/Assembly-CSharp/` — 1,725 `.cs` files, 2.2 MB: **correct class/method/field/enum layout, empty bodies**
- Useful as the API contract / class map for the rebuild. Not runnable logic.

### Stage D — Native decompilation (Ghidra) ✅ COMPLETE
- Ghidra 12.2 + Temurin JDK 25 (`D:\boneworks-quest\tools\`), project `D:\boneworks-quest\ghidra\proj` `Boneworks` (Ghidra analysis: 1087 s, succeeded).
- `scripts/ImportHeader.java`: imported `il2cpp_ghidra.h` (from `il2cpp.h`, inheritance rewritten) → **122,547 types** in the program DTM.
- `scripts/ApplyIl2Cpp.java`: **106,175 functions named** (106,188 script entries, 4,564 created), **103,993 signatures applied** (2,182 parse failures, mostly odd generics).
- `scripts/DecompileShard.java`: decompiling game namespaces/non-library code (~36k entries incl. generic instantiations) to `D:\boneworks-quest\decomp\ghidra_c\<Type>.c` in 4 parallel read-only headless shards (logs `logs\ghidra_decompile_shard_*.log`).
- Verified sample (`StressLevelZero.SFX.JukeBoxMachine`): full typed C with real field names, e.g. `if ((__this->fields).headsetOn == false) return;`. This is the ground truth for re-implementation.
- **Result:** `D:\boneworks-quest\decomp\ghidra_c\` — **1,962 `.c` files, 35.8 MB, 13,666 methods decompiled, 0 failures** (8 RVA-folded generic methods missing). 4 shards: 3389/3266/3436/3583 entries, all exit 0.
- Biggest files: `StressLevelZero.VRMK.SLZ_BodyBlender.c` (674 KB), `SLZ_Body.c` (588 KB), `StressLevelZero.Interaction.BoxGrip.c` (461 KB), `HandPoseAnimator.c` (378 KB), `StressLevelZero.Interaction.VirtualController.c` (339 KB), `StressLevelZero.Interaction.Grip.c` (321 KB), `StressLevelZero.Arena.Arena_GameManager.c` (283 KB), `UltimateRope.c` (844 KB).
- Breakdown: StressLevelZero 818 files, global/un-namespaced 735, Utilties 61, Boneworks 37, + smaller third-party (UltimateGameTools, RealisticEyeMovements, VLB, …).
- **Excluded as libraries** (not yet decompiled, decompile on demand): PuppetMasta (1027 methods, ragdoll physics), RootMotion.* (2115, IK), Chronos (1119, time control), Valve.* (9549, VR rendering package), Oculus (2784), Steamworks (2709), OVRPlugin, TMPro, ProBuilder, UnityStandardAssets.
- Project copies `Boneworks_s1..s3` exist in `ghidra\proj` for parallel runs (re-copy after any change to the main project).

### Stage E — Asset extraction (AssetStudioModCLI 0.20) ✅ COMPLETE
- `D:\boneworks-quest\tools\AssetStudioModCLI472\AssetStudioModCLI.exe` (.NET Framework 4.7.2 build; the net10 zip wants a runtime we don't have)
- Asset census from `assets.xml` (488,183 entries): **MonoBehaviour 471,381 (96.6%)**, Mesh 9,701, Texture2D 5,248, AudioClip 1,379, Shader 234, Sprite 180, VideoClip 29, Texture2DArray 14, Font 13, TextAsset 4.
- First run exported every MonoBehaviour JSON one-by-one (14.3k files, useless for port) → killed and deleted those.
- **Active run** (filtered): `-t tex2d,tex2dArray,sprite,textAsset,font,shader,movieTexture,audio,video,mesh -g fileName -f assetName_pathID --unity-version 2018.4.10f1 --assembly-folder dump\cpp2il --max-export-tasks 3 --fbx-animation auto --export-asset-list xml`, log `logs\assetstudio_export2.log`, output `D:\boneworks-quest\ripped\export\`.
- MonoBehaviour/scene component data (transforms, references, prefab links) is **not** covered by this pass — that comes from the scene/prefab YAML route (AssetRipper) in the rebuild stage.
- **Result:** 15,850 files, **14.23 GB** in `D:\boneworks-quest\ripped\export\`: 8,707 `.obj` meshes, 5,484 `.png` textures/sprites, 1,379 `.wav` audio clips, 234 `.shader`, 25 `.webm` + 3 `.ogv` + 1 `.m4v` videos, 11 `.ttf` + 1 `.otf` fonts, 4 `.txt`, 1 `.xml` (assets list). Log ends at progress 15,577/16,937 with exit 0 — ~990 meshes + ~70 textures from the census did not produce files (likely unsupported/failed conversions; no error lines logged). Re-run per-type if any specific scene mesh is missing.
- Unity batch-mode test on 2018.4.10f1: **exits 1 — "not been activated with a valid License"**. Hub 4.0.4 GUI launched for Kai to sign in; licensing is the current gate before project creation/import.

### Stage F — Library decompile (PuppetMasta, RootMotion, Chronos, Valve, Oculus, Steamworks, TMPro, ProBuilder, UnityEngine wrappers, …) ✅ COMPLETE
- `scripts/DecompileLibs.java` (same as DecompileShard, INCLUDE list of 27 library top-level namespaces = 41,570 script entries), output `D:\boneworks-quest\decomp\ghidra_c_libs\`, 4 shards.
- **Result:** 4,139 `.c` files, 69.2 MB, **35,046 method bodies, 3 failed, 3 missing**; 4 shards: 8,934 / 7,848 / 9,095 / 9,172. Top namespaces by file count: Valve 1192, UnityEngine 1011, Oculus 395, OVR 349, RootMotion 269, TMPro 168, Steamworks 135, Chronos 116, ProBuilder 87, PuppetMasta 80, UnityStandardAssets 70, ch 64, OVRPlugin 51, Unity 49.
- **Grand total decompiled:** `decomp\ghidra_c\` + `decomp\ghidra_c_libs\` = **6,101 files, 105 MB, ~48.7k methods**.
- **Android Build Support installed** ✅ (`D:\Unity\2018.4.10f1\Editor\Data\PlaybackEngines\AndroidPlayer`).
- **Unity license**: not activated yet — `%LOCALAPPDATA%\Unity\licenses` has no license file; needs Unity Hub sign-in (Kai) or official Unity CLI login. Hub config is empty (never launched).

---

## 3. The truth about "exactly like the real BONEWORKS"

- The original C# source is **not in the build**. IL2CPP compiles C# to C++ then native x64; only metadata (names, signatures, layouts) survives. Nobody — no tool — can recover the original source text.
- What authoritative sources exist:
  1. **Decompiled native code** (Ghidra/IDA + IL2CPP symbols) = actual behavior, with made-up variable names, inlining, and optimizer distortion. This is the ground truth.
  2. **Serialized scene/prefab data** (AssetRipper/AssetStudio) = exact transforms, component values, references, meshes, textures, audio, animation, materials.
  3. **Metadata DLLs** = exact class shapes, field offsets, enum values, method signatures.
- So port = re-implement every script in C# matching the decompiled behavior, re-bind it to the extracted scenes/prefabs (script references in scenes point to old assembly GUIDs and break on export), then adapt to Quest.
- Where "recreate" is unavoidable:
  - **Rendering:** PC build is built-in render pipeline + `PostProcessing` stack + custom shaders, real-time lights, reflection probes, 4K textures. Quest needs mobile-viable shaders, baked lighting, compressed textures. Visual parity is a tuning exercise, not a copy.
  - **XR input:** SteamVR actions (`actions.json` + SteamVR_Actions) must be remapped to Quest Touch controllers. The game already ships `Oculus.VR`/`OVRPlugin`, so the Oculus code path exists in decompiled code — leverage it instead of rewriting from scratch.
  - **Plugins:** Steam API, Steam Audio phononscene, ProRes wrapper are x64 native — no Android equivalents. Need replacement (Steam Audio has Android build; Steamworks features stubbed on Quest).
  - **Performance:** a 1:1 port of PC scene density will not hold 72/90/120 Hz on Quest. Expect per-scene budgets, LODs, reduced realtime lights, fewer rigidbodies awake.
- A complete, faithful Quest port is a months-scale project. Scope order that produces something playable early:
  1. `empty_scene` / `sandbox_blankBox` — boot + player rig + hand physics
  2. `scene_breakroom` — interaction core (grip, holster, tools, doors, climbing)
  3. `scene_museum` — enemy AI, weapons, combat, spawning
  4. `scene_streets` → `runoff` → `sewerStation` → `warehouse` → `subwayStation` → `tower` → `towerBoss` — campaign
  5. `arena` + sandbox scenes — bonus modes

---

## 4. Environment

| Item | State |
|---|---|
| GPU / CPU / RAM | RTX 5060 Ti / Ryzen 5 5600X / 16 GB |
| Disk | C: 292 GB free, D: 958 GB free |
| .NET | runtimes 6.0.36 + 8.0.34 (no SDK) |
| Java | not installed |
| adb | not installed |
| Quest device connected | none detected on USB |
| Unity / Unity Hub | Unity Hub 4.0.4.65535 installed (MSIX, winget, Unity CDN). Unity 2018.4.10f1 editor + Android Build Support downloaded from official Unity CDN (changeset `a0470569e97b`), Authenticode-valid (Unity Technologies Aps), installers in `D:\boneworks-quest\installers\`; editor install pending UAC approval → `D:\Unity\2018.4.10f1` |
| Quest target | **Quest 3S** (Snapdragon XR2 Gen 2, 1832×1920/eye, same GPU class as Quest 3) |
| Python | not installed (Store stub only) |
| Ghidra | not installed |

### Needed from Kai (blockers only)
1. **Unity 2018.4.10f1** via Unity Hub (free license, same version as the build so serialized assets import cleanly) — needed for the actual Quest project and Android build module.
2. **Quest model** (Quest 2 / 3 / 3S) — sets GPU/CPU budget and texture policy.
3. **Enable Developer Mode + USB debugging** on the headset when ready to test; adb can be pulled from Google's platform-tools zip.

---

## 5. Toolchain on disk
- `tools/Il2CppDumper/` — done its job
- `tools/Cpp2IL.exe` — metadata + disassembly dumps
- `tools/ilspycmd/win/.../ilspycmd.exe` — C# decompiler for reconstructed DLLs
- `tools/AssetRipper/AssetRipper.GUI.Free.exe` — asset extraction (web GUI; can be driven headless with `--headless --port`)
