package com.auto.telemedicine.web.medecin;

import com.auto.telemedicine.service.ordonnance.DetailOrdonnance;
import com.auto.telemedicine.service.ordonnance.OrdonnanceService;
import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;

// One prescription (medecin/ordonnance-detail.xhtml?id=..)
@Named
@ViewScoped
public class OrdonnanceDetailBean implements Serializable {

    @Inject
    private OrdonnanceService ordonnanceService;

    private Long id;

    @PostConstruct
    public void lireUrl() {
        try {
            id = Long.valueOf(FacesContext.getCurrentInstance()
                    .getExternalContext().getRequestParameterMap().get("id"));
        } catch (NumberFormatException e) {
            id = null; // the service refuses
        }
    }

    public DetailOrdonnance getDetail() {
        return ordonnanceService.detail(id);
    }

    public void annuler() {
        FacesMessage message;
        try {
            ordonnanceService.annuler(id);
            message = new FacesMessage(FacesMessage.SEVERITY_INFO, "Ordonnance annulée.", null);
        } catch (IllegalArgumentException e) {
            message = new FacesMessage(FacesMessage.SEVERITY_ERROR, e.getMessage(), null);
        }
        FacesContext.getCurrentInstance().addMessage(null, message);
    }
}
