package patrones.estrategia;

import dominio.Cancion;
import java.util.List;

/**
 * Forma de ordenar las canciones pendientes de una playlist.
 */
public interface EstrategiaReproduccion
{
  List<Cancion> ordenar (List<Cancion> canciones);

  String getNombre ();
}
