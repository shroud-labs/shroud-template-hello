#!/usr/bin/env bash
# Points git at .githooks/ so the pre-commit secret scan runs on every local commit.
set -euo pipefail
cd "$(git rev-parse --show-toplevel)"
chmod +x .githooks/*
git config core.hooksPath .githooks
echo "Git hooks enabled (.githooks/pre-commit runs scripts/secret-scan.py --staged)."
