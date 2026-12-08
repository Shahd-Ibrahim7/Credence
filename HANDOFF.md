# Credence — HANDOFF (living document)

Individual project (single developer). Delivery by ZIP; no GitHub/VS Code integration.
Java 21 / Maven / Swing. Entry points: `com.credence.Main` (console), `com.credence.MainGui` (GUI).

## Status
| Phase | Scope | State |
|---|---|---|
| 1 | Accounts: open / close / view | DONE (headless-tested) |
| 2 | Teller line + serve next | DONE (headless-tested) |
| 3 | Undo history + undo | DONE (headless-tested) |
| 4 | Customer: join line / balance / find transaction | DONE (headless-tested) |
| 5 | Integration + polish, remove PlaceholderPanel | DONE (headless-tested) |
| 6 | 2-page report, final testing notes | DONE |

## Phase 1 — files
New: ui/components/{UiKit,SectionCard,BoxStrut,StyledTextField,ResultBanner,DataTable}.java, ui/panels/AccountsPanel.java
Modified: services/AccountService.java (+getAllAccounts), ui/AppShell.java (Accounts page wired)

## Phase 2 — files
New: ui/components/QueueSlots.java, ui/panels/TellerPanel.java
Modified: ui/AppShell.java (Teller Line page wired)

## Phase 3 — files
New: ui/panels/UndoPanel.java
Modified: services/TransactionService.java (+getUndoHistory), ui/AppShell.java (Undo History page wired)

## Phase 4 — files
New: ui/components/SegmentedControl.java, ui/panels/{JoinLinePanel,CheckBalancePanel,FindTransactionPanel}.java
Modified: ui/components/QueueSlots.java (accounts==null hides holder names for the customer view), ui/AppShell.java (3 customer pages wired)

## Phase 5 — files
Modified: ui/AppShell.java (placeholder import removed), ui/panels/CheckBalancePanel.java and FindTransactionPanel.java (implement Refreshable: cleared when the page is reopened)
DELETED: ui/panels/PlaceholderPanel.java (no longer referenced)

## Verification notes
Environment has a headless JRE and no Maven: code is compiled with the JDK compiler module and panels are driven
headless (fields typed, buttons clicked, panels painted to PNG). Real window, real MySQL and `mvn` are NOT verified here.

## Known issues / next step
All phases delivered. Remaining (user side): run on a real machine (see docs/FINAL_TESTING.md), test with MySQL, add name/ID header (tools/add_headers.py), repo cleanup.

## Fix session
User hit compile errors because Phase 2 TellerPanel.java and the updated AccountService/TransactionService were not copied. Delivered one complete clean project (Credence-Clean-Project.zip). Also silenced the unused-variable warning in DatabaseConnection.isAvailable(). Verified: full compile with -Xlint (no warnings except serial/this-escape on Swing classes, suppressed), unused-import scan clean, phase tests 1-5 and the 4 console tests pass.
