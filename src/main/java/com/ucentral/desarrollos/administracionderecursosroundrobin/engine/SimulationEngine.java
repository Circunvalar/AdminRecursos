package com.ucentral.desarrollos.administracionderecursosroundrobin.engine;

import com.ucentral.desarrollos.administracionderecursosroundrobin.config.SimulationConfig;
import com.ucentral.desarrollos.administracionderecursosroundrobin.factory.ProcessFactory;
import com.ucentral.desarrollos.administracionderecursosroundrobin.model.InstructionType;
import com.ucentral.desarrollos.administracionderecursosroundrobin.model.ProcessState;
import com.ucentral.desarrollos.administracionderecursosroundrobin.model.SimProcess;
import com.ucentral.desarrollos.administracionderecursosroundrobin.model.SimulationSnapshot;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;
import java.util.Random;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

public class SimulationEngine {
    private final Consumer<SimulationSnapshot> snapshotConsumer;
    private final Consumer<String> logConsumer;
    private final MemoryManager memoryManager;
    private final ProcessFactory processFactory;

    private final Deque<SimProcess> priorityQueue;
    private final Deque<SimProcess> readyQueue;
    private final List<SimProcess> blocked;
    private final List<SimProcess> suspended;
    private final Deque<SimProcess> waitingMemory;
    private final List<SimProcess> finished;

    private ScheduledExecutorService executor;
    private SimProcess running;
    private boolean runningFlag;
    private int timeSeconds;
    private int nextAutoCreateAt;
    private int totalCreated;
    private int totalFinished;

    public SimulationEngine(Consumer<SimulationSnapshot> snapshotConsumer, Consumer<String> logConsumer) {
        this.snapshotConsumer = snapshotConsumer;
        this.logConsumer = logConsumer;
        this.memoryManager = new MemoryManager(SimulationConfig.MEMORY_TOTAL_KB, SimulationConfig.SEGMENT_SIZE_KB);
        this.processFactory = new ProcessFactory(new Random());
        this.priorityQueue = new ArrayDeque<>();
        this.readyQueue = new ArrayDeque<>();
        this.blocked = new ArrayList<>();
        this.suspended = new ArrayList<>();
        this.waitingMemory = new ArrayDeque<>();
        this.finished = new ArrayList<>();
        this.running = null;
        this.runningFlag = false;
        this.timeSeconds = 0;
        this.nextAutoCreateAt = SimulationConfig.AUTO_CREATE_INTERVAL_SECONDS;
        this.totalCreated = 0;
        this.totalFinished = 0;
    }

    public void start() {
        if (runningFlag) {
            return;
        }
        runningFlag = true;
        if (executor == null || executor.isShutdown()) {
            executor = Executors.newSingleThreadScheduledExecutor();
        }
        executor.scheduleAtFixedRate(this::tickSafe, 0, 1, TimeUnit.SECONDS);
    }

    public void stop() {
        runningFlag = false;
        if (executor != null) {
            executor.shutdownNow();
            executor = null;
        }
        emitSnapshot();
    }

    public void createManualProcess() {
        if (!runningFlag) {
            return;
        }
        SimProcess process = processFactory.createRandomProcess();
        enqueueNewProcess(process, "Manual");
    }

    private void tickSafe() {
        try {
            tick();
        } catch (Exception ex) {
            logConsumer.accept("Error en simulacion: " + ex.getMessage());
        }
    }

    private void tick() {
        if (!runningFlag) {
            return;
        }
        timeSeconds++;
        handleAutoCreation();
        handleBlockedQueues();
        handleMemoryWaiting();
        dispatchIfNeeded();
        runCpuSlice();
        emitSnapshot();
    }

    private void handleAutoCreation() {
        if (timeSeconds >= nextAutoCreateAt) {
            nextAutoCreateAt = timeSeconds + SimulationConfig.AUTO_CREATE_INTERVAL_SECONDS;
            if (processFactory.shouldAutoCreate()) {
                SimProcess process = processFactory.createRandomProcess();
                enqueueNewProcess(process, "Auto");
            }
        }
    }


    private void enqueueNewProcess(SimProcess process, String source) {
        totalCreated++;
        if (memoryManager.allocate(process)) {
            process.setState(ProcessState.READY);
            if (process.getPriority() == 0) {
                priorityQueue.add(process);
            } else {
                readyQueue.add(process);
            }
            logConsumer.accept(source + " crea " + process.summary());
        } else {
            process.setState(ProcessState.WAITING_MEMORY);
            waitingMemory.add(process);
            logConsumer.accept(source + " crea " + process.summary() + " (espera memoria)");
        }
    }

    private void handleMemoryWaiting() {
        if (waitingMemory.isEmpty()) {
            return;
        }
        int attempts = waitingMemory.size();
        for (int i = 0; i < attempts; i++) {
            SimProcess process = waitingMemory.poll();
            if (process == null) {
                break;
            }
            if (memoryManager.allocate(process)) {
                process.setState(ProcessState.READY);
                if (process.getPriority() == 0) {
                    priorityQueue.add(process);
                } else {
                    readyQueue.add(process);
                }
                logConsumer.accept("Memoria asignada a " + process.summary());
            } else {
                waitingMemory.add(process);
            }
        }
    }

