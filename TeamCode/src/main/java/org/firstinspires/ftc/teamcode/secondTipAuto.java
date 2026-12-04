package org.firstinspires.ftc.teamcode;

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
import static com.pedropathing.ivy.groups.Groups.parallel;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotorEx;

import org.firstinspires.ftc.teamcode.pedro.Constants;

@Autonomous(name = "secondTipAuto", group = "Autonomous")
public class secondTipAuto extends LinearOpMode {

    private Follower follower;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(59.9464, 130.9622, 90);
    private final Pose tapBeforeShoot = poseFactory.of(58.2107, 129.2503, 90);
    private final Pose parkStart = poseFactory.of(58.2107, 125.2503, 90);
    private final Pose park = poseFactory.of(13.2888, 124.3914, 0);
    private final Pose parkControl1 = poseFactory.of(32.8955, 95.1555, 0);
    CRServo windMill;
    DcMotorEx throwWheel;
    // Autonomous routine
    public Command autoRoutine() {
        return sequential(
                waitMs(10000),
                parallel(
                        follow(follower, tapBeforeShoot()),
                        instant(() -> throwWheel.setVelocity(1300))
                ),
                waitMs(750),
                instant(() -> windMill.setPower(.4)),
                waitMs(7000),

                instant(() -> windMill.setPower(0)),
                instant(() -> throwWheel.setVelocity(0)),
                follow(follower, park())
        );
    }

    @Override
    public void runOpMode() {
        Scheduler.reset();
        follower = Constants.create(hardwareMap);
        follower.setPose(start);
        follower.update();
        windMill = hardwareMap.get(CRServo.class, "windMill");
        throwWheel = hardwareMap.get(DcMotorEx.class, "throwWheel");
        waitForStart();
        schedule(autoRoutine());

        while (opModeIsActive()) {
            follower.update();
            Scheduler.execute();

            telemetry.addData("x", follower.pose().x());
            telemetry.addData("y", follower.pose().y());
            telemetry.addData("heading", follower.pose().heading());

            if (follower.currentPath() != null) {
                telemetry.addData("Current path distance remaining", follower.distanceToEndpoint());
                telemetry.addData("Path number", follower.pathIndex());
            }

            telemetry.update();
        }
    }

    public Path tapBeforeShoot() {
        return Paths.line(start, tapBeforeShoot).linear(start, tapBeforeShoot);
    }

    public Path park() {
        return Paths.curve(parkStart, parkControl1, park).linear(parkStart, park);
    }
}
