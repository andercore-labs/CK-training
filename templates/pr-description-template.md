# [TICKET-KEY] — [Short summary, ≤70 chars]

## What

<!-- One paragraph: what this PR adds or fixes. No bullet lists here — prose only. -->

## Why

<!-- One sentence: the business/technical reason. Link to Jira. -->

Closes [TICKET-KEY](https://impetusde.atlassian.net/browse/TICKET-KEY)

## Changes

<!-- Bullet list of files changed and what changed in each -->
- `path/to/File.java` — Added `methodName()` with X behaviour
- `path/to/OtherFile.java` — Updated `existingMethod()` to Y

## Test Plan

<!-- How a reviewer can verify this works. Be specific. -->
- [ ] Run `./mvnw test` — all N tests pass
- [ ] `curl` the endpoint manually with valid and invalid inputs
- [ ] Check that existing `GET /path/{id}` still returns 200

## Notes for Reviewer

<!-- Anything non-obvious: design decision rationale, what was NOT changed intentionally, follow-up tickets -->
