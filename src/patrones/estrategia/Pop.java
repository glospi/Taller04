package patrones.estrategia;

/**
 * Preset con medios y agudos realzados.
 */
public class Pop extends PresetMultiplicador
{
  /**
   * Crea el preset Pop.
   */
  public Pop ()
  {
    super ("Pop", 0.8, 1.4, 1.2);
  }
}
