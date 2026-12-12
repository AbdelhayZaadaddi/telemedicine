# Plan 02 — Sécurité & utilisateurs

**Goal:** users log in with their email and password, each role (PATIENT, MEDECIN, ADMIN)
has its own pages and menu, patients can sign up, and everyone can edit their profile.

**Trello list:** "2. Sécurité & utilisateurs"

**Done when:**

- Opening a protected page without being logged in shows the login page.
- After login, each user lands on the home page of their role.
- A patient cannot open `/medecin/*` or `/admin/*` (HTTP 403), and so on for each role.
- Passwords are stored as PBKDF2 hashes, never in clear text.

---

## How it works

Jakarta Security is built into WildFly. Three pieces work together:

```text
login.xhtml  ──>  LoginBean  ──>  SecurityContext.authenticate(email, password)
                                        │
                                        ▼
                  @DatabaseIdentityStoreDefinition (security/SecurityConfig)
                  - SELECT mot_de_passe_hash FROM utilisateur WHERE email = ?
                  - compares with the PBKDF2 hash
                  - SELECT role FROM utilisateur WHERE email = ?  ->  the user's role
                                        │
                                        ▼
                  web.xml security-constraint: /patient/* -> PATIENT, /medecin/* -> MEDECIN, /admin/* -> ADMIN
```

- **Passwords**: `Pbkdf2PasswordHash` (built into Jakarta Security, no extra library).
  Stored format: `PBKDF2WithHmacSHA256:iterations:salt:hash`.
- **Pages**: one folder per role, protected in `web.xml` (see `docs/project-structure.md`).

---

## Card 1 — Authentification Jakarta Security (rôles PATIENT, MEDECIN, ADMIN)

1. **WildFly (once):** let the application use Jakarta Security:
   `wildfly/setup-security.sh` sets `integrated-jaspi=false` on the `other` security domain.
   `src/main/webapp/WEB-INF/jboss-web.xml` uses the `other` domain.
2. **`security/SecurityConfig`:** the 2 annotations
   - `@CustomFormAuthenticationMechanismDefinition` → our own login page `login.xhtml`
   - `@DatabaseIdentityStoreDefinition` → checks email + password in the `utilisateur` table
     (only active users) and reads the role.
3. **`web.xml`:** one `security-constraint` per folder + the 3 `security-role`.
4. **`login.xhtml` + `web/LoginBean`:** the form, login, logout, redirection to the role's home page.
5. **`web/CurrentUserBean`:** the logged-in user for the pages (name, initials, role).
   `repository/UtilisateurRepository.findByEmail`.
6. **Layout:** menu depends on the role, user box shows the real user + "Déconnexion".
7. **Home page per role:** `patient/accueil.xhtml`, `medecin/accueil.xhtml`, `admin/accueil.xhtml`.
8. **Test data:** replace `hash_demo` by a real PBKDF2 hash (demo password for every test user).

**Check:**

- `/telemedicine/patient/accueil.xhtml` without login → redirected to the login page.
- Log in as `y.idrissi@mail.com` → patient home page, patient menu, name in the user box.
- As a patient, `/telemedicine/medecin/accueil.xhtml` → 403.
- Wrong password → "Email ou mot de passe incorrect".

**Commit:** `feat: add Jakarta Security authentication with roles`

## Card 2 — Inscription patient (création automatique du dossier médical)

Sign-up form (public page): creates the `Patient` with a PBKDF2 hash
(`Pbkdf2PasswordHash.generate`) **and** its empty `DossierMedical` in the same transaction.
Bean Validation on the form fields (`@NotBlank`, `@Email`, `@Past`...). Email must be unique.

## Card 3 — Contrôle d'accès aux données (chacun ne voit que ses données)

Pages and services always use the logged-in user (`CurrentUserBean`), never an id sent by the
browser. Example: a patient sees only **their** appointments; a doctor sees only the records of
**their** patients.

## Card 4 — Écran Mon profil (modifier infos, changer mot de passe)

Edit name, phone, address. Change password: old password checked, new one hashed with PBKDF2.
