package org.firstinspires.ftc.teamcode;

import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;


import org.firstinspires.ftc.teamcode.pedro.Constants;
@TeleOp(name = "BEST AUTO NOV 30")
public class pedroAssistedTele extends OpMode {
    private Follower follower;
    DcMotorEx throwWheel;
    DcMotor intake;
    CRServo intakeLeft;
    CRServo intakeRight;
    CRServo windMill;

    double leftStickx;
    double leftSticky;
    double rightStickx;

    double inmotor = 0;
    @Override
    public void init() {
        follower = Constants.create(hardwareMap);
    }

    public void start(){
        follower.setPose(OpModeStorage.autonomousEndPose);
        follower.update();
        throwWheel = hardwareMap.get(DcMotorEx.class, "throwWheel");
        intake = hardwareMap.get(DcMotor.class, "intake");
        windMill = hardwareMap.get(CRServo.class, "windMill");
        intakeLeft = hardwareMap.get(CRServo.class, "intakeLeft");
        intakeRight = hardwareMap.get(CRServo.class, "intakeRight");
    }
    public void loop(){
        if(Math.abs(gamepad1.left_stick_x)>0.05) {
            leftStickx = (-gamepad1.left_stick_x);
        } else {
            leftStickx = (0);
        }
        if(Math.abs(gamepad1.left_stick_y)>0.05) {
            leftSticky = (-gamepad1.left_stick_y);
        } else {
            leftSticky = (0);
        }
        if(Math.abs(gamepad1.right_stick_x)>0.05) {
            rightStickx = (-gamepad1.right_stick_x);
        } else {
            rightStickx = (0);
        }
        ManualDrive.driveOrHold(
                follower,
                leftSticky,
                leftStickx,
                rightStickx
        );
        follower.update();
        telemetry.addData("X", follower.pose().x());
        telemetry.addData("Y", follower.pose().y());
        telemetry.addData("Heading", Math.toDegrees(follower.pose().heading()));
        telemetry.addData("Follower Mode", follower.mode());
        telemetry.addData("Path completion", follower.completion());
        telemetry.addData("Distance remaining in path", follower.remainingDistance());
        telemetry.update();

        if (gamepad2.y){
            throwWheel.setVelocity(-1500);
        }else if (gamepad2.right_trigger > 0.05){
            if (gamepad2.x) {
                throwWheel.setVelocity(1400);
            } else if (gamepad2.b){
                throwWheel.setVelocity(2000);
            } else {
                throwWheel.setVelocity(1310);
            }
        } else {
            throwWheel.setVelocity(0);
        }
        //Dead Zone turn on intake and side intakes
        if (gamepad2.y){
            intake.setPower(-1);
            intakeLeft.setPower(1);
            intakeRight.setPower(-1);
        } else if(gamepad2.left_trigger > 0.05){
            intake.setPower(1);
            intakeLeft.setPower(-.5);
            intakeRight.setPower(.5);
        } else {
            intake.setPower(0);
            intakeLeft.setPower(0);
            intakeRight.setPower(0);
        }
        if(gamepad2.y){
            windMill.setPower(-1);
        } else if(gamepad2.left_bumper){
            windMill.setPower(1);
        }
        else{
            windMill.setPower(0);
        }
        telemetry.update();
    }
}
