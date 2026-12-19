# Security and access to data

This page explains who can open which pages, and how each user only sees their own data.

## 1. Login (Jakarta Security)

| Piece | File | Role |
|-------|------|------|
| Login form | `login.xhtml` + `web/LoginBean` | Sends email + password to Jakarta Security |
| Configuration | `security/SecurityConfig` | Login page + check in the `utilisateur` table (active users only, PBKDF2 passwords) |
| WildFly setting | `wildfly/setup-security.sh` + `WEB-INF/jboss-web.xml` | Lets WildFly use the application's own security configuration |

Passwords are never stored: only their PBKDF2 hash (`PBKDF2WithHmacSHA256:iterations:salt:hash`).

## 2. Pages: one folder per role (`web.xml`)

| Folder | Who can open it |
|--------|-----------------|
| `/patient/*` | PATIENT |
| `/medecin/*` | MEDECIN |
| `/admin/*` | ADMIN |
| `/compte/*` | any logged-in user (e.g. Mon profil) |
| `index`, `login`, `inscription` | everybody |

- Not logged in → redirected to the login page.
- Wrong role → HTTP 403 and the page `erreur-403.xhtml`.

## 3. Data: each user only sees their own data

Protecting the pages is not enough: a patient could change a number in a request
(e.g. "show appointment 12") to see someone else's data. So the **services** follow these rules:

1. **Never trust a user id sent by the browser.** The logged-in user always comes from
   `CurrentUser.getId()` (given by Jakarta Security at login).
2. **Methods work on "the logged-in user"**, not on "the user with id X".
   Example: `ProfilService.modifierInfos(...)` has no id parameter, so it can only change
   the profile of the person who is logged in.
3. **When an id is needed** (e.g. a doctor opens a medical record), the service checks that the
   data belongs to the logged-in user before returning it, and otherwise throws
   `AccesRefuseException`.
4. **Role checks in services** with `currentUser.exigerPatient()`, `exigerMedecin()`,
   `exigerAdmin()` (they throw `AccesRefuseException`), in addition to the folder protection.

### Example

```java
// A patient's appointments: the patient comes from the login, not from the page
public List<RendezVous> mesRendezVous() {
    currentUser.exigerPatient();
    return rendezVousRepository.findByPatient(currentUser.getId());
}
```

A doctor opens a medical record only if this patient has an appointment with them
(see `DossierService`).

### Who sees what

| Data | Patient | Médecin | Admin |
|------|---------|---------|-------|
| Own profile | ✔ | ✔ | ✔ |
| Appointments | own only | own patients only | — |
| Waiting room | own place | own queue | — |
| Medical record | own (read only) | patients with an appointment with them | — |
| Prescriptions | own | the ones they wrote | — |
| Users, specialties, medicines | — | — | ✔ |

## 4. Files, PDF and real time

These addresses are outside the role folders, so `web.xml` protects them too and the service
checks the owner.

| Address | Checks |
|---------|--------|
| `/documents` | The patient of the record or a doctor who follows them |
| `/ordonnances/pdf` | The patient or the doctor who wrote the prescription |
| `/ws/attente` | Logged-in patient or doctor. The server only sends "refresh": the page then reloads its data with the normal checks |

Uploaded documents are stored in WildFly's data folder, outside the web application, so no URL
reaches them directly. Only PDF, PNG and JPEG up to 5 MB are accepted, recognised by their
first bytes and not by their name.

## 5. Deactivated accounts

An account deactivated by the administrator cannot log in, and an open session is refused at
the next action (`CurrentUser.getId()`).
