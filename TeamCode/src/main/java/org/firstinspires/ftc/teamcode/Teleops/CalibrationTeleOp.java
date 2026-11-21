package org.firstinspires.ftc.teamcode.Teleops;
import static com.pedropathing.api.Paths.curve;
import static com.pedropathing.api.Paths.line;
import static com.pedropathing.ivy.Scheduler.schedule;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.Tests.Calibration;


@TeleOp(name="Calibration TeleOp")
public class CalibrationTeleOp extends LinearOpMode {
    @Override
    public void runOpMode() throws InterruptedException {
        Calibration cal = new Calibration(hardwareMap, gamepad1, gamepad2, telemetry);
        waitForStart();
        while (opModeIsActive())
        {
            // DRIVE //
            cal.varsUpdate();
            cal.resetOdometry();
            //cal.RCTdriveUpdate();

            // FLYWHEEL //
            //cal.tuneBBFFPflywheel();
            //cal.handleBBFFPflywheel();
            //cal.handlePIDFFlywheel();
            //cal.passivePIDFFlywheel();
            //cal.pidCorrection();

            // SHOOTER //
            //cal.tuneShooter();
            //cal.testShootControls();

            // HOOD //
            //cal.tuneHoodPosition();

            // TURRET //
            //cal.tuneTurretPosition();
            //cal.cycleTurretMode();

            // BLOCKER //
            cal.toggleBlocker();

            // INTAKE //
            cal.toggleIntake();

            // TRANSFER //
            //cal.toggleTransfer();
            //cal.tuneShootingTransferPower();

            // DEPOLLINATOR //
            //cal.toggleDepollinator();
            cal.tuneDepollinatorPosition();

            // MISCELLANEOUS //
            //cal.getStickAngle();
            telemetry.update();
        }
    }
}