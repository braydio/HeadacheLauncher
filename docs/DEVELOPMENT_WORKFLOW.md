# Development workflow

1. Select a release specification and feature ID; record scope and dependencies.
2. Develop on an isolated release branch/worktree. Keep main stable.
3. Update feature status, tests and changelog with implementation. Distinguish planned, partial, source implemented, qualified and accepted.
4. Run ./test.sh and ./install.sh --build-only using platform 35 and build-tools 35.0.0. Verify SDK availability and licenses. Existing user-owned SDK may be selected at ~/.local/share/custodian-android-sdk.
5. Use existing signing key and package com.custodian.field. Install via authorized USB ADB; preserve data. Existing workstation updater remains supported.
6. Record exact commit, test results, APK identity, device results, defects and explicit deferrals. Verify prior features including Spotify, search, gestures, widgets and settings.
7. Obtain owner acceptance before merging main. Do not equate source inspection with native compilation or device validation.

Owner handles signing/building or delegates to Codex. Documentation and source changes may be prepared remotely. Never commit credentials or signing material.
