package com.auto.telemedicine.web.commun;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;

// Runs an action of a page and shows its result: the success message, or the business error
public final class Messages {

    private Messages() {
    }

    // true if the action worked
    public static boolean executer(Runnable action, String succes) {
        FacesMessage message;
        boolean reussi = false;
        try {
            action.run();
            message = new FacesMessage(FacesMessage.SEVERITY_INFO, succes, null);
            reussi = true;
        } catch (IllegalArgumentException e) {
            message = new FacesMessage(FacesMessage.SEVERITY_ERROR, e.getMessage(), null);
        }
        FacesContext.getCurrentInstance().addMessage(null, message);
        return reussi;
    }
}
