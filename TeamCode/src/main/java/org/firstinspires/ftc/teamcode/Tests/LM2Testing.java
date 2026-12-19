package org.firstinspires.ftc.teamcode.Tests;

import static org.firstinspires.ftc.teamcode.Mechanisms.Drivetrain.l;

import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;
import org.firstinspires.ftc.teamcode.Mechanisms.Light;
import org.firstinspires.ftc.teamcode.Mechanisms.Shooter.Blocker;
import org.firstinspires.ftc.teamcode.Mechanisms.Shooter.Flywheel;
import org.firstinspires.ftc.teamcode.Mechanisms.Shooter.Hood;
import org.firstinspires.ftc.teamcode.Mechanisms.Shooter.Shooter;
import org.firstinspires.ftc.teamcode.Mechanisms.Shooter.Transfer;
import org.firstinspires.ftc.teamcode.Mechanisms.Shooter.Turret;
import org.firstinspires.ftc.teamcode.Mechanisms.Taker.Depollinator;
import org.firstinspires.ftc.teamcode.Mechanisms.Taker.Taker;
import org.firstinspires.ftc.teamcode.Utils.Hardware.HwMotor;
import org.firstinspires.ftc.teamcode.Utils.Hardware.HwServo;
import org.firstinspires.ftc.teamcode.Utils.Utils;
import org.firstinspires.ftc.teamcode.pedro.Constants;

public class LM2Testing {
    // Miscellaneous
    HardwareMap hardwareMap;
    Gamepad gamepad1;
    Gamepad gamepad2;
    Telemetry telemetry;

    Blocker blocker;
    Transfer transfer;
    Taker taker;
    Turret turret;
    Flywheel flywheel;
    Hood hood;
    Depollinator depollinator;
    Light light;
    Shooter shooter;

    boolean TUNING_PIDF = false;

    public Follower follower;

    public LM2Testing(HardwareMap hwMap, Gamepad gp1, Gamepad gp2, Telemetry tlm) {
        hardwareMap = hwMap;
        gamepad1 = gp1;
        gamepad2 = gp2;
        telemetry = tlm;

        follower = Constants.create(hardwareMap);

        blocker = new Blocker(hardwareMap.get(Servo.class, "blocker"));
        transfer = new Transfer(hardwareMap);
        turret = new Turret(hardwareMap);
        taker = new Taker(hardwareMap.get(DcMotorEx.class, "taker"));
        flywheel = new Flywheel(hwMap);

        hood = new Hood(hardwareMap.get(Servo.class, "hood"));
        depollinator = new Depollinator(hardwareMap.get(Servo.class, "depollinator"));
        light = new Light(hardwareMap.get(Servo.class, "light"));

        flywheel.setMode(Flywheel.Mode.CONTROL);
        blocker.lower();
        transfer.setMode(Transfer.Mode.IDLE);
        depollinator.setMode(Depollinator.Mode.CONTROL);
        depollinator.servo().setPosition(0);
        hood.setPosition(0.58);
        shooter = new Shooter(follower, hardwareMap, tlm);
        flywheel.setTargetVelocity(2010);

        taker.nulltake();
    }

    // Drive
    double x;
    double y;
    double heading;
    public Pose odometryResetPose = new Pose(48-l,72,0);

    public void positionUpdate() {
        x = follower.pose().x();
        y = follower.pose().y();
        heading = follower.pose().heading();
        Utils.syncPose(x,y,heading);
    }
    public void odometryResetControl() {
        if (gamepad1.startWasPressed()) {
            follower.setPose(odometryResetPose);
            follower.hold(odometryResetPose);
        }
    }
    public void driveControl() {
        positionUpdate();
        DrivePowers powers = ManualDrive.fieldCentric(
                -gamepad1.left_stick_y,
                -gamepad1.left_stick_x,
                -gamepad1.right_stick_x,
                heading
        );
        ManualDrive.driveOrHold(follower, powers);
        follower.update();
    }
    public void driveTelemetry() {
        telemetry.addLine("--------------- Drive ---------------");
        telemetry.addLine("Drive Controls: ");
        telemetry.addLine("Field Centric Driving - Left Stick");
        telemetry.addLine("Robot Centric Turning - Right Stick");
        telemetry.addLine("Reset Odometry - Start");
        telemetry.addLine("(Odometry Reset Position is at (24,24) facing 90 degrees)");
        telemetry.addData("X ", x);
        telemetry.addData("Y ", y);
        telemetry.addData("Heading", Math.toDegrees(heading));
        telemetry.addData("Hive distance: ", Utils.getHiveDistance());
    }

    public void blocker() {
        if (gamepad1.dpadUpWasPressed()) {
            blocker.servo().increment(1);
        } else if (gamepad1.dpadDownWasPressed()) {
            blocker.servo().increment(-1);
        }
        if (gamepad1.xWasPressed()) { //down
            blocker.servo().setPosition(0);
        } else if (gamepad1.bWasPressed()) { //up
            blocker.servo().setPosition(1);
        } else if (gamepad1.yWasPressed()) {
            blocker.servo().setPosition(0.5);
        }

        telemetry.addLine("--------------- Blocker ---------------");
        telemetry.addData("Blocker Position: ", blocker.servo().getPosition());
    }

