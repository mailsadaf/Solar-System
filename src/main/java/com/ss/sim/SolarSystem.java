package com.ss.sim;
import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

public class SolarSystem extends Application {

    static final double WIDTH = 1000;
    static final double HEIGHT = 1000;
    static final double CENTER_X = WIDTH / 2;
    static final double CENTER_Y = HEIGHT / 2;

    static final double G = 6.67430e-11;
    static final double TIME_STEP = 60 * 60 * 24; // one day
    static final double SCALE = 1 / 1.5e9;       // meters → pixels

    static class Body {
        String name;
        double x, y;
        double vx, vy;
        double mass;
        double radius;
        Color color;
        List<double[]> trail = new ArrayList<>();

        Body(String name, double x, double y, double vx, double vy,
             double mass, double radius, Color color) {
            this.name = name;
            this.x = x;
            this.y = y;
            this.vx = vx;
            this.vy = vy;
            this.mass = mass;
            this.radius = radius;
            this.color = color;
        }

        void update(List<Body> bodies) {
            double fx = 0;
            double fy = 0;

            for (Body b : bodies) {
                if (b == this) continue;

                double dx = b.x - this.x;
                double dy = b.y - this.y;
                double dist = Math.sqrt(dx * dx + dy * dy);

                if (dist == 0) continue;

                double force = G * this.mass * b.mass / (dist * dist);
                fx += force * dx / dist;
                fy += force * dy / dist;
            }

            vx += fx / mass * TIME_STEP;
            vy += fy / mass * TIME_STEP;

            x += vx * TIME_STEP;
            y += vy * TIME_STEP;

            trail.add(new double[]{
                    x * SCALE + CENTER_X,
                    y * SCALE + CENTER_Y
            });

            if (trail.size() > 500) {
                trail.remove(0);
            }
        }

        void draw(GraphicsContext gc) {
            gc.setStroke(color);
            for (int i = 1; i < trail.size(); i++) {
                gc.strokeLine(
                        trail.get(i - 1)[0], trail.get(i - 1)[1],
                        trail.get(i)[0], trail.get(i)[1]
                );
            }

            double px = x * SCALE + CENTER_X;
            double py = y * SCALE + CENTER_Y;

            gc.setFill(color);
            gc.fillOval(
                    px - radius,
                    py - radius,
                    radius * 2,
                    radius * 2
            );

            gc.setFill(Color.WHITE);
            gc.fillText(name, px + radius + 3, py);
        }
    }

    @Override
    public void start(Stage stage) {
        Canvas canvas = new Canvas(WIDTH, HEIGHT);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        List<Body> bodies = new ArrayList<>();

        Body sun = new Body(
                "Sun",
                0, 0,
                0, 0,
                1.989e30,
                10,
                Color.YELLOW
        );

        Body earth = new Body(
                "Earth",
                1.496e11, 0,
                0, 29_780,
                5.972e24,
                5,
                Color.CORNFLOWERBLUE
        );

        Body moon = new Body(
                "Moon",
                1.496e11 + 384_400_000, 0,
                0, 29_780 + 1_022,
                7.342e22,
                3,
                Color.LIGHTGRAY
        );

        Body mars = new Body(
                "Mars",
                2.279e11, 0,
                0, 24_077,
                6.39e23,
                4,
                Color.RED
        );

        bodies.add(sun);
        bodies.add(earth);
        bodies.add(moon);
        bodies.add(mars);

        new AnimationTimer() {
            @Override
            public void handle(long now) {
                gc.setFill(Color.BLACK);
                gc.fillRect(0, 0, WIDTH, HEIGHT);

                for (Body b : bodies) {
                    b.update(bodies);
                }

                for (Body b : bodies) {
                    b.draw(gc);
                }
            }
        }.start();

        stage.setTitle("Solar System Simulation (Java)");
        stage.setScene(new Scene(new javafx.scene.Group(canvas)));

        stage.show();
        stage.setOnCloseRequest(event -> {
            System.exit(0);
        });
    }

    public static void main(String[] args) {
        launch();
    }
}
