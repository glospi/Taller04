package patrones.estrategia;

/**
 * Forma de procesar las bandas de un audio.
 */
public interface Preset
{
  String getNombre ();

  double getGraves ();

  double getMedios ();

  double getAgudos ();

  double procesar (double bandaGraves, double bandaMedios,
                   double bandaAgudos);
}
