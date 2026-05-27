package com.ucentral.desarrollos.administracionderecursosroundrobin.factory;

import com.ucentral.desarrollos.administracionderecursosroundrobin.config.SimulationConfig;
import com.ucentral.desarrollos.administracionderecursosroundrobin.model.InstructionType;
import com.ucentral.desarrollos.administracionderecursosroundrobin.model.SimProcess;

import java.util.Random;

public class ProcessFactory {
    private final Random random;
    private int nextId;

    public ProcessFactory(Random random) {
        this.random = random;
        this.nextId = 1;
    }

    public SimProcess createRandomProcess() {
        int execTime = randomRange(SimulationConfig.PROCESS_TIME_MIN, SimulationConfig.PROCESS_TIME_MAX);
        int memory = randomRange(SimulationConfig.PROCESS_MEMORY_MIN, SimulationConfig.PROCESS_MEMORY_MAX);
        int priority = randomRange(SimulationConfig.PRIORITY_MIN, SimulationConfig.PRIORITY_MAX);
        return new SimProcess(nextId++, execTime, memory, priority);
    }

    public boolean shouldAutoCreate() {
        return random.nextBoolean();
    }

    public InstructionType randomInstruction() {
        int value = randomRange(1, 3);
        if (value == 1) {
            return InstructionType.CPU;
        }
        if (value == 2) {
            return InstructionType.IO;
        }
        return InstructionType.MEMORY;
    }

    public int randomIoBlock() {
        return randomRange(SimulationConfig.IO_BLOCK_MIN, SimulationConfig.IO_BLOCK_MAX);
    }

    public int randomMemBlock() {
        return randomRange(SimulationConfig.MEM_BLOCK_MIN, SimulationConfig.MEM_BLOCK_MAX);
    }

    private int randomRange(int min, int max) {
        return min + random.nextInt(max - min + 1);
    }
}


