package com.ucentral.desarrollos.administracionderecursosroundrobin.model;

public class SimProcess {
    private final int id;
    private final int totalTimeSeconds;
    private final int memoryKb;
    private final int priority;
    private int remainingSeconds;
    private int quantumRemaining;
    private int blockRemaining;
    private ProcessState state;

    public SimProcess(int id, int totalTimeSeconds, int memoryKb, int priority) {
        this.id = id;
        this.totalTimeSeconds = totalTimeSeconds;
        this.memoryKb = memoryKb;
        this.priority = priority;
        this.remainingSeconds = totalTimeSeconds;
        this.quantumRemaining = 0;
        this.blockRemaining = 0;
        this.state = ProcessState.NEW;
    }

    public int getId() {
        return id;
    }

    public int getTotalTimeSeconds() {
        return totalTimeSeconds;
    }

    public int getMemoryKb() {
        return memoryKb;
    }

    public int getPriority() {
        return priority;
    }

    public int getRemainingSeconds() {
        return remainingSeconds;
    }

    public void setRemainingSeconds(int remainingSeconds) {
        this.remainingSeconds = Math.max(0, remainingSeconds);
    }

    public int getQuantumRemaining() {
        return quantumRemaining;
    }

    public void setQuantumRemaining(int quantumRemaining) {
        this.quantumRemaining = quantumRemaining;
    }

    public int getBlockRemaining() {
        return blockRemaining;
    }

    public void setBlockRemaining(int blockRemaining) {
        this.blockRemaining = Math.max(0, blockRemaining);
    }

    public ProcessState getState() {
        return state;
    }

    public void setState(ProcessState state) {
        this.state = state;
    }

    public boolean isFinished() {
        return remainingSeconds <= 0;
    }

    public String summary() {
        return "P" + id + " [pri " + priority + ", mem " + memoryKb + " KB, rem " + remainingSeconds + " s]";
    }
}


