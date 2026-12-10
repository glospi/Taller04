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

  public void visitar (Cancion cancion)
  {
    detalle = "Artista: " + cancion.getArtista ()
              + " | Genero: " + cancion.getGenero ();
  }

  public void visitar (EpisodioPodcast episodio)
  {
    detalle = "Podcast: " + episodio.getArtistaOPodcast ()
              + " | Ep. " + episodio.getNumero ();
  }
}
