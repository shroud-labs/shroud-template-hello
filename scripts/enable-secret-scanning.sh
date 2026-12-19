#!/usr/bin/env bash
# Turns on GitHub secret scanning and push protection for a repo.
# Usage: scripts/enable-secret-scanning.sh <owner>/<repo>   (needs gh with admin rights)
set -euo pipefail
repo="${1:?usage: $0 <owner>/<repo>}"
gh api -X PATCH "repos/$repo" --input - >/dev/null <<'JSON'
{
  "security_and_analysis": {
    "secret_scanning": { "status": "enabled" },
    "secret_scanning_push_protection": { "status": "enabled" }
  }
}
JSON
gh api "repos/$repo" --jq '.security_and_analysis'
