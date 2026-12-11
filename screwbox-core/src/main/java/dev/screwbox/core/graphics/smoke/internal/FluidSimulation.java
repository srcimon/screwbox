package dev.screwbox.core.graphics.smoke.internal;

import dev.screwbox.core.Percent;
import dev.screwbox.core.Vector;
import dev.screwbox.core.graphics.Color;
import dev.screwbox.core.utils.MathUtil;

import java.util.Arrays;

import static java.util.Objects.nonNull;

public class FluidSimulation {

    private final int resolution;
    private final int resolutionMinusTwo; // performance
    private final int resolutionMinusOne; // performance
    private final double physicalCellSize; // performance

    private final double[] densityR;
    private final double[] densityR0;

    private final double[] densityG;
    private final double[] densityG0;

    private final double[] densityB;
    private final double[] densityB0;

    private final double[] densityA;
    private final double[] densityA0;

    private final double[] velocityX;
    private final double[] velocityX0;

    private final double[] velocityY;
    private final double[] velocityY0;

    private final boolean[] obstacles;

    private Boolean hasDensity = false;

    public FluidSimulation(final int resolution) {
        this.resolution = resolution;
        this.resolutionMinusTwo = resolution - 2;
        this.resolutionMinusOne = resolution - 1;
        this.physicalCellSize = 1.0 / resolutionMinusTwo;
        final int cellCount = resolution * resolution;
        this.densityR = new double[cellCount];
        this.densityR0 = new double[cellCount];
        this.densityG = new double[cellCount];
        this.densityG0 = new double[cellCount];
        this.densityB = new double[cellCount];
        this.densityB0 = new double[cellCount];
        this.densityA = new double[cellCount];
        this.densityA0 = new double[cellCount];
        this.velocityX = new double[cellCount];
        this.velocityX0 = new double[cellCount];
        this.velocityY = new double[cellCount];
        this.velocityY0 = new double[cellCount];
        this.obstacles = new boolean[cellCount];
    }

    public int resolution() {
        return resolution;
    }

    public boolean hasDensity() {
        if (nonNull(hasDensity)) {
            return hasDensity;
        }
        final int cellCount = resolution * resolution;

        for (int i = 0; i < cellCount; i++) {
            if (densityR[i] > 0 || densityG[i] > 0 || densityB[i] > 0 || densityA[i] > 0) {
                hasDensity = true;
                return true;
            }
        }
        hasDensity = false;
        return false;
    }

    public void addDensity(final int x, final int y, final double amount, final Color color) {
        final int index = index(x, y);
        if (isInGrid(x, y) && isFree(index)) {
            hasDensity = true;
            densityR[index] += color.r() / 255.0 * amount;
            densityG[index] += color.g() / 255.0 * amount;
            densityB[index] += color.b() / 255.0 * amount;
            densityA[index] += color.opacity().value() * amount;
        }
    }

    private boolean isFree(final int index) {
        return !obstacles[index];
    }

    public Color densityAt(final int x, final int y) {
        final int index = index(x, y);
        return Color.rgb(
            Color.clampRgbRange((int) (densityR[index] * 255.0)),
            Color.clampRgbRange((int) (densityG[index] * 255.0)),
            Color.clampRgbRange((int) (densityB[index] * 255.0)),
            Percent.of(densityA[index]));
    }

    public Vector velocityAt(final int x, final int y) {
        final int index = index(x, y);
        return Vector.of(velocityX[index], velocityY[index]);
    }

    public void addVelocity(final int x, final int y, final Vector velocity) {
        final int index = index(x, y);
        if (isInGrid(x, y) && isFree(index)) {
            velocityX[index] += velocity.x();
            velocityY[index] += velocity.y();
        }
    }

    public void advanceVelocity(final int x, final int y, final Vector velocity, final double delta) {
        final int index = index(x, y);
        if (isInGrid(x, y) && isFree(index)) {
            velocityX[index] = MathUtil.advance(velocityX[index], velocity.x(), delta);
            velocityY[index] = MathUtil.advance(velocityY[index], velocity.y(), delta);
        }
    }

    public boolean isInGrid(final int x, final int y) {
        return x > 0 &&
               y > 0 &&
               x < resolution &&
               y < resolution;
    }

