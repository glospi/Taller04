package patrones.estrategia;

import dominio.Cancion;
import java.util.ArrayList;
import java.util.List;

public class ModoAleatorio implements EstrategiaReproduccion
{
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
}
