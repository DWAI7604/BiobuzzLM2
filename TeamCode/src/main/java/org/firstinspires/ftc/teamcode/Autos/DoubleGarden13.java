package org.firstinspires.ftc.teamcode.Autos;

import com.pedropathing.api.Paths;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.deadline;
import static com.pedropathing.ivy.groups.Groups.parallel;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.pedropathing.paths.interpolator.Interpolator;

import org.firstinspires.ftc.teamcode.Robot;

@Autonomous(name = "1:3 Double Garden", group = "Autonomous")
public class DoubleGarden13 extends LinearOpMode {

    private Follower f;
    Robot bot;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(41.25, 10.3952, -90);
    private final Pose startBase = poseFactory.of(7.3125, 10.395, -90);
    private final Pose startBaseControl1 = poseFactory.of(6.75, 22.75, 0);
    private final Pose startBaseSegment1Heading = poseFactory.of(7.3125, 10.395, -90);
    private final Pose startBaseSegment2Start = poseFactory.of(7.3125, 10.395, -90);
    private final Pose startBaseSegment2End = poseFactory.of(7.3125, 10.395, -70);
    private final Pose startBaseSegment3Start = poseFactory.of(7.3125, 10.395, -70);
    private final Pose startBaseSegment3End = poseFactory.of(7.3125, 10.395, -90);
    private final Pose startBaseSegment4Heading = poseFactory.of(7.3125, 10.395, -90);
    private final Pose gardenPush = poseFactory.of(12.75, 88.75, -90);
    private final Pose gardenPushControl1 = poseFactory.of(24.75, 69.75, 0);
    private final Pose gardenPushControl2 = poseFactory.of(3.75, 57.75, 0);
    private final Pose gardenPushControl3 = poseFactory.of(5.75, 58.75, 0);
    private final Pose gardenPushSegment1Heading = poseFactory.of(12.75, 88.75, -90);
    private final Pose gardenPushSegment2Start = poseFactory.of(12.75, 88.75, -90);
    private final Pose gardenPushSegment2End = poseFactory.of(12.75, 88.75, -100);
    private final Pose gardenPushSegment4Start = poseFactory.of(12.75, 88.75, -79.969);
    private final Pose gardenPushSegment4End = poseFactory.of(12.75, 88.75, -90);
    private final Pose gardenPushSegment5Heading = poseFactory.of(12.75, 88.75, -90);
    private final Pose pushHive2 = poseFactory.of(32.75, 126.4899, 46);
    private final Pose pushHive2Control1 = poseFactory.of(32.75, 74.75, 0);
    private final Pose pushHive2Segment1Start = poseFactory.of(32.75, 126.4899, -90);
    private final Pose pushHive2Segment1End = poseFactory.of(32.75, 126.4899, 65);
    private final Pose pushHive2Segment3Start = poseFactory.of(32.75, 126.4899, 83.337);
    private final Pose pushHive2Segment3End = poseFactory.of(32.75, 126.4899, 46);
    private final Pose hive2Flower2 = poseFactory.of(46.75, 126.06, 85.3715);
    private final Pose hive2Flower2Control1 = poseFactory.of(46.75, 122.984, 0);
    private final Pose hive2Flower2Segment1Target = poseFactory.of(48, 141.5, 0);
    private final Pose flower2Flower1 = poseFactory.of(15.44, 46.75, 180);
    private final Pose flower2Flower1Control1 = poseFactory.of(28.9922, 114.8666, 0);
    private final Pose flower2Flower1Control2 = poseFactory.of(34.1401, 46.6244, 0);
    private final Pose flower2Flower1Segment1Start = poseFactory.of(15.44, 46.75, 90);
    private final Pose flower2Flower1Segment1End = poseFactory.of(15.44, 46.75, 65);
    private final Pose flower2Flower1Segment3Start = poseFactory.of(15.44, 46.75, 78.3267);
    private final Pose flower2Flower1Segment3End = poseFactory.of(15.44, 46.75, 180);
    private final Pose flower2Flower1Segment4Heading = poseFactory.of(15.44, 46.75, 180);
    private final Pose flower1Hive2 = poseFactory.of(32.75, 126.4899, -90);
    private final Pose flower1Hive2Control1 = poseFactory.of(32.75, 46.75, 0);
    private final Pose hive2Base = poseFactory.of(10.75, 119.75, 0);
    private final Pose hive2BaseControl1 = poseFactory.of(10.3733, 136.3823, 0);
    private final Pose hive2BaseSegment1Start = poseFactory.of(10.75, 119.75, -90);
    private final Pose hive2BaseSegment1End = poseFactory.of(10.75, 119.75, 0);
    private final Pose hive2BaseSegment2Heading = poseFactory.of(10.75, 119.75, 0);

