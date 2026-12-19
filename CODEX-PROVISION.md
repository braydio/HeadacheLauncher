# HeadacheLauncher v2.3.5 — local Pixel provisioning and acceptance

## Objective
Build and upgrade the existing launcher on the Android device over authorized ADB, then configure the interactive widgets, Muse and SSH to `user@host`. Preserve existing launcher preferences, widgets, signing key and other apps. Use the existing workstation account. Do not push this personal configuration or avatar to the public repository. No factory reset, root, bootloader unlocking, uninstall/reinstall, new SSH exposure or bypass of Android security prompts is necessary.

## 1. Build and install
From the extracted source directory:

```bash
adb devices -l
./test.sh
./install.sh --build-only
./install.sh
adb shell dumpsys package com.custodian.field | grep -E 'versionName=|versionCode='
adb shell cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.HOME
```

If the SDK is missing, the installer acquires pinned official Google tools; accept licenses on the local machine. If compilation fails, fix the actual compiler error against SDK 35 and repeat. If signature mismatch occurs, recover the previous local signing key; do not uninstall the existing launcher. Verify version 2.3.1 and HOME resolves to `com.custodian.field/.FieldActivity` or guide the owner to choose it in Default apps. Preserve the original home backup.

## 2. Optional permissions
Explain that notification access enables Spotify active media sessions and optionally resumes a Maps route using its ongoing navigation notification action (the launcher does not read notification bodies); system-write access enables brightness changes. Open the respective screens via ADB, then have the owner approve each optional permission on the phone:

```bash
adb shell am start -a android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS
adb shell am start -a android.settings.action.MANAGE_WRITE_SETTINGS -d package:com.custodian.field
```

Open Spotify and play a track. In the launcher deck select Spotify. Verify title/artist, artwork when supplied, play/pause, previous/next, seek if offered, and that the decorative spectrum stops when paused. Connect headphones, then car stereo when safely parked; verify the device label changes and the Bluetooth shortcut opens Settings. This lists connected audio outputs, not a definitive active route. Test both edge controls on home; if OS gestures conflict, choose Slider widget only in Settings → Controls & permissions. Test switching back to adaptive brightness from Display settings. Restore the owner's desired brightness and volume after validation.

## 3. Muse companion
Identify the actual installed Muse app via the launcher app chooser, rather than assuming a package or deep link. Select Settings → Companion & workstation → Companion app. Open Muse, obtain the owner's chosen default fluffy avatar image (use a user-approved cropped screenshot of only the avatar if no export exists). Do not capture private chat content. If an image is available locally, copy it to Downloads and import with the Settings → Companion & workstation → Companion avatar document picker:

```bash
adb push /path/to/muse-avatar.png /sdcard/Download/muse-avatar.png
```

Tap the avatar to verify it launches the selected app. Full-color framed avatar is the intended design. Do not upload the image or its path to a public repository. The app does not alter Muse itself.

## 4. remote workstation SSH
Verify the actual Termux package and installed build (`adb shell pm list packages | grep termux`). Use an existing compatible Termux install; do not overwrite a differently signed version. Open Termux. **The following commands run inside Termux, not on Arch or in an ordinary ADB shell.** Codex may use an authorized on-device UI workflow or ask the owner to paste them. ADB shell cannot normally write Termux private files.

```bash
pkg install openssh
mkdir -p ~/.termux
# Preserve existing properties; remove only an existing active allow-external-apps setting.
cp -p ~/.termux/termux.properties ~/.termux/termux.properties.before-headache 2>/dev/null || true
if [ -f ~/.termux/termux.properties ]; then
  sed -i '/^[[:space:]]*allow-external-apps[[:space:]]*=/d' ~/.termux/termux.properties
fi
printf '\nallow-external-apps=true\n' >> ~/.termux/termux.properties
termux-reload-settings
ssh user@host # replace with your configured destination
```

`allow-external-apps` expands Termux's trust boundary; only grant its RUN_COMMAND permission to the locally built launcher if the owner agrees. Confirm the server host key using a trusted local remote workstation session (e.g. `ssh-keygen -lf /etc/ssh/ssh_host_ed25519_key.pub` if the server offers that key). Never disable StrictHostKeyChecking or delete known_hosts. Check resolution and existing SSH/Tailscale connectivity before making network changes. If the hostname doesn't resolve, use the verified Tailscale MagicDNS hostname or IP with the same user. Avoid enabling a public SSH listener/firewall opening. Reuse an existing working key. If no key exists, create a dedicated Ed25519 key in Termux and authorize **only its public key** on the correct remote workstation account with owner approval; never transfer private keys or passwords. If password/passphrase is needed, let the owner type it directly. Do not log secrets.

