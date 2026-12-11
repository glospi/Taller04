package patrones.estrategia;

/**
 * Preset que duplica los graves.
 */
public class BassBoost extends PresetMultiplicador
{
  /**
   * Crea el preset Bass Boost.
   */
  public BassBoost ()
  {
    super ("Bass Boost", 2.0, 1.0, 1.0);
  }
}
