package com.ss.sim;

import javafx.animation.AnimationTimer;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class OrbitalSimulation {
    private Canvas canvas;
    private GraphicsContext gc;

    private List<Planet> planets = new ArrayList<>();
    private Moon earthMoon;

    private double zoom = 1.0;
    private boolean paused = false;
    private double speedMultiplier = 1.0; // Adjusted speed multiplier for better control

    private AnimationTimer timer;

    private double observerLat = 0.0;
    private double observerLon = 0.0;

    private LocalDateTime simTime;

    // Scale astronomical distances to canvas
    private double distanceScale = 0.15; // Adjusted scale for better fit

    public OrbitalSimulation(Canvas canvas) {
        this.canvas = canvas;
        this.gc = canvas.getGraphicsContext2D();
        this.simTime = LocalDateTime.now();

        initPlanets();
        initMoon();
        setupTimer();
    }

    private void initPlanets() {
        planets.clear();
        planets.add(new Planet("Mercury", 58, 4, Color.GRAY));
        planets.add(new Planet("Venus", 108, 7, Color.BEIGE));
        planets.add(new Planet("Earth", 150, 10, Color.BLUE));
        planets.add(new Planet("Mars", 228, 8, Color.RED));
        planets.add(new Planet("Jupiter", 778, 20, Color.ORANGE));
        planets.add(new Planet("Saturn", 1427, 17, Color.LIGHTYELLOW));
        planets.add(new Planet("Uranus", 2871, 12, Color.LIGHTBLUE));
        planets.add(new Planet("Neptune", 4497, 12, Color.DARKBLUE));
    }

    private void initMoon() {
        Planet earth = planets.get(2);
        earthMoon = new Moon("Moon", 0.384, 3, Color.LIGHTGRAY, earth);
    }

    private void setupTimer() {
        timer = new AnimationTimer() {
            private long lastUpdate = 0;

            @Override
            public void handle(long now) {
                if (lastUpdate == 0) lastUpdate = now;
                if (!paused) {
                    double deltaSec = (now - lastUpdate) / 1e9 * speedMultiplier;
                    updatePositions(deltaSec);
                    draw();
                }
                lastUpdate = now;
            }
        };
    }

    private void updatePositions(double deltaSec) {
        for (Planet p : planets) {
            p.updatePosition(deltaSec);
        }
        earthMoon.updatePosition(deltaSec);
        simTime = simTime.plus((long) (deltaSec * 3600), ChronoUnit.SECONDS);
    }

    private double getScreenX(double x) {
        return canvas.getWidth() / 2 + x * distanceScale * zoom;
    }

    private double getScreenY(double y) {
        // Invert Y axis to center orbits properly
        return canvas.getHeight() / 2 - y * distanceScale * zoom;
    }

    private void draw() {
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());

        double cx = canvas.getWidth() / 2;
        double cy = canvas.getHeight() / 2;

        // Draw Sun at center
        gc.setFill(Color.YELLOW);
        gc.fillOval(cx - 15, cy - 15, 30, 30);

        // Draw planet orbits
        for (Planet p : planets) {
            gc.setStroke(Color.GRAY.deriveColor(0, 1, 1, 0.3));
            double r = p.getOrbitRadius() * distanceScale * zoom;
            gc.strokeOval(cx - r, cy - r, 2 * r, 2 * r);
        }

        // Draw planets
        for (Planet p : planets) {
            double x = getScreenX(p.getX());
            double y = getScreenY(p.getY());
            gc.setFill(p.getColor());
            gc.fillOval(x - p.getSize(), y - p.getSize(), p.getSize() * 2, p.getSize() * 2);

            // Saturn rings
            if ("Saturn".equals(p.getName())) {
                gc.setStroke(Color.BEIGE);
                gc.strokeOval(x - p.getSize() * 2, y - p.getSize() * 0.5, p.getSize() * 4, p.getSize());
            }
        }

        // Draw Moon orbit around Earth
        Planet earth = planets.get(2);
        double moonOrbitR = earthMoon.getOrbitRadius() * distanceScale * zoom * 1000; // scale moon orbit
        double ex = getScreenX(earth.getX());
        double ey = getScreenY(earth.getY());
        gc.setStroke(Color.GRAY.deriveColor(0, 1, 1, 0.3));
        gc.strokeOval(ex - moonOrbitR, ey - moonOrbitR, moonOrbitR * 2, moonOrbitR * 2);

        // Draw Moon with phase
        double mx = getScreenX(earthMoon.getX());
        double my = getScreenY(earthMoon.getY());

        double phase = calculateMoonPhase();
        gc.setFill(Color.BLACK);
        gc.fillOval(mx - earthMoon.getSize(), my - earthMoon.getSize(),
                earthMoon.getSize() * 2, earthMoon.getSize() * 2);
        gc.setFill(Color.LIGHTGRAY);
        gc.fillArc(mx - earthMoon.getSize(), my - earthMoon.getSize(),
                earthMoon.getSize() * 2, earthMoon.getSize() * 2,
                90, 360 * phase, javafx.scene.shape.ArcType.ROUND);
    }

    private double calculateMoonPhase() {
        Planet earth = planets.get(2);
        double dx = -earth.getX() + earthMoon.getX();
        double dy = -earth.getY() + earthMoon.getY();
        double angle = Math.atan2(dy, dx);
        double phase = (1 + Math.cos(angle)) / 2.0;
        return phase;
    }

    // --- Public controls for SkyViewApp ---
    public void zoomIn() {
        zoom *= 1.2;
    }

    public void zoomOut() {
        zoom /= 1.2;
    }

    public void togglePause() {
        paused = !paused;
    }

    public void increaseSpeed() {
        speedMultiplier *= 2;
    }

    public void decreaseSpeed() {
        speedMultiplier /= 2;
    }

    public void stop() {
        timer.stop();
    }

    public void jumpToNextEclipse() {
        paused = true;
        System.out.println("Next eclipse triggered!");
    }

    public void start() {
        timer.start();
    }

    // Observer location
    public void setObserverLat(double lat) {
        observerLat = lat;
    }

    public void setObserverLon(double lon) {
        observerLon = lon;
    }

    // --- Inner classes ---
    public static class Planet {
        private String name;
        private double orbitRadius;
        private double size;
        private Color color;
        private double angle;

        public Planet(String name, double orbitRadius, double size, Color color) {
            this.name = name;
            this.orbitRadius = orbitRadius;
            this.size = size;
            this.color = color;
            this.angle = Math.random() * 2 * Math.PI;
        }

        public void updatePosition(double deltaSec) {
            double speed = 2 * Math.PI / (orbitRadius * 0.02); // demo speed
            angle += speed * deltaSec;
        }

        public double getX() {
            return orbitRadius * Math.cos(angle);
        }

        public double getY() {
            return orbitRadius * Math.sin(angle);
        }

        public double getSize() {
            return size;
        }

        public Color getColor() {
            return color;
        }

        public double getOrbitRadius() {
            return orbitRadius;
        }

        public String getName() {
            return name;
        }
    }

    public static class Moon {
        private String name;
        private double orbitRadius;
        private double size;
        private Color color;
        private Planet planet;
        private double angle;

        public Moon(String name, double orbitRadius, double size, Color color, Planet planet) {
            this.name = name;
            this.orbitRadius = orbitRadius;
            this.size = size;
            this.color = color;
            this.planet = planet;
            this.angle = Math.random() * 2 * Math.PI;
        }

        public void updatePosition(double deltaSec) {
            double speed = 2 * Math.PI / (27 * 24 * 3600); // Moon period ~27 days
            angle += speed * deltaSec;
        }

        public double getX() {
            return planet.getX() + orbitRadius * Math.cos(angle);
        }

        public double getY() {
            return planet.getY() + orbitRadius * Math.sin(angle);
        }

        public double getSize() {
            return size;
        }

        public Color getColor() {
            return color;
        }

        public String getName() {
            return name;
        }

        public double getOrbitRadius() {
            return orbitRadius;
        }
    }
}