On the launcher, select the SSH page → Edit and enter `user@host` (or the verified reachable replacement). Tap Connect and approve the Termux command permission if prompted. If needed inspect `adb shell dumpsys package com.custodian.field` for whether `com.termux.permission.RUN_COMMAND` is granted. Do not use `run-as` against release packages or force access to private files. A successful terminal session should display the remote shell; verify with `hostname` and `whoami`, then exit. The launcher does not store passwords or claim SSH availability before a session succeeds.

## 5. Regression and handoff
- Confirm app drawer autofocus, fuzzy finalist, backspace cancellation, ambiguous search, alphabet rail and accent selection still work.
- Confirm exact `ssh`, `dim`, `mute`, `next`, `pause`, `play`, `bluetooth`, `controls`, `muse` appear as actions and do not execute without explicit tap/Go. Verify existing favorites and native widgets remain.
- Verify media playback animation, charge pulse, avatar bounce and the motion toggle. Check rotation/large-font layout and gesture conflicts on the actual device. Check logcat for launcher crashes without collecting notification contents or unrelated personal data.
- Keep only desired widget pages (suggest Spotify, Controls, Companion, SSH and Glance; hide Connection if unneeded). Keep graphite plus the selected accent, no dock or notification feed. Restore user settings after tests. Note that SSH connection and Muse avatar are local provisioning, not public-source data.
- Return exact build/version, APK SHA-256, native compile/sign result, install result, each actual device check, and any permission or connectivity blockers. Do not claim a test passed unless observed. If needed, use `./restore.sh` to switch back to the prior launcher; avoid `--remove` unless the owner explicitly requests removal.

## 2.1.1 presentation acceptance
Verify the Android label is Headache Launcher and the package is still com.custodian.field. Do not reset preferences. Confirm a portrait and a landscape avatar both show the complete image with no crop or distortion; restore the preferred image afterward. Test the footer arrows on every page and verify ellipsis is isolated in the header. Test the alphabet pop-out at A, Z and #, on slow inward scrubbing and with Android animations disabled. Open the new settings page; check each section, permission status, toggle persistence, delay, accent and visible page selection. Inspect the layout at the owner's actual font/display scaling and check that the bottom command button stays reachable. Record screenshots only with owner approval and avoid private chat, credentials and media content; report any layout issues, compilation errors and APK checksum.

## 2.1.2 acceptance additions
- Check the alphabet with keyboard hidden at A, M, Z and #; verify the surrounding letters fan inward and the 76 dp preview fits without clipping. Check fast and fine scrubbing.
- Choose Compact, Medium and Large under Appearance. Confirm clock/date/battery and bar scale together, fit the available width, and persist on restart. Test battery fill at the actual charge level and while charging.
- Open Spotify page with no active session (and with access revoked if the owner agrees); confirm the body is blank, title remains actionable, and playback controls return when a session becomes active. No placeholder strings should appear. Confirm settings still exposes permission guidance.
- Repeatedly swipe header/footer forward and backward through enabled widgets; verify continuous wrap both ways. Repeat with only one page and a sparse page selection. Verify the Spotify seek bar, brightness/volume sliders and third-party widget input still work independently.
- Confirm existing personal configuration and widget bindings survive the signed in-place upgrade.

## 2.1.3 acceptance additions
- Verify Shortcuts is collapsed on fresh home and after an app launch/return. Tap header repeatedly during animations; check no clipped, stuck or invisible rows. Back closes the expanded shelf before opening search.
- With four pinned apps and distinct launcher history, verify up to four additional recent rows, no duplicate apps, pinned first, newest recent first. Disable recents and clear history in Settings; verify empty sections and the entire empty card are hidden appropriately. Pin/unpin by long press and confirm persistence across restart.
- Test compact, medium and large home info sizes, all accent colors, largest system font, motion disabled, and a tall native widget. When content exceeds viewport, the home scrolls while the search button remains fixed; verify the shelf header remains reachable. Recheck edge gestures and widget paging. Do not claim physical acceptance from source checks alone.