    public void turretPosition() {
        if (gamepad1.dpadRightWasPressed()) {
            turret.increment(-1);
        } else if (gamepad1.dpadLeftWasPressed()) {
            turret.increment(1);
        } else if (gamepad1.xWasPressed()) {
            turret.setPosition(0.001);
        } else if (gamepad1.bWasPressed()) {
            turret.setPosition(1);
        } else if (gamepad1.aWasPressed()) {
            turret.setPosition(0.5);
        }

        telemetry.addLine("--------------- Turret ---------------");
        telemetry.addData("Turret Position: ", turret.getServos()[0].getPosition());
        telemetry.addData("Turret Angle", turret.getPositionToAngle(turret.getPosition()));
    }

    //transfer
    public void transfer() {
        if (gamepad1.left_trigger_pressed && gamepad1.right_trigger_pressed) {
            shooter.setMode(Shooter.Mode.FLUSH);
        } else if (gamepad1.left_trigger_pressed) {
            transfer.setMode(Transfer.Mode.ACTIVE);
        } else if (gamepad1.right_trigger_pressed) {
            transfer.setMode(Transfer.Mode.IDLE);
        } else {
            transfer.setMode(Transfer.Mode.STOPPED);
        }

        if (gamepad1.dpadUpWasPressed()) transfer.setIdlePower(transfer.idlePower() + 0.02);
        else if (gamepad1.dpadDownWasPressed()) transfer.setIdlePower(transfer.idlePower() - 0.02);
        else if (gamepad1.dpadRightWasPressed()) transfer.setActivePower(transfer.activePower() + 0.02);
        else if (gamepad1.dpadLeftWasPressed()) transfer.setActivePower(transfer.activePower() - 0.02);

        flywheel.setMode(Flywheel.Mode.OUTTAKE);

        flywheel.update();
        transfer.update();
        shooter.update();

        telemetry.addLine("--------------- Transfer ---------------");
        telemetry.addData("Transfer Velocity: ", transfer.motor().getVelocity());
        telemetry.addData("Filtered Velocity", transfer.motor().getFilteredVelocity());
        telemetry.addData("Transfer Power: ", transfer.motor().getPower());
        telemetry.addData("Error: ", transfer.motor().getError());
        telemetry.addData("Target Velocity: ", transfer.motor().getTargetVelocity());
        telemetry.addData("Idle Power: ", transfer.idlePower());
        telemetry.addData("Active Power: ", transfer.activePower());
    }

    public void taker() {
        if (gamepad1.rightBumperWasPressed()) {
            taker.intake();
        } else if (gamepad1.leftBumperWasPressed()) {
            taker.outtake();
        } else if (gamepad1.yWasPressed()) {
            taker.nulltake();
        } else if (gamepad1.xWasPressed()) {
            transfer.setMode(Transfer.Mode.FLUSH);
        } else if (gamepad1.bWasPressed()) {
            transfer.setMode(Transfer.Mode.IDLE);
        }
        taker.update();
        transfer.update();

        telemetry.addLine("--------------- Taker ---------------");
        telemetry.addData("Taker Velocity: ", taker.getMotor().getVelocity());
        telemetry.addData("Taker Power:", taker.getMotor().getPower());
        telemetry.addData("Mode", taker.getMode());
        telemetry.addData("Start Power", taker.getStartPower());
        telemetry.addData("Target Power", taker.getTargetPower());
        telemetry.addData("Start Mode", taker.getStartMode());
        telemetry.addData("Start Lerp Time", taker.getStartLerpTime());
        telemetry.addData("End Lerp Time", taker.getEndLerpTime());
        telemetry.addData("Start Target Power", taker.getStartTargetPower());
    }

    //shooter

