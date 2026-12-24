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
- **Manifest gap found in APK #1:** Unity 2018.4's Oculus provider did NOT inject `com.oculus.intent.category.VR` or `android.hardware.vr.headtracking` (only LAUNCHER) → app would boot in 2D theater mode. Fixed with custom main manifest `Project\Assets\Plugins\Android\AndroidManifest.xml` (VR category, headtracking feature, focusaware, `supportedDevices=quest|quest2|quest3|quest3s`).
- **APK #9 VERIFIED** (build #9, `result=Succeeded errors=0`, 10m37s, 19:51): `C:\boneworks-quest\hellopuppets\build\HelloPuppetsQuest.apk` — 667 MB (0.65 GB), manifest `aapt dump xmltree` confirms:
  - `com.oculus.intent.category.VR` in the UnityPlayerActivity intent-filter
  - `android.hardware.vr.headtracking` (`version=1`, `required=true`) + `glEsVersion 0x30000`
  - `com.oculus.vr.focusaware=true`, `com.oculus.supportedDevices=quest|quest2|quest3|quest3s`
  - `minSdk 23`, `targetSdk 28`, package `com.otherworld.puppets.quest` v1.3-quest (code 13)
  - 4,916 entries: 8 scenes in `assets/bin/Data/level0..level6.split*`, `libil2cpp.so` + `libunity.so` + `libmain.so`, `libOVRPlugin.so`, `libvrapi.so`, `libOVRLipSync.so`, `libAudioPluginOculusSpatializer.so`, `assets/Puppets.cfg`.

## Next session (device testing)
1. **First APK is ready — work paused here per Kai.** Sideload when Quest 3S is connected (Developer Mode + USB debugging):
   `adb install -r C:\boneworks-quest\hellopuppets\build\HelloPuppetsQuest.apk`
   then `adb logcat -s Unity` for first-boot errors.
2. Known follow-ups: some WAVs logged `FSBTool ERROR: Failed decoding audio clip` during Android reimport; `Oculus.Platform` / VoiceMod / SteamVR unused paths may throw `DllNotFound`; test boot on device and fix runtime issues scene by scene (RileysLab → MainMenu → OtherworldLogo → MeatLocker → Stage → TeaParty → RoscoChase → Credits).

## Hardware / tool paths (C:)
- Unity 2018.4.27f1: `C:\boneworks-quest\Unity\2018.4.27f1\Editor\Unity.exe`
- Unity 2018.4.10f1 (parked BONEWORKS): moving to `C:\boneworks-quest\Unity\2018.4.10f1`
- Android SDK: `C:\asdk` (platform-tools, build-tools 28.0.3, legacy SDK Tools r25.2.5); NDK: `C:\boneworks-quest\AndroidNDK\android-ndk-r16b` (Unity 2018.4 rejects r19c); JDK8: `C:\boneworks-quest\tools\jdk8\jdk8u514-b01`
- Game project: `C:\boneworks-quest\hellopuppets\Project`
- Decompiled C#: `C:\boneworks-quest\hellopuppets\decomp` (after move)
- Installers: `C:\boneworks-quest\hellopuppets\installers` + `C:\boneworks-quest\installers`

## Quest 3S runtime testing (Dec 23)

Device: Quest 3S `340YC20G8C0394` (`panther`), Developer Mode + USB debugging enabled, `C:\asdk\platform-tools\adb.exe`.
Package: `com.otherworld.puppets.quest` / `com.unity3d.player.UnityPlayerActivity`. APK: `C:\boneworks-quest\hellopuppets\build\HelloPuppetsQuest.apk`.

### Build #9 first boot (19:55)
- Installed + launched OK: Oculus XR initialized (multiview), `TButt Platform: OculusMobile`, `TButt HMD: OculusQuest`, hand controllers bound, 72 FPS, renderscale 1.2, FFR Medium.
- Logo scene ran through its `LogoSceneManager.IntroRoutine` (18s logo, voicemail, fade out, additive load of MainMenu, fade in).
- Symptom: after the logo the world was a black void with only the `HelloPuppets_Logo` sprite visible.