## 2.1.4 acceptance additions
- Verify mode, delay (250 ms default), and five-match default. Disabled mode must not auto-launch. Strict mode should retain prior confidence behavior. Aggressive launches the top eligible match; ordinary queries over the threshold stay manual. Results must remain visible beyond the threshold.
- With auto-launch temporarily disabled, select an app explicitly three times for the same ambiguous one-letter search, then switch to Adaptive and verify a learned leading result opens. Auto-launches must not strengthen associations. Reset learned searches and verify aliases remain. Exercise a custom alias, alias replacement, removal, and reserved command rejection.
- Verify countdown cancellation when typing, backspacing, tapping/holding a result, scrolling, hiding the keyboard, leaving the launcher or losing focus. Commands such as `ssh` and `mute` remain explicit-only.
- Long-press drawer and shortcut rows. Verify pin/unpin, App info, hide/unhide, aliases. Test uninstall with a disposable app and Android's confirmation; cancel if the owner has not approved actual removal. Verify no unintended app deletion and no changes to existing signing identity, widgets, or preferences.

## 2.1.5 acceptance additions
1. Run `./test.sh`, then compile/install with existing local signing key. Verify package version 2.1.5. Do not clear preferences.
2. Open launcher settings from Home and Apps. Open a nested settings dialog (e.g. size or search mode), then send Home via gesture and `adb shell input keyevent KEYCODE_HOME`. Verify all dialogs close, the home screen shows and shelf is collapsed. Repeat with auto-open search enabled, and check regular app-return behavior remains unchanged. Test also system settings search with keyboard open and Home.
3. Verify collapsed Shortcuts always visible above command search with no pins, recents disabled or empty history, all widget sizes and Compact/Large home info. Expand and scroll with four pinned and four recent apps; check no duplicate app rows, independent widget navigation, and collapse on Home. Test with large font and landscape.
4. Add an ordinary private ChatGPT project URL through Shortcuts → Add link, named CUSTODIAN. Obtain the actual authenticated project URL from the owner's browser/session; never invent or publish it, and do not create a public share link. Confirm it opens the intended project; document whether Android opens ChatGPT or the browser. Test edit/remove and process restart. Test sharing a URL from browser to Headache Launcher and Android's publisher pin shortcut flow using a supported app; verify accept, cancel, opening, and removal.
5. Tap system settings search (list/magnifier icon next to gear) on Home and Apps. Type brightness, volume, Bluetooth, eSIM, wireless debugging, VPN. Confirm keyboard focus, matching categories, explicit selection/Go only, correct page or documented fallback. Confirm no app-search learning/alias/auto-launch effects.
6. Re-run previous device acceptance (Spotify, Muse, SSH, widget binding, accent, adaptive search) and report actual compiler results, screenshots, APK hash, and any OEM intent differences.

## 2.1.6 visual acceptance
1. Run the full suite, compile with Android SDK 35, reuse the existing signing key, install in place, verify versionName 2.1.7/versionCode 217.
2. Capture actual device screenshots at all three home-info sizes and at least Amber and Ice. Check clock width, widget header/footer alignment, fixed shortcuts and search button, font scaling, and gesture navigation.
3. Check every widget page; exercise looping arrows and swipes, Spotify controls/seek, full-fit Muse avatar, SSH and the native widget. Verify inactive Spotify remains blank.
4. Test launcher settings filter with `delay`, `brightness`, `avatar`, multiple words, an unmatched query, and clear. Change a filtered option and verify the query remains when the settings screen reloads. Home must dismiss settings and nested dialogs. Android settings search remains separate.
5. Check drawer autofocus, leading result countdown and cancellation, hidden apps, aliases, app management, and alphabet scrub. Verify the motion switch and Android animator-off setting. Report screenshots, actual failures, and installed APK SHA-256; do not infer UI acceptance from Java syntax checks.

## 2.1.7 companion accent acceptance
- Use the existing imported Muse PNG (or import locally). Do not commit personal artwork.
- On the Companion page, cycle Amber, Ice, Sage, Rose, Violet and Monochrome. Confirm blue umbrella, clothes and glow track the palette, warm face/fur remain unchanged, full image fits, and transparent edges remain clean.
- Toggle Settings → Companion & workstation → Avatar follows accent off and verify original colors return; on restores the current accent. Change the imported image and ensure no stale tint. Restart and verify preferences persist.

- Verify the companion card displays Plate-Boy when Muse is selected, and the editable display name persists without changing the app binding.

