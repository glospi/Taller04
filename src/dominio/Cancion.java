package dominio;

import patrones.visitante.VisitanteAudio;

/**
 * Cancion de la biblioteca, con artista y genero.
 */
public class Cancion extends Audio
{
  private String artista;
  private String genero;

  /**
   * Crea una cancion.
   *
   * @param titulo nombre visible de la cancion
   * @param artista interprete de la cancion
   * @param genero genero musical
   * @param rutaSonido ruta del archivo .wav
   * @param rutaPortada ruta de la imagen de portada
   * @param duracionMicros duracion total en microsegundos
   */
  public Cancion (String titulo, String artista, String genero,
                  String rutaSonido, String rutaPortada,
                  long duracionMicros)
  {
    super (titulo, rutaSonido, rutaPortada, duracionMicros);
    this.artista = artista;
    this.genero = genero;
  }

  /**
   * Retorna el artista de la cancion.
   *
   * @return artista
   */
  public String getArtista ()
  {
    return artista;
  }

  /**
   * Retorna el genero musical de la cancion.
   *
   * @return genero
   */
  public String getGenero ()
  {
    return genero;
  }

  @Override
  public void aceptar (VisitanteAudio visitante)
  {
    visitante.visitar (this);
  }

  @Override
  public String getArtistaOPodcast ()
  {
    return artista;
  }
}
