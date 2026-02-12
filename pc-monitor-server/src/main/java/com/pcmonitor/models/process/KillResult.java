package com.pcmonitor.models.process;

/**
 * Résultat d'une tentative d'arrêt d'un processus.
 */
public class KillResult {

    private int pid;
    private boolean killed;
    private String message;

    public KillResult() {
    }

    public KillResult(int pid, boolean killed, String message) {
        this.pid = pid;
        this.killed = killed;
        this.message = message;
    }

    public int getPid() {
        return pid;
    }

    public void setPid(int pid) {
        this.pid = pid;
    }

    public boolean isKilled() {
        return killed;
    }

    public void setKilled(boolean killed) {
        this.killed = killed;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}

