package com.auto.telemedicine.security;

import jakarta.annotation.security.DeclareRoles;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.security.enterprise.authentication.mechanism.http.CustomFormAuthenticationMechanismDefinition;
import jakarta.security.enterprise.authentication.mechanism.http.LoginToContinue;
import jakarta.security.enterprise.identitystore.DatabaseIdentityStoreDefinition;
import jakarta.security.enterprise.identitystore.Pbkdf2PasswordHash;

// Jakarta Security configuration of the whole application.
//
// 1. How the user logs in: with our own page login.xhtml.
//    When someone opens a protected page without being logged in, they are sent to login.xhtml,
//    and back to the page they wanted after login.
//
// 2. Where users are checked: in the utilisateur table, through the WildFly datasource.
//    - callerQuery: gets the password hash of an active user from their email
//    - groupsQuery: gets the user's role (PATIENT, MEDECIN or ADMIN)
//    - the password typed by the user is compared with the hash using PBKDF2
@CustomFormAuthenticationMechanismDefinition(
        loginToContinue = @LoginToContinue(
                loginPage = "/login.xhtml",
                errorPage = "",            // errors are shown on the login page itself
                useForwardToLogin = false  // redirect (the URL in the browser becomes login.xhtml)
        )
)
@DatabaseIdentityStoreDefinition(
        dataSourceLookup = "java:jboss/datasources/TelemedicineDS",
        callerQuery = "SELECT mot_de_passe_hash FROM utilisateur WHERE email = ? AND actif = TRUE",
        groupsQuery = "SELECT role::text FROM utilisateur WHERE email = ?",
        hashAlgorithm = Pbkdf2PasswordHash.class
)
@DeclareRoles({"PATIENT", "MEDECIN", "ADMIN"})
@ApplicationScoped
public class SecurityConfig {
}
