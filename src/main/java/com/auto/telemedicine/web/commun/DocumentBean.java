package com.auto.telemedicine.web.commun;

import com.auto.telemedicine.entity.enums.TypeDocument;
import com.auto.telemedicine.service.dossier.DocumentService;
import com.auto.telemedicine.web.medecin.DossierBean;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.http.Part;
import java.io.IOException;
import java.io.InputStream;

// The "Ajouter un document" form of the record page
@Named
@RequestScoped
public class DocumentBean {

    @Inject
    private DocumentService documentService;

    @Inject
    private DossierBean dossierBean;

    private Part fichier;
    private TypeDocument type = TypeDocument.AUTRE;
    private Long rendezVousId; // optional: the consultation it belongs to

    public void ajouter() {
        FacesMessage message;
        try {
            if (fichier == null || fichier.getSize() == 0) {
                throw new IllegalArgumentException("Choisissez un fichier");
            }
            // Check the size before loading the file in memory
            if (fichier.getSize() > DocumentService.TAILLE_MAX) {
                throw new IllegalArgumentException("Le fichier dépasse 5 Mo");
            }
            try (InputStream contenu = fichier.getInputStream()) {
                documentService.ajouter(dossierBean.getPatientId(), fichier.getSubmittedFileName(),
                        contenu.readAllBytes(), type, rendezVousId);
            }
            message = new FacesMessage(FacesMessage.SEVERITY_INFO, "Document ajouté.", null);
        } catch (IllegalArgumentException e) {
            message = new FacesMessage(FacesMessage.SEVERITY_ERROR, e.getMessage(), null);
        } catch (IOException e) {
            message = new FacesMessage(FacesMessage.SEVERITY_ERROR, "Le fichier n'a pas pu être lu", null);
        }
        FacesContext.getCurrentInstance().addMessage(null, message);
    }

    public TypeDocument[] getTypes() {
        return TypeDocument.values();
    }

    public Part getFichier() {
        return fichier;
    }

    public void setFichier(Part fichier) {
        this.fichier = fichier;
    }

    public TypeDocument getType() {
        return type;
    }

    public void setType(TypeDocument type) {
        this.type = type;
    }

    public Long getRendezVousId() {
        return rendezVousId;
    }

    public void setRendezVousId(Long rendezVousId) {
        this.rendezVousId = rendezVousId;
    }
}
