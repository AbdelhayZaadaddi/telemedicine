package com.auto.telemedicine.service.dossier;

import com.auto.telemedicine.entity.Consultation;
import com.auto.telemedicine.entity.DocumentMedical;
import com.auto.telemedicine.entity.DossierMedical;
import com.auto.telemedicine.entity.enums.TypeDocument;
import com.auto.telemedicine.repository.dossier.ConsultationRepository;
import com.auto.telemedicine.repository.dossier.DocumentMedicalRepository;
import com.auto.telemedicine.repository.dossier.DossierMedicalRepository;
import com.auto.telemedicine.repository.rendezvous.RendezVousRepository;
import com.auto.telemedicine.repository.utilisateur.PatientRepository;
import com.auto.telemedicine.security.AccesRefuseException;
import com.auto.telemedicine.security.CurrentUser;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

// The files of the medical records. They are stored on the server's disk, outside the web
// folder, so the only way to read one is through this service, which checks the rights.
@ApplicationScoped
@Transactional
public class DocumentService {

    public static final int TAILLE_MAX = 5 * 1024 * 1024; // 5 MB

    // A file ready to be sent to the browser
    public record Fichier(Path chemin, String nom, String contentType) {
    }

    @Inject
    private CurrentUser currentUser;

    @Inject
    private RendezVousRepository rendezVousRepository;

    @Inject
    private PatientRepository patientRepository;

    @Inject
    private DossierMedicalRepository dossierMedicalRepository;

    @Inject
    private ConsultationRepository consultationRepository;

    @Inject
    private DocumentMedicalRepository documentMedicalRepository;

    // Doctor: adds a file to the record of one of their patients. rendezVousId is optional.
    public void ajouter(Long patientId, String nom, byte[] contenu, TypeDocument type, Long rendezVousId) {
        currentUser.exigerMedecin();
        exigerSuivi(patientId);
        if (contenu.length > TAILLE_MAX) {
            throw new IllegalArgumentException("Le fichier dépasse 5 Mo");
        }
        TypeFichier format = TypeFichier.reconnaitre(contenu);
        if (format == null) {
            throw new IllegalArgumentException("Seuls les fichiers PDF, PNG et JPEG sont acceptés");
        }

        DossierMedical dossier = dossierMedicalRepository.findByPatient(patientId);
        if (dossier == null) {
            dossier = new DossierMedical();
            dossier.setPatient(patientRepository.findById(patientId));
            dossierMedicalRepository.create(dossier);
        }

        DocumentMedical document = new DocumentMedical();
        document.setDossier(dossier);
        document.setType(type == null ? TypeDocument.AUTRE : type);
        document.setNomFichier(nomPropre(nom));
        if (rendezVousId != null) {
            Consultation consultation = consultationRepository.findByRendezVous(rendezVousId);
            if (consultation == null || !consultation.getDossier().getId().equals(dossier.getId())) {
                throw new IllegalArgumentException("Consultation introuvable dans ce dossier");
            }
            document.setConsultation(consultation);
        }
        // Random name on disk: the name given by the user is never used in a path
        String chemin = dossier.getId() + "/" + UUID.randomUUID() + "." + format.extension();
        document.setChemin(chemin);
        documentMedicalRepository.create(document);
        ecrire(racine().resolve(chemin), contenu);
    }

    // For the patient who owns the record, or a doctor who follows them
    public Fichier ouvrir(Long documentId) {
        DocumentMedical document = documentMedicalRepository.findById(documentId);
        if (document == null) {
            throw new AccesRefuseException("Document inaccessible");
        }
        Long patientId = document.getDossier().getPatient().getId();
        if (currentUser.isMedecin()) {
            exigerSuivi(patientId);
        } else if (!currentUser.isPatient() || !patientId.equals(currentUser.getId())) {
            throw new AccesRefuseException("Ce document ne vous appartient pas");
        }
        Path chemin = racine().resolve(document.getChemin()).normalize();
        if (!chemin.startsWith(racine()) || !Files.isRegularFile(chemin)) {
            return null; // known in the database but the file is not on this server
        }
        String contentType = "application/octet-stream";
        for (TypeFichier format : TypeFichier.values()) {
            if (chemin.toString().endsWith("." + format.extension())) {
                contentType = format.contentType();
            }
        }
        return new Fichier(chemin, document.getNomFichier(), contentType);
    }

    private void exigerSuivi(Long patientId) {
        if (patientId == null || !rendezVousRepository.existeEntre(currentUser.getId(), patientId)) {
            throw new AccesRefuseException("Ce patient n'est pas suivi par vous");
        }
    }

    // "C:\\docs\\bilan.pdf" -> "bilan.pdf", at most 200 characters
    static String nomPropre(String nom) {
        String propre = nom == null ? "" : nom.substring(Math.max(nom.lastIndexOf('/'), nom.lastIndexOf('\\')) + 1);
        propre = propre.replaceAll("[\\p{Cntrl}\"]", "").trim();
        if (propre.isEmpty()) {
            return "document";
        }
        return propre.length() > 200 ? propre.substring(propre.length() - 200) : propre;
    }

    // The data folder of WildFly: kept when the application is deployed again
    private static Path racine() {
        String data = System.getProperty("jboss.server.data.dir", System.getProperty("user.home"));
        return Path.of(data, "telemedicine-documents").toAbsolutePath().normalize();
    }

    private static void ecrire(Path chemin, byte[] contenu) {
        try {
            Files.createDirectories(chemin.getParent());
            Files.write(chemin, contenu);
        } catch (IOException e) {
            throw new UncheckedIOException(e); // the transaction is rolled back
        }
    }
}
