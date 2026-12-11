package patrones.fabrica;

import dominio.Audio;
import dominio.Cancion;
import dominio.EpisodioPodcast;

/**
 * Fabrica audios a partir de los campos de una linea de la biblioteca.
 */
public class FabricaAudio
{
  /** Tipo de linea para una cancion.  */
  public static final String TIPO_CANCION = "cancion";

  /** Tipo de linea para un episodio de podcast.  */
  public static final String TIPO_PODCAST = "podcast";

  /**
   * Crea una fabrica de audios.
   */
  public FabricaAudio ()
  {
  }

  /**
   * Indica si el tipo de linea es conocido.
   *
   * @param tipo texto de la primera columna
   * @return true si corresponde a cancion o podcast
   */
  public static boolean esTipoValido (String tipo)
  {
    return TIPO_CANCION.equalsIgnoreCase (tipo)
           || TIPO_PODCAST.equalsIgnoreCase (tipo);
  }

  /**
   * Crea el audio descrito por una linea ya separada en campos.
   *
   * @param campos seis campos de la linea
   * @param duracionMicros duracion calculada desde el archivo de sonido
   * @return el audio creado, o null si los datos no son validos
   */
  public Audio crear (String[] campos, long duracionMicros)
  {
    int numero;

    if (campos == null || campos.length != 6
        || !esTipoValido (campos[0]))
      {
        return null;
      }

    if (TIPO_CANCION.equalsIgnoreCase (campos[0]))
      {
        return new Cancion (campos[1], campos[2], campos[3],
                            campos[4], campos[5], duracionMicros);
      }

    try
      {
        numero = Integer.valueOf (campos[3]);
      }
    catch (NumberFormatException e)
      {
        return null;
      }
    return new EpisodioPodcast (campos[1], numero, campos[4], campos[5],
                                duracionMicros);
  }
}