    private void handleBlockedQueues() {
        updateBlockedList(blocked, ProcessState.BLOCKED);
        updateBlockedList(suspended, ProcessState.SUSPENDED);
    }

    private void updateBlockedList(List<SimProcess> list, ProcessState state) {
        if (list.isEmpty()) {
            return;
        }
        List<SimProcess> ready = new ArrayList<>();
        for (SimProcess process : list) {
            process.setBlockRemaining(process.getBlockRemaining() - 1);
            process.setRemainingSeconds(process.getRemainingSeconds() - 1);
            if (process.isFinished()) {
                finishProcess(process);
            } else if (process.getBlockRemaining() <= 0) {
                process.setState(ProcessState.READY);
                ready.add(process);
            }
        }
        list.removeIf(p -> p.getState() != state);
        for (SimProcess process : ready) {
            if (process.getPriority() == 0) {
                priorityQueue.add(process);
            } else {
                readyQueue.add(process);
            }
            logConsumer.accept(process.summary() + " vuelve a listo");
        }
    }

    private void dispatchIfNeeded() {
        if (running != null) {
            return;
        }
        if (!priorityQueue.isEmpty()) {
            running = priorityQueue.poll();
            running.setState(ProcessState.RUNNING);
            running.setQuantumRemaining(0);
            logConsumer.accept("CPU toma " + running.summary() + " (prioridad)");
            return;
        }
        if (!readyQueue.isEmpty()) {
            running = readyQueue.poll();
            running.setState(ProcessState.RUNNING);
            running.setQuantumRemaining(SimulationConfig.QUANTUM_SECONDS);
            logConsumer.accept("CPU toma " + running.summary() + " (RR)");
        }
    }

    private void runCpuSlice() {
        if (running == null) {
            return;
        }
        if (running.getPriority() == 0) {
            running.setRemainingSeconds(running.getRemainingSeconds() - 1);
            if (running.isFinished()) {
                finishProcess(running);
                running = null;
            }
            return;
        }

        if (running.getQuantumRemaining() <= 0) {
            InstructionType instruction = processFactory.randomInstruction();
            if (instruction == InstructionType.CPU) {
                running.setQuantumRemaining(SimulationConfig.QUANTUM_SECONDS);
            } else {
                int blockTime = instruction == InstructionType.IO
                        ? processFactory.randomIoBlock()
                        : processFactory.randomMemBlock();
                blockTime = Math.min(blockTime, running.getRemainingSeconds());
                running.setBlockRemaining(blockTime);
                running.setState(instruction == InstructionType.IO ? ProcessState.BLOCKED : ProcessState.SUSPENDED);
                if (instruction == InstructionType.IO) {
                    blocked.add(running);
                    logConsumer.accept(running.summary() + " bloqueado por E/S " + blockTime + " s");
                } else {
                    suspended.add(running);
                    logConsumer.accept(running.summary() + " suspendido por memoria " + blockTime + " s");
                }
                running = null;
                return;
            }
        }

        running.setRemainingSeconds(running.getRemainingSeconds() - 1);
        running.setQuantumRemaining(running.getQuantumRemaining() - 1);

        if (running.isFinished()) {
            finishProcess(running);
            running = null;
            return;
        }
        if (running.getQuantumRemaining() <= 0) {
            running.setState(ProcessState.READY);
            readyQueue.add(running);
            logConsumer.accept(running.summary() + " vuelve a cola RR");
            running = null;
        }
    }

    private void finishProcess(SimProcess process) {
        process.setState(ProcessState.FINISHED);
        memoryManager.release(process);
        finished.add(process);
        totalFinished++;
        logConsumer.accept(process.summary() + " termina");
    }

    private void emitSnapshot() {
        List<String> priority = toSummary(priorityQueue);
        List<String> ready = toSummary(readyQueue);
        List<String> blockedSummary = toSummary(blocked, ProcessState.BLOCKED);
        List<String> suspendedSummary = toSummary(suspended, ProcessState.SUSPENDED);
        List<String> waitingSummary = toSummary(waitingMemory);
        List<String> finishedSummary = finished.stream()
                .sorted(Comparator.comparingInt(SimProcess::getId))
                .map(SimProcess::summary)
                .toList();

        SimulationSnapshot snapshot = new SimulationSnapshot(
                timeSeconds,
                memoryManager.getUsedKb(),
                memoryManager.getTotalKb(),
                running == null ? null : running.summary(),
                priority,
                ready,
                blockedSummary,
                suspendedSummary,
                waitingSummary,
                finishedSummary,
                totalCreated,
                totalFinished,
                priorityQueue.size(),
                readyQueue.size(),
                blockedSummary.size(),
                suspendedSummary.size(),
                waitingSummary.size()
        );
        snapshotConsumer.accept(snapshot);
    }

    private List<String> toSummary(Deque<SimProcess> queue) {
        List<String> values = new ArrayList<>();
        for (SimProcess process : queue) {
            values.add(process.summary());
        }
        return values;
    }

    private List<String> toSummary(List<SimProcess> list, ProcessState state) {
        List<String> values = new ArrayList<>();
        for (SimProcess process : list) {
            if (process.getState() == state) {
                values.add(process.summary() + " (" + process.getBlockRemaining() + " s)");
            }
        }
        return values;
    }

}

