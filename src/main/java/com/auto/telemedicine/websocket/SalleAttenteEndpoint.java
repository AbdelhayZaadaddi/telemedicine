package com.auto.telemedicine.websocket;

import jakarta.inject.Inject;
import jakarta.websocket.OnClose;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.ServerEndpoint;

// The open waiting room and agenda pages connect here (see resources/js/temps-reel.js).
// Only logged-in patients and doctors can connect (web.xml).
@ServerEndpoint("/ws/attente")
public class SalleAttenteEndpoint {

    @Inject
    private Connexions connexions;

    @OnOpen
    public void ouvrir(Session session) {
        connexions.ajouter(session);
    }

    @OnClose
    public void fermer(Session session) {
        connexions.retirer(session);
    }
}
