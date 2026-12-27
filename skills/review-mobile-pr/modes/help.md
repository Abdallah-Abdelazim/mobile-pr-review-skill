# Help

Print the guide below as written (it's for the user, so don't add to it), then stop: no review, no `gh` calls, no run directory.

````
review-mobile-pr: reviews Android, iOS and KMP pull requests.

  /review-mobile-pr <PR URL or number> [options]
  /review-mobile-pr --local [<base>] [options]

With no options it reviews the PR, has one more agent challenge every
finding, and saves the comments as a pending (draft) review that only
you can see until you submit it on GitHub.
You can pass options as flags or just say what you want in your request:
"review #123 and post it live" works the same as `#123 --live`.

WHAT TO REVIEW
  (default)            A GitHub PR.
  --local [<base>]     Your current branch against <base> (default: the
                       repo's main branch), before a PR exists. Commits
                       only; nothing is posted. "review my branch before
                       I open a PR"
  --re-review          The author pushed fixes: check every review thread
                       and what changed since your last review. Cheap up
                       to 400 changed lines. "re-review #123", "did they
                       fix my comments?"
    --full / --quick   Force a full review of the whole PR / the cheap path.
    With --local:      --re-review <commit> --threads <file>, since there's
                       no PR to read the earlier review and threads from.

WHERE THE COMMENTS GO
  (default, --draft)   Pending draft review; you submit it on GitHub.
  --live (--now)       Posted right away, visible to everyone.
                       "post it live"
  --dry-run            Full review, printed only; nothing posted.
                       "just show me", "don't post anything"

HOW HARD TO LOOK
  --lite               Two review passes instead of up to six. Cheaper;
                       skips tests, comments, type design,
                       deprecations and the debate. "a quick/cheap review"
  --no-debate          Skip the debate: the agent that tries to disprove
                       every finding and its fix before posting (on by
                       default; ~230k tokens, ~12 min). "skip the debate"
  --debate             Debate anyway under --lite or a quick re-review.
  --spec <source>      Also check the PR against requirements: a ticket
                       key (MOP-1234), a Jira, Confluence, Google Docs or
                       Notion link, a web page or a local file.
                       Repeatable. "check it against MOP-1234"

ACTIONS (only when you ask for them by name)
  --apply-safe-fixes   Apply small, safe fixes to your local checkout
                       too (uncommitted). "apply the safe fixes"
  --resolve            With --re-review and --live: resolve your own
                       threads it judged fixed. Never anyone else's.
                       "resolve my fixed threads"
  --force              Review a commit this skill already reviewed.
                       "review it again anyway"

WHICH ONE DO I WANT?
  First look at a PR ............ /review-mobile-pr 123
  Faster, all passes, no debate . /review-mobile-pr 123 --no-debate
  Small PR, save tokens ......... /review-mobile-pr 123 --lite
  Author says "fixed, PTAL" ..... /review-mobile-pr 123 --re-review
  My own branch, no PR yet ...... /review-mobile-pr --local
  PR implements a ticket ........ /review-mobile-pr 123 --spec MOP-1234
  Try it without posting ........ /review-mobile-pr 123 --dry-run

Options combine, e.g. `123 --lite --spec MOP-1234`. The run's header
lists the options it used, so you can check what it understood.
````
