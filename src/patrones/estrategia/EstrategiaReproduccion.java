package patrones.estrategia;

import dominio.Cancion;
import java.util.List;

/**
 * Forma de ordenar las canciones pendientes de una playlist.
 */
public interface EstrategiaReproduccion
{
  /**
   * Ordena una lista de canciones pendientes.
   *
   * @param canciones canciones a ordenar
   * @return nueva lista ordenada
   */
  List<Cancion> ordenar (List<Cancion> canciones);

  /**
   * Retorna el nombre visible del modo.
   *
   * @return nombre del modo
   */
  String getNombre ();
}
