# CUSTODIAN Launcher 2.0.2 — Icon-first & alphabet scrub
A native Java Android HOME application. Graphite, restrained amber, large clock and date, a live battery strip, up to four pinned applications, and a search-first application drawer. No third-party libraries, network permission, ads, analytics, root, or paid widgets. It changes only the default launcher and installs its own package. V1 utilities are untouched.

## What changed in 2.0.2
- Removed Home/Apps headings, battery label, search prompt and permanent gesture hints. Clock, date, battery percentage, app names, result count and opening status remain. Search, back, settings, clear, battery and diamond are drawn line icons with accessible labels on controls. App icons are gently desaturated for recognition without overpowering the palette.
- Short fade/slide transitions, touch ripples, a live magnifying alphabet rail and letter-preview pop animation. Animations respect Android's disabled animator setting; haptics respect system settings.
- Hide the keyboard to expose the A–Z/# rail. Drag along it for fast browsing; drag left into the list while holding to engage fine selection (at least 25 dp per letter), then move vertically. Slide back to the rail for fast browsing again. The enlarged letter preview follows the selected section; unavailable letters jump to the next available section (or last previous section if needed). Non-Latin and numeric names are grouped under #; accented Latin initial letters map to A–Z. The first rail touch clears any active search filter so all apps are available. The rail never launches apps. Closing the keyboard cancels pending auto-launch. Tap a result to open it. Accessibility scroll/adjust actions and arrow keys also support letter browsing.
- Same package ID, signing key location, preferences, theme and fuzzy ranking as 2.0.1; install using the same Arch account to preserve favorites and preferences.

## Install on Arch
Connect your unlocked Pixel and authorize USB debugging. Extract the ZIP, open its directory, and run:

```sh
sudo pacman -S --needed android-tools jdk-openjdk curl unzip zip
./install.sh
```

The script uses an existing SDK if available. Otherwise it downloads Google's pinned command-line tools, checks their SHA-256, offers SDK license acceptance, and installs Android SDK 35 and Build Tools 35.0.0. It builds a native APK, signs it with a new local key (saved under `~/.local/share/custodian-launcher`, or XDG_DATA_HOME), verifies the signature and installs it through ADB. It tries to set the HOME activity; if Android refuses, choose CUSTODIAN Launcher in Settings > Apps > Default apps > Home app. The APK remains at `build/CUSTODIAN-Launcher-v2.0.2.apk`. Keep the local signing key and password to install subsequent updates without clearing launcher preferences. For build without a phone: `./install.sh --build-only`.

## Interaction
- Home: tap clock/the search icon, or swipe up over the home screen, to open the keyboard-focused app drawer.
- Type an app name, prefix or typo. Results are ranked immediately. After 650 ms of no edits, a sufficiently strong and distinct top result opens automatically. Ambiguous matches never auto-launch. Backspacing cancels auto-launch; tapping a result or pressing keyboard Go opens it explicitly. Example: `chr` may launch Chrome, `ca` will remain ambiguous between Calendar and Camera, `chorme` can match Chrome. Actual results depend on installed apps.
- Hold a result to pin/unpin it; up to four favorites. Hold a home favorite to unpin.
- Settings gear: toggle auto-launch, choose 350/650/1000 ms delay, optionally open the keyboard immediately on every home entry, or switch home apps. Default leaves the home screen clean and opens the keyboard upon entering the drawer.
- The existing system keyboard, system navigation, status icons and Quick Settings remain Android-controlled. Search covers launchable apps in the current user profile; work/private profiles, app shortcuts, notification badges, widgets, and system recents integration are not implemented.

## Rollback
`./restore.sh` attempts to restore the previously resolved HOME component for this device/user. `./restore.sh --remove` also removes CUSTODIAN Launcher after successful restoration. If Android does not permit the change, pick your previous launcher in Settings > Apps > Default apps > Home app; then optionally uninstall CUSTODIAN Launcher from Settings. No other apps are removed. This does not undo the separate v1 package.

## Validation and limitations
`./test.sh` runs 13 pure-Java ranking assertions, 49 alphabet-index assertions (including fine/coarse selection and missing letters), and shell syntax checks. The manifest and resource XML were also parsed successfully. The authoring environment lacks Android SDK/build tools and network access, so Android compilation, APK signing, native UI execution and device installation were not tested there. This archive is complete source plus a local APK build/install pipeline, not a precompiled APK. Target API 34, compile API 35, min API 26; physical Pixel 11 behavior (including gesture animation and IME) remains unverified. SDK acquisition requires internet and user license acceptance. No root or OEM unlock.
