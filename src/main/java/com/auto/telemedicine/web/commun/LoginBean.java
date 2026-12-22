package com.auto.telemedicine.web.commun;

import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.ExternalContext;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.security.enterprise.AuthenticationStatus;
import jakarta.security.enterprise.SecurityContext;
import jakarta.security.enterprise.authentication.mechanism.http.AuthenticationParameters;
import jakarta.security.enterprise.credential.UsernamePasswordCredential;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

// Login form (login.xhtml) and logout.
@Named
@RequestScoped
public class LoginBean {

    @Inject
    private SecurityContext securityContext;

    // Filled by the form
    private String email;
    private String password;

    public String login() {
        FacesContext facesContext = FacesContext.getCurrentInstance();
        ExternalContext externalContext = facesContext.getExternalContext();
        HttpServletRequest request = (HttpServletRequest) externalContext.getRequest();
        HttpServletResponse response = (HttpServletResponse) externalContext.getResponse();

        // Ask Jakarta Security to check the email and password (see SecurityConfig)
        AuthenticationParameters parameters = AuthenticationParameters.withParams()
                .credential(new UsernamePasswordCredential(email, password));
        AuthenticationStatus status = securityContext.authenticate(request, response, parameters);

        switch (status) {
            case SEND_CONTINUE:
                // The user had asked for a protected page before logging in:
                // Jakarta Security already redirects to it, JSF must not answer.
                facesContext.responseComplete();
                return null;
            case SUCCESS:
                // Login from the login page itself: go to the home page of the role
                return homePage(request) + "?faces-redirect=true";
            default:
                facesContext.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                        "Email ou mot de passe incorrect", null));
                return null;
        }
    }

    public String logout() throws ServletException {
        ExternalContext externalContext = FacesContext.getCurrentInstance().getExternalContext();
        ((HttpServletRequest) externalContext.getRequest()).logout();
        externalContext.invalidateSession();
        return "/login?faces-redirect=true";
    }

    // Home page of each role
    private String homePage(HttpServletRequest request) {
        if (request.isUserInRole("ADMIN")) {
            return "/admin/accueil";
        }
        if (request.isUserInRole("MEDECIN")) {
            return "/medecin/accueil";
        }
        return "/patient/accueil";
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
