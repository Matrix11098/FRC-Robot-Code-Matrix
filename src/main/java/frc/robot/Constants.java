package frc.robot;

import edu.wpi.first.math.geometry.Translation2d;
import edu.wpi.first.math.util.Units;

/** Toutes les valeurs à adapter à TON robot sont ici. */
public final class Constants {
  private Constants() {}

  // ---------- CAN ID ----------
  // DRIVE : repris de ton projet Swerve-Drive-Only.
  // TURN : A VERIFIER dans REV Hardware Client (supposé : 1-2, 3-4, 5-6, 7-8 par module).
  public static final int FRONT_LEFT_DRIVE_ID = 3;
  public static final int FRONT_LEFT_TURN_ID = 4;
  public static final int FRONT_RIGHT_DRIVE_ID = 5;
  public static final int FRONT_RIGHT_TURN_ID = 6;
  public static final int BACK_LEFT_DRIVE_ID = 2;
  public static final int BACK_LEFT_TURN_ID = 1;
  public static final int BACK_RIGHT_DRIVE_ID = 7;
  public static final int BACK_RIGHT_TURN_ID = 8;

  // ---------- Distance entre les CENTRES des roues : A MESURER sur le robot ----------
  // 25.5 et 21 pouces : valeurs d'exemple du tutoriel de l'equipe 6814.
  public static final double WHEEL_BASE = Units.inchesToMeters(25.5); // avant <-> arrière
  public static final double TRACK_WIDTH = Units.inchesToMeters(21.0); // gauche <-> droite

  // ---------- Module SDS MK3 avec NEO ----------
  public static final double WHEEL_DIAMETER = 0.1016; // 4 pouces
  // Pignon du moteur drive : 14 dents = MK3 Standard (8.16), 16 dents = MK3 Fast (6.86)
  public static final double MK3_STANDARD = (50.0 / 14.0) * (16.0 / 28.0) * (60.0 / 15.0);
  public static final double MK3_FAST = (48.0 / 16.0) * (16.0 / 28.0) * (60.0 / 15.0);
  public static final double DRIVE_GEAR_RATIO = MK3_STANDARD; // ou MK3_FAST
  public static final double TURN_GEAR_RATIO = 12.8; // tours moteur pour 1 tour du module

  // ---------- Sens des moteurs (à vérifier en mode Test, voir Robot.java) ----------
  public static final boolean DRIVE_INVERTED = true;
  public static final boolean TURN_INVERTED = false;

  // ---------- Réglages ----------
  public static final double TURN_KP = 0.5; // augmente si la roue est molle, baisse si elle vibre
  public static final double TURN_KD = 0.0;
  public static final int DRIVE_CURRENT_LIMIT = 40; // ampères
  public static final int TURN_CURRENT_LIMIT = 20; // ampères

  // ---------- Pilotage ----------
  public static final int CONTROLLER_PORT = 0;
  public static final double DEADBAND = 0.10;
  public static final double SPEED_SCALE = 0.30; // 30 % pour les premiers essais, 1.0 = maximum

  // ---------- Calculs automatiques, ne pas modifier ----------
  private static final double NEO_FREE_SPEED_RPM = 5676.0;

  /** Vitesse maximale théorique du robot, en m/s. */
  public static final double MAX_SPEED =
      NEO_FREE_SPEED_RPM / 60.0 / DRIVE_GEAR_RATIO * Math.PI * WHEEL_DIAMETER;

  /** Vitesse de rotation maximale théorique, en rad/s. */
  public static final double MAX_ANGULAR_SPEED =
      MAX_SPEED / Math.hypot(WHEEL_BASE / 2.0, TRACK_WIDTH / 2.0);

  // Repère WPILib : +X = avant, +Y = gauche
  public static final Translation2d FRONT_LEFT =
      new Translation2d(WHEEL_BASE / 2.0, TRACK_WIDTH / 2.0);
  public static final Translation2d FRONT_RIGHT =
      new Translation2d(WHEEL_BASE / 2.0, -TRACK_WIDTH / 2.0);
  public static final Translation2d BACK_LEFT =
      new Translation2d(-WHEEL_BASE / 2.0, TRACK_WIDTH / 2.0);
  public static final Translation2d BACK_RIGHT =
      new Translation2d(-WHEEL_BASE / 2.0, -TRACK_WIDTH / 2.0);
}
