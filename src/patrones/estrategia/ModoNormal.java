package patrones.estrategia;

import dominio.Cancion;
import java.util.ArrayList;
import java.util.List;

public class ModoNormal implements EstrategiaReproduccion
{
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
}