    public DensityInfo densityData() {
        return new DensityInfo(resolution, densityR, densityG, densityB, densityA);
    }

    private int index(final int x, final int y) {
        return x + y * resolution;
    }

    public void step(final double delta, final double viscosity, final double diffusion, final int iterations) {
        // diffuse the volecities x and y
        diffuseVelocity(delta, viscosity, iterations);

        // clean up so that same amount of fluid is everywhere
        project(velocityX0, velocityY0, velocityX, velocityY, iterations);

        // advect velocities
        advect(velocityX, velocityX0, velocityX0, velocityY0, delta);
        advect(velocityY, velocityY0, velocityX0, velocityY0, delta);

        // clean that up
        project(velocityX, velocityY, velocityX0, velocityY0, iterations);

        // diffuse all colors
        diffuseRGB(diffusion, delta, iterations);

        // advect all three color channels using the solved velocities
        advect(densityR, densityR0, velocityX, velocityY, delta);
        advect(densityG, densityG0, velocityX, velocityY, delta);
        advect(densityB, densityB0, velocityX, velocityY, delta);
        advect(densityA, densityA0, velocityX, velocityY, delta);

        // avoid velocity stacking at boundary
//        resetBoundaryVelocity();
    }

    private void diffuseVelocity(final double delta, final double diffuse, final int iterations) {
        final double a = calculateA(delta, diffuse);
        double cRecip = 1.0 / (1.0 + 4.0 * a);

        for (int iteration = 0; iteration < iterations; iteration++) {
            for (int y = 1; y < resolutionMinusOne; y++) {
                final int row = y * resolution;


                for (int x = 1; x < resolutionMinusOne; x++) {
                    diffuseVelocityCell(x, row, a, cRecip);
                }
            }
        }
    }

    private void diffuseVelocityCell(final int x, final int row, final double a, final double cRecip) {
        final int index = x + row;
        if (obstacles[index]) {
            velocityX0[index] = 0;
            velocityY0[index] = 0;
            return;
        }

        final int top = x + row - resolution;
        final int bottom = x + row + resolution;
        final int left = index - 1;
        final int right = index + 1;

        final double nLeft = obstacles[left] ? -velocityX0[index] : velocityX0[left];
        final double nRight = obstacles[right] ? -velocityX0[index] : velocityX0[right];
        final double nTop = velocityX0[obstacles[top] ? index : top];
        final double nBot = velocityX0[obstacles[bottom] ? index : bottom];

        final double nLeftY = velocityY0[obstacles[left] ? index : left];
        final double nRightY = velocityY0[obstacles[right] ? index : right];
        final double nTopY = obstacles[top] ? -velocityY0[index] : velocityY0[top];
        final double nBotY = obstacles[bottom] ? -velocityY0[index] : velocityY0[bottom];

        velocityX0[index] = (velocityX[index] + a * (nRight + nLeft + nBot + nTop)) * cRecip;
        velocityY0[index] = (velocityY[index] + a * (nRightY + nLeftY + nBotY + nTopY)) * cRecip;
    }

    private double calculateA(final double delta, final double diffuse) {
        return delta * diffuse * resolutionMinusTwo * resolutionMinusTwo;
    }

    private void diffuseRGB(final double diffuse, final double delta, final int iterations) {
        final double a = calculateA(delta, diffuse);
        final double cRecip = 1.0 / (1.0 + 4.0 * a);

        for (int iteration = 0; iteration < iterations; iteration++) {
            for (int j = 1; j < resolutionMinusOne; j++) {
                final int row = j * resolution;
                final int topRow = row - resolution;
                final int botRow = row + resolution;

                for (int i = 1; i < resolutionMinusOne; i++) {
                    final int curr = i + row;

                    if (obstacles[curr]) {
                        densityR0[curr] = 0;
                        densityG0[curr] = 0;
                        densityB0[curr] = 0;
                        densityA0[curr] = 0;
                        continue;
                    }

                    final int left = obstacles[curr - 1] ? curr : curr - 1;
                    final int right = obstacles[curr + 1] ? curr : curr + 1;
                    final int top = obstacles[topRow + i] ? curr : topRow + i;
                    final int bot = obstacles[botRow + i] ? curr : botRow + i;

                    densityR0[curr] = (densityR[curr] + a * (densityR0[right] + densityR0[left] + densityR0[bot] + densityR0[top])) * cRecip;
                    densityG0[curr] = (densityG[curr] + a * (densityG0[right] + densityG0[left] + densityG0[bot] + densityG0[top])) * cRecip;
                    densityB0[curr] = (densityB[curr] + a * (densityB0[right] + densityB0[left] + densityB0[bot] + densityB0[top])) * cRecip;
                    densityA0[curr] = (densityA[curr] + a * (densityA0[right] + densityA0[left] + densityA0[bot] + densityA0[top])) * cRecip;
                }
            }
        }
    }

