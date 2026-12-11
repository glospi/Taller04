package patrones.estrategia;

/**
 * Forma de procesar las bandas de un audio.
 */
public interface Preset
{
  /**
   * Retorna el nombre visible del preset.
   *
   * @return nombre del preset
   */
  String getNombre ();

  /**
   * Retorna el multiplicador de graves.
   *
   * @return multiplicador de graves
   */
  double getGraves ();

  /**
   * Retorna el multiplicador de medios.
   *
   * @return multiplicador de medios
   */
  double getMedios ();

  /**
   * Retorna el multiplicador de agudos.
   *
   * @return multiplicador de agudos
   */
  double getAgudos ();

  /**
   * Combina las tres bandas segun la forma de procesar del preset.
   *
   * @param bandaGraves valor de la banda de graves
   * @param bandaMedios valor de la banda de medios
   * @param bandaAgudos valor de la banda de agudos
   * @return muestra procesada
   */
  double procesar (double bandaGraves, double bandaMedios,
                   double bandaAgudos);
}
