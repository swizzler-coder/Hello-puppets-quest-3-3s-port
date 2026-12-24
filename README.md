# Quest Port Workbench — Progress Log

Public progress tracker for porting Steam PC VR games to **Meta Quest 3S** (Snapdragon XR2 Gen 2, Android arm64).
This repo holds **only status, analysis, and tooling** — no game code, assets, binaries, or extracted content.

Active project: **Hello Puppets!** (Otherworld Interactive, Unity 2018.4.27f1, Mono) — porting first because the C# source is fully recoverable.
Parked project: **BONEWORKS** (StressLevelZero, Unity 2018.4.10f1, IL2CPP) — reverse-engineering pipeline complete, rebuild not started.

Last updated: 2026-12-23 (evening PT)

---

## Hello Puppets! → Quest 3S

| Stage | Status | Notes |
|---|---|---|
| Recon | ✅ | Unity **2018.4.27f1** (changeset `4e283b7d3f88`), **Mono** backend, 2.3 GB data, 8 scenes, Win64 plugins only |
| C# source recovery | ✅ | ilspycmd → **real method bodies**: 1,055 files (`Assembly-CSharp`, 2.86 MB) + 183 files (`Assembly-CSharp-firstpass`, 0.67 MB) |
| Code analysis | ✅ | [`docs/HELLO_PUPPETS_ANALYSIS.md`](docs/HELLO_PUPPETS_ANALYSIS.md) — architecture, VR rig, third-party deps, Quest patch list |
| Asset extraction | ✅ | AssetRipper 2.0.0 → Unity project with 8 scenes (14,770 files, 2.55 GB), 3,802 meshes, 816 textures, 1,988 audio clips, 34 shaders |
| Engine install | ✅ | Unity **2018.4.27f1** at `C:\boneworks-quest\Unity\2018.4.27f1`; Android Build Support module install next |
| Android toolchain | ✅ | NDK r19c (`C:\boneworks-quest\AndroidNDK\android-ndk-r19c`), SDK at `C:\asdk` (`platform-tools`, `platforms;android-28`, `build-tools;28.0.3`), Oculus Integration v35.0 package downloaded |
| Open scene in editor | 🟡 | Export moving to SSD project `C:\boneworks-quest\hellopuppets\Project`; auto-open wired for `RileysLab.unity` |
| First Quest build boot | ⬜ | Needs Android module + compile fixes + Android plugin swap |
| Playable RileysLab | ⬜ | First milestone after boot |
| Full 8-scene parity | ⬜ | OtherworldLogo → MainMenu → RileysLab → MeatLocker → Stage → TeaParty → RoscoChase → Credits |

### Scenes
`Assets/_Scenes/Final/{OtherworldLogo, MainMenu, RileysLab, MeatLocker, Stage, TeaParty, RoscoChase, Credits}.unity`

### Key port findings (from analysis)
- Real VR input path is `TButt.Input → TBInputOculus → OVRInput`; Quest controller maps already exist (`TBController_Oculus_QuestLeft/Right`).
- `MegaGrab` is a screenshot utility, not grab logic.
- `OvrAvatar`, `OVRVoiceMod`, `Oculus.Platform`, SteamVR samples, MoviePlayer are unused by gameplay and can be dropped.
- Known blockers: Quest 3S not recognized in `TBOculusSettings.GetOculusMobileVersion()` (control type stays `None`); obsolete `OVRManager` fields in `TBCameraOculus`; SteamVR refs in `HeadsetManager`; pause bound to `Start` (OS menu button on Quest); SharpConfig can't read `StreamingAssets` from inside an APK.
- Target engine recommendation in the analysis: 2018.4.27f1 keeps asset/shader compatibility; a later move to a modern LTS is a possible follow-up if 2018.4 Android tooling blocks Quest 3S support.

---

## BONEWORKS → Quest 3S (parked)

