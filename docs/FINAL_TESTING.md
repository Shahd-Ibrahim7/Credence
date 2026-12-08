# Credence — final testing and cleanup guide

## 0. What was and was NOT verified while building
Verified (headless, on the build machine): the whole project compiles; the four console test programs
run; every GUI screen was driven through its fields/buttons and rendered to images; the full Admin and
Customer flows were run through the real application shell.
NOT verified: a real Swing window on a real screen, MySQL reads/writes, `mvn` itself. Please do sections 1-3.

## 1. Build and run (on your machine)
1. `mvn clean compile`  (must finish with BUILD SUCCESS)
2. Run `com.credence.MainGui` (GUI) from VS Code / your IDE. Console version: `com.credence.Main`.
3. With MySQL off, the GUI shows a red "Offline: data is not saved" chip and works in memory.
   With MySQL on (db.properties filled in), it shows the connected chip and keeps data between runs.

## 2. GUI test script (follow in order, ~10 minutes)
Admin
1. Accounts: open "Sara Ali" -> #5001; open "Omar Hassan" -> #5002. Try "A1" and an empty name -> error, nothing created.
2. Close 9999 -> "Account not found". Close "abc" -> "Invalid account number".
Customer
3. Join line: 5001 Deposit 500 -> position 1. 5002 Withdraw 100 -> position 2. 5001 Deposit 50 -> position 3.
4. A fourth request -> "Line is full". Account 9999 -> "Account not found". Amount 0 / -5 / abc -> "Invalid amount".
Admin
5. Close 5001 -> "Customer is waiting in the line".
6. Teller Line: Serve -> receipt #1001, new balance 500. Serve -> "Insufficient balance" (5002 has 0), no number used.
   Serve -> receipt #1002. Serve again -> "No customers waiting".
7. Close 5001 -> "Balance is not zero". Undo History: shows #1002 on top.
8. Undo -> #1002 undone, new balance. Undo -> #1001 undone. Undo -> "Nothing to undo".
9. Close 5001 -> success (balance 0, not in line, not in undo history).
Customer
10. Check balance 5002 -> name and balance; 7777 -> "Account not found".
11. Find transaction: by account 5001 -> list (Reversed shown in red); by transaction number 1002 -> found with "Comparisons: n"; 1500 -> "Not found" with comparisons.
Admin
12. Dashboard: accounts, total money, waiting + queue slots, undo size, transactions (of 100), reversed.
13. Switch role works both ways; Exit on the welcome screen closes the app.
14. Resize/maximize the window: nothing should overlap or clip.
15. Rules to try: fill the undo stack (20 served transactions without undoing) -> serving shows "Undo history is full" and the customer stays at the front.

## 3. Database check (needs MySQL)
Run PersistenceTest, then in the GUI: open accounts, serve, close the app, reopen -> data, counters (next account #, next transaction #), queue and undo history must still be there.

## 4. Repository cleanup (do this yourself; nothing was pushed)
- Add a `.gitignore` with `target/` and `*.class`, then `git rm -r --cached target`.
- Remove `credence-gui-step1.zip` from the repo (old delivery).
- Delete `src/main/java/com/credence/ui/panels/PlaceholderPanel.java` (Phase 5).
- `db.properties` is tracked: keep a `db.properties.example`, put your real password only in a local untracked copy.
- Empty folders `database/`, `docs/` and `ui/dialogs/` can be removed or filled (put the report in `docs/`).
- Optional: the test programs live in `src/main/java/.../tests` and only print results; moving them to `src/test` with JUnit and assertions would make `mvn test` meaningful.

## 5. Header comment with your name and ID
The PDF asks for names/IDs as a comment at the top of every file. Run once from the project root:
`python tools/add_headers.py "Your Name" "Your ID"`
It adds the comment to every .java file (skips files that already have it).

## 6. Submission checklist
[ ] Source folder zipped without `target/` and `.git`   [ ] Report (docs/Credence_Report.docx or .pdf) with your name/ID filled in
[ ] Header comments added   [ ] Be ready to explain: BankState, each data structure, serveNext, undoLast, closeAccount rules, binary search comparisons
