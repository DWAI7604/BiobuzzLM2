package org.firstinspires.ftc.teamcode.Mechanisms.Shooter;

import com.pedropathing.controllers.filters.KalmanFilter;

//pretty much copied from revamped line for line

public class FlywheelController {
    public enum ControlMode {
        BUILTIN_CONTROL,
        CUSTOM_CONTROL
    }

    // Kalman
    public static double MODEL_COVARIANCE = 6;
    public static double DATA_COVARIANCE = 2;

    KalmanFilter filter;
    private double targetVelocity = 0.0;
    private double filteredVelocity = 0.0;
    private ControlMode controlMode = ControlMode.BUILTIN_CONTROL;

    public FlywheelController() {
        filter = new KalmanFilter(MODEL_COVARIANCE, DATA_COVARIANCE);

    }

    public void updateFilter(double mv) {
        filter.update(mv);
        filteredVelocity = filter.state();
    }

    public void setControlMode(ControlMode m) {controlMode = m;}

    public double getTargetVelocity() {
        return targetVelocity;
    }

    public double getFilteredVelocity() {return filter.state();}
}