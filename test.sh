#!/usr/bin/env bash
set -euo pipefail
cd -- "$(dirname -- "${BASH_SOURCE[0]}")"
TMP=$(mktemp -d); trap 'rm -rf "$TMP"' EXIT
javac -d "$TMP" src/com/custodian/field/SearchRank.java src/com/custodian/field/AlphabetIndex.java tests/SearchRankTest.java tests/AlphabetIndexTest.java src/com/custodian/field/HomeState.java tests/HomeStateTest.java src/com/custodian/field/WidgetPages.java tests/WidgetPagesTest.java
java -cp "$TMP" SearchRankTest
java -cp "$TMP" com.custodian.field.AlphabetIndexTest
java -cp "$TMP" com.custodian.field.HomeStateTest
java -cp "$TMP" com.custodian.field.WidgetPagesTest
javac -d "$TMP" src/com/custodian/field/ReactiveLogic.java tests/ReactiveLogicTest.java
java -cp "$TMP" com.custodian.field.ReactiveLogicTest
javac -d "$TMP" src/com/custodian/field/PresentationMath.java tests/PresentationMathTest.java
java -cp "$TMP" com.custodian.field.PresentationMathTest
javac -d "$TMP" src/com/custodian/field/HomeInfoSize.java tests/HomeInfoSizeTest.java
java -cp "$TMP" com.custodian.field.HomeInfoSizeTest
bash -n install.sh
bash -n restore.sh
javac -d "$TMP" src/com/custodian/field/SearchRank.java src/com/custodian/field/ReactiveLogic.java src/com/custodian/field/AdaptiveSearch.java tests/AdaptiveSearchTest.java
java -cp "$TMP" com.custodian.field.AdaptiveSearchTest
javac -d "$TMP" src/com/custodian/field/SearchRank.java src/com/custodian/field/SettingsIndex.java src/com/custodian/field/ShortcutLinks.java tests/SettingsShortcutTest.java
java -cp "$TMP" com.custodian.field.SettingsShortcutTest
javac -d "$TMP" src/com/custodian/field/SearchRank.java src/com/custodian/field/SettingsFilter.java tests/SettingsFilterTest.java
java -cp "$TMP" com.custodian.field.SettingsFilterTest
javac -d "$TMP" src/com/custodian/field/HomeState.java src/com/custodian/field/AvatarAccent.java tests/AvatarAccentTest.java
java -cp "$TMP" com.custodian.field.AvatarAccentTest
javac -d "$TMP" src/com/custodian/field/ApertureIcons.java src/com/custodian/field/KineticMath.java tests/KineticMathTest.java
java -cp "$TMP" com.custodian.field.KineticMathTest
javac -d "$TMP" src/com/custodian/field/ApertureIcons.java src/com/custodian/field/KineticMath.java src/com/custodian/field/ResonanceSignal.java tests/KineticRefinementTest.java
java -cp "$TMP" com.custodian.field.KineticRefinementTest
javac -d "$TMP" src/com/custodian/field/ApertureIcons.java src/com/custodian/field/KineticMath.java tests/ApertureExpansionTest.java
java -cp "$TMP" com.custodian.field.ApertureExpansionTest
javac -d "$TMP" src/com/custodian/field/FrequencyResponse.java tests/FrequencyResponseTest.java
java -cp "$TMP" com.custodian.field.FrequencyResponseTest
javac -d "$TMP" src/com/custodian/field/ContextActionPolicy.java src/com/custodian/field/ReactiveLogic.java tests/ContextActionPolicyTest.java
java -cp "$TMP" com.custodian.field.ContextActionPolicyTest
javac -d "$TMP" src/com/custodian/field/DestinationKey.java src/com/custodian/field/ReactiveLogic.java src/com/custodian/field/SearchRank.java src/com/custodian/field/AdaptiveSearch.java tests/DestinationKeyTest.java
java -cp "$TMP" com.custodian.field.DestinationKeyTest
javac -d "$TMP" src/com/custodian/field/WeatherLogic.java tests/WeatherLogicTest.java
java -cp "$TMP" com.custodian.field.WeatherLogicTest
javac -d "$TMP" src/com/custodian/field/EphemeraLogic.java src/com/custodian/field/ReactiveLogic.java tests/EphemeraLogicTest.java
java -cp "$TMP" com.custodian.field.EphemeraLogicTest
bash -n setup-workstation-update.sh
javac -d "$TMP" src/com/custodian/field/CarFocusPolicy.java tests/CarFocusPolicyTest.java
java -cp "$TMP" com.custodian.field.CarFocusPolicyTest

javac -d "$TMP" src/com/custodian/field/InstinctRank.java src/com/custodian/field/InstinctUtility.java tests/InstinctTest.java
java -cp "$TMP" com.custodian.field.InstinctTest

javac -d "$TMP" src/com/custodian/field/IdentityPolicy.java tests/IdentityPolicyTest.java
java -cp "$TMP" com.custodian.field.IdentityPolicyTest
