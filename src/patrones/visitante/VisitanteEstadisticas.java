package patrones.visitante;

import dominio.Cancion;
import dominio.EpisodioPodcast;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Visitante que acumula las estadisticas del Wrapped.
 *
 * <p>Recorre todos los audios una sola vez y guarda los totales, la
 * cancion mas escuchada y mas saltada, el artista mas escuchado y el
 * Top 3 de canciones.</p>
 */
public class VisitanteEstadisticas implements VisitanteAudio
{
  private long microsTotales;
  private Cancion masEscuchada;
  private Cancion masSaltada;
  private List<Cancion> canciones;
  private List<String> artistas;
  private List<Integer> reproduccionesArtistas;

  /**
   * Crea un visitante sin datos acumulados.
   */
  public VisitanteEstadisticas ()
  {
    this.microsTotales = 0;
    this.masEscuchada = null;
    this.masSaltada = null;
    this.canciones = new ArrayList<Cancion> ();
    this.artistas = new ArrayList<String> ();
    this.reproduccionesArtistas = new ArrayList<Integer> ();
  }

  /**
   * Acumula los datos de una cancion.
   *
   * @param cancion cancion visitada
   */
  public void visitar (Cancion cancion)
  {
    int i;

    canciones.add (cancion);
    microsTotales += cancion.getMicrosEscuchados ();

    if (cancion.getReproducciones () > 0
        && (masEscuchada == null
            || cancion.getReproducciones ()
               > masEscuchada.getReproducciones ()))
      {
        masEscuchada = cancion;
      }
    if (cancion.getSaltos () > 0
        && (masSaltada == null
            || cancion.getSaltos () > masSaltada.getSaltos ()))
      {
        masSaltada = cancion;
      }

    for (i = 0; i < artistas.size (); i++)
      {
        if (artistas.get (i).equals (cancion.getArtista ()))
          {
            reproduccionesArtistas.set
              (i, Integer.valueOf (reproduccionesArtistas.get (i).intValue ()
                                   + cancion.getReproducciones ()));
            return;
          }
      }
    artistas.add (cancion.getArtista ());
    reproduccionesArtistas.add
      (Integer.valueOf (cancion.getReproducciones ()));
  }

  /**
   * Acumula el tiempo escuchado de un episodio.
   *
   * @param episodio episodio visitado
   */
  public void visitar (EpisodioPodcast episodio)
  {
    microsTotales += episodio.getMicrosEscuchados ();
  }

  /**
   * Retorna los minutos totales reproducidos.
   *
   * @return minutos escuchados, redondeados hacia abajo
   */
  public long getMinutosTotales ()
  {
    return microsTotales / 60000000L;
  }

  /**
   * Retorna los segundos totales reproducidos.
   *
   * @return segundos escuchados, redondeados hacia abajo
   */
  public long getSegundosTotales ()
  {
    return microsTotales / 1000000L;
  }

  /**
   * Retorna la cancion mas escuchada.
   *
   * @return cancion mas escuchada, o null si no hay reproducciones
   */
  public Cancion getMasEscuchada ()
  {
    return masEscuchada;
  }

  /**
   * Retorna la cancion mas saltada.
   *
   * @return cancion mas saltada, o null si no hay saltos
   */
  public Cancion getMasSaltada ()
  {
    return masSaltada;
  }

  /**
   * Retorna el artista mas escuchado.
   *
   * @return nombre del artista, o null si no hay reproducciones
   */
  public String getArtistaMasEscuchado ()
  {
    int i;
    int mejor;
    String resultado;

    mejor = 0;
    resultado = null;
    for (i = 0; i < artistas.size (); i++)
      {
        if (reproduccionesArtistas.get (i).intValue () > mejor)
          {
            mejor = reproduccionesArtistas.get (i).intValue ();
            resultado = artistas.get (i);
          }
      }
    return resultado;
  }

  /**
   * Retorna las tres canciones mas escuchadas.
   *
   * @return lista con hasta tres canciones, de mas a menos escuchada
   */
  public List<Cancion> getTop3 ()
  {
    List<Cancion> ordenadas;
    List<Cancion> mejores;
    int i;

    ordenadas = new ArrayList<Cancion> ();
    for (Cancion cancion : canciones)
      {
        if (cancion.getReproducciones () > 0)
          {
            ordenadas.add (cancion);
          }
      }
    Collections.sort (ordenadas, new Comparator<Cancion> ()
      {
        public int compare (Cancion primera, Cancion segunda)
        {
          if (primera.getReproducciones () > segunda.getReproducciones ())
            {
              return -1;
            }
          if (primera.getReproducciones () < segunda.getReproducciones ())
            {
              return 1;
            }
          return 0;
        }
      });

    mejores = new ArrayList<Cancion> ();
    i = 0;
    while (i < ordenadas.size () && i < 3)
      {
        mejores.add (ordenadas.get (i));
        i++;
      }
    return mejores;
  }
}
