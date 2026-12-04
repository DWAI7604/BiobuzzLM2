/*In the class this is used, make sure to initialise the following:
 * Encoder Mode
 * Zero Power Behaviour
 */

package org.firstinspires.ftc.teamcode.Utils.Hardware;

import static com.pedropathing.utils.Utils.lerp;

import com.pedropathing.controllers.filters.KalmanFilter;
import com.pedropathing.utils.Timer;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import org.firstinspires.ftc.teamcode.Utils.PIDF;

public class HwMotor {
    public enum ControlMode {
        RUN_WITH_CONTROL,
        RUN_WITHOUT_CONTROL,
        RUN_BUILTIN_CONTROL,
        RUN_PIDF_CONTROL
    }
    public enum MotorMode {
        SPINUP,
        REGEN,
        HOLD,
        SPINDOWN
    }
    public enum Type {
        POWER,
        VELOCITY
    }

// Piecewise BangBang-Proportional control for general motor use
    // Control
    public static double GAIN = 3.0;
    public static double DEENERGISE_POWER = 0.001;
    public static double MAX_VELOCITY = 2550; //measured qualitatively

    // Spinup
    public static double SPINUP_KICK = 1.0;
    public static double SPINUP_THRESHOLD = 0.75;
    public static double SPINUP_HYSTERESIS = 0.7;

    // Regen
    public static double REGEN_KICK = 0.4;
    public static double REGEN_THRESHOLD = 0.92;
    public static double REGEN_HYSTERESIS = 0.95;
    public static double REGEN_GAIN = 0.75;

    // Kalman
    KalmanFilter filter;
    public static double MODEL_COVARIANCE = 2;
    public static double DATA_COVARIANCE = 0.2;

    private double targetVelocity = 0.0;
    private double error = 0.0;
    private MotorMode motorMode = MotorMode.SPINUP;
    private ControlMode controlMode = ControlMode.RUN_WITHOUT_CONTROL;

    private DcMotorEx motor;
    private Timer timer;
    private PIDF pidf = new PIDF(0, 0, 0, 0);
    boolean LERPING;

    private double lastPower = 0;
    private double lastX = 0;
    private double filteredVelocity = 0.0;

    public HwMotor(DcMotorEx m) {
        motor = m;

        filter = new KalmanFilter(MODEL_COVARIANCE, DATA_COVARIANCE);
        motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        timer = new Timer();
        timer.reset();

        LERPING = false;
    }

    public void updateFilter() {
        filter.update(motor.getVelocity());
        filteredVelocity = filter.state();
        error = targetVelocity - filteredVelocity;
    }

    private double updateVelocity(double tv) {
        targetVelocity = tv;
        //TODO FIX SPINDOWN/UP LOGIC
        switch (motorMode) {
            case SPINUP:
                if (filteredVelocity > SPINUP_HYSTERESIS * targetVelocity) {
                    motorMode = (filteredVelocity < REGEN_THRESHOLD * targetVelocity) ? HwMotor.MotorMode.REGEN : HwMotor.MotorMode.HOLD;
                }
                break;
            case REGEN:
                if (filteredVelocity > REGEN_HYSTERESIS * targetVelocity) {
                    motorMode = HwMotor.MotorMode.HOLD;
                } else if (filteredVelocity < SPINUP_THRESHOLD * targetVelocity) {
                    motorMode = HwMotor.MotorMode.SPINUP;
                }
                break;
            case HOLD:
                if (filteredVelocity < SPINUP_THRESHOLD * targetVelocity) {
                    motorMode = HwMotor.MotorMode.SPINUP;
                } else if (filteredVelocity < REGEN_THRESHOLD * targetVelocity) {
                    motorMode = HwMotor.MotorMode.REGEN;
                } else if (filteredVelocity > (2 - REGEN_HYSTERESIS) * targetVelocity) {
                    motorMode = HwMotor.MotorMode.SPINDOWN;
                }
                break;
            case SPINDOWN:
                if (filteredVelocity > (2 - REGEN_THRESHOLD) * targetVelocity) {
                    motorMode = HwMotor.MotorMode.HOLD;
                }
                break;
        }
        return switch (motorMode) {
            case SPINDOWN -> DEENERGISE_POWER;
            case SPINUP -> SPINUP_KICK * Math.signum(error);
            case REGEN -> (REGEN_KICK + REGEN_GAIN * velocityToPower(error)) * Math.signum(error);
            default -> GAIN * velocityToPower(error);
        };
    }