    public void fade(final double fade) {
        for (int i = 0; i < densityR.length; i++) {
            densityR[i] = Math.max(0, densityR[i] - fade);
            densityG[i] = Math.max(0, densityG[i] - fade);
            densityB[i] = Math.max(0, densityB[i] - fade);
            densityA[i] = Math.max(0, densityA[i] - fade);
        }

        // cache maybe invalid
        if (Boolean.TRUE.equals(hasDensity)) {
            hasDensity = null;
        }
    }

    private void linearSolve(final double[] x, final double[] x0, final int iterations) {
        for (int k = 0; k < iterations; k++) {
            linearSolveInteration(x, x0);
        }
    }

    private void linearSolveInteration(final double[] x, final double[] x0) {
        for (int j = 1; j < resolutionMinusOne; j++) {
            int indexCurrent = 1 + j * resolution;
            int indexLeft = indexCurrent - 1;
            int indexRight = indexCurrent + 1;
            int indexTop = indexCurrent - resolution;
            int indexBottom = indexCurrent + resolution;

            for (int i = 1; i < resolutionMinusOne; i++) {
                if (obstacles[indexCurrent]) {
                    x[indexCurrent] = 0;
                } else {
                    final double nRight = x[obstacles[indexRight] ? indexCurrent : indexRight];
                    final double nLeft = x[obstacles[indexLeft] ? indexCurrent : indexLeft];
                    final double nBottom = x[obstacles[indexBottom] ? indexCurrent : indexBottom];
                    final double nTop = x[obstacles[indexTop] ? indexCurrent : indexTop];
                    x[indexCurrent] = (x0[indexCurrent] + nRight + nLeft + nBottom + nTop) * 0.25;
                }

                indexCurrent++;
                indexLeft++;
                indexRight++;
                indexTop++;
                indexBottom++;
            }
        }
    }

    private void project(final double[] velocX, final double[] velocY, final double[] p, final double[] div, final int iter) {
        projectVelocities(velocX, velocY, p, div);
        linearSolve(p, div, iter);
        projectVelocities(velocX, velocY, p);
    }

    private void projectVelocities(final double[] velocX, final double[] velocY, final double[] p, final double[] div) {
        for (int j = 1; j < resolutionMinusOne; j++) {
            for (int i = 1; i < resolutionMinusOne; i++) {
                final int index = index(i, j);

                if (obstacles[index]) {
                    div[index] = 0;
                    p[index] = 0;
                    continue;
                }

                final int left = index(i - 1, j);
                final int right = index(i + 1, j);
                final int top = index(i, j - 1);
                final int bot = index(i, j + 1);

                div[index] = -0.5 * physicalCellSize * (velocX[right] - velocX[left] + velocY[bot] - velocY[top]);
                p[index] = 0;
            }
        }
    }

    private void resetBoundaryVelocity() {
        for (int i = 0; i < resolution; i++) {
            // top
            velocityX[i] = 0;
            velocityY[i] = 0;
            velocityX0[i] = 0;
            velocityY0[i] = 0;

            // bottom
            final int bottomIndex = resolutionMinusOne * resolution + i;
            velocityX[bottomIndex] = 0;
            velocityY[bottomIndex] = 0;

            // left
            final int leftIndex = i * resolution;
            velocityX[leftIndex] = 0;
            velocityY[leftIndex] = 0;

            // right
            final int rightIndex = leftIndex + resolutionMinusOne;
            velocityX[rightIndex] = 0;
            velocityY[rightIndex] = 0;
        }
    }

