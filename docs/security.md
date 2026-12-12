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

### Example: how the next services will apply it

```java
// A patient's appointments: the patient comes from the login, not from the page
public List<RendezVous> mesRendezVous() {
    currentUser.exigerPatient();
    return rendezVousRepository.findByPatient(currentUser.getId());
}

// A doctor opens a record: allowed only if this patient has an appointment with this doctor
public DossierMedical dossier(Long dossierId) {
    currentUser.exigerMedecin();
    DossierMedical dossier = dossierMedicalRepository.findById(dossierId);
    if (!rendezVousRepository.existeEntre(currentUser.getId(), dossier.getPatient().getId())) {
        throw new AccesRefuseException("Ce patient n'est pas suivi par vous");
    }
    return dossier;
}
```

### Who sees what

| Data | Patient | Médecin | Admin |
|------|---------|---------|-------|
| Own profile | ✔ | ✔ | ✔ |
| Appointments | own only | own patients only | — |
| Waiting room | own place | own queue | — |
| Medical record | own (read only) | patients with an appointment with them | — |
| Prescriptions | own | the ones they wrote | — |
| Users, specialties, medicines | — | — | ✔ |