    public double powerToVelocity(double p) {
        return p == DEENERGISE_POWER ? DEENERGISE_POWER : p * MAX_VELOCITY;
    }
    public double velocityToPower(double v) {
        return v / MAX_VELOCITY;
    }

    public void setPosition(Type type, double x) {
        switch (type) {
            case POWER:
                if (x != lastPower) {
                    switch (controlMode) {
                        case RUN_WITH_CONTROL:
                            motor.setPower(updateVelocity(powerToVelocity(x)));
                            break;
                        case RUN_PIDF_CONTROL:
                            if (lastX != x) {
                                pidf.setSetPoint(x);
                            }
                            setPosition(Type.POWER, pidf.calculate(motor.getPower()));
                        default:
                            motor.setPower(x);
                            break;
                    }
                    lastPower = x;
                }
                break;
            case VELOCITY:
                if (powerToVelocity(x) != lastPower) {
                    switch (controlMode) {
                        case RUN_WITH_CONTROL:
                            motor.setPower(updateVelocity(x));
                            break;
                        case RUN_BUILTIN_CONTROL:
                            motor.setVelocity(x);
                            break;
                        case RUN_PIDF_CONTROL:
                            if (lastX != x) {
                                pidf.setSetPoint(x);
                            }
                            setPosition(Type.VELOCITY, pidf.calculate(filteredVelocity));
                            break;
                        default:
                            motor.setPower(velocityToPower(x));
                            break;
                    }
                    lastPower = velocityToPower(x);

                }

        }
        double lastX = x;
    }

    public PIDF getPIDF() {return pidf;}
    public void lerpPower(double startPower, double endPower, double seconds) {
        if (getPower() != endPower && !LERPING) {
            timer.reset();
            LERPING = true;
        } else if (getPower() == endPower)
            LERPING = false;

        if (LERPING) {
            setPosition(HwMotor.Type.POWER,
                lerp(startPower, endPower, timer.seconds() / seconds));
        }
    }

    public void deenergise() {
        setPosition(Type.POWER, DEENERGISE_POWER);
    }
    public void stop() {
        setPosition(Type.POWER, 0);
    }

    // Sets
    public void setZeroPowerBehaviour(DcMotor.ZeroPowerBehavior behaviour) {motor.setZeroPowerBehavior(behaviour);}
    public void setEncoderMode(DcMotor.RunMode mode) {motor.setMode(mode);}
    public void setControlMode(ControlMode mode) {controlMode = mode;}
    public void setDirection(DcMotorSimple.Direction direction) {motor.setDirection(direction);}
    public void setGain(double g) {GAIN = g;}
    public void setMaxVelocity(double v) {MAX_VELOCITY = v;}
    public void setSpinupThreshold(double t) {SPINUP_THRESHOLD = t;}
    public void setSpinupHysteresis(double h) {SPINUP_HYSTERESIS = h;}
    
    // Gets
    public double getTargetVelocity() {return targetVelocity;}
    public double getError() {return error;}
    public double getMaxVelocity() {return MAX_VELOCITY;}
    public double getVelocity() {return motor.getVelocity();}
    public double getPower() {return motor.getPower();}
    public double getFilteredVelocity() {return filter.state();}
    public DcMotorEx motor() {return motor;}

    public void reset() {
        filter.reset();
        error = 0.0;
        motorMode = MotorMode.SPINUP;
    }
}
