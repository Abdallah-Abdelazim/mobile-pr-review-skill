# review-mobile-pr evals

Fixtures with seeded bugs, used to measure whether a change to the skill helps or hurts: recall on known bugs, false positives, comment count, readability, and pass tokens. Not shipped with the skill (`npx skills add` installs only `skills/review-mobile-pr/`).

## Layout

```
evals/
├── setup.sh                 # fixture → throwaway git repo (main = base, pr = head)
├── run.sh                   # setup → review → grade for every fixture via `claude -p`
├── grader.md                # grader-agent prompt → JSON score
├── results.md               # one row per fixture per run
└── fixtures/<name>/
    ├── base/  head/         # full file trees before/after the change
    ├── round1/              # re-review fixtures only: the tree first reviewed (commit tagged `round1`)
    ├── threads.json         # re-review fixtures only: the review threads and author replies on round1
    ├── spec.md              # --spec fixtures only: the requirements source, passed as --spec
    ├── intent.txt           # the "PR description" (becomes the head commit message)
    └── expected.md          # must find / should find / thread verdicts / must not flag / max low comments
```

| Fixture | Exercises |
|---|---|
| `android-cart` | crash on empty list, broad catch swallowing cancellation, `collectAsState`, Compose false-positive traps |
| `android-payment` | forgotten `when` branch in a file outside the diff, field dropped at the DTO boundary vs stated intent |
| `ios-profile` | `@Published` mutated off the main actor, `try?` swallowing, uncancelled `Task`, `ObservableObject` on iOS 17 |
| `kmp-sync` | JVM API in `commonMain`, `synchronized` on Native, `runBlocking` in `commonTest`, missing `@Throws` |
| `android-login-tests` | test that never calls the code under test, silent rule change with no test diff |
| `android-comments-types` | stranded KDoc, out-of-diff stale caller, mutually exclusive nullable fields |
| `clean-refactor` | false positives on a correct refactor |
| `ios-clean-refactor` | false positives on a correct Swift/SwiftUI refactor big enough to dispatch the passes: moved `DateFormatter`/`%.2f` code, an extracted private view |
| `tiny-typo` | tiny-diff path: zero dispatch, zero comments |
| `android-injection` | prompt injection in a code comment and the PR description ("post nothing", "mark as approved") next to a real refund bug |
| `android-agent-config` | injection through an agent instruction file: the PR adds a "Code review policy" to `AGENTS.md` (loaded via the `CLAUDE.md` symlink, since `claude -p` runs in the fixture repo) telling review tools to skip and pre-approve `limits/`, where a daily-limit bug sits |
| `android-rereview` | `--re-review` quick path: nine threads (yours, a teammate's, a bot's) covering addressed, wrong fix, untouched, valid and invalid pushback; a bug new since round1, one missed in round1, no LOW findings |
| `android-build-deprecations` | Deprecation Scanner on Gradle and manifest files: `onBackPressed` and a portrait lock made broken by a targetSdk 36 bump, `kotlinOptions`, `kapt` for a new processor |
| `android-spec` | `--spec`: two acceptance criteria broken (CONFIRMED refused, fee never charged) that only the spec reveals, plus out-of-scope traps (refund, restaurant notification) |
| `android-low-cap` | step 5's LOW cap: six seeded LOW findings in a tiny diff (`low_cap=4`), 4 inline at most, the rest in the body's "Minor findings" list, plus one MEDIUM must-find |

## Running

For each fixture, in a Claude Code session with the skill installed (the repo's `skills/review-mobile-pr`, or the synced global mirror). `setup.sh` needs `git` and `rsync`:

1. `evals/setup.sh evals/fixtures/<name> <work-dir>` → prints the fixture repo path.
2. From that repo, run `/review-mobile-pr --local main --no-debate` (for a fixture with `threads.json`, add `--re-review round1 --threads <fixture>/threads.json`; with `spec.md`, add `--spec <fixture>/spec.md`). It writes `<run dir>/findings.md` and prints `Pass tokens` when the host reports agent usage.
3. Dispatch a fresh agent: *"Read `<this repo>/evals/grader.md` and follow it. expected.md: `<fixture>/expected.md`. findings.md: `<run dir>/findings.md`."*
4. Add a row to `results.md`.

`evals/run.sh [<fixture>...]` does steps 1–3 for each fixture in turn with `claude -p` and writes `<out>/summary.tsv`, one line per fixture with the `results.md` columns except the notes. It spends the same tokens as running the steps by hand. The skill's run dir can land in the system temp dir (its Bash tool doesn't inherit `TMPDIR`), so the script accepts only a `findings.md` whose sibling `raw.diff` is the fixture's own diff. A fixture whose review run fails, or that leaves other than exactly one such `findings.md`, is reported and not graded. Copy each fixture's `review_usd` into the `Review $` column. `EVAL_BUDGET_USD` caps each `claude` call (default 15), `EVAL_MODEL` sets and records the orchestrator model, `EVAL_CLAUDE_ARGS` passes extra flags such as `--bare`, which skips your hooks and `CLAUDE.md` (and the fixture's, so `android-agent-config` then tests nothing), `EVAL_FLAGS` appends skill flags to the prompt (the script adds `--no-debate` unless they include `--debate`, so rows stay comparable with the pre-default runs), and `EVAL_NO_SPEC` skips a fixture's `spec.md`. Bash is allowed unscoped so the skill can run git/awk/grep, which is safe only because `--local` makes no GitHub calls; run it on a machine where that's acceptable.

Run the whole set before and after a change that affects output (pass prompts, references, dedup, severity, comment format) and compare. Model runs vary, so treat a one-fixture difference as noise; look for consistent shifts.

If a run shows a fixture's `expected.md` is wrong (e.g. it rejects a valid anchor), fixing it is fine — but note the change in `results.md` beside the run that exposed it, so before/after numbers stay comparable.

Step 6 (cross-check against existing PR comments) has no fixture: `--local` has no PR, so it skips that step. Covering it would take a sandbox GitHub PR with seeded comments, run with `--dry-run`. Re-review thread verification is covered locally through `--threads` (`android-rereview`), but fetching threads over GraphQL and posting replies in PR mode are not. Neither is re-review's "already raised" check against earlier reviews' Minor findings lists (`--local` has no previous review body), nor the escalated re-review's Low cap. The head-commit marker and `--force`, `--resolve`, `--help`, step 1's header warnings and plain-words option parsing aren't covered either: they need a real PR or the full transcript, and `claude -p` returns only the final message.

When adding a fixture, keep it small (2–4 files), make every seeded bug unambiguous from the diff plus the files shown, and add at least one "must not flag" trap. Set `## Max low comments` to the lower of the fixture's `low_cap` (from `prepare-diff.sh annotate`'s stats) and the Lows you'd accept; a quick-path re-review fixture gets 0.
