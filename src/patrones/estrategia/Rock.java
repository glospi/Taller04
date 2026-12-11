package patrones.estrategia;

/**
 * Preset con graves y agudos fuertes y medios atenuados.
 */
public class Rock extends PresetMultiplicador
{
  /**
   * Crea el preset Rock.
   */
  public Rock ()
  {
    super ("Rock", 1.8, 0.7, 1.6);
  }
}
