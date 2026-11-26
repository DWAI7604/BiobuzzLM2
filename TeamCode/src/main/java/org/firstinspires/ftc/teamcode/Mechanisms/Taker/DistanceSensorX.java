package org.firstinspires.ftc.teamcode.Mechanisms.Taker;

import com.pedropathing.utils.Timer;
import com.qualcomm.robotcore.hardware.DistanceSensor;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

public class DistanceSensorX {
    private final DistanceSensor distanceSensor;
    private final Telemetry telemetry;
    private final Timer distanceSensorTimer;
    private final Timer missTimer;
    private final int DIST = 5; // distance to a ball
    private final double TIME_FOR_BALL = 0.5; // seconds to detect a ball
    private final double TIME_FOR_MISS = 0.2; // seconds to reset after not seeing a ball

    public DistanceSensorX(DistanceSensor ds, Telemetry te){
        //Init passed objects
        distanceSensor = ds;
        telemetry = te;
        distanceSensorTimer = new Timer();
        missTimer = new Timer();
    }

    public double getDistance() {
        return distanceSensor.getDistance(DistanceUnit.CM);
    }

    public int ballsFoundRecently = 0;
    public boolean lookingAtBall = false;
    public int getBallsFoundRecently() {
        return ballsFoundRecently;
    }
    public int decreaseBallsFoundRecently() {
        ballsFoundRecently -= 1;
        return ballsFoundRecently;
    }
    public void resetBallsFoundRecently() {
        ballsFoundRecently = 0;
        distanceSensorTimer.reset();
        missTimer.reset();
    }
    public void lookForBallsProcedure() {
        // check if looking at ball
        boolean foundBall = getDistance() < DIST;
        if(lookingAtBall && !foundBall) {
            // it went away...
            lookingAtBall = false; distanceSensorTimer.reset(); missTimer.reset();
        } else if(!lookingAtBall && foundBall) {
            // found one!
            lookingAtBall = true; distanceSensorTimer.reset(); missTimer.reset();
        }
        if(lookingAtBall && distanceSensorTimer.seconds() > TIME_FOR_BALL) {
            // yay! made it!
            ballsFoundRecently += 1; distanceSensorTimer.reset(); missTimer.reset();
        } else if(!lookingAtBall && missTimer.seconds() > TIME_FOR_MISS) {
            // aw.
            distanceSensorTimer.reset(); missTimer.reset();
        }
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