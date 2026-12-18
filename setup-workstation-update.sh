#!/usr/bin/env bash
# Run once on the workstation from the actual HeadacheLauncher Git checkout.
set -euo pipefail
cd -- "$(dirname -- "${BASH_SOURCE[0]}")"
repo=$(git rev-parse --show-toplevel)
[[ "$(git remote get-url origin)" =~ (github\.com[:/]braydio/HeadacheLauncher)(\.git)?$ ]] || { echo "Wrong origin"; exit 1; }
serial=${1:-}
mkdir -p "$HOME/.local/bin" "$HOME/.config/headache-launcher"
printf '%s\n' "$repo" > "$HOME/.config/headache-launcher/repo"
printf '%s\n' "$serial" > "$HOME/.config/headache-launcher/adb-serial"
cat > "$HOME/.local/bin/headache-update" <<'SCRIPT'
#!/usr/bin/env bash
set -euo pipefail
exec 9>"$HOME/.config/headache-launcher/update.lock"
flock -n 9 || { echo "An update is already running"; exit 1; }
repo=$(cat "$HOME/.config/headache-launcher/repo")
serial=$(cat "$HOME/.config/headache-launcher/adb-serial")
cd -- "$repo"
[[ "$(git branch --show-current)" == main ]] || { echo "Checkout main first"; exit 1; }
[[ -z "$(git status --porcelain --untracked-files=no)" ]] || { echo "Tracked local changes; not updating"; exit 1; }
git pull --ff-only origin main
[[ "$(git rev-parse HEAD)" == "$(git rev-parse origin/main)" ]] || { echo "Local main differs from origin/main; not installing"; exit 1; }
if [[ -n "$serial" ]]; then
  [[ "$serial" != *:* ]] || adb connect "$serial"
  export ANDROID_SERIAL="$serial"
else
  mapfile -t devices < <(adb devices | awk '$2=="device"{print $1}')
  [[ ${#devices[@]} == 1 ]] || { echo "Connect exactly one authorized Pixel or configure its ADB serial"; exit 1; }
  export ANDROID_SERIAL="${devices[0]}"
fi
model=$(adb shell getprop ro.product.model | tr -d '\r')
[[ "$model" == *Pixel* ]] || { echo "Refusing non-Pixel target: $model"; exit 1; }
./test.sh
./install.sh
SCRIPT
chmod 700 "$HOME/.local/bin/headache-update"
echo "Ready. From your phone: Headache Settings → System → Update Headache Launcher."
echo "Keep ADB paired and reachable; rerun this setup with the current adb serial if the endpoint changes."
