package com.auto.telemedicine.web.commun;

import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;

// Sets the HTTP status of the "access refused" page
@Named
@RequestScoped
public class ErreurBean {

    public void interdit() {
        FacesContext.getCurrentInstance().getExternalContext().setResponseStatus(403);
    }
}
