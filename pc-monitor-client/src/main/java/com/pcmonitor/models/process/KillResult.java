package com.pcmonitor.models.process;

/**
 * Résultat d'une tentative d'arrêt d'un processus.
 */
public class KillResult {

    private int pid;
    private boolean killed;
    private String message;

    public int getPid() {
        return pid;
    }

    public boolean isKilled() {
        return killed;
    }

    public String getMessage() {
        return message;
    }
}

