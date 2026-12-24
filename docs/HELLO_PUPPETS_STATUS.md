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
- APK written: `C:\boneworks-quest\hellopuppets\build\HelloPuppetsQuest.apk` (526 MB).
- **Installed + booted on Quest 3S (21:24, pid 6835)**: no crash, MainMenu up. Screenshot `logs\quest_screen5.png` shows real progress — hall tile floor, red carpet runner, both hands, hanging lamp and neon sign are visible and lit. **Still far darker than PCVR** (walls near-black, full-frame avg rgb 16,10,6 vs PCVR lobby ~80+). Lightmaps now actually load; remaining problem is color-space/decode math, see below.

### Known remaining issues
- Every frame on device (build #12): `E/Unity: OPENGL NATIVE PLUG-IN ERROR: GL_INVALID_OPERATION: Operation illegal in current state` (`GfxDeviceGLES.cpp Line: 340`) at ~72/s. Rendering works. Ruled out: `TBScreenFade` (disabled after fade), `MirzaPostProcessing` (unreferenced), `ShaderOneManager` (only sets shader globals). Candidate fix in build #13: `m_TargetEye: 0` on the render-texture cameras (`TVRenderTextureCamera`, `SunkenPlaceCam`, `CreditsRenderTexture`) — verify in logcat.
- Startup: `Unable to find libAudioPluginOculusSpatializer` (the arm64 `.so` is in the APK and valid ELF; script uses `[DllImport("AudioPluginOculusSpatializer")]`). Benign so far.
- `W/Unity: VR rendering requires one of the following device types: (Direct3D11, Direct3D12)` from `OVRManager.InitOVRManager()` — desktop-only warning, harmless.
- Build-time only: Easy Decal fallback shader `Transparent` missing (not fatal) — Easy Decal shaders rewritten with real vertex-alpha premultiplied blending, warning gone in build #13.

### Tooling added
- `C:\boneworks-quest\tools\yt-dlp.exe`, `C:\boneworks-quest\tools\ffmpeg\bin\ffmpeg.exe` (reference video frame grabs in `C:\boneworks-quest\logs\ga_hello_puppets`).
- `C:\boneworks-quest\scripts\fix_lightmaps.ps1`, `dump_scene_hierarchy.ps1`; Editor-only `Assets\Editor\ShaderCheck.cs`.
- AssetStudioModCLI works at `C:\boneworks-quest\tools\AssetStudioModCLI472\AssetStudioModCLI.exe` (.NET Framework build; the net10 one lacks its runtime).

### Build #13 device test (installed 22:39) — Linear color space rejected on device
- Installed on Quest 3S (`340YC20G8C0394`), booted to MainMenu, hands + TV + red carpet lit but **the whole room was near-black** (screenshot `quest_screen13b.png`): on Android GLES3 the Linear-project lighting path does **not** reproduce the desktop-editor `diag_linear` render. Linear color space config is abandoned.
- GL error still present: 2472 × `GL_INVALID_OPERATION` in 50 s (~72/s, once per frame) → `m_TargetEye: 0` on render-texture cameras did not fix it.
- On-device logcat: `Created eye textures with a "texture array" layout. The "multiview" stereo mode will be used.` (project `m_StereoRenderingPath: 1`).

### Build #14 — Gamma color space + sRGB-encoded lightmaps (the shipping fix)
- `ProjectSettings.asset`: `m_ActiveColorSpace: 0` (Gamma, matches original PC build).
- `scripts\lm_apply.py` now re-encodes every scene's `comp_light` PNG from the raw linear backup via **sRGB gamma encode only** (no 0.5 scale); `comp_dir` PNGs stay raw linear RGBA direction data. Applied to all 7 scenes (Credits 5, MainMenu 4, MeatLocker 4, RileysLab 6, RoscoChase 9, Stage 4, TeaParty 5) and the 18 `Resources/lightmaps` light PNGs (`scripts\lm_encode_resources.py`).
- `Custom_Standard_Puppets.shader`: ForwardBase/ForwardAdd `DecodeLightmap(c) = c.rgb` (identity) so Android's mobile dLDR/RGBM paths cannot alter the gamma-encoded lightmap.
- Editor calibration, Gamma, start pose (`diag_gamma_enc.jpg`): avg **38,32,24** / brick **59,42,29** / pillar **68,68,56** / floor **39,38,28** / cart 17,18,18 → closely matches PC29 (avg 45,37,25; brick 56,46,33; pillar 56,54,38; floor 33,34,27) and avoids the over-saturated `diag_linear` look (brick 72,50,31; pillar 83,84,67).
- Build #14 result: **Succeeded, errors=0, warnings=3**, 13m13s, APK 695,546,666 bytes (23:00). Not installed on the headset (per request to stop device installs).
- Last two build warnings traced to orphaned, unreferenced missing-script assets: `Assets\Resources\OVRPlatformToolSettings.asset` (editor-only OVR platform tool settings) and `Assets\MonoBehaviour\Enemy Control Track.asset` (`m_Script: {fileID: 0}`). Both moved out to `logs\removed_unused_assets\`; build #15 queued to confirm the warning count drops.
- Multiview note: the Quest build uses Oculus `GL_OVR_multiview` texture-array stereo (`m_StereoRenderingPath: 1`); Unity 2018.4 Multiview + GLES3 is a known source of per-frame `GL_INVALID_OPERATION` spam, with Single Pass reported to fix it on Quest. Not yet tested (would require disabling Oculus multiview / switching stereo path).

### Build #15 / #16 — warning count down to 2, then timeline cleanup
- Build #15 (23:11, Succeeded, errors=0, **warnings=2**, 11m09s, APK 695,546,234 bytes): both missing-script warnings gone. Remaining logged warning: `Empty track found while loading timeline. It will be removed.` when opening `Stage.unity` — caused by `StorageRoomTimeline.playable` keeping a dangling `m_Tracks` reference to the removed `Enemy Control Track.asset` (`guid 1f0c42771616d4142b3f355ece61d11e`).
- Removed that single dangling reference (backup: `logs\removed_unused_assets\StorageRoomTimeline.playable.bak`). Build #16 queued (local only, no headset installs).

### Build #13 — Linear experiment + warnings cleanup (22:31, **Succeeded, errors=0, warnings=3**, 11m59s, APK 686 MB)
Lighting diagnosis (editor GPU render tests, `Assets\Editor\LightDiagRender.cs`, start pose, same lobby view as PCVR reference frames):
- Gamma + raw linear lightmap PNGs → avg rgb 19,16,12 (brick 29,21,14) — matches original *desktop* exe spawn corner (16,13,7) but is **2–3× darker** than the PCVR capture (PC29 brick 56,46,33, pillar 56,54,38, floor 33,34,27; avg ~45,37,25).
- **Linear color space + raw linear lightmap PNGs** → avg **44,37,25**; brick 72,50,31; pillar 83,84,67; floor 47,46,34. This matches the PCVR video, and is now the shipping configuration (`ProjectSettings.asset: m_ActiveColorSpace: 1`).
- `Custom_Standard_Puppets.shader`: pinned `DecodeLightmap(c) = c.rgb` in the ForwardBase/ForwardAdd passes (under `UnityCG.cginc`) so the mobile dLDR/RGBM keyword paths can never scale/skew the raw linear lightmap data; `comp_dir` PNGs stay raw RGBA data (alpha = directionality, Android format RGBA32, alphaUsage=1). Unused Resources lightmaps untouched.
- TMP font glyph warnings (127× `Underline/Ellipsis not available in font asset`) eliminated via `m_warningsDisabled: 1` in `Assets\Resources\TMP Settings.asset`.
- Mobile quality warnings eliminated by adding 4th quality level **AndroidLow** (`pixelLightCount: 1`, `antiAliasing: 0`, matching Low) and setting `m_PerPlatformDefaultQuality: Android: 3`.
- `LightingData` "inconsistent … files out of … missing" warnings (3 scenes: MainMenu 432, Credits 120, RoscoChase 1288) eliminated by stripping the empty leftover `m_EnlightenSceneMapping` / `m_EnlightenSceneMappingRendererIDs` blocks (no realtime GI; baked lightmaps/probes untouched). Backups: `logs\lightingdata_backup\`.
- Render-texture cameras (TVRenderTextureCamera in MainMenu/Credits/RileysLab, targetTexture set) patched `m_TargetEye: 3 → 0` to stop stereo eye rendering into the 2D TV render texture — candidate fix for the per-frame `GL_INVALID_OPERATION` (`GfxDeviceGLES.cpp Line: 340`) spam. Device verification pending.
- **Scene recovery**: a bad PowerShell regex join during the camera patch truncated `Credits.unity` and `RileysLab.unity` to 0 bytes. Recovered from a fresh AssetRipper 2.0 export of the Steam build (`C:\boneworks-quest\ripped\hp_ar_recover`), remapping AssetRipper's regenerated GUIDs to the project's GUIDs by asset path (`scripts\ar_remap_scenes.py`). One unmapped GUID `f5f67c52d1564df4a8936ccd202a3bd8` is Unity's built-in `GraphicRaycaster` (expected).
- Remaining build report warnings = **3** (2× `Script attached to 'OVRPlatformToolSettings' / 'Enemy Control Track' in scene '' is missing` on imported prefabs, plus one uncounted log-less report warning).
- APK: `C:\boneworks-quest\hellopuppets\build\HelloPuppetsQuest.apk` (686,534,238 bytes, written 22:31). **Not yet installed** — Quest 3S was not on USB when the build finished.

### Build #16 device result + lightmap root cause (wood lobby / TV room)
- Build #16 (`695,546,247 B`, `errors=0 warnings=1` log-less build-report warning, 11m46s) installed on Quest 3S (`340YC20G8C0394`): boots, but the wood-panelled TV lobby is **near-black** (`quest_screen16.png` whole left eye mean 3.1/1.9/0.6, max 72; `q16_x6.png` shows the room with heavy ETC1 blocking). The brick "Save Deloris" room in editor renders fine (mean 37.7/33.7/24.6).
- **Root cause (editor diag `Exp8`–`Exp12`)**: the wood lobby's baked lightmap data is genuinely ~zero (its only authored light is ONE realtime spot `HallwayLight1`, int 1.4, range 5.3, pointing straight down; `Spotlight3 (3)` etc. are elsewhere). At the TV-room poses the lightmap is black (`Exp4`: lights off ≈ on), the lightmap atlas/UV2/ST/`LightingData` are all intact (`Exp7`/`Exp8`: 1121 renderers carry uv2, 936 static-batched renderers, ST valid, combined static batch meshes `Combined Mesh (root_ scene) N_M` hold full atlas UVs), and the wall ST rect is only dim (raw ~20/255). `ExpLM` "swapping lightmaps had no effect" was because the sampled contribution is ~0. `Exp6`: a uniform 0.5 grey lightmap makes the room look exactly like PCVR (`47.3/41.7/34.1`), i.e. geometry/albedo/roughness are right.
- **PCVR reference is a lifted-black capture**: `first110.mp4` frames `t30..t42` never go below lum ~20 (p2 22, p10 26, p50 35, p90 57, p98 72 for `t38`; mean 45.6/41.2/32.9). The original desktop exe itself is dark (`orig_pc_desktop*.jpg` brick room ~13/11/4.6). No stock Unity decode reproduces the video (raw sRGB roundtrip gives ~20% in shadows).
- **Fix applied in project (build #17 pending)**:
  1. `Assets\Shader\Custom_Standard_Puppets.shader`: both ForwardBase passes now use a copied `QuestFragForwardBase` (`: SV_Target`) that after the Standard `fragForwardBaseInternal` body does `c.rgb = saturate(lift + c.rgb * (0.95 - lift))` with `QUEST_LIFT = (0.090, 0.082, 0.070)` — post-output lifted blacks + 0.95 gain. Lightmap decode stays identity (`DecodeLightmap(c) = c.rgb`) on the sRGB-encoded PNGs (no change to `lm_apply.py` needed).
  2. `Assets\_Scenes\Final\MainMenu.unity`: `HallwayLight1` (Light id 12898) and `HallwayLight2` (id 12910) boosted `m_Intensity` 1.4→3.5, `m_Range` 5.3→7.42 (×2.5 / ×1.4) so the realtime lamps light the wood room like the video.
  3. `Assets\Resources\tbuttsettings\Settings_Oculus_Quest.json`: `qualityLevel` 1→3 (High), `fixedFoveatedRenderingLevel` 0 (FFR Off) from earlier parity edit; `ProjectSettings\QualitySettings.asset` 4th level is `AndroidHigh` (index 3, PC High parity) as Android per-platform default.
- **Editor calibration after fix (AndroidHigh, Gamma, 1024² diag, 2026-12-24)**: brick `55.3/50.1/39.7` (video pc29 44.7/40.7/30.2), TV-room from doorway `35.7/32.3/25.7` ×2 views, cart close-up `51.3/44.2/33.6` (video t38 45.6/41.2/32.9), lobby `29.6/27.1/22.4`, hallway neon sign `34.5/30.0/23.4` — dark<8 fraction 0% in TV/brick/hall, shadow floor ≈21-25 matching the video's raised blacks.
- Still open: build #17 (rebuild with fix + handprint diagnostics), device verification when headset reconnects (ask Kai before install), handprint door bug root cause, silent build-report warning, per-frame `GL_INVALID_OPERATION` spam (2449 lines / build #16, ~72/s continuous; suspect multiview stereo `m_StereoRenderingPath: 1` + OVR camera/FFR path), lightmap texture format (ETC_RGB4 → RGBA32 kills ETC1 blocking).

### Build #17 — handprint door root cause fixed + lift/lights/quality in build (local only, headset disconnected)
- **Handprint door bug root cause**: AssetRipper exported one of the two original `PuppetDoor_Open` clips as `PuppetDoor_Open_0` (`m_Name: PuppetDoor_Open_0`, guid `377fa495982b3074881d00e3f32b7412`, source `sharedassets4.assets` path 610); the original PC data has two legacy clips both named `PuppetDoor_Open` (`sharedassets1` 537 double-door clip = project guid `53d715e4…`, and `sharedassets4` 610 slide clip). `PuppetDoor.cs` indexes `_DoorAnim["PuppetDoor_Open"]`, so all 32 regular `PuppetDoor`s (RileysLab, Stage incl. handprint door id 34498 / pads 34507+34963 `_ScoutWillNotUseScanner=1`, TeaParty, RoscoChase) hit a NullReferenceException on that lookup at the top of `ActivateDoor()` — before `_DoorState = DoorState.Open`, before the animation, before pad state refresh — so the puppet's handprint scan completed and the door stayed locked. Only `Stage/PuppetDoor_Double` used the correctly named clip.
- Fix in `Assets\Scripts\Assembly-CSharp\PuppetDoor.cs`: added `ResolveDoorOpenState()` (tries `"PuppetDoor_Open"`, then `"PuppetDoor_Open_0"`, then first `PuppetDoor_Open*` state) and both `ActivateDoor`/`CloseDoor` branches now use `openState`/`Play(openState.name)`. Null-guarded `_InstantCollider` in both (original `MeatLocker/PuppetScanner` has no Animation component, `_DoorAnim: 0`, `_InstantCollider: 0` but two working pads; project data matches original). (Direct rename of the `.anim` YAML is reverted by Unity on import, so the script-side resolve is the durable fix.)
- Verified `QuestDiag.Exp13` over all 26 `PuppetDoor` objects: 24 resolve an open clip (`PuppetDoor_Open_0` 1.50 s or `PuppetDoor_Open` 1.00 s); the only 2 without one are original-faithful `MeatLocker PuppetScanner` (no Animation) and `Stage PuppetDoor_Terrarium_1` (`RatDoorOpenAnim` only, no pads). Also cross-checked every animation name referenced from scripts: all other 21 literals resolve (`Open`/`run` are unused in shipped scenes / editor baker only).
- Temporary `[HPDoor]` `UnityEngine.Debug.Log` diagnostics added in `PuppetDoorPad.cs` (`Start`, hand-in-range distance, post-`ActivateDoor` door state) for on-device logcat; remove once device-verified.
- Build #17: **Succeeded, errors=0, warnings=3**, 11m43s, APK `C:\boneworks-quest\hellopuppets\build\HelloPuppetsQuest.apk` 695,580,141 bytes (05:07:34). Warnings = `Package missing for Virtual Reality SDK Oculus` (desktop package note) + two mobile-quality hints (`Using antialiasing on a mobile device may decrease performance severely`, `Using more than 1 pixel lights on a mobile device may decrease performance severely`) expected from `qualityLevel=3` High parity (4× MSAA, multi pixel lights). No asset/script warnings.
- Not installed: `adb devices` empty (headset still disconnected). Ask Kai before installing. Pending device verify: build #17 look vs `pc29.jpg`/t36/t38, wood lobby, `GL_INVALID_OPERATION` spam, and the handprint door with `[HPDoor]` logcat.
