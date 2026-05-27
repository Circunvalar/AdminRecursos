package com.ucentral.desarrollos.administracionderecursosroundrobin.model;

import java.util.List;

public record SimulationSnapshot(
        int timeSeconds,
        int memoryUsedKb,
        int memoryTotalKb,
        String running,
        List<String> priorityQueue,
        List<String> readyQueue,
        List<String> blocked,
        List<String> suspended,
        List<String> waitingMemory,
        List<String> finished,
        int totalCreated,
        int totalFinished,
        int countPriority,
        int countReady,
        int countBlocked,
        int countSuspended,
        int countWaitingMemory
) {
}

