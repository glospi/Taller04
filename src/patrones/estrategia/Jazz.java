package patrones.estrategia;

/**
 * Preset con graves realzados y medios atenuados.
 */
public class Jazz extends PresetMultiplicador
{
  /**
   * Crea el preset Jazz.
   */
  public Jazz ()
  {
    super ("Jazz", 1.4, 0.8, 1.2);
  }
}
