package dominio;

import patrones.visitante.VisitanteAudio;

/**
 * Episodio de un podcast.  Es a la vez un audio reproducible y parte de
 * la coleccion de episodios de su podcast.
 */
public class EpisodioPodcast extends Audio
{
  private int numero;
  private Podcast podcast;

  /**
   * Crea un episodio de podcast.
   *
   * @param titulo nombre visible del episodio
   * @param numero numero del episodio dentro del podcast
   * @param rutaSonido ruta del archivo .wav
   * @param rutaPortada ruta de la imagen de portada
   * @param duracionMicros duracion total en microsegundos
   */
  public EpisodioPodcast (String titulo, int numero, String rutaSonido,
                          String rutaPortada, long duracionMicros)
  {
    super (titulo, rutaSonido, rutaPortada, duracionMicros);
    this.numero = numero;
    this.podcast = null;
  }

  /**
   * Retorna el numero del episodio.
   *
   * @return numero del episodio
   */
  public int getNumero ()
  {
    return numero;
  }

  /**
   * Retorna el podcast al que pertenece el episodio.
   *
   * @return podcast del episodio, o null si aun no se agrego
   */
  public Podcast getPodcast ()
  {
    return podcast;
  }

  /**
   * Asocia el episodio a su podcast.  Lo invoca el propio podcast al
   * agregar el episodio.
   *
   * @param podcast podcast al que pertenece el episodio
   */
  public void setPodcast (Podcast podcast)
  {
    this.podcast = podcast;
  }

  @Override
  public void aceptar (VisitanteAudio visitante)
  {
    visitante.visitar (this);
  }

  @Override
  public String getArtistaOPodcast ()
  {
    if (podcast == null)
      {
        return "";
      }
    return podcast.getNombre ();
  }
}
