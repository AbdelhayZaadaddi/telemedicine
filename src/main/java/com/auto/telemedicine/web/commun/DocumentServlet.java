package com.auto.telemedicine.web.commun;

import com.auto.telemedicine.security.AccesRefuseException;
import com.auto.telemedicine.service.dossier.DocumentService;
import jakarta.inject.Inject;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

// Downloads a medical document: /documents?id=5 (login required, see web.xml)
@WebServlet("/documents")
public class DocumentServlet extends HttpServlet {

    @Inject
    private DocumentService documentService;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            DocumentService.Fichier fichier = documentService.ouvrir(Long.valueOf(request.getParameter("id")));
            if (fichier == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            response.setContentType(fichier.contentType());
            response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''"
                    + URLEncoder.encode(fichier.nom(), StandardCharsets.UTF_8).replace("+", "%20"));
            response.setHeader("X-Content-Type-Options", "nosniff");
            response.setHeader("Cache-Control", "no-store");
            Files.copy(fichier.chemin(), response.getOutputStream());
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
        } catch (AccesRefuseException e) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
        }
    }
}
