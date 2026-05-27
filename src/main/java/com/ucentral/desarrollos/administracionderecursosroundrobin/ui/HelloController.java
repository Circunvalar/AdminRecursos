package com.ucentral.desarrollos.administracionderecursosroundrobin.ui;

import com.ucentral.desarrollos.administracionderecursosroundrobin.engine.SimulationEngine;
import com.ucentral.desarrollos.administracionderecursosroundrobin.model.SimulationSnapshot;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TextArea;

public class HelloController {
    @FXML
    private Button startButton;

    @FXML
    private Button stopButton;

    @FXML
    private Button createButton;

    @FXML
    private Label statusLabel;

    @FXML
    private Label timeLabel;

    @FXML
    private Label memoryLabel;

    @FXML
    private ProgressBar memoryBar;

    @FXML
    private Label runningLabel;

    @FXML
    private Label createdLabel;

    @FXML
    private Label finishedCountLabel;

    @FXML
    private Label priorityCountLabel;

    @FXML
    private Label readyCountLabel;

    @FXML
    private Label blockedCountLabel;

    @FXML
    private Label suspendedCountLabel;

    @FXML
    private Label waitingCountLabel;

    @FXML
    private ListView<String> priorityQueueList;

    @FXML
    private ListView<String> readyQueueList;

    @FXML
    private ListView<String> blockedList;

    @FXML
    private ListView<String> suspendedList;

    @FXML
    private ListView<String> waitingMemoryList;

    @FXML
    private ListView<String> finishedList;

    @FXML
    private TextArea logArea;

    private SimulationEngine engine;

    @FXML
    private void initialize() {
        stopButton.setDisable(true);
        createButton.setDisable(true);
        logArea.setEditable(false);
        logArea.setWrapText(true);
        statusLabel.setText("Estado: detenido");
        memoryBar.setProgress(0);
        engine = new SimulationEngine(this::onSnapshot, this::onLogEvent);
    }

    @FXML
    private void onStartClicked() {
        engine.start();
        startButton.setDisable(true);
        stopButton.setDisable(false);
        createButton.setDisable(false);
        statusLabel.setText("Estado: corriendo");
        appendLog("Simulacion iniciada.");
    }

    @FXML
    private void onStopClicked() {
        engine.stop();
        startButton.setDisable(false);
        stopButton.setDisable(true);
        createButton.setDisable(true);
        statusLabel.setText("Estado: detenido");
        appendLog("Simulacion detenida. Estructuras finales mostradas.");
    }

    @FXML
    private void onCreateClicked() {
        engine.createManualProcess();
    }

    private void onSnapshot(SimulationSnapshot snapshot) {
        Platform.runLater(() -> {
            timeLabel.setText("Tiempo: " + snapshot.timeSeconds() + " s");
            memoryLabel.setText("Memoria: " + snapshot.memoryUsedKb() + " / " + snapshot.memoryTotalKb() + " KB");
            runningLabel.setText(snapshot.running() == null ? "CPU: libre" : "CPU: " + snapshot.running());
            double total = snapshot.memoryTotalKb();
            memoryBar.setProgress(total == 0 ? 0 : snapshot.memoryUsedKb() / total);

            createdLabel.setText(String.valueOf(snapshot.totalCreated()));
            finishedCountLabel.setText(String.valueOf(snapshot.totalFinished()));
            priorityCountLabel.setText(String.valueOf(snapshot.countPriority()));
            readyCountLabel.setText(String.valueOf(snapshot.countReady()));
            blockedCountLabel.setText(String.valueOf(snapshot.countBlocked()));
            suspendedCountLabel.setText(String.valueOf(snapshot.countSuspended()));
            waitingCountLabel.setText(String.valueOf(snapshot.countWaitingMemory()));

            priorityQueueList.getItems().setAll(snapshot.priorityQueue());
            readyQueueList.getItems().setAll(snapshot.readyQueue());
            blockedList.getItems().setAll(snapshot.blocked());
            suspendedList.getItems().setAll(snapshot.suspended());
            waitingMemoryList.getItems().setAll(snapshot.waitingMemory());
            finishedList.getItems().setAll(snapshot.finished());
        });
    }

    private void onLogEvent(String message) {
        Platform.runLater(() -> appendLog(message));
    }

    private void appendLog(String message) {
        logArea.appendText(message + System.lineSeparator());
    }
}