    private void projectVelocities(final double[] velocX, final double[] velocY, final double[] p) {
        for (int y = 1; y < resolutionMinusOne; y++) {
            for (int x = 1; x < resolutionMinusOne; x++) {
                final int index = index(x, y);

                if (obstacles[index]) {
                    velocX[index] = 0;
                    velocY[index] = 0;
                    continue;
                }

                final int left = index(x - 1, y);
                final int right = index(x + 1, y);
                final int top = index(x, y - 1);
                final int bot = index(x, y + 1);

                // mirror pressure
                final double pressureLeft = p[obstacles[left] ? index : left];
                final double pressureRight = p[obstacles[right] ? index : right];
                final double pressureTop = p[obstacles[top] ? index : top];
                final double pressureBottom = p[obstacles[bot] ? index : bot];

                velocX[index] -= 0.5 * (pressureRight - pressureLeft) / physicalCellSize;
                velocY[index] -= 0.5 * (pressureBottom - pressureTop) / physicalCellSize;
            }
        }
    }

    private void advect(final double[] d, final double[] d0, final double[] velocX, final double[] velocY, final double dt) {
        final double tdRes = dt * resolutionMinusTwo;
        final double maxVal = resolution - 1.5;

        for (int j = 1; j < resolutionMinusOne; j++) {
            for (int i = 1; i < resolutionMinusOne; i++) {
                final int ix = index(i, j);

                if (obstacles[ix]) {
                    d[ix] = 0;
                    continue;
                }

                final double x = Math.clamp(i - tdRes * velocX[ix], 0.5, maxVal);
                final double y = Math.clamp(j - tdRes * velocY[ix], 0.5, maxVal);

                final int i0i = (int) x;
                final int j0i = (int) y;
                final int i1i = i0i + 1;
                final int j1i = j0i + 1;

                final double s1 = x - i0i;
                final double s0 = 1.0 - s1;
                final double t1 = y - j0i;
                final double t0 = 1.0 - t1;

                final int base0 = j0i * resolution;
                final int base1 = j1i * resolution;

                final int idx00 = base0 + i0i;
                final int idx10 = base0 + i1i;
                final int idx01 = base1 + i0i;
                final int idx11 = base1 + i1i;

                final double m00 = obstacles[idx00] ? 0.0 : 1.0;
                final double m01 = obstacles[idx01] ? 0.0 : 1.0;
                final double m10 = obstacles[idx10] ? 0.0 : 1.0;
                final double m11 = obstacles[idx11] ? 0.0 : 1.0;

                d[ix] = s0 * (t0 * d0[idx00] * m00 + t1 * d0[idx01] * m01) +
                        s1 * (t0 * d0[idx10] * m10 + t1 * d0[idx11] * m11);
            }
        }
    }

    public void loadCells(final FluidSimulation source, final int deltaX, final int deltaY) {
        hasDensity = null;
        final double resolutionFactor = (double) resolution / (double) source.resolution;
        for (int x = 1; x < resolutionMinusOne; x++) {
            for (int y = 1; y < resolutionMinusOne; y++) {

                final int xOld = x + deltaX;
                final int yOld = y + deltaY;

                if (xOld >= 1 && xOld < source.resolutionMinusOne &&
                    yOld >= 1 && yOld < source.resolutionMinusOne) {

                    int ix = x + y * resolution;
                    int ixOld = xOld + yOld * source.resolution;

                    densityR[ix] = source.densityR[ixOld];
                    densityR0[ix] = source.densityR0[ixOld];
                    densityG[ix] = source.densityG[ixOld];
                    densityG0[ix] = source.densityG0[ixOld];

                    densityB[ix] = source.densityB[ixOld];
                    densityB0[ix] = source.densityB0[ixOld];
                    densityA[ix] = source.densityA[ixOld];
                    densityA0[ix] = source.densityA0[ixOld];

                    velocityX[ix] = source.velocityX[ixOld] * resolutionFactor;
                    velocityX0[ix] = source.velocityX0[ixOld] * resolutionFactor;
                    velocityY[ix] = source.velocityY[ixOld] * resolutionFactor;
                    velocityY0[ix] = source.velocityY0[ixOld] * resolutionFactor;

                    obstacles[ix] = source.obstacles[ixOld];
                }
            }
        }
    }

    public void setObstacle(final int x, final int y) {
        if (isInGrid(x, y)) {
            obstacles[index(x, y)] = true;
        }
    }

    public void clearObstacles() {
        Arrays.fill(obstacles, false);
    }
}
