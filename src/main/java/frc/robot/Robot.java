package frc.robot;

import com.revrobotics.PersistMode;
import com.revrobotics.REVLibError;
import com.revrobotics.ResetMode;
import com.revrobotics.spark.SparkLowLevel.MotorType;
import com.revrobotics.spark.SparkMax;
import com.revrobotics.spark.config.SparkBaseConfig.IdleMode;
import com.revrobotics.spark.config.SparkMaxConfig;
import edu.wpi.first.wpilibj.DriverStation;
import edu.wpi.first.wpilibj.Joystick;
import edu.wpi.first.wpilibj.TimedRobot;
import edu.wpi.first.wpilibj.Timer;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import frc.robot.ModuleControl.Corner;
import frc.robot.ModuleControl.Request;

/** Supported chassis only. No steering angle feedback or automatic centering. */
public final class Robot extends TimedRobot {
    private final Joystick pad = new Joystick(0);
    private final ModuleControl control = new ModuleControl();
    private final SparkMax[] motors = new SparkMax[9]; // CAN IDs 1 to 8
    private final boolean[] configured = new boolean[9];

    @Override
    public void robotInit() {
        for (Corner corner : Corner.values()) {
            configure(corner.drive, corner.invertDrive);
            configure(corner.steer, true);
        }
        stop();
    }

    private void configure(int id, boolean inverted) {
        SparkMax motor = new SparkMax(id, MotorType.kBrushless);
        motors[id] = motor;
        motor.stopMotor();
        SparkMaxConfig config = new SparkMaxConfig();
        config.inverted(inverted).idleMode(IdleMode.kBrake).smartCurrentLimit(20);
        REVLibError result = motor.configure(config, ResetMode.kResetSafeParameters,
                PersistMode.kNoPersistParameters);
        configured[id] = result == REVLibError.kOk;
        SmartDashboard.putString("Bench/" + id + "/Config", result.toString());
    }

    private int health() {
        int mask = 0;
        for (int id = 1; id <= 8; id++) {
            SparkMax motor = motors[id];
            boolean ok = configured[id] && !motor.hasActiveFault()
                    && motor.getLastError() == REVLibError.kOk;
            double applied = motor.getAppliedOutput();
            ok &= motor.getLastError() == REVLibError.kOk && Double.isFinite(applied);
            if (ok) mask |= 1 << id;
            SmartDashboard.putBoolean("Bench/" + id + "/Healthy", ok);
            SmartDashboard.putNumber("Bench/" + id + "/Applied", applied);
        }
        return mask;
    }

    @Override
    public void robotPeriodic() {
        boolean connected = DriverStation.isJoystickConnected(0)
                && DriverStation.getStickAxisCount(0) >= 5
                && DriverStation.getStickButtonCount(0) >= 4;
        int buttons = connected ? DriverStation.getStickButtons(0) & 15 : 0;
        double y = connected ? pad.getRawAxis(1) : 0;
        double x = connected ? pad.getRawAxis(4) : 0;
        Request request = control.update(DriverStation.isTeleopEnabled(), connected,
                buttons, y, x, health(), Timer.getFPGATimestamp());

        for (int id = 1; id <= 8; id++) {
            if (id != request.id()) motors[id].stopMotor();
        }
        if (request.id() != 0) {
            SparkMax selected = motors[request.id()];
            selected.set(request.duty());
            if (selected.getLastError() != REVLibError.kOk) {
                selected.stopMotor();
                request = control.reset("Command failed on SPARK " + request.id());
            }
        }
        SmartDashboard.putString("Bench/Status", request.status());
        SmartDashboard.putNumber("Bench/Active CAN ID", request.id());
        SmartDashboard.putNumber("Bench/Duty", request.duty());
        SmartDashboard.putNumber("Bench/Left Y", y);
        SmartDashboard.putNumber("Bench/Right X", x);
        SmartDashboard.putNumber("Bench/Button mask", buttons);
    }

    private void stop() {
        control.reset("Stopped");
        for (int id = 1; id <= 8; id++) motors[id].stopMotor();
    }

    @Override public void disabledInit() { stop(); }
    @Override public void teleopInit() { stop(); }
    @Override public void autonomousInit() { stop(); }
    @Override public void testInit() { stop(); }
}
