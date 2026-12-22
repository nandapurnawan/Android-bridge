#!/data/data/com.termux/files/usr/bin/bash
set -u

section() { printf "\n== %s ==\n" "$1"; }
check_cmd() {
  if command -v "$1" >/dev/null 2>&1; then
    printf "[OK] %s: %s\n" "$1" "$(command -v "$1")"
  else
    printf "[MISSING] %s\n" "$1"
  fi
}

section "Termux environment"
printf "PREFIX=%s\n" "${PREFIX:-unknown}"
printf "HOME=%s\n" "${HOME:-unknown}"
printf "SHELL=%s\n" "${SHELL:-unknown}"
check_cmd python
check_cmd git
check_cmd node
check_cmd rish

section "Python"
if command -v python >/dev/null 2>&1; then
  python --version 2>&1
fi

section "Shizuku / rish"
if command -v rish >/dev/null 2>&1; then
  printf "Running read-only identity check...\n"
  if rish -c id 2>&1; then
    printf "[OK] rish command executed. Confirm the identity is Android shell (uid=2000).\n"
  else
    printf "[ERROR] rish could not execute. Check that Shizuku is running and Termux is authorized.\n"
  fi

  printf "\nAndroid release: "
  rish -c 'getprop ro.build.version.release' 2>&1 || true
  printf "Device model: "
  rish -c 'getprop ro.product.model' 2>&1 || true
else
  printf "[SKIP] rish is not available in PATH.\n"
fi

section "Storage"
df -h "$HOME" 2>&1 || true

section "Result"
printf "Diagnostics complete. No packages or settings were changed.\n"
