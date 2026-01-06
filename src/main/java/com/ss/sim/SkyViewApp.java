package com.ss.sim;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

public class SkyViewApp extends Application {

    private OrbitalSimulation simulation;

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Solar System Sky View");

        // Canvas for simulation
        Canvas canvas = new Canvas(1200, 1200);

        simulation = new OrbitalSimulation(canvas);

        // Observer controls
        Label latLabel = new Label("Latitude:");
        TextField latField = new TextField("0");
        Label lonLabel = new Label("Longitude:");
        TextField lonField = new TextField("0");
        Button setObserverBtn = new Button("Set Observer");

        setObserverBtn.setOnAction(e -> {
            try {
                double lat = Double.parseDouble(latField.getText());
                double lon = Double.parseDouble(lonField.getText());
                simulation.setObserverLat(lat);
                simulation.setObserverLon(lon);
            } catch (NumberFormatException ex) {
                System.out.println("Invalid latitude/longitude");
            }
        });

        HBox observerBox = new HBox(10, latLabel, latField, lonLabel, lonField, setObserverBtn);
        observerBox.setPadding(new Insets(10));

        // Simulation control buttons
        Button zoomInBtn = new Button("Zoom In >");
        Button zoomOutBtn = new Button("Zoom Out <");
        Button pauseBtn = new Button("Pause/Resume");
        Button speedUpBtn = new Button("Speed +");
        Button speedDownBtn = new Button("Speed -");
        Button nextEclipseBtn = new Button("Next Eclipse N");

        zoomInBtn.setOnAction(e -> simulation.zoomIn());
        zoomOutBtn.setOnAction(e -> simulation.zoomOut());
        pauseBtn.setOnAction(e -> simulation.togglePause());
        speedUpBtn.setOnAction(e -> simulation.increaseSpeed());
        speedDownBtn.setOnAction(e -> simulation.decreaseSpeed());
        nextEclipseBtn.setOnAction(e -> simulation.jumpToNextEclipse());

        HBox controlBox = new HBox(10, zoomOutBtn, zoomInBtn, pauseBtn, speedDownBtn, speedUpBtn, nextEclipseBtn);
        controlBox.setPadding(new Insets(10));

        BorderPane root = new BorderPane();
        root.setCenter(canvas);
        root.setTop(observerBox);
        root.setBottom(controlBox);

        Scene scene = new Scene(root);
        scene.setOnKeyPressed(event -> {
            switch (event.getCode()) {
                case PLUS, EQUALS -> simulation.zoomIn();
                case MINUS -> simulation.zoomOut();
                case SPACE -> simulation.togglePause();
                case UP -> simulation.increaseSpeed();
                case DOWN -> simulation.decreaseSpeed();
                case N -> simulation.jumpToNextEclipse();
            }
        });
        primaryStage.setScene(scene);
        primaryStage.show();

        // Start simulation
        simulation.start();
    }

    @Override
    public void stop() {
        simulation.stop();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
