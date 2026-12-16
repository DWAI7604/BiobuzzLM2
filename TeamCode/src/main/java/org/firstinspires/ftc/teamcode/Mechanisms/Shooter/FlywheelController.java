package org.firstinspires.ftc.teamcode.Mechanisms.Shooter;

import com.pedropathing.controllers.filters.KalmanFilter;
import com.seattlesolvers.solverslib.controller.PIDFController;


//pretty much copied from revamped line for line

public class FlywheelController {

    // Kalman
    public static double MODEL_COVARIANCE = 6;
    public static double DATA_COVARIANCE = 2;
    PIDFController pidf;

    KalmanFilter filter;
    private double targetVelocity = 0.0;
    private double filteredVelocity = 0.0;
    private double output = 0.0;

    private double kP = 0.6;
    private double kI = 1.0;
    private double kD = 0.1;
    private double kF = 14.4;
    private double sP = 0.0;

    public FlywheelController() {
        filter = new KalmanFilter(MODEL_COVARIANCE, DATA_COVARIANCE);
        pidf = new PIDFController(kP, kI, kD, kF);
    }

    public void updateFilter(double pv) {
        filter.update(pv);
        filteredVelocity = filter.state();
    }
    public void updatePIDF(double pv, double sp) {
        if (sP != sp) {
            sP = sp;
            pidf.setSetPoint(sP);
        }
        output = pidf.calculate(pv);
    }
    public void update(double pv, double sp) {
        updateFilter(pv);
        updatePIDF(filteredVelocity, sp);
    }
    public double output() {return output;}

    public double getTargetVelocity() {
        return targetVelocity;
    }

    public double getFilteredVelocity() {return filteredVelocity;}
}