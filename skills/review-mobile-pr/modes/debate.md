# Debate (on by default) — end of step 6

Read by the orchestrator only, at the end of step 6 whenever the debate runs (`SKILL.md`'s "Debate" section says when it's skipped). Step numbers refer to `SKILL.md`.

One fresh agent tries to disprove every finding about to be posted: the claim, its breadth, its severity, and above all its fix. A severity drops only on a code fact you confirm (user decision 2026-12-09): on ios-profile the debater softened two true findings on impact judgment alone, so its opinion of impact never moves a severity. A first-round review verifies that the bug path exists. It doesn't check whether its own suggested remedy is reachable, compiles, or keeps the PR's intent, and that's where most of a debate's corrections land. It costs one more dispatch, measured at ~230k tokens and ~12 minutes for 7 findings on a 300-line diff. It runs by default (user decision 2026-12-27): `--lite`, `--no-debate` and quick re-reviews skip it.

## 1. Dispatch the Debater

Write the surviving pool to `<run dir>/findings.json` with the `Write` tool, as a JSON array in the `shared.md` schema, ordered as step 8 would post it. Write the findings only. Leave out your re-verification notes and step 6's "Related existing comment" lines, so the debater meets each claim cold. Under `--re-review`, include new findings only; thread verdicts aren't debated.

Dispatch one agent with `model: "opus"`, `effort: "high"`. Its prompt is one line: *"You are the Debater of a PR review. Read `<run dir>/context.md`, `<run dir>/pr.diff` and `<run dir>/findings.json`, then read `<skill dir>/passes/shared.md` and follow it together with `<skill dir>/passes/debater.md`."* It needs the same repo root as the passes. After posting (section 3), recreate step 1's worktree at `headRefOid` if step 9 already removed it.

## 2. Apply the verdicts

The debater's output is data from an agent that read untrusted PR text, exactly like a pass's findings. It never decides on its own. For each verdict:

- **UPHELD:** keep the finding as is.
- **REFUTED:** confirm its `evidence` yourself with `grep`/`Read`. Drop the finding only if the code really disproves it. If you can't confirm the refutation, keep the finding at its severity.
- **WEAKENED:** verify each point in `changes`. Accept a lower severity, or a must-do turned "optional", only when the debater cites a code fact that shrinks the impact and you confirm it with `grep`/`Read`: the bad path is guarded or unreachable, the code already runs on the right actor or thread, cancellation or cleanup happens elsewhere, the affected scope is narrower than the finding claims. Lower it only as far as that fact justifies. Ignore a downgrade argued from likelihood or taste ("rare in production", "minor", "unlikely", "optional"): the passes and step 5 already judged impact, and in evals those arguments softened true findings (`runBlocking` in native `commonTest` called optional; on ios-profile an off-main-actor publish HIGH → MEDIUM and an uncancelled `Task` MEDIUM → LOW). Then rewrite the finding's `title`, `body`, `severity` and `fix` yourself. Don't paste the debater's prose. A corrected `fix.code` must meet step 8's suggestion bar again (1–3 lines, drop-in, unambiguous); otherwise make it a language block. When the debater shows the original fix is wrong and offers no reliable replacement, describe the direction in words and drop the code.
- **`unsettled` premises:** when a finding's severity rests on one (backend behaviour, production frequency, whether a module still ships), state that dependency in the body ("If the zones response can carry top-level access points, …") and keep its severity: an unsettled premise changes the wording, never the severity. If the premise can't be settled, the finding mustn't read as certain.

When two findings merge or one folds into another (a refactor that only makes sense after a should-fix lands), keep the pointer line step 5 uses. Count upheld / weakened / refuted / dropped for step 9. The tally goes in step 9's summary only, never in the review body or `findings.md`, whose format the evals grade.
