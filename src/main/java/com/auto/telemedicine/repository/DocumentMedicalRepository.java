package com.auto.telemedicine.repository;

import com.auto.telemedicine.entity.DocumentMedical;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.util.List;

@ApplicationScoped
@Transactional
public class DocumentMedicalRepository extends GenericRepository<DocumentMedical, Long> {

    public DocumentMedicalRepository() {
        super(DocumentMedical.class);
    }

    // Newest first
    public List<DocumentMedical> findByDossier(Long dossierId) {
        return em.createQuery("SELECT d FROM DocumentMedical d WHERE d.dossier.id = :id "
                        + "ORDER BY d.dateAjout DESC", DocumentMedical.class)
                .setParameter("id", dossierId)
                .getResultList();
    }
}
