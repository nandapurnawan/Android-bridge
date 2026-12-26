#!/data/data/com.termux/files/usr/bin/bash
# Jovi Agent local capability CLI.
# Deliberately allow-listed: no arbitrary shell, eval, or user-supplied command execution.
set -eu

say() { printf '%s\n' "$*"; }
has() { command -v "$1" >/dev/null 2>&1; }

usage() {
  cat <<'EOF'
Jovi Agent — Termux capability gateway

Usage:
  bash termux/jovi-agent.sh status
  bash termux/jovi-agent.sh device
  bash termux/jovi-agent.sh battery
  bash termux/jovi-agent.sh storage
  bash termux/jovi-agent.sh help

Only read-only, allow-listed operations are exposed.
EOF
}

device_info() {
  if has rish; then
    say "Provider: Shizuku/rish"
    printf 'Android release: '
    rish -c 'getprop ro.build.version.release' 2>/dev/null || say "unavailable"
    printf 'Device model: '
    rish -c 'getprop ro.product.model' 2>/dev/null || say "unavailable"
    printf 'ABI: '
    rish -c 'getprop ro.product.cpu.abi' 2>/dev/null || say "unavailable"
  else
    say "Shizuku/rish: unavailable (basic Termux mode)"
    if has getprop; then
      printf 'Android release: '; getprop ro.build.version.release || true
      printf 'Device model: '; getprop ro.product.model || true
      printf 'ABI: '; getprop ro.product.cpu.abi || true
    else
      say "Android properties unavailable."
    fi
  fi
}

battery_info() {
  if has termux-battery-status; then
    termux-battery-status
  else
    say "Termux:API battery command is missing."
    say "Install the Termux:API app from the same trusted source as Termux,"
    say "then install the termux-api package inside Termux."
    return 2
  fi
}

storage_info() {
  df -h "${HOME:-.}"
}

status_info() {
  say "=== Jovi Agent / Termux status ==="
  printf 'Termux prefix: %s\n' "${PREFIX:-unknown}"
  printf 'Architecture: %s\n' "$(uname -m 2>/dev/null || printf unknown)"
  printf 'Python: '; if has python; then python --version 2>&1; else say "missing"; fi
  printf 'Git: '; if has git; then git --version; else say "missing"; fi
  printf 'Termux:API: '; if has termux-battery-status; then say "available"; else say "not detected"; fi
  printf 'Shizuku/rish: '; if has rish; then say "available"; else say "not detected"; fi
  say "No settings or files were changed."
}

case "${1:-help}" in
  status)  status_info ;;
  device)  device_info ;;
  battery) battery_info ;;
  storage) storage_info ;;
  help|-h|--help) usage ;;
  *) say "Unknown capability. Arbitrary commands are not accepted."; usage; exit 64 ;;
esac
