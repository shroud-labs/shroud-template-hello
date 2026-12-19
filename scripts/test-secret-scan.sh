#!/usr/bin/env bash
# Self-test for scripts/secret-scan.py: commits fake secrets into a throwaway repo
# and checks that every scan mode catches them, and that clean code passes.
# Fake values are assembled at runtime so this file never contains a literal secret.
set -euo pipefail

here="$(cd "$(dirname "$0")" && pwd)"
work="$(mktemp -d)"
trap 'rm -rf "$work"' EXIT

cd "$work"
git init -q -b main .
git config user.email test@example.invalid
git config user.name test
mkdir scripts
cp "$here/secret-scan.py" "$here/secret-patterns.json" scripts/
scan() { python3 scripts/secret-scan.py "$@"; }

fail=0
expect() { # expect <exit code> <label> <scan args...>
  local want="$1" label="$2"; shift 2
  local out got=0
  out="$(scan "$@" 2>&1)" || got=$?
  if [ "$got" != "$want" ]; then
    echo "FAIL $label: exit $got, expected $want"; echo "$out"; fail=1
  else
    echo "ok   $label"
  fi
}

# Clean baseline, including look-alikes that must not trigger.
cat > Clean.kt <<'EOF'
const val TOKEN_HEADER = "Authorization"
val apiKey: String = System.getenv("API_KEY") ?: ""
val passwordHint = "Use at least 12 characters"
val docs = "https://example.com/docs/api-keys"
EOF
touch .env.example
git add -A && git commit -qm base
expect 0 "clean repo --all" --all

r() { LC_ALL=C tr -dc "$1" </dev/urandom | head -c "$2"; }
up="A-Z0-9"; an="A-Za-z0-9"

cat > Leak.kt <<EOF
val awsKey = "AKIA$(r "$up" 16)"
val gh = "ghp_$(r "$an" 36)"
val claude = "sk-ant-api03-$(r "$an" 40)"
val firebase = "AIza$(r "$an" 35)"
const val API_SECRET = "$(r a-z 12)$(r 0-9 12)"
val db = "postgres://admin:$(r "$an" 12)@db.example.com/app"
EOF
printf -- '-----BEGIN %s-----\n%s\n' "OPENSSH PRIVATE KEY" "$(r "$an" 60)" > notes.txt
git add Leak.kt notes.txt
expect 1 "staged fake keys" --staged
report="$(scan --staged 2>/dev/null || true)"
for id in aws-access-key-id github-token anthropic-api-key google-api-key generic-secret-assignment url-credentials private-key; do
  case "$report" in *": $id:"*) ;; *) echo "FAIL rule $id not reported"; fail=1 ;; esac
done
case "$report" in *ghp_[A-Za-z0-9][A-Za-z0-9][A-Za-z0-9][A-Za-z0-9][A-Za-z0-9]*) echo "FAIL value printed unredacted"; fail=1 ;; esac
echo "$report"
git commit -qm leak
expect 1 "committed fake keys --range" --range main~1..main
expect 1 "committed fake keys --all" --all

# Secret added, then removed in a later commit: still caught in the range.
git rm -q Leak.kt notes.txt && git commit -qm "remove leak"
expect 0 "after removal --all" --all
expect 1 "history still has it --range" --range main~2..main

# Forbidden files, even when forced past .gitignore.
echo "storePassword=x" > keystore.properties
echo '{}' > google-services.json
head -c 64 /dev/urandom > release.jks
git add -f keystore.properties google-services.json release.jks
expect 1 "forbidden files staged" --staged
git commit -qm files
expect 1 "forbidden files --range" --range main~1..main

[ "$fail" = 0 ] && echo "secret-scan self-test passed" || { echo "secret-scan self-test FAILED"; exit 1; }
