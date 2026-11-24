package org.firstinspires.ftc.teamcode.Mechanisms.Shooter;

import com.pedropathing.controllers.filters.KalmanFilter;

//pretty much copied from revamped line for line

public class FlywheelController {
    public enum Mode {
        SPINUP,
        REGEN,
        HOLD,
        SPINDOWN
    }

    // PSF
    public static double GAIN = 0.0006;
    public static double VELOCITY_FF = 0.00057;
    public static double SECONDARY_VELOCITY_FF = 0.0008;
    public static double SECONDARY_SWITCH = 2080;
    public static double STATIC_FF = 0.055;

    // Spinup
    public static double SPINUP_KICK = 1.0;
    public static double SPINUP_THRESHOLD = 0.75;
    public static double SPINUP_HYSTERESIS = 0.7;

    // Regen
    public static double REGEN_KICK = 0.4;
    public static double REGEN_THRESHOLD = 0.92;
    public static double REGEN_HYSTERESIS = 0.95;
    public static double REGEN_GAIN = 0.0003;

    // Kalman
    public static double STATE_STANDARD_DEVIATION = 2;
    public static double MEASUREMENT_STANDARD_DEVIATION = 0.2;

    KalmanFilter filter;
    private double targetVelocity = 0.0;
    private double error = 0.0;
    private Mode mode = Mode.SPINUP;

    public FlywheelController() {
        filter = new KalmanFilter(STATE_STANDARD_DEVIATION, MEASUREMENT_STANDARD_DEVIATION);
    }

    public double update(double measuredVelocity, double commandedVelocity) {
        filter.update(measuredVelocity);
        double filteredVelocity = filter.state();
        targetVelocity = commandedVelocity;

        error = targetVelocity - filteredVelocity;

        switch (mode) {
            case SPINUP:
                if (filteredVelocity > SPINUP_HYSTERESIS * targetVelocity) {
                    mode = (filteredVelocity < REGEN_THRESHOLD * targetVelocity) ? Mode.REGEN : Mode.HOLD;
                }
                break;
            case REGEN:
                if (filteredVelocity > REGEN_HYSTERESIS * targetVelocity) {
                    mode = Mode.HOLD;
                } else if (filteredVelocity < SPINUP_THRESHOLD * targetVelocity) {
                    mode = Mode.SPINUP;
                }
                break;
            case HOLD:
                if (filteredVelocity < SPINUP_THRESHOLD * targetVelocity) {
                    mode = Mode.SPINUP;
                } else if (filteredVelocity < REGEN_THRESHOLD * targetVelocity) {
                    mode = Mode.REGEN;
                } else if (filteredVelocity > (2 - REGEN_HYSTERESIS) * targetVelocity) {
                    mode = Mode.SPINDOWN;
                }
                break;
            case SPINDOWN:
                if (filteredVelocity > (2 - REGEN_THRESHOLD) * targetVelocity) {
                    mode = Mode.HOLD;
                }
                break;
        }

        return switch (mode) {
            case SPINDOWN -> 0;
            case SPINUP -> SPINUP_KICK * Math.signum(error);
            case REGEN -> (REGEN_KICK + REGEN_GAIN * error) * Math.signum(error); //change this to use FF in the future if viable
            case HOLD -> {
                double velocityFF = targetVelocity < SECONDARY_SWITCH ? targetVelocity * SECONDARY_VELOCITY_FF
                        : targetVelocity * VELOCITY_FF;
                yield GAIN * error + velocityFF + STATIC_FF * Math.signum(error);
            }
        };
    }

    public void reset() {
        filter.reset();
        error = 0.0;
        mode = Mode.SPINUP;
    }

    public Mode getMode() {
        return mode;
    }

    public double getTargetVelocity() {
        return targetVelocity;
    }

    public double getError() {
        return error;
    }
    public double getFilteredVelocity() {return filter.state();}
}
