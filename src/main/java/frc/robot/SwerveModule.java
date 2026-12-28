package frc.robot;

import com.revrobotics.PersistMode;
import com.revrobotics.RelativeEncoder;
import com.revrobotics.ResetMode;
import com.revrobotics.spark.FeedbackSensor;
import com.revrobotics.spark.SparkBase.ControlType;
import com.revrobotics.spark.SparkClosedLoopController;
import com.revrobotics.spark.SparkLowLevel.MotorType;
import com.revrobotics.spark.SparkMax;
import com.revrobotics.spark.config.SparkBaseConfig.IdleMode;
import com.revrobotics.spark.config.SparkMaxConfig;
import edu.wpi.first.math.MathUtil;
import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.math.kinematics.SwerveModuleState;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;

/**
 * Un module swerve : 1 moteur pour avancer (drive) et 1 moteur pour tourner (turn).
 *
 * <p>Pas de CANcoder : l'angle vient de l'encodeur interne du moteur turn. Cet encodeur est relatif,
 * il vaut 0 quand le SPARK MAX s'allume. Les roues doivent donc être droites à l'allumage.
 */
public class SwerveModule {
  private final String name;
  private final SparkMax driveMotor;
  private final SparkMax turnMotor;
  private final RelativeEncoder turnEncoder;
  private final SparkClosedLoopController turnController;

  /** Dernier angle demandé, gardé quand le joystick est au centre. */
  private double lastAngle = 0.0;

  public SwerveModule(String name, int driveId, int turnId) {
    this.name = name;
    driveMotor = new SparkMax(driveId, MotorType.kBrushless);
    turnMotor = new SparkMax(turnId, MotorType.kBrushless);
    turnEncoder = turnMotor.getEncoder();
    turnController = turnMotor.getClosedLoopController();

    SparkMaxConfig driveConfig = new SparkMaxConfig();
    driveConfig
        .inverted(Constants.DRIVE_INVERTED)
        .idleMode(IdleMode.kBrake)
        .smartCurrentLimit(Constants.DRIVE_CURRENT_LIMIT)
        .voltageCompensation(12.0);

    SparkMaxConfig turnConfig = new SparkMaxConfig();
    turnConfig
        .inverted(Constants.TURN_INVERTED)
        .idleMode(IdleMode.kCoast) // roues faciles à aligner à la main
        .smartCurrentLimit(Constants.TURN_CURRENT_LIMIT)
        .voltageCompensation(12.0);
    // Tours du moteur -> angle du module en radians
    turnConfig.encoder.positionConversionFactor(2.0 * Math.PI / Constants.TURN_GEAR_RATIO);
    turnConfig
        .closedLoop
        .feedbackSensor(FeedbackSensor.kPrimaryEncoder)
        .pid(Constants.TURN_KP, 0.0, Constants.TURN_KD)
        .outputRange(-1.0, 1.0);

    driveMotor.configure(
        driveConfig, ResetMode.kResetSafeParameters, PersistMode.kPersistParameters);
    turnMotor.configure(
        turnConfig, ResetMode.kResetSafeParameters, PersistMode.kPersistParameters);
  }

  /** Angle actuel du module. 0 = roue vers l'avant, positif = vers la gauche. */
  public Rotation2d getAngle() {
    return new Rotation2d(turnEncoder.getPosition());
  }

  /** Applique la vitesse (m/s) et l'angle calculés pour ce module. */
  public void setDesiredState(SwerveModuleState state) {
    if (Math.abs(state.speedMetersPerSecond) < 0.01) {
      stop();
      return;
    }

    Rotation2d currentAngle = getAngle();
    // Évite de tourner de plus de 90° : la roue inverse son sens à la place.
    state.optimize(currentAngle);
    // Ralentit la roue tant qu'elle n'est pas encore au bon angle.
    state.cosineScale(currentAngle);

    double volts = state.speedMetersPerSecond / Constants.MAX_SPEED * 12.0;
    run(state.angle.getRadians(), volts);
  }

  /** Commande directe : angle en radians, moteur drive en volts. */
  public void run(double angleRadians, double driveVolts) {
    lastAngle = angleRadians;
    double current = turnEncoder.getPosition();
    // Chemin le plus court : l'erreur reste toujours entre -180° et +180°.
    double target = current + MathUtil.angleModulus(angleRadians - current);
    turnController.setSetpoint(target, ControlType.kPosition);
    driveMotor.setVoltage(driveVolts);
  }

  /** Arrête la roue et garde son angle. */
  public void stop() {
    run(lastAngle, 0.0);
  }

  /** À appeler SEULEMENT quand la roue est droite. */
  public void zeroTurnEncoder() {
    turnEncoder.setPosition(0.0);
    lastAngle = 0.0;
  }

  public void updateDashboard() {
    double degrees = Math.toDegrees(MathUtil.angleModulus(turnEncoder.getPosition()));
    SmartDashboard.putNumber("Swerve/" + name + " angle (deg)", degrees);
  }
}
