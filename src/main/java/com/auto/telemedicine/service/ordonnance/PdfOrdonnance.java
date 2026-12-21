package com.auto.telemedicine.service.ordonnance;

import com.lowagie.text.Document;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
import java.io.OutputStream;

// Draws a prescription as a PDF file
public final class PdfOrdonnance {

    private PdfOrdonnance() {
    }

    public static void ecrire(DetailOrdonnance o, OutputStream sortie) {
        Font titre = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
        Font gras = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11);
        Font normal = FontFactory.getFont(FontFactory.HELVETICA, 11);
        Font petit = FontFactory.getFont(FontFactory.HELVETICA, 8);

        Document document = new Document(PageSize.A4, 50, 50, 50, 50);
        PdfWriter.getInstance(document, sortie);
        document.open();

        document.add(new Paragraph(o.medecin(), titre));
        document.add(new Paragraph(o.specialite() + " - n° d'ordre " + o.numeroOrdre(), normal));
        document.add(new Paragraph(" "));
        document.add(new Paragraph("Ordonnance " + o.numero(), titre));
        document.add(new Paragraph("Patient : " + o.patient(), gras));
        document.add(new Paragraph("Émise le " + o.dateEmission() + " - valide jusqu'au " + o.validite(), normal));
        if (o.annulee()) {
            document.add(new Paragraph("ORDONNANCE ANNULÉE", titre));
        }
        if (!o.integre()) {
            document.add(new Paragraph("ATTENTION : contenu modifié après la signature", titre));
        }

        for (DetailOrdonnance.Ligne l : o.lignes()) {
            document.add(new Paragraph(" "));
            document.add(new Paragraph(l.medicament(), gras));
            document.add(new Paragraph(l.posologie() + " - " + l.dureeJours() + " jour(s) - quantité "
                    + l.quantite(), normal));
            if (l.instructions() != null) {
                document.add(new Paragraph(l.instructions(), normal));
            }
        }

        document.add(new Paragraph(" "));
        document.add(new Paragraph("Empreinte SHA-256 : " + o.signature(), petit));
        document.close();
    }
}
