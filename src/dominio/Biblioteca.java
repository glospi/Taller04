package dominio;

import java.util.ArrayList;
import java.util.List;

/**
 * Biblioteca con todos los audios y podcasts cargados.
 */
public class Biblioteca
{
  private List<Audio> audios;
  private List<Podcast> podcasts;

  /**
   * Crea una biblioteca vacia.
   */
  public Biblioteca ()
  {
    this.audios = new ArrayList<Audio> ();
    this.podcasts = new ArrayList<Podcast> ();
  }

  /**
   * Agrega un audio a la biblioteca.
   *
   * @param audio audio que se agrega
   */
  public void agregarAudio (Audio audio)
  {
    if (audio != null)
      {
        audios.add (audio);
      }
  }

  /**
   * Agrega un podcast a la biblioteca.
   *
   * @param podcast podcast que se agrega
   */
  public void agregarPodcast (Podcast podcast)
  {
    if (podcast != null)
      {
        podcasts.add (podcast);
      }
  }

  /**
   * Retorna todos los audios de la biblioteca.
   *
   * @return lista de audios
   */
  public List<Audio> getAudios ()
  {
    return audios;
  }

  /**
   * Retorna todos los podcasts de la biblioteca.
   *
   * @return lista de podcasts
   */
  public List<Podcast> getPodcasts ()
  {
    return podcasts;
  }

  /**
   * Retorna solo las canciones de la biblioteca.
   *
   * @return lista de canciones, en orden de carga
   */
  public List<Cancion> getCanciones ()
  {
    List<Cancion> canciones = new ArrayList<Cancion> ();

    for (Audio audio : audios)
      {
        if (audio instanceof Cancion)
          {
            canciones.add ((Cancion) audio);
          }
      }
    return canciones;
  }

  /**
   * Indica si la biblioteca no tiene audios.
   *
   * @return true si esta vacia
   */
  public boolean estaVacia ()
  {
    return audios.isEmpty ();
  }
}
