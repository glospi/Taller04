package dominio;

import java.util.ArrayList;
import java.util.List;

/**
 * Podcast compuesto por episodios numerados.
 *
 * <p>Mantiene el orden de sus episodios y conoce cual sigue despues de
 * uno dado, reiniciando desde el primero al terminar el ultimo.</p>
 */
public class Podcast
{
  private String nombre;
  private List<EpisodioPodcast> episodios;

  /**
   * Crea un podcast vacio.
   *
   * @param nombre nombre del podcast
   */
  public Podcast (String nombre)
  {
    this.nombre = nombre;
    this.episodios = new ArrayList<EpisodioPodcast> ();
  }

  /**
   * Agrega un episodio manteniendo el orden por numero.
   *
   * @param episodio episodio que se agrega al podcast
   */
  public void agregarEpisodio (EpisodioPodcast episodio)
  {
    int posicion;
    int cantidad;

    if (episodio == null)
      {
        return;
      }

    posicion = 0;
    cantidad = episodios.size ();
    while (posicion < cantidad
           && episodios.get (posicion).getNumero () <= episodio.getNumero ())
      {
        posicion++;
      }
    episodios.add (posicion, episodio);
    episodio.setPodcast (this);
  }

  /**
   * Retorna el episodio que sigue a uno dado, reiniciando desde el
   * primero despues del ultimo.
   *
   * @param actual episodio que acaba de terminar
   * @return siguiente episodio, o null si el podcast esta vacio
   */
  public EpisodioPodcast getEpisodioSiguiente (EpisodioPodcast actual)
  {
    int indice;

    if (episodios.isEmpty ())
      {
        return null;
      }

    indice = episodios.indexOf (actual);
    if (indice < 0)
      {
        return episodios.get (0);
      }
    return episodios.get ((indice + 1) % episodios.size ());
  }

  /**
   * Retorna el nombre del podcast.
   *
   * @return nombre del podcast
   */
  public String getNombre ()
  {
    return nombre;
  }

  /**
   * Retorna los episodios del podcast, ordenados por numero.
   *
   * @return lista de episodios
   */
  public List<EpisodioPodcast> getEpisodios ()
  {
    return episodios;
  }

  /**
   * Retorna cuantos episodios tiene el podcast.
   *
   * @return cantidad de episodios
   */
  public int getCantidadEpisodios ()
  {
    return episodios.size ();
  }

  @Override
  public String toString ()
  {
    return nombre;
  }
}
