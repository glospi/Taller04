package patrones.estrategia;

/**
 * Preset que procesa el audio multiplicando cada banda por un valor.
 */
public abstract class PresetMultiplicador implements Preset
{
  private String nombre;
  private double graves;
  private double medios;
  private double agudos;

  /**
   * Guarda el nombre y los multiplicadores del preset.
   *
   * @param nombre nombre visible
   * @param graves multiplicador de graves
   * @param medios multiplicador de medios
   * @param agudos multiplicador de agudos
   */
  protected PresetMultiplicador (String nombre, double graves,
                                 double medios, double agudos)
  {
    this.nombre = nombre;
    this.graves = graves;
    this.medios = medios;
    this.agudos = agudos;
  }

  public String getNombre ()
  {
    return nombre;
  }

  public double getGraves ()
  {
    return graves;
  }

  public double getMedios ()
  {
    return medios;
  }

  public double getAgudos ()
  {
    return agudos;
  }

  public double procesar (double bandaGraves, double bandaMedios,
                          double bandaAgudos)
  {
    return bandaGraves * graves + bandaMedios * medios
           + bandaAgudos * agudos;
  }

  @Override
  public String toString ()
  {
    return nombre;
  }
}