## Kinetic and Harmonics 2.2.2 acceptance
1. Build with SDK 35 and run the full test.sh suite; record compile errors/fixes, installed package version 230 / 2.3.0, APK SHA256 and screenshots or screen recordings.
2. On home, tap the command glyph: ordinary keyboard-first search still works. Hold for 320 ms: seven aperture actions fan out by default. Test 5/7/9 layout choices and drag across every slot, verify selected highlight and release launches the selected action. Stationary release allows tapping; Back, outside tap and Home dismiss. Repeat rapidly and while rotating; no stuck gesture, accidental launch, or overlapping clipped targets. Configure a custom app in each slot and test persistence. Test automatic population from pins/history, searchable picker, context-menu Add to Aperture, automatic category glyph, original icon, manual icon override and all six accents. Verify no duplicate auto-filled slots when enough apps exist. Test TalkBack long-click and keyboard/DPAD access.
3. Pinch Spotify, Controls and Companion in/out, verify distinct sizes persist after page change and process restart. Check normal horizontal widget swipes, media seeking and volume/brightness sliders. Third-party widgets must not be intercepted. Test both edge gestures and launcher vertical scroll.
4. With imported Plate-Boy image, verify full image fits next to clock and in the companion widget, the separate arc reflects battery charge, all six accents work, tilt is bounded, and portrait opens Muse. Turn Persistent companion off and back on. Import a replacement, verify both surfaces refresh.
5. Drag horizontally on clock/date, verify alarm and recent apps (no fabricated timestamps); release on a recent app launches its exact component; release on an alarm opens the alarm. Return to the neutral zone and release to cancel; cancellation must restore clock without opening anything. Regular taps must retain previous actions. Verify empty alarm/history remains quiet.
6. Spotify playing/paused/disconnected: test ambient glow, touch particles, card outlines, battery accent; verify no playback data placeholder. Connect charger; effects respond. Switch off Reactive effects, activate Battery Saver, background and return, enable system Remove animations, and check no continued animation/sensor capture. Check normal search performance and frame pacing with `adb shell dumpsys gfxinfo com.custodian.field`.
7. Optional only with owner approval: enable Audio-reactive resonance from Kinetic settings and approve Android audio permission. Verify distinct bass/mid/treble response and 24-band spectrum against known test tones and music. Test all three 0–100% intensity controls, the 65–200% smoothing slider, and low-volume adaptive gain. Compare screen recordings before/after; assess actual frame pacing, fades, halo edges and brightness variation. Pause, resume, seek, change tracks, and switch Bluetooth routes. Check stale-sample fade/retry and verify changing one intensity does not change the other two. If global output Visualizer is unsupported, confirm the live mode fades to rest, with no fake beats or crashes; explicitly disabling live mode gives gentle playback breathing. Deny/revoke permission and test. No audio capture should continue when backgrounded or paused; no audio written to storage or transmitted. The manifest adds RECORD_AUDIO but feature is off by default. Do not substitute microphone recording.
8. Native calendar event scrub and automatic detection of named Android Modes are not included. Test total-silence interruption filter only as an atmosphere suppression condition, plus Battery Saver.
9. Verify all existing v2.1.7 features remain intact (settings navigation, shortcuts, avatar tint, app ranking, system settings search, native widget binding, Termux SSH). Preserve local credentials and signing key. Report actual acceptance, remaining issues, and changes made locally; do not publish private configuration.

## V2.3.0 cohesion acceptance
- Search exact voice access, capture, directions home, quiet and Bluetooth. Check that only an explicit tap/Go executes the action and that partial terms retain normal app search.
- Assign Voice Access, Navigate home and Screenshot via Voice Access to arbitrary Aperture slots; try tap and drag/release. Voice Access must be installed/enabled by the owner. Capture opens Voice Access and prompts the spoken screenshot command, not an independent global screenshot service.
- Set Homeward destination locally, connect the intended stereo, choose Car audio in settings. Verify one compact row appears for the selected audio output, not other headphones; tap or dismiss, disconnect, reconnect; verify address and car selection survive upgrade. Test fallback if Maps unavailable. No location permission or continuous background monitoring.
- Compare the spectral command ring across accents, music genres, silence, motion off and power saver. Verify no flicker, clipping or continuous animation at rest and measure device battery impact before declaring readiness.

