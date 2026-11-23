package org.firstinspires.ftc.teamcode.Mechanisms.Taker;

import static com.pedropathing.utils.Utils.lerp;

import com.pedropathing.utils.Timer;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Gamepad;

import org.firstinspires.ftc.robotcore.external.Telemetry;

public class Taker {
    private final DcMotorEx taker;
    private final Gamepad gamepad1;
    private final Telemetry telemetry;
    double takerPower;
    double targetTakerPower;
    double initialTakerPower;
    double initialTargetTakerPower;
    double startLerpTime;
    double endLerpTime;
    private String[] takerStates;
    final double outtakeTime = 0.5; //seconds



    public Taker(Gamepad gamepad1, DcMotorEx t, Telemetry te){
        //Init passed objects
        this.gamepad1 = gamepad1;
        taker = t;
        telemetry = te;

        takerTimer = new Timer();
        takerStates = new String[] {"Outtake","Nulltake","Intake"};
    }
    
    //Sets taker power if the passed power differs from the current power
    private void setPower(double power) {
        if (power != takerPower){
            takerPower = power;
            taker.setPower(power);
        }
    }

    final double intakePower = 1;
    public void intake() {setPower(intakePower);}

    final double outtakePower = -1;
    public void outtake() {setPower(outtakePower);}

    final double nulltakePower = 0;
    public void nulltake() {setPower(nulltakePower);}

    private final Timer takerTimer;
    public void takerControl() {
        if (gamepad1.xWasPressed()) { //turns off taker
            targetTakerPower = nulltakePower; //saves as this value for reference
            nulltake();
        }
        if (gamepad1.rightBumperWasPressed()) {
            targetTakerPower = intakePower;

            if (takerPower >= nulltakePower) {intake();} // if power is 0-1, immediately set the power to 1
            else { //if it's below 0 (outtaking), in order to not change rpm too fast
                initialTakerPower = takerPower; //saves current power as initial power to lerp from
                takerTimer.reset(); //resets timer so that it can be referenced from 0
            }
        }
        if (gamepad1.bWasPressed()) {
            if (targetTakerPower != outtakePower) {initialTargetTakerPower = targetTakerPower;} //stops from overriding initial target power if button is pressed multiple times
            initialTakerPower = takerPower; //saves so it is not overwritten
            targetTakerPower = outtakePower;
            takerTimer.reset();
        }
        if (targetTakerPower == intakePower && takerPower < intakePower) { //only if it is not already intakePower, to not be redundant
            setPower(lerp(initialTakerPower, targetTakerPower, takerTimer.seconds() * 1.5)); //lerps power up to 1 from the initial power
        }
        if (targetTakerPower == outtakePower) { //lerps power down to outtake, then lerps back up to initial power
            startLerpTime = Math.abs(takerPower - targetTakerPower) / 2; //duration of the lerp, the 2 is arbitrary to lower the time it takes
            endLerpTime = Math.abs(targetTakerPower - initialTakerPower) / 2; //same, but for the return to the initial power
            if (takerTimer.seconds() < startLerpTime) { //while executing the initial lerp
                setPower(lerp(initialTakerPower, targetTakerPower, takerTimer.seconds() / startLerpTime)); //scales the seconds from the timer by the lerp time to make it go 0-1
            }
            if (takerTimer.seconds() > startLerpTime + outtakeTime && takerTimer.seconds() < startLerpTime + outtakeTime + endLerpTime) { //if it has been outtaking for long enough and is not done lerping back
                setPower(lerp(targetTakerPower, initialTargetTakerPower, (takerTimer.seconds() - startLerpTime - outtakeTime) / endLerpTime)); //subtracts elapsed time from the timer to still scale from 0-1
            }
            if (takerTimer.seconds() > startLerpTime + outtakeTime + endLerpTime) { //if it is done lerping
                targetTakerPower = initialTargetTakerPower; //passes power control back, afterwards ends the loop
                setPower(targetTakerPower); //finalises the initial position
            }
        }
    }

    public void takerTelemetry() {
        telemetry.addLine("Intake Controls: ");
        telemetry.addLine("Intake - Right Bumper");
        telemetry.addLine("Outtake - Left Bumper");
        telemetry.addLine("Nulltake - X");
        telemetry.addData("Taker State", takerStates[(int)taker.getPower()+1]);
        telemetry.addLine("==========================================");
    }

    public void loop(){
        takerControl();
        takerTelemetry();
    }


}