    public void shooterTest() {
        if (gamepad1.startWasPressed()) TUNING_PIDF = !TUNING_PIDF;

        if (!TUNING_PIDF) {
            if (gamepad1.dpadUpWasPressed()) flywheel.setTargetVelocity(flywheel.getTargetVelocity() + 10);
            else if (gamepad1.dpadDownWasPressed()) flywheel.setTargetVelocity(flywheel.getTargetVelocity() - 10);

            if (gamepad1.dpadRightWasPressed()) hood.servo().increment(1);
            else if (gamepad1.dpadLeftWasPressed()) hood.servo().increment(-1);
        } else {
            if (gamepad1.dpadUpWasPressed()) {
                transfer.setActivePower(transfer.activePower() + 0.05);
            } else if (gamepad1.dpadDownWasPressed()) {
                transfer.setActivePower(transfer.activePower() - 0.05);
            }
            /*if (gamepad1.dpadUpWasPressed()) {
                p += 0.1;
                flywheel.setPIDF(p,i,d,f);
            } else if (gamepad1.dpadDownWasPressed()) {
                p -= 0.1;
                flywheel.setPIDF(p,i,d,f);
            } else if (gamepad1.dpadRightWasPressed()) {
                f += 0.1;
                flywheel.setPIDF(p,i,d,f);
            } else if (gamepad1.dpadLeftWasPressed()) {
                f -= 0.1;
                flywheel.setPIDF(p,i,d,f);
            } else if (gamepad1.rightBumperWasPressed()) {
                i += 1;
                flywheel.setPIDF(p,i,d,f);
            } else if (gamepad1.leftBumperWasPressed()) {
                i -= 1;
                flywheel.setPIDF(p,i,d,f);
            } else if (gamepad1.rightTriggerWasPressed()) {
                d += 0.1;
                flywheel.setPIDF(p,i,d,f);
            } else if (gamepad1.leftTriggerWasPressed()) {
                d -= 0.1;
                flywheel.setPIDF(p,i,d,f);
            }*/
        }
        
        if (gamepad1.bWasPressed()) {
            blocker.toggle();
        }
        if (gamepad1.aWasPressed()) {
            transfer.toggle();
        }

        else if (gamepad1.xWasPressed()) taker.getMotor().setPower(1);
        else if (gamepad1.yWasPressed()) {taker.getMotor().deenergise();}
        else if (gamepad1.backWasPressed()) {
            transfer.setMode(Transfer.Mode.FLUSH);
            taker.getMotor().setPower(-1);
        }

        flywheel.update();
        transfer.update();
        telemetry.addLine("--------------- Shooter ---------------");
        telemetry.addData("Hood Position: ", hood.servo().getPosition());
        telemetry.addData("Target Flywheel Velocity: ", flywheel.getTargetVelocity());
        telemetry.addData("Filtered Flywheel Velocity: ", flywheel.getFilteredVelocity());
        telemetry.addData("kP:", 0);
        telemetry.addData("kI:", 3);
        telemetry.addData("kD:", 1);
        telemetry.addData("kF:", 0);
        telemetry.addData("Transfer Amperage: ", transfer.motor().motor().getCurrent(CurrentUnit.AMPS));
        telemetry.addData("Transfer Active Power", transfer.activePower());
        telemetry.addData("Tuning Accessory Variable", TUNING_PIDF);
    }

    public void incrementShooter() {
        if (gamepad1.dpadUpWasPressed()) {
            //flywheel.getMotors()[0].set
        }
    }

    public void powerTransfer() {
        transfer.motor().setPower(1);
    }
    public void depollinator() {

        if (gamepad1.dpadUpWasPressed()) {
            depollinator.servo().increment(1);
        } else if (gamepad1.dpadDownWasPressed()) {
            depollinator.servo().increment(-1);
        } else if (gamepad1.dpadLeftWasPressed()) {
            depollinator.servo().increment(10);
        } else if (gamepad1.dpadRightWasPressed()) {
            depollinator.servo().increment(-10);
        } else if (gamepad1.xWasPressed()) { //up
            depollinator.servo().setPosition(0);
            //depollinator.setMode(Depollinator.Mode.LOWER);
        } else if (gamepad1.bWasPressed()) { //down
            depollinator.servo().setPosition(1);
            //depollinator.setMode(Depollinator.Mode.RAISE);
        }
        depollinator.update();

        telemetry.addLine("--------------- Depollinator ---------------");
        telemetry.addData("Depollinator Position: ", depollinator.servo().getPosition());
    }

    public void leftStickTurret(){
        double rx = gamepad1.right_stick_x;
        double ry = gamepad1.right_stick_y;
        double angle = Math.toDegrees(Math.atan2(ry, rx));
        if (angle >= 180){
            angle = -360 + angle;
        }
        turret.setAngle(angle);

        telemetry.addLine("--------------- Turret ---------------");
        telemetry.addData("Turret Position: ", turret.getPosition());
        telemetry.addData("Turret Angle", turret.getPositionToAngle(turret.getPosition()));
        telemetry.addData("Joystick Angle", angle);
    }

    public void autoTurret(){

        telemetry.addData("Turret angle: ", Utils.getHiveAngle());
        telemetry.addData("Angle", turret.getAngle());
        turret.setAngle(Utils.getHiveAngle());
    }

    public void light() {
        if (light.mode() == Light.Mode.JOYSTICK) {
            double rx = gamepad1.right_stick_x;
            double ry = gamepad1.right_stick_y;

            double angle = Math.toDegrees(Math.atan2(ry, rx));
            double colour = Math.abs(angle) / 180;

            light.setColour(colour);
        }
        if (gamepad1.aWasPressed()) {light.setMode(Light.Mode.SHOOTER_RESPONSE);}
        else if (gamepad1.bWasPressed()) {light.setMode(Light.Mode.AUTO);}
        else if (gamepad1.yWasPressed()) {light.setMode(Light.Mode.FULL);}
        else if (gamepad1.xWasPressed()) {light.setMode(Light.Mode.ENDGAME);}
        else if (gamepad1.startWasPressed()) {light.setMode(Light.Mode.OFF);}

        light.update();

        telemetry.addLine("--------------- Light ---------------");
        telemetry.addData("Position: ", light.servo().getPosition());
        telemetry.addData("Scaled Position: ", light.getColour());
        telemetry.addData("Mode: ", light.mode());
    }
}
