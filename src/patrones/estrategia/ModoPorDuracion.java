package patrones.estrategia;

import dominio.Cancion;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Modo que ordena las canciones de la mas corta a la mas larga.
 */
public class ModoPorDuracion implements EstrategiaReproduccion
{
  /**
   * Crea el modo Segun duracion.
   */
  public ModoPorDuracion ()
  {
  }

  /**
   * Ordena las canciones por duracion ascendente.
   *
   * @param canciones canciones pendientes
   * @return copia ordenada por duracion
   */
  public List<Cancion> ordenar (List<Cancion> canciones)
  {
    List<Cancion> ordenadas;

    if (canciones == null)
      {
        return new ArrayList<Cancion> ();
      }

    ordenadas = new ArrayList<Cancion> (canciones);
    Collections.sort (ordenadas, new Comparator<Cancion> ()
      {
        public int compare (Cancion primera, Cancion segunda)
        {
          if (primera.getDuracionMicros () < segunda.getDuracionMicros ())
            {
              return -1;
            }
          if (primera.getDuracionMicros () > segunda.getDuracionMicros ())
            {
              return 1;
            }
          return 0;
        }
      });
    return ordenadas;
  }

  public String getNombre ()
  {
    return "Segun duracion";
  }

  @Override
  public String toString ()
  {
    return getNombre ();
  }
}
