package org.firstinspires.ftc.teamcode.Mechanisms.Shooter;

import com.pedropathing.controllers.filters.KalmanFilter;

import org.firstinspires.ftc.teamcode.Utils.PIDF;

public class FlywheelController {
    public enum Mode {
        SPINUP,
        REGEN,
        HOLD,
        SPINDOWN
    }
    public enum ControlMode {
        BUILTIN_CONTROL,
        CUSTOM_CONTROL,
        PIDF_CONTROL
    }

    // PSF
    public static double GAIN = 1.53;
    public static double VELOCITY_FF = 1.4535;
    public static double SECONDARY_VELOCITY_FF = 2.04;
    public static double SECONDARY_SWITCH = 2080;
    public static double STATIC_FF = 140.15;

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
    public static double MODEL_COVARIANCE = 6;
    public static double DATA_COVARIANCE = 2;

    KalmanFilter filter;
    private double targetVelocity = 0.0;
    private double filteredVelocity = 0.0;
    private double error = 0.0;

    private Mode mode = Mode.SPINUP;
    private PIDF pidf;
    private ControlMode controlMode = ControlMode.PIDF_CONTROL;

    public FlywheelController() {
        pidf = new PIDF(0,0,0,0);
        filter = new KalmanFilter(MODEL_COVARIANCE, DATA_COVARIANCE);
    }

    public void update(double mv) {
        filter.update(mv);
        filteredVelocity = filter.state();
        targetVelocity = pidf.calculate(filteredVelocity);
    }
    public double updateVelocity(double tv) {
        targetVelocity = tv;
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
    public void setControlMode(ControlMode m) {controlMode = m;}

    public Mode getMode() {return mode;}
    public PIDF pidf() {return pidf;}
    public void setPidf(double p,double i, double d,double f){pidf.setPIDF(p,i,d,f);}

    public double getTargetVelocity() {return targetVelocity;}

    public double getError() {return error;}
    public double getFilteredVelocity() {return filter.state();}
}
