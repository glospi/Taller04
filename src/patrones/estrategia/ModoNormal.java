package patrones.estrategia;

import dominio.Cancion;
import java.util.ArrayList;
import java.util.List;

/**
 * Modo que mantiene el orden original de la playlist.
 */
public class ModoNormal implements EstrategiaReproduccion
{
  /**
   * Crea el modo Normal.
   */
  public ModoNormal ()
  {
  }

  /**
   * Copia las canciones sin cambiar su orden.
   *
   * @param canciones canciones pendientes
   * @return copia en el mismo orden
   */
  public List<Cancion> ordenar (List<Cancion> canciones)
  {
    if (canciones == null)
      {
        return new ArrayList<Cancion> ();
      }
    return new ArrayList<Cancion> (canciones);
  }

  public String getNombre ()
  {
    return "Normal";
  }

  @Override
  public String toString ()
  {
    return getNombre ();
  }
}
