package patrones.visitante;

import dominio.Audio;
import dominio.Cancion;
import dominio.EpisodioPodcast;

/**
 * Visitante que describe un audio segun su tipo concreto.
 */
public class VisitanteDetalle implements VisitanteAudio
{
  private String detalle;

  /**
   * Crea el visitante sin detalle calculado.
   */
  public VisitanteDetalle ()
  {
    this.detalle = "";
  }

  /**
   * Retorna el detalle del audio indicado.
   *
   * @param audio audio a describir
   * @return texto con artista y genero, o podcast y numero
   */
  public String obtenerDetalle (Audio audio)
  {
    detalle = "";
    if (audio != null)
      {
        audio.aceptar (this);
      }
    return detalle;
  }

  /**
   * Describe una cancion por artista y genero.
   *
   * @param cancion cancion visitada
   */
  public void visitar (Cancion cancion)
  {
    detalle = "Artista: " + cancion.getArtista ()
              + " | Genero: " + cancion.getGenero ();
  }

  /**
   * Describe un episodio por podcast y numero.
   *
   * @param episodio episodio visitado
   */
  public void visitar (EpisodioPodcast episodio)
  {
    detalle = "Podcast: " + episodio.getArtistaOPodcast ()
              + " | Ep. " + episodio.getNumero ();
  }
}
