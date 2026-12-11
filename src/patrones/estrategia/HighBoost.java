package patrones.estrategia;

/**
 * Preset que duplica los agudos.
 */
public class HighBoost extends PresetMultiplicador
{
  /**
   * Crea el preset High Boost.
   */
  public HighBoost ()
  {
    super ("High Boost", 1.0, 1.0, 2.0);
  }
}
