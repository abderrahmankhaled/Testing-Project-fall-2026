# Northstar Bank – UI Testing Coursework Package

## Final execution status (25 December 2026)
- UI test catalogue: 40/40 cases passed.
- Selenium automated suite: 23/23 passed, 0 failures, 0 errors.
- Guided manual smoke walkthrough: 11/11 confirmed passed.

## Important academic note
The course PDF provides a banking dashboard description and testing requirements, but no original bank application source was supplied. This package therefore contains a small **educational demo application** based on that description. It is not a real bank and must not be used with real customer data.

## Application
- HTML/CSS/JavaScript frontend.
- Demo client: John Doe, account 123456789, initial balance $1,000.00.
- States: Unverified, Verified, Suspended, Closed.
- Transactions: Deposit, Withdraw, Transfer, View Statement.
- Validation, notifications, recent activity, and state simulation controls.

## Run the application
Requires Python 3:
```bash
python run_app.py
```
Open http://127.0.0.1:8000

## Run automated UI tests
Requires Google Chrome and Selenium 4 (Selenium Manager may obtain a compatible driver where internet access permits):
```bash
pip install -r requirements.txt
python -m unittest discover -s tests -v
```
Optional URL override on Windows PowerShell:
```powershell
$env:BANK_URL="http://127.0.0.1:8000"
python -m unittest discover -s tests -v
```

## Test data and rules
- Verified: Deposit, Withdraw, Transfer, View Statement.
- Suspended: View only.
- Closed: View only.
- Unverified: View only.
- Deposit amount must be positive and have at most two decimal places.
- Withdrawal/transfer cannot exceed available balance.
- Transfer recipient must be 6–20 digits and cannot be the current account.

The course brief's state table and example GUI are interpreted as requiring Suspended to be view-only. The same view-only rule is applied to Closed and Unverified in this demo.

## Final execution notes
The test controls are inside a collapsed HTML `<details>` element. The Selenium setup expands the Demo & test controls section before using the state selector or reset button. This resolved the earlier ElementNotInteractableException in the test harness. The final user-reported run completed with `Ran 23 tests in 10.158s` and `OK`.

The manual smoke checks were confirmed by the user during the guided walkthrough. The evidence folder contains a text transcription of the final automated run; a screenshot of the user's terminal was not supplied and is not fabricated.

## Deliverables
See `deliverables/` for the test plan, 40-case catalogue (XLSX/CSV), execution workbook, defect log, and final report (DOCX/PDF).

## Scope limitations
The course brief mentions client onboarding, admin approval, and state transitions, but the UI example is a simplified client dashboard. The demo includes state simulation for testing, not a complete authentication or real admin workflow. Transfers are simulated locally: the recipient account is validated but no second account or external banking service is involved. No backend, database, real authentication, or production security is implemented.
