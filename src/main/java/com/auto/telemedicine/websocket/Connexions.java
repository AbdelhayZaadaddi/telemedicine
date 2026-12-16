package com.auto.telemedicine.websocket;

import com.auto.telemedicine.service.SalleAttenteChangee;
import com.auto.telemedicine.service.SalleAttenteService;
import jakarta.annotation.Resource;
import jakarta.enterprise.concurrent.ManagedScheduledExecutorService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.enterprise.event.TransactionPhase;
import jakarta.inject.Inject;
import jakarta.websocket.Session;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

// Keeps the open WebSocket connections.
// The messages carry no data: a page that receives one reloads its content with its own rights.
@ApplicationScoped
public class Connexions {

    // A page that reloads closes and reopens its connection: wait before saying the patient left
    private static final int DELAI_SECONDES = 20;

    private final Set<Session> sessions = ConcurrentHashMap.newKeySet();

    @Inject
    private SalleAttenteService salleAttenteService;

    @Resource
    private ManagedScheduledExecutorService executor;

    public void ajouter(Session session) {
        sessions.add(session);
    }

    public void retirer(Session session) {
        sessions.remove(session);
        String email = session.getUserPrincipal().getName();
        executor.schedule(() -> {
            if (!estConnecte(email)) {
                salleAttenteService.quitterApresDeconnexion(email);
            }
        }, DELAI_SECONDES, TimeUnit.SECONDS);
    }

    // Called once the change is saved in the database
    public void prevenir(@Observes(during = TransactionPhase.AFTER_SUCCESS) SalleAttenteChangee evenement) {
        for (Session session : sessions) {
            if (session.isOpen()) {
                session.getAsyncRemote().sendText("actualiser");
            }
        }
    }

    private boolean estConnecte(String email) {
        return sessions.stream().anyMatch(s -> s.getUserPrincipal().getName().equals(email));
    }
}
