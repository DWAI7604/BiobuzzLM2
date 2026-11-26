/*package org.firstinspires.ftc.teamcode.Autos;

import static com.pedropathing.api.Paths.*;
import com.pedropathing.api.Paths;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.*;
import static com.pedropathing.ivy.groups.Groups.deadline;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.pedropathing.paths.interpolator.Interpolator;

import org.firstinspires.ftc.teamcode.Robot;

@Autonomous(name = "Single Garden", group = "Autonomous")
public class SingleGarden extends LinearOpMode {

    private Follower f;
    Robot bot;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(41.25, 8.5, -90);
    private final Pose startGarden = poseFactory.of(6.75, 8.5, -90);
    private final Pose startGardenControl1 = poseFactory.of(6.75, 22.75, 0);
    private final Pose gardenHive1 = poseFactory.of(32.75, 13.75, -90);
    private final Pose gardenHive1Control1 = poseFactory.of(19.75, 13.75, 0);
    private final Pose hive1Push = poseFactory.of(12.75, 88.75, -90);
    private final Pose hive1PushControl1 = poseFactory.of(24.75, 69.75, 0);
    private final Pose hive1PushControl2 = poseFactory.of(3.75, 57.75, 0);
    private final Pose hive1PushControl3 = poseFactory.of(5.75, 58.75, 0);
    private final Pose hive1PushSegment1Heading = poseFactory.of(12.75, 88.75, -90);
    private final Pose hive1PushSegment2Start = poseFactory.of(12.75, 88.75, -90);
    private final Pose hive1PushSegment2End = poseFactory.of(12.75, 88.75, -72);
    private final Pose hive1PushSegment4Start = poseFactory.of(12.75, 88.75, -60.5853);
    private final Pose hive1PushSegment4End = poseFactory.of(12.75, 88.75, -90);
    private final Pose hive1PushSegment5Heading = poseFactory.of(12.75, 88.75, -90);
    private final Pose pushBase = poseFactory.of(9.75, 94.75, 0);
    private final Pose pushBaseControl1 = poseFactory.of(15.75, 76.75, 0);
    private final Pose pushBaseControl2 = poseFactory.of(9.75, 73.75, 0);
    private final Pose pushBaseSegment1Heading = poseFactory.of(9.75, 94.75, -90);
    private final Pose pushBaseSegment2Start = poseFactory.of(9.75, 94.75, -90);
    private final Pose pushBaseSegment2End = poseFactory.of(9.75, 94.75, 0);
    private final Pose pushBaseSegment3Heading = poseFactory.of(9.75, 94.75, 0);

    // Autonomous routine
    public Command autoRoutine() {
        return sequential(
                bot.cmdStart,
                bot.cmdBlockerDown,
                waitMs(250),
                bot.cmdIdleShooter,
                bot.cmdIntake,
                waitMs(100),
                bot.cmdShoot,
                deadline(waitMs(3000),follow(f, startGarden())),
                bot.cmdNulltake,
                follow(f, gardenHive1()),
                bot.cmdShoot,
                bot.cmdStop,
                deadline(waitMs(10000),follow(f, hive1Push())),
                follow(f, pushBase())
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
            bot.positionUpdate();
            bot.updateAimpoint();
            f.update();
            Scheduler.execute();

            telemetry.addData("x", f.pose().x());
            telemetry.addData("y", f.pose().y());
            telemetry.addData("heading", f.pose().heading());

            if (f.currentPath() != null) {
                telemetry.addData("Current path distance remaining", f.distanceToEndpoint());
                telemetry.addData("Path number", f.pathIndex());
            }

            telemetry.update();
        }
        bot.stop();
    }

    public Path startGarden() {
        return Paths.curve(start, startGardenControl1, startGarden).constant(startGarden);
    }

    public Path gardenHive1() {
        return Paths.curve(startGarden, gardenHive1Control1, gardenHive1).constant(gardenHive1);
    }

    public Path hive1Push() {
        return Paths.curve(gardenHive1, hive1PushControl1, hive1PushControl2, hive1PushControl3, hive1Push).heading(Interpolator.piecewise().until(0.0699, Interpolator.constant(hive1PushSegment1Heading)).until(0.2231, Interpolator.linear(hive1PushSegment2Start, hive1PushSegment2End)).until(0.4291, Interpolator.tangent.reverse()).until(0.7032, Interpolator.linear(hive1PushSegment4Start, hive1PushSegment4End)).until(1, Interpolator.constant(hive1PushSegment5Heading)));
    }

    public Path pushBase() {
        return Paths.curve(hive1Push, pushBaseControl1, pushBaseControl2, pushBase).heading(Interpolator.piecewise().until(0.0794, Interpolator.constant(pushBaseSegment1Heading)).until(0.7694, Interpolator.linear(pushBaseSegment2Start, pushBaseSegment2End)).until(1, Interpolator.constant(pushBaseSegment3Heading)));
    }
}
*/