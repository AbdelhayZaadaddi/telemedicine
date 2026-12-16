package com.auto.telemedicine.web;

import com.auto.telemedicine.service.DetailOrdonnance;
import com.auto.telemedicine.service.OrdonnanceService;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.util.List;

// Page "Ordonnances" of the doctor (medecin/ordonnances.xhtml)
@Named
@RequestScoped
public class OrdonnancesEmisesBean {

    @Inject
    private OrdonnanceService ordonnanceService;

    private List<DetailOrdonnance> ordonnances; // loaded once per request

    public List<DetailOrdonnance> getOrdonnances() {
        if (ordonnances == null) {
            ordonnances = ordonnanceService.ordonnancesEmises();
        }
        return ordonnances;
    }
}