| Stage | Status | Notes |
|---|---|---|
| Recon | ✅ | Unity 2018.4.10f1, IL2CPP 24.1, 3,031 types / 27,521 methods, 15.3 GB data, 26 scenes |
| IL2CPP metadata dump | ✅ | Il2CppDumper 6.7.46: `dump.cs` (16.6 MB), `il2cpp.h` (25.1 MB), `script.json`, 57 dummy DLLs |
| Ghidra analysis | ✅ | Ghidra 12.2 + JDK 25, 1,087 s on `GameAssembly.dll` |
| Symbols + types | ✅ | 122,547 types imported; **106,175 functions named**; **103,993 signatures applied** |
| Game code decompile | ✅ | **1,962 `.c` files, 35.8 MB, 13,666 methods, 0 failures** |
| Library decompile | ✅ | **4,139 `.c` files, 69.2 MB, 35,046 methods** — PuppetMasta, RootMotion/FinalIK, Chronos, Valve, Oculus/OVR, Steamworks, TMPro, ProBuilder, UnityStandardAssets, UnityEngine wrappers |
| Raw asset export | ✅ | 15,850 files / 14.23 GB: 8,707 meshes, 5,484 textures, 1,379 WAVs, 234 shaders, videos, fonts |
| Scene/prefab project export | ⏸ | AssetRipper pass was started then stopped for RAM/disk when work moved to Hello Puppets |
| Rebuild | ⬜ | Not started |

Details: [`docs/BONEWORKS_STATUS.md`](docs/BONEWORKS_STATUS.md)

---

## Repo layout

```
docs/
  BONEWORKS_STATUS.md        full BONEWORKS pipeline log
  HELLO_PUPPETS_STATUS.md    live Hello Puppets checklist
  HELLO_PUPPETS_ANALYSIS.md  deep code analysis + Quest patch list
scripts/
  ghidra/
    ApplyIl2Cpp.java        applies Il2CppDumper script.json names + C signatures
    ImportHeader.java       imports converted il2cpp.h (122k types) into Ghidra DTM
    DecompileShard.java     parallel per-type C decompile of game code
    DecompileLibs.java      same for library namespaces
```

## Pipeline (reproducible)

**Mono Unity game (Hello Puppets)**
1. `ilspycmd Assembly-CSharp.dll -o decomp/Assembly-CSharp -p` → real C#.
2. AssetRipper 2.0.0 headless: `POST /LoadFolder` with `Path=<Game>_Data`, then `POST /Export/UnityProject` with output path → full Unity project.
3. Drop decompiled sources into `Assets/Scripts`, precompiled third-party DLLs into `Assets/Plugins`, fix PC-only APIs, target Android arm64.

**IL2CPP Unity game (BONEWORKS)**
1. Il2CppDumper → `dump.cs`, `il2cpp.h`, `script.json`.
2. Convert `il2cpp.h` inheritance (`: Base {` → `{ Base super;`) + prepend fixed-width typedefs.
3. Ghidra: import header types (`ImportHeader.java`), then apply names/signatures (`ApplyIl2Cpp.java`).
4. Decompile game + library entries in parallel read-only shards (`DecompileShard.java`, `DecompileLibs.java`).

## Toolchain used

- Unity 2018.4.27f1 (Hello Puppets), Unity 2018.4.10f1 (BONEWORKS), Unity Hub 4.0.4, Unity CLI 1.4.0
- Ghidra 12.2 + Temurin JDK 25, Il2CppDumper 6.7.46, Cpp2IL pre-release.21, ilspycmd 11.3
- AssetStudioModCLI v0.20, AssetRipper 2.0.0, Oculus Integration v35.0
- Android SDK cmdline-tools (platform-tools, android-28, build-tools 28.0.3), NDK r19c

## Notes

- Everything here is documentation/tooling written for this port. No copyrighted game content is hosted in this repository.
- Owned copies of both games are used as the source for personal porting work.