### Build #10 — shader fix (20:39, `result=Succeeded`, 11m38s)
Root cause of the dark world found: **every custom shader AssetRipper exported was a dummy stub** (`//DummyShaderTextExporter`, unlit single-pass `_MainTex * _Color`) — world `Custom/Standard_Puppets` (358 mats), `Custom/Unlit_Puppets` (27), `Custom/Hands/Diffuse` (16), the TButt screen fade, and all `TMP_*` TextMeshPro shaders (only their Properties block survived).
Fixes applied:
- `Custom/Standard_Puppets.shader` ← real Unity 2018.4 built-in `Standard.shader` (surface shader, keeps lightmaps/normal maps/keywords).
- `Custom/Unlit_Puppets.shader`, `Custom/Hands/Diffuse.shader`, `TButt/UI/Unlit Transparent Color.shader` rewritten for real (unlit CG / Standard surface / overlay alpha blend).
- Restored real TextMeshPro **1.3.0** `TMP_*.shader` + `TMPro*.cginc` from Unity's official `com.unity.textmeshpro` package (`TMP Essential Resources.unitypackage`); names match originals.
- Result: lobby / Mortimer's Handeemen stage now renders with `Mortimer` puppet, scout puppet, curtains and neon sign.
- Lighting still wrong (very dark, flat): baked lightmaps were imported as desktop **BC6H (24) / BC7 (25)** `.texture2D` assets — not sampleable on Adreno GLES3.

### Build #11 — lightmap fix, first attempt (21:06, Succeeded, 16m30s, APK 489 MB, errors=370)
- Exported the real lightmaps from original `Puppets_Data` with `AssetStudioModCLI` (`--filter-by-name Lightmap --image-format png`, 110 PNGs, 7 scene sets + 36 Resources stage/teaparty maps).
- `scripts/fix_lightmaps.ps1`: replaced all **74** `.texture2D` lightmap assets in `Assets/_Scenes/Final/*` with PNG + TextureImporter metas keeping the original GUIDs (LightingData.asset refs stay valid).
- **Mistake**: switched project to Linear color space. That broke loading: `LightingData.asset` references lightmaps as `{fileID: 2800000, guid: …, type: 2}` (native Texture2D); a PNG-imported texture is `type: 3`, so all refs read as missing (`Unknown error occurred while loading '...Lightmap-0_comp_light.png'`, 370 errors).

### Build #12 — correct lightmap fix (21:21, **Succeeded, errors=0**, warnings=135, 10m32s, APK 526 MB)
- `LightingData.asset` reference type patched `type: 2` → `type: 3` for all 74 PNG lightmap refs across the 7 scenes.
- Color space reverted to **Gamma** (`m_ActiveColorSpace: 0`) to match the original PC Unity 2018.4 build (linear HDR lightmaps + Gamma pipeline is what the original game does; pixel output = lightmap linear × albedo^(2.2)).
- Lightmap PNGs re-copied **raw** from the original decode (linear HDR lightmap data; no gamma lift — Unity 2018.4 will encode level-24/25 lightmaps to dLDR ×2 on mobile, giving rendered = 2 × linear data, same as PCVR after gamma output).
- `csc.rsp` added (`-nowarn:0649,0414,0219,0618,0162,0108,0252,1522,0612`) → **all 2,029 C# compile warnings gone**.
- Easy Decal shaders rewritten (real vertex-alpha premultiplied decal), OVR MR camera-frame shader fallback fixed (`Alpha-Diffuse` → `Diffuse`), no missing-fallback warnings.
- Remaining build warnings (135): 127× TMP font asset missing Underline/Ellipsis glyphs (TMP 1.3.0 check, cosmetic), 2× Unity mobile quality hints, 6× `Lighting data asset 'LightingData' is inconsistent …` during asset import.
- APK written: `C:\boneworks-quest\hellopuppets\build\HelloPuppetsQuest.apk` (526 MB). Not yet installed — Quest battery was dead at 21:22.

### Known remaining issues
- Every frame on device: `E/Unity: OPENGL NATIVE PLUG-IN ERROR: GL_INVALID_OPERATION: Operation illegal in current state` (`GfxDeviceGLES.cpp Line: 340`) at ~72/s. Rendering works. Ruled out: `TBScreenFade` (disabled after fade), `MirzaPostProcessing` (unreferenced), `ShaderOneManager` (only sets shader globals).
- Startup: `Unable to find libAudioPluginOculusSpatializer` (the arm64 `.so` is in the APK and valid ELF; script uses `[DllImport("AudioPluginOculusSpatializer")]`). Benign so far.
- `W/Unity: VR rendering requires one of the following device types: (Direct3D11, Direct3D12)` from `OVRManager.InitOVRManager()` — desktop-only warning, harmless.
- Build-time only: Easy Decal fallback shader `Transparent` missing (not fatal).

### Tooling added
- `C:\boneworks-quest\tools\yt-dlp.exe`, `C:\boneworks-quest\tools\ffmpeg\bin\ffmpeg.exe` (reference video frame grabs in `C:\boneworks-quest\logs\ga_hello_puppets`).
- `C:\boneworks-quest\scripts\fix_lightmaps.ps1`, `dump_scene_hierarchy.ps1`; Editor-only `Assets\Editor\ShaderCheck.cs`.
- AssetStudioModCLI works at `C:\boneworks-quest\tools\AssetStudioModCLI472\AssetStudioModCLI.exe` (.NET Framework build; the net10 one lacks its runtime).
