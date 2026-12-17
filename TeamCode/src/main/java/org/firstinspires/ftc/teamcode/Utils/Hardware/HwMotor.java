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
import com.seattlesolvers.solverslib.controller.PIDFController;

public class HwMotor {
    public enum Type {
        POWER,
        VELOCITY
    }

// Piecewise BangBang-Proportional control for general motor use
    // Control
    public static double DEENERGISE_POWER = 0.001;
    public static double MAX_VELOCITY = 2550; //measured qualitatively


    // Kalman
    KalmanFilter filter;
    public static double MODEL_COVARIANCE = 2;
    public static double DATA_COVARIANCE = 0.2;

    private double targetVelocity = 0.0;
    private double error = 0.0;

    private DcMotorEx motor;
    private Timer timer;
    boolean LERPING;

    private double lastPower = 0;
    private double lastVelocity = 0;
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

    public void setPower(double p) {
        if (p != lastPower) {
            motor.setPower(p);
            lastPower = p;
        }
    }
    public void setVelocity(double v) {
        if (v != lastVelocity) {
            motor.setVelocity(v);
            lastVelocity = v;
        }
    }
    public void lerpPower(double startPower, double endPower, double seconds) {
        if (getPower() != endPower && !LERPING) {
            timer.reset();
            LERPING = true;
        } else if (getPower() == endPower)
            LERPING = false;

        if (LERPING) {
            setPower(lerp(startPower, endPower, timer.seconds() / seconds));
        }
    }

    public void deenergise() {
        setPower(DEENERGISE_POWER);
    }
    public void stop() {setPower(0);}

    // Sets
    public void setZeroPowerBehaviour(DcMotor.ZeroPowerBehavior behaviour) {motor.setZeroPowerBehavior(behaviour);}
    public void setEncoderMode(DcMotor.RunMode mode) {motor.setMode(mode);}
    public void setDirection(DcMotorSimple.Direction direction) {motor.setDirection(direction);}
    public void setMaxVelocity(double v) {MAX_VELOCITY = v;}
    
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
    }
}
