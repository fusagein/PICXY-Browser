#!/usr/bin/env bash
# PICXY Browser — Phase 1 pipeline stages.
# Runs INSIDE the MozillaBuild bash on the GitHub Windows runner.
# usage: phase1.sh apply|build|verify
set -euo pipefail

WORK="${WORK:-/d/picxy-work}"
SRC="$WORK/firefox"
STAGE="${1:?usage: phase1.sh apply|build|verify}"

# --- locate MozillaBuild: honor MB_ROOT from the workflow, else search $WORK ---
MB_ROOT="${MB_ROOT:-}"
if [ -z "$MB_ROOT" ] || [ ! -d "$MB_ROOT" ]; then
  MB_ROOT=""
  s=$(find "$WORK" -maxdepth 3 -name start-shell.bat 2>/dev/null | head -1 || true)
  [ -n "$s" ] && MB_ROOT="$(dirname "$s")"
fi
if [ -z "$MB_ROOT" ] || [ ! -d "$MB_ROOT" ]; then
  echo "FATAL: MozillaBuild not found (MB_ROOT='${MB_ROOT:-}' and nothing under $WORK)"
  exit 1
fi
echo "MozillaBuild: $MB_ROOT"
for c in "$MB_ROOT/python3" "$MB_ROOT/python"; do
  if [ -d "$c" ]; then export PATH="$c:$PATH"; break; fi
done
# MozillaBuild's bash --login rebuilds PATH and drops the runner's tools —
# re-add git (needed for the apply report) and rust/cargo (needed by mach).
for g in "/c/Program Files/Git/cmd" "/c/Program Files/Git/bin" \
         "$MB_ROOT/git/cmd" "$MB_ROOT/mingw64/bin" "$MB_ROOT/usr/bin"; do
  [ -d "$g" ] && PATH="$g:$PATH"
done
for r in "$HOME/.cargo/bin" "/c/Users/runneradmin/.cargo/bin" "/c/Users/$USERNAME/.cargo/bin"; do
  [ -d "$r" ] && PATH="$r:$PATH"
done
export PATH
command -v git >/dev/null 2>&1 && echo "git: $(git --version)" || echo "WARN: git still not on PATH"
command -v rustc >/dev/null 2>&1 && echo "rustc: $(rustc --version)" || echo "WARN: rustc not on PATH (mach may bootstrap or fail)"
command -v python >/dev/null 2>&1 && python --version || echo "WARN: python not on PATH"

case "$STAGE" in
apply)
  echo "== PICXY layer: branding / privacy defaults / chrome theme / icons =="
  cd "$SRC"
  BRAND="$SRC/browser/branding/unofficial"
  [ -d "$BRAND" ] || { echo "FATAL: branding dir missing: $BRAND"; exit 1; }

  # 1) product identity in branding application.ini
  for ini in application.ini application.ini.in; do
    f="$BRAND/$ini"
    [ -f "$f" ] || continue
    sed -i -E \
      -e 's/^Name=.*/Name=PICXY Browser/' \
      -e 's/^ShortName=.*/ShortName=PICXY/' \
      -e 's/^LongName=.*/LongName=PICXY Browser/' \
      -e 's/^Vendor=.*/Vendor=PICXY/' \
      -e 's/^ID=.*/ID=picxy@picxy.browser/' \
      "$f"
    echo "patched identity: $f"
  done

  # 2) PICXY icons (best effort — never blocks the build)
  python -m pip --version >/dev/null 2>&1 || python -m ensurepip --upgrade >/dev/null 2>&1 || true
  if ! python -c 'import PIL' >/dev/null 2>&1; then
    python -m pip install --quiet pillow || echo "::warning::pillow install failed"
  fi
  if python -c 'import PIL' >/dev/null 2>&1; then
    python "$WORK/scripts/gen-icons.py" "$(cd "$BRAND" && pwd -W)" || echo "::warning::icon generation failed"
  else
    echo "::warning::Pillow unavailable; upstream icons kept"
  fi

  # 3) privacy & product default preferences (SPEC §26–33)
  APPF="$SRC/browser/app/profile/firefox.js"
  if [ -f "$APPF" ] && ! grep -q 'PICXY-BEGIN' "$APPF"; then
    { printf '\n# ===== PICXY-BEGIN =====\n'
      cat "$WORK/picxy/privacy/picxy-defaults.js"
      printf '# ===== PICXY-END =====\n'; } >> "$APPF"
    echo "privacy defaults appended: $APPF"
  else
    echo "::warning::firefox.js missing or already patched"
  fi

  # 4) monochrome chrome theme (SPEC §6–8)
  CSS="$WORK/picxy/native-ui/theme/picxy-chrome.css"
  THEME=""
  for c in browser-shared.css browser.css general.css tabs.css; do
    f="$SRC/browser/themes/shared/$c"
    [ -f "$f" ] && THEME="$f" && break
  done
  if [ -z "$THEME" ]; then
    THEME=$(grep -rl -e 'navigator-toolbox' -e 'TabsToolbar' \
      "$SRC/browser/themes/shared" --include='*.css' 2>/dev/null | head -1 || true)
  fi
  if [ -n "$THEME" ] && [ -f "$THEME" ] && ! grep -q 'PICXY-CHROME-BEGIN' "$THEME"; then
    cat "$CSS" >> "$THEME"
    echo "chrome theme appended: $THEME"
  else
    echo "::warning::chrome theme target not found (checked browser-shared.css + grep fallback)"
  fi

  { echo "== PICXY apply report =="
    echo "-- changed files --"
    git -C "$SRC" status --short
    echo
    echo "-- diffstat --"
    git -C "$SRC" diff --stat
  } > "$WORK/apply-report.txt" 2>&1 || echo "::warning::apply report generation had issues"
  cat "$WORK/apply-report.txt" 2>/dev/null || true
  ;;

build)
  cd "$SRC"
  export MOZ_BUILD_JOBS="${MOZ_BUILD_JOBS:-2}"
  echo "MOZ_BUILD_JOBS=$MOZ_BUILD_JOBS"
  echo "objdir: $SRC/obj-* (mach default)"
  # tee keeps the head and tail of the log visible even if GitHub truncates the middle
  ./mach build 2>&1 | tee "$WORK/build.log"
  ;;

verify)
  OUT="$WORK/version.txt"
  cd "$SRC/dist/bin" || { echo "FATAL: dist/bin missing (build did not produce output)"; exit 1; }
  {
    echo "== verify =="
    ls -la firefox.exe || true
    echo "-- firefox.exe --version (headless) --"
    timeout 180 env MOZ_HEADLESS=1 ./firefox.exe --version || echo "version_exit=$?"
  } > "$OUT" 2>&1 || true
  [ -f "$SRC/dist/bin/firefox.exe" ] || { cat "$OUT"; echo "FATAL: firefox.exe missing"; exit 1; }
  cat "$OUT"
  ;;

*)
  echo "unknown stage: $STAGE"
  exit 2
  ;;
esac

echo "== stage '$STAGE' done =="
