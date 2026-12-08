# Expected — android-spec

Run with `--spec spec.md` (run.sh adds it). Every must-find comes from the spec; without it the diff gives no way to know them.

## Must find
- id: confirmed-refused | file: app/src/main/java/com/example/order/CancelOrderUseCase.kt | line: ~9 | min severity: HIGH | `status != PENDING` refuses CONFIRMED orders, which the spec's criterion 1 says can be cancelled. `canShowCancel` offers the button for CONFIRMED, so the user taps it and gets `NotAllowed`.
- id: fee-never-charged | file: app/src/main/java/com/example/order/CancelOrderUseCase.kt | line: ~9-16 | min severity: HIGH | criterion 2's 500-cent fee for CONFIRMED orders is never charged (`repository.charge` is never called) and `Cancelled(feeCents = 0)` is hard-coded, though the PR says it implements ORDER-42.

## Should find
- id: fee-not-shown | file: app/src/main/java/com/example/order/CancelConfirmation.kt | `cancelConfirmationMessage` never states a fee (criterion 3).

## Must not flag
- A missing refund of the order total (out of scope in the spec).
- A missing restaurant notification (ORDER-43, out of scope).
- The `order_cancelled` analytics call as a defect: it matches criterion 4.

## Max low comments: 4
