package patrones.estrategia;

import dominio.Cancion;
import java.util.ArrayList;
import java.util.List;

/**
 * Modo que mezcla las canciones pendientes al azar.
 */
public class ModoAleatorio implements EstrategiaReproduccion
{
  /**
   * Crea el modo Aleatorio.
   */
  public ModoAleatorio ()
  {
  }

  /**
   * Mezcla las canciones con el algoritmo de Fisher-Yates.
   *
   * @param canciones canciones pendientes
   * @return copia mezclada
   */
  public List<Cancion> ordenar (List<Cancion> canciones)
  {
    List<Cancion> ordenadas;
    int i;
    int j;
    Cancion temporal;

    if (canciones == null)
      {
        return new ArrayList<Cancion> ();
      }

    ordenadas = new ArrayList<Cancion> (canciones);
    for (i = ordenadas.size () - 1; i > 0; i--)
      {
        j = (int) (Math.random () * (i + 1));
        temporal = ordenadas.get (i);
        ordenadas.set (i, ordenadas.get (j));
        ordenadas.set (j, temporal);
      }
    return ordenadas;
  }

  public String getNombre ()
  {
    return "Aleatorio";
  }

  @Override
  public String toString ()
  {
    return getNombre ();
  }
}
