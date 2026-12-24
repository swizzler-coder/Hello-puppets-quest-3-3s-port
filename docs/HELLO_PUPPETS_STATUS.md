# Hello Puppets! → Meta Quest 3S — Port Status

Game: `C:\Program Files (x86)\Steam\steamapps\common\Hello Puppets!` (Otherworld Interactive)
Engine build: **Unity 2018.4.27f1**, changeset `4e283b7d3f88`, **Mono** backend (not IL2CPP).
Target: Quest 3S (Snapdragon XR2 Gen 2, Android arm64).

> All active work moved from slow D: HDD to C: SSD (`C:\boneworks-quest\`). Short Android paths: `C:\asdk`, `C:\boneworks-quest\AndroidNDK\android-ndk-r19c`.

## Recon (done)
- `Puppets_Data`: 2.3 GB data, 8 levels (`level0`–`level7`), scenes:
  `Assets/_Scenes/Final/{OtherworldLogo, MainMenu, RileysLab, MeatLocker, Stage, TeaParty, RoscoChase, Credits}.unity`
- Managed: `Assembly-CSharp.dll` (1.6 MB), `Assembly-CSharp-firstpass.dll` (356 KB), plus third-party DLLs
  (DOTween, DOTweenPro, AstarPathfindingProject, DigitalOpus MeshBaker, ch.sycoforge.Decal, SteamVR, Oculus.VR/Platform, SharpConfig).
- Native plugins (`Puppets_Data/Plugins`): `AudioPluginOculusSpatializer.dll`, `openvr_api.dll`, `OVRLipSync.dll`, `OVRPlugin.dll`, `OVRVoiceMod.dll`.
- `StreamingAssets`: `Puppets.cfg` (`bUseHeadset = true`) + SteamVR action bindings (PC-only, drop on Quest).
- C# decompiled with ilspycmd → **real method bodies**: `Assembly-CSharp` 1,055 files (2.86 MB), `Assembly-CSharp-firstpass` 183 files (0.67 MB).
- Deep analysis: [`HELLO_PUPPETS_ANALYSIS.md`](HELLO_PUPPETS_ANALYSIS.md).

## Completed
- **Unity 2018.4.27f1** installed to `C:\boneworks-quest\Unity\2018.4.27f1` (2.06 GB, Windows standalone support verified; version `2018.4.27.5122107`).
- **AssetRipper 2.0.0** export COMPLETE: 8 scenes, 14,770 files, 2.55 GB (`ExportedProject` with Assets/Packages/ProjectSettings; 3,802 mesh files, 816 textures, 1,988 audio clips, 34 shaders, 1,050 materials, 64 animator controllers).
- **Android toolchain on C:**
  - SDK `C:\asdk`: cmdline-tools, `platform-tools` (adb), `platforms;android-28`, `build-tools;28.0.3` ✅
  - NDK r19c `C:\boneworks-quest\AndroidNDK\android-ndk-r19c` ✅
  - Unity prefs `AndroidSdkRoot` / `AndroidNdkRoot` set.
  - Oculus Integration v35.0 `.unitypackage` downloaded.
- **Project scaffolds on C:**
  - `C:\boneworks-quest\hellopuppets\Project` — AssetRipper Unity project (moving from D:, canonical rebuild project)
  - `C:\boneworks-quest\hellopuppets\HelloPuppetsQuest` — early 2018.4.10f1 scaffold with decompiled C# (Scripts/Game, Scripts/Firstpass), 17 managed DLLs, `Assets/Editor/AutoOpenScene.cs`.

- **Android Build Support module installed** into `C:\boneworks-quest\Unity\2018.4.27f1\Editor\Data\PlaybackEngines\AndroidPlayer` (Variations: il2cpp, mono; gradle 5.1.1 bundled; OpenJDK folder present but empty → need JDK 8).
- **AssetRipper project fully on C:** `C:\boneworks-quest\hellopuppets\Project` (14,772 files, 8 scenes).
- **Unity 2018.4.27f1 opened the project** on `RileysLab.unity` (AutoOpenScene marker); first import/compile in progress (hashing 6,284 assets).
- **GitHub progress repo live:** https://github.com/swizzler-coder/Hello-puppets-quest-3-3s-port (docs + Ghidra scripts only).

## In progress / next
1. Wait for Unity first import; check compile errors and the scene view.
2. Install **Android Build Support** module for 2018.4.27f1 into `C:\boneworks-quest\Unity\2018.4.27f1` (UAC), then point JdkPath at module's OpenJDK 8 (or valid JDK).
3. First compile: expect errors from dropped/obsolete APIs; apply Quest patch list from analysis:
   - `TBOculusSettings.GetOculusMobileVersion()` recognize Quest 3S (or default Quest 2 path) so control type isn't `None`
   - `TBCore.SetActivePlatform()` add Android/Oculus detection
   - `TBCameraOculus` remove obsolete `OVRManager` fields (`enableAdaptiveResolution`, `minRenderScale`, `maxRenderScale`)
   - `HeadsetManager` drop `SteamVR_Events`/`Valve.VR`
   - Remap pause off `OVRInput.RawButton.Start` (Quest OS menu)
   - SharpConfig: load `Puppets.cfg` from `Application.persistentDataPath`/Resources instead of StreamingAssets in APK
   - Drop OvrAvatar, OVRVoiceMod, Oculus.Platform, SteamVR sample code
   - Swap `Assets/Plugins` x64 Windows DLLs for Android: OVRPlugin (`libOVRPlugin.so`), Oculus spatializer, lip sync (or stub)
4. Build blank/`RileysLab` APK arm64, install via adb, boot on Quest 3S.
5. Scene-by-scene playable pass: RileysLab → MainMenu → OtherworldLogo → MeatLocker → Stage → TeaParty → RoscoChase → Credits.

## Hardware / tool paths (C:)
- Unity 2018.4.27f1: `C:\boneworks-quest\Unity\2018.4.27f1\Editor\Unity.exe`
- Unity 2018.4.10f1 (parked BONEWORKS): moving to `C:\boneworks-quest\Unity\2018.4.10f1`
- Android SDK: `C:\asdk`; NDK: `C:\boneworks-quest\AndroidNDK\android-ndk-r19c`
- Game project: `C:\boneworks-quest\hellopuppets\Project`
- Decompiled C#: `C:\boneworks-quest\hellopuppets\decomp` (after move)
- Installers: `C:\boneworks-quest\hellopuppets\installers` + `C:\boneworks-quest\installers`
