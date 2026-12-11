package patrones.estrategia;

/**
 * Preset sin cambios en ninguna banda.
 */
public class Flat extends PresetMultiplicador
{
  /**
   * Crea el preset Flat.
   */
  public Flat ()
  {
    super ("Flat", 1.0, 1.0, 1.0);
  }
}
