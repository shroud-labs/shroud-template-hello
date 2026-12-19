#!/usr/bin/env bash
# Protects the default branch of a Shroud project repo on GitHub:
#   - changes reach main only through pull requests (no direct pushes, no force pushes, no deletion)
#   - the "CI passed" check must be green and the branch up to date before merging
#   - admins follow the same rules
# Usage: scripts/protect-main.sh <owner>/<repo>    (needs `gh` logged in with admin rights on the repo)
set -euo pipefail

repo="${1:?usage: $0 <owner>/<repo>}"
branch="$(gh api "repos/$repo" --jq .default_branch)"

gh api --method PUT "repos/$repo/branches/$branch/protection" --input - <<JSON
{
  "required_status_checks": { "strict": true, "contexts": ["CI passed"] },
  "enforce_admins": true,
  "required_pull_request_reviews": {
    "required_approving_review_count": 0,
    "dismiss_stale_reviews": false,
    "require_code_owner_reviews": false
  },
  "restrictions": null,
  "required_linear_history": true,
  "allow_force_pushes": false,
  "allow_deletions": false,
  "required_conversation_resolution": false
}
JSON

echo "Protected $repo@$branch: PRs only, required check \"CI passed\"."
