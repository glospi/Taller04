package patrones.estrategia;

/**
 * Preset con realce de graves y agudos.
 */
public class Clasica extends PresetMultiplicador
{
  /**
   * Crea el preset Clasica.
   */
  public Clasica ()
  {
    super ("Clasica", 1.2, 1.0, 1.5);
  }
}
