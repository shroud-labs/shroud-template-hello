# Keeping secrets out of this repository

This repository is **public**. Anything committed, even for one commit, can be copied by anyone, and bots
watch public GitHub for leaked keys within minutes. Secrets (API keys, tokens, passwords, keystores, Firebase
config, service account files) live only in **Settings → Secrets and variables → Actions**. See
[`CI.md`](CI.md) for the list.

## Four layers

| Layer | Where | Catches |
|---|---|---|
| `.gitignore` | repo root | secret files (`local.properties`, `.env`, `*.jks`, `google-services.json`, `*.p8`, ...) before they are staged |
| Secret scan | `scripts/secret-scan.py` with rules in `scripts/secret-patterns.json` | secret-looking values in added lines, and forbidden files even when forced past `.gitignore` |
| CI | `Secret scan` job in `ci.yml`, part of the required `CI passed` check | every commit of a pull request, plus all tracked files |
| GitHub push protection | repo settings | known token formats, rejected by GitHub at `git push` |

Shroud runs the same rules (`secret-patterns.json`) before every commit it makes, so its commits never
contain a match.

## Scan locally

```bash
python3 scripts/secret-scan.py --staged        # what you are about to commit
python3 scripts/secret-scan.py --all           # every tracked file
python3 scripts/secret-scan.py --range main..HEAD
scripts/install-hooks.sh                       # run the --staged scan on every git commit
scripts/test-secret-scan.sh                    # self-test: fake keys must be caught
```

Findings show the file, line, rule and only the first characters of the value. Exit code 1 blocks the
commit or fails CI.

**False positive?** Don't paste the value somewhere else to dodge the rule. Read it from configuration
instead: CI secrets in workflows, `System.getenv` in build scripts, a backend for runtime values. A
placeholder without digits (`"YOUR_API_KEY"`) does not trigger the generic rule.

## Turn on GitHub push protection

Needs `gh` with admin rights on the repo:

```bash
scripts/enable-secret-scanning.sh <owner>/<repo>
```

By hand: **Settings → Advanced Security** (or *Code security*) → enable **Secret Protection** / *Secret
scanning* and **Push protection**. Both are free for public repositories.

## If a secret was pushed

1. **Revoke or rotate it first**, at the service that issued it. Deleting the commit is not enough: the
   repo is public and the value may already be copied.
2. Remove it from the code and read it from a CI secret or a backend instead.
3. Open a pull request with the fix. Rewriting history is optional once the secret is revoked, and `main`
   does not allow force pushes.
