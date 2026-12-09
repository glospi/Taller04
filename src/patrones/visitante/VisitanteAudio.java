package patrones.visitante;

import dominio.Cancion;
import dominio.EpisodioPodcast;

/**
 * Contrato del patron Visitor sobre los tipos de audio.
 *
 * <p>Cada visitante decide como tratar una cancion o un episodio sin
 * que el resto del sistema necesite preguntar por su tipo concreto.</p>
 */
public interface VisitanteAudio
{
  /**
   * Procesa una cancion.
   *
   * @param cancion cancion visitada
   */
  void visitar (Cancion cancion);

  /**
   * Procesa un episodio de podcast.
   *
   * @param episodio episodio visitado
   */
  void visitar (EpisodioPodcast episodio);
}