## V2.3.1 destinations acceptance
- Set Headache as default launcher; in ChatGPT long-press a project and choose Add to home screen. Confirm the actual native pin request, expand Shortcuts → Destinations and open it. Verify the project itself opens, not merely ChatGPT or a browser. If publisher does not issue the standard request, report actual behavior without inventing a deep link.
- Long-press the destination to assign an alias and Aperture slot; verify explicit and configured auto-launch, exact destination identity, independent parent app and multiple projects, clock recents, process recreation, and upgrade persistence. Remove one project and verify other pins survive.
- Long-press an installed app → App destinations; pin a published shortcut if available. Confirm unavailable/disabled shortcuts cannot auto-launch, web links remain separate, and no app uninstallation is offered for destinations. Verify all three icon treatments and 5/7/9 layouts.


## V2.3.2 Atmosphere acceptance
- Reuse original signing key and install in place; run test.sh then install.sh. Check clock, battery, charge indication, and date with all three sizing choices and persistent companion enabled/disabled; no clipping in 12/24-hour time or enlarged Android font settings.
- Enable Weather, select a city and verify current conditions, horizontal cycling, 12-hour forecast, long-press settings, units and disable/hide. Check missing connectivity, cached data, and expiry. Confirm city selection handles identical names.
- Optional follow mode: grant approximate location, verify city-scale rounded coordinates, deny/revoke permission, return from another app, and confirm no background permission requested. On Android 26–29, follow uses recent network-provider location only.
- Enable optional weather ambience under rain/snow/fog; verify subtle animations respect reduced motion, app drawer, power saving and audio resonance. Validate on the actual Pixel; no claim of device acceptance from source tests alone.


## V2.3.3 Homeward continuity acceptance
- Connect selected car audio, verify Navigate home is visible, tap, press Home, repeat; the action must remain visible until disconnect or disablement.
- With media access granted and Maps actively navigating, verify a repeat tap reopens existing guidance without replacing it where Maps exposes a usable navigation-category action. End navigation and tap again; verify fresh home directions. Hold during active navigation to request a new route home.
- Revoke media access or enter a Maps version with no accessible navigation notification; confirm direct home directions still work, and visibility remains independent of notification state.
- Disconnect and reconnect selected stereo; verify hide/reappear and existing configuration survives in-place upgrade. No notification text logging or collection.


## V2.3.4 Ephemera and phone update
- In the existing GitHub checkout on Archdesk: git pull --ff-only origin main; ./test.sh; ./install.sh; ./setup-workstation-update.sh [optional exact adb serial]. Verify the original signing key and device selection. Run Termux SSH with the saved target as before. On phone, open Settings → System → Update Headache Launcher; confirm the SSH command runs the wrapper and no separate ZIP/Codex flow is needed. Test disconnected ADB, ambiguous devices, wrong device and dirty tracked checkout by inspection or isolated fixture, not by changing user state. Wireless debugging remains Android-controlled.
- Termux must have storage access (termux-setup-storage), allow-external-apps=true and a working noninteractive SSH key/known host. Share a disposable fixture screenshot/video to Ephemera; test copy and share, verify private staged copy opens, queue and expiry; for send, compare SHA on workstation, then assert queue only after callback success. Failed transfer must not queue original. Google Photos and other provider URIs may not expose a MediaStore original: preserve those originals, show result.
- With user-approved photo/video permission, enable screenshot/recording retention; test expired vs fresh screenshot, normal Camera photo, favorite, Keep, modified file, unknown URI, and one batch Android trash confirmation. Use disposable fixture media, not existing personal photos. Only enable automatic trash with the owner's explicit choice and Media management access; verify expiry threshold and undo via Android trash.
- Capture from Aperture Scratch Camera; check original stays outside gallery, can be copied/shared/explicitly saved. Test camera cancellation and activity recreation. Check selected rows, sliders, switches, text inputs and list dialogs in each accent; Android-owned system permission and trash dialogs are not themed.


## V2.3.5 Resonance: Motion acceptance
- Connect selected Homeward stereo with launcher visible and while another app is foreground. Return home; Spotify is selected once, provided its page is enabled. Swipe to another widget and verify no forced return while connected. Disconnect/reconnect and verify one new focus. Other headphones, a hidden Spotify page and disabled focus should not cause switching. No music auto-start.
- Compare music with glow 0/20/60, motion 100, spectrum 80, smoothing 35/65/100/200. Verify readable clock and cards, visible bass displacement/mid wave/treble shimmer, no continuous high wash, no hard flashes. With live audio enabled, silence must settle; check low-power and reduce-motion behavior.
- Check persistent companion battery arc stays correct and the audio pulse doesn't change the battery fraction. Verify via actual Pixel screenshots and user playback; pure signal tests are not a substitute for visual review.