    // Autonomous routine
    public Command autoRoutine() {
        return sequential(
                bot.cmdStart,
                bot.cmdShoot,
                bot.cmdIntake,
                deadline(waitMs(2100),follow(f, startBase())),
                bot.cmdNulltake,
                deadline(waitMs(5000),follow(f, gardenPush())),
                parallel(
                        follow(f, pushHive2()),
                        sequential(
                                waitMs(900),
                                bot.cmdLowerDepollinator
                        )
                ),
                bot.cmdShoot,
                deadline(waitMs(3000),follow(f, hive2Flower2())),
                bot.cmdShoot,
                bot.cmdNulltake,
                parallel(
                        deadline(waitMs(6000),follow(f, flower2Flower1())),
                        sequential(waitMs(250), bot.cmdRaiseDepollinator),
                        sequential(waitMs(1000), bot.cmdLowerDepollinator),
                        sequential(waitMs(1250), bot.cmdIntake)),
                parallel(
                        follow(f, flower1Hive2()),
                        sequential(waitMs(250), bot.cmdRaiseDepollinator)),
                bot.cmdShoot,
                bot.cmdStop,
                follow(f, hive2Base())
        );
    }

    @Override
    public void runOpMode() {
        bot = new Robot(hardwareMap,gamepad1,gamepad2,telemetry);
        bot.commands();
        Scheduler.reset();
        f = bot.follower;
        f.setPose(start);
        f.update();

        waitForStart();
        bot.start();
        schedule(autoRoutine());

        while (opModeIsActive()) {
            bot.autoLoop();

            Scheduler.execute();

            telemetry.addData("x", f.pose().x());
            telemetry.addData("y", f.pose().y());
            telemetry.addData("heading", f.pose().heading());

            if (f.currentPath() != null) {
                telemetry.addData("Current path distance remaining", f.distanceToEndpoint());
                telemetry.addData("Path number", f.pathIndex());
            }

        }
        bot.stop();
    }

    public Path startBase() { //misnamed but lazy to change it
        return Paths.curve(start, startBaseControl1, startBase).heading(Interpolator.piecewise().until(0.0778, Interpolator.constant(startBaseSegment1Heading)).until(0.4777, Interpolator.linear(startBaseSegment2Start, startBaseSegment2End)).until(0.9177, Interpolator.linear(startBaseSegment3Start, startBaseSegment3End)).until(1, Interpolator.constant(startBaseSegment4Heading)));
    }

    public Path gardenPush() {
        return Paths.curve(startBase, gardenPushControl1, gardenPushControl2, gardenPushControl3, gardenPush).heading(Interpolator.piecewise().until(0.0699, Interpolator.constant(gardenPushSegment1Heading)).until(0.2231, Interpolator.linear(gardenPushSegment2Start, gardenPushSegment2End)).until(0.5236, Interpolator.tangent.reverse()).until(0.7032, Interpolator.linear(gardenPushSegment4Start, gardenPushSegment4End)).until(1, Interpolator.constant(gardenPushSegment5Heading)));
    }

    public Path pushHive2() {
        return Paths.curve(gardenPush, pushHive2Control1, pushHive2).heading(Interpolator.piecewise().until(0.2766, Interpolator.linear(pushHive2Segment1Start, pushHive2Segment1End)).until(0.6383, Interpolator.tangent).until(1, Interpolator.linear(pushHive2Segment3Start, pushHive2Segment3End)));
    }

    public Path hive2Flower2() {
        return Paths.curve(pushHive2, hive2Flower2Control1, hive2Flower2).heading(Interpolator.piecewise().until(1, Interpolator.facingPoint(hive2Flower2Segment1Target)));
    }

    public Path flower2Flower1() {
        return Paths.curve(hive2Flower2, flower2Flower1Control1, flower2Flower1Control2, flower2Flower1).heading(Interpolator.piecewise().until(0.1132, Interpolator.linear(flower2Flower1Segment1Start, flower2Flower1Segment1End)).until(0.6606, Interpolator.tangent.reverse()).until(0.9433, Interpolator.linear(flower2Flower1Segment3Start, flower2Flower1Segment3End)).until(1, Interpolator.constant(flower2Flower1Segment4Heading)));
    }

    public Path flower1Hive2() {
        return Paths.curve(flower2Flower1, flower1Hive2Control1, flower1Hive2).heading(Interpolator.piecewise().until(1, Interpolator.tangent.reverse()));
    }

    public Path hive2Base() {
        return Paths.curve(flower1Hive2, hive2BaseControl1, hive2Base).heading(Interpolator.piecewise().until(0.707, Interpolator.linear(hive2BaseSegment1Start, hive2BaseSegment1End)).until(1, Interpolator.constant(hive2BaseSegment2Heading)));
    }
}
