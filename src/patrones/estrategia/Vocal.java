package patrones.estrategia;

/**
 * Preset que realza los medios.
 */
public class Vocal extends PresetMultiplicador
{
  /**
   * Crea el preset Vocal.
   */
  public Vocal ()
  {
    super ("Vocal", 0.6, 1.6, 0.8);
  }
}
