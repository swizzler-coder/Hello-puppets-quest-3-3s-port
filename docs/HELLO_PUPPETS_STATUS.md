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

- **Unity 2018.4.27f1 import + compile COMPLETE on Windows editor** (headless batch, 16,760 log lines, exit 0, **0 `error CS`**): `Library/ScriptAssemblies/Assembly-CSharp.dll` 1,756 KB built from the 1,055 decompiled scripts + 183 firstpass scripts + 20 managed DLLs.
- **JdkPath** set to Temurin JDK 8 (`C:\boneworks-quest\tools\jdk8\jdk8u514-b01`).
- **Oculus Android natives staged & copied** into `Project\Assets\Plugins\Android\` (from Oculus Integration v35.0, `quest_patches\android_plugins\`, guide `ANDROID_PLUGINS_APPLY.md`):
  - `OVRPlugin.aar` (AndroidUniversal, OVRPlugin 1.67.0, arm64 `libOVRPlugin.so` + `libvrapi.so`; all 212 `ovrp_*` entry points the 1.52 managed wrapper calls exist)
  - `libs\arm64-v8a\libOVRLipSync.so` (10.3 MB), `libs\arm64-v8a\libAudioPluginOculusSpatializer.so` (5.5 MB)
  - Managed side kept as-is (`Oculus.VR.dll` 1.52.0); no v35 scripts imported (would duplicate types). Dropped on purpose: platform loader, avatar loader, VoiceMod (no Android lib in v35; unused).
- **Editor build script added:** `Project\Assets\Editor\QuestBuild.cs` — switches to Android, sets IL2CPP + ARM64 (required for 64-bit in 2018.4) + min SDK 23 + GLES3 + Virtual Reality Supported with Oculus SDK + bundle id `com.otherworld.puppets.quest`, builds 8 scenes to `C:\boneworks-quest\hellopuppets\build\HelloPuppetsQuest.apk`.

- **Quest runtime patches applied by hand** (source-patch subagent died at its usage limit):
  - `TButt/Settings/TBOculusSettings.cs` — `GetOculusMobileVersion()` treats any model containing `Quest` or starting with `Meta` as Quest family (Quest 3S → 6DOF hand controllers).
  - `HeadsetManager.cs` — `SteamVR_Events.InputFocus.Listen` only when `XRSettings.loadedDeviceName == "OpenVR"`.
  - `OW/Util.cs` — `ReadConfigFieldsFromFile()` reads `Puppets.cfg` from `persistentDataPath` (override) on Android, falls back to compiled defaults with `PuppetsConfig.bUseHeadset = true` instead of throwing on `jar:file:` paths.
  - `PlayerController.cs` — pause also on left **Y** (`TBInput.Button.Action2`) alongside `Options`, since Menu/Start is system-owned on Quest.
- **Toolchain fixes for the 2018.4 Android builder:**
  - `C:\asdk\tools` replaced with legacy Android SDK Tools **r25.2.5** (with `Pkg.Revision` bumped to 26.1.1) because 2018.4's `sdktools.jar` calls the legacy `android` command; modern cmdline-tools fails with `Invalid command android`.
  - `QuestBuild.Configure()` now also sets `EditorPrefs` `AndroidSdkRoot` / `AndroidNdkRoot` / `AndroidNDKRoot` / `JdkPath`.

- **NDK r16b** (`16.1.4479499`) extracted to `C:\boneworks-quest\AndroidNDK\android-ndk-r16b`; Unity 2018.4 rejects r19c ("Unable to locate Android NDK") and accepts r16b.
- **FIRST APK BUILT** (build #8, `result=Succeeded errors=0`, 15m45s): `C:\boneworks-quest\hellopuppets\build\HelloPuppetsQuest.apk` — 0.65 GB, package `com.otherworld.puppets.quest` v1.3-quest (code 13), minSdk 23 / targetSdk 28, arm64-v8a native libs: `libil2cpp.so`, `libunity.so`, `libmain.so`, `libOVRPlugin.so`, `libvrapi.so`, `libOVRLipSync.so`, `libAudioPluginOculusSpatializer.so`.
- **Manifest gap found in APK #1:** Unity 2018.4's Oculus provider did NOT inject `com.oculus.intent.category.VR` or `android.hardware.vr.headtracking` (only LAUNCHER) → app would boot in 2D theater mode. Fixed with custom main manifest `Project\Assets\Plugins\Android\AndroidManifest.xml` (VR category, headtracking feature, focusaware, `supportedDevices=quest|quest2|quest3|quest3s`); **rebuild #9 running** to bake it in.

## In progress / next
1. Build #9 (manifest fix) → verify `aapt dump xmltree` shows VR category + headtracking.
2. **STOP once APK #9 is verified** (per Kai). Sideload later with `adb install -r HelloPuppetsQuest.apk` when Quest 3S is connected (Developer Mode + USB debugging).
3. Known follow-ups for next session: some WAVs logged `FSBTool ERROR: Failed decoding audio clip` during Android reimport; `Oculus.Platform` / VoiceMod / SteamVR unused paths; test boot on device and fix runtime issues scene by scene.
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
