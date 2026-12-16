# Plan 07 — Administration

**Goal:** the administrator manages the specialties, the medicines and the user accounts.

**Trello list:** "7. Administration"

All services start with `currentUser.exigerAdmin()`.

---

## Card 1 — Specialties

Add, rename, delete. The name is unique. A specialty used by a doctor cannot be deleted.

## Card 2 — Medicines

Add, edit, delete. Unique on name + form + dosage. A medicine used in a prescription cannot
be deleted.

## Card 3 — Users

List and search by role, create a doctor account, activate / deactivate, reset a password.
An administrator cannot deactivate their own account.
