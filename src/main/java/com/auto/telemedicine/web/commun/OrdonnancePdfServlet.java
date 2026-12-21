package com.auto.telemedicine.web.commun;

import com.auto.telemedicine.security.AccesRefuseException;
import com.auto.telemedicine.service.ordonnance.DetailOrdonnance;
import com.auto.telemedicine.service.ordonnance.OrdonnanceService;
import com.auto.telemedicine.service.ordonnance.PdfOrdonnance;
import jakarta.inject.Inject;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

// Downloads a prescription: /ordonnances/pdf?id=5 (login required, see web.xml)
@WebServlet("/ordonnances/pdf")
public class OrdonnancePdfServlet extends HttpServlet {

    @Inject
    private OrdonnanceService ordonnanceService;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            // The service checks that this prescription may be read by the logged-in user
            DetailOrdonnance detail = ordonnanceService.detail(Long.valueOf(request.getParameter("id")));
            response.setContentType("application/pdf");
            response.setHeader("Content-Disposition", "attachment; filename=" + detail.numero() + ".pdf");
            response.setHeader("Cache-Control", "no-store");
            PdfOrdonnance.ecrire(detail, response.getOutputStream());
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
        } catch (AccesRefuseException e) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
        }
    }
}
