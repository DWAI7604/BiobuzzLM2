package org.firstinspires.ftc.teamcode.Mechanisms.Taker;

import com.qualcomm.robotcore.hardware.DistanceSensor;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

public class DistanceSensorX {
    private final DistanceSensor distanceSensor;
    private final Telemetry telemetry;

    public DistanceSensorX(DistanceSensor ds, Telemetry te){
        //Init passed objects
        distanceSensor = ds;
        telemetry = te;
    }

    public double getDistance() {
        return distanceSensor.getDistance(DistanceUnit.CM);
    }

    public void telemetry() {
        telemetry.addData("Distance (cm)", getDistance());
        telemetry.addLine("==========================================");
        telemetry.update();
    }

    public void loop(){
        telemetry();
    }
}