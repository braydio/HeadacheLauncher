#!/usr/bin/env bash
set -euo pipefail
cd -- "$(dirname -- "${BASH_SOURCE[0]}")"
TMP=$(mktemp -d); trap 'rm -rf "$TMP"' EXIT
javac -d "$TMP" src/com/custodian/field/SearchRank.java src/com/custodian/field/AlphabetIndex.java tests/SearchRankTest.java tests/AlphabetIndexTest.java
java -cp "$TMP" SearchRankTest
java -cp "$TMP" com.custodian.field.AlphabetIndexTest
bash -n install.sh
bash -n restore.sh
