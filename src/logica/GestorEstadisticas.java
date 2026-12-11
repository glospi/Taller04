package logica;

import dominio.Audio;
import dominio.Biblioteca;
import patrones.visitante.VisitanteEstadisticas;

/**
 * Registra reproducciones y saltos, y calcula el Wrapped.
 */
public class GestorEstadisticas
{
  /**
   * Crea un gestor sin datos propios; los contadores viven en cada audio.
   */
  public GestorEstadisticas ()
  {
  }

  /**
   * Registra que un audio termino de reproducirse completo.
   *
   * @param audio audio terminado
   */
  public void registrarReproduccion (Audio audio)
  {
    if (audio == null)
      {
        return;
      }
    audio.incrementarReproducciones ();
    audio.sumarMicrosEscuchados (audio.getDuracionMicros ());
  }

  /**
   * Registra que un audio se salto antes de terminar.
   *
   * @param audio audio saltado
   * @param microsegundos microsegundos escuchados antes de saltar
   */
  public void registrarSalto (Audio audio, long microsegundos)
  {
    if (audio == null)
      {
        return;
      }
    audio.registrarSalto ();
    audio.sumarMicrosEscuchados (microsegundos);
  }

  /**
   * Recorre la biblioteca y calcula las estadisticas actuales.
   *
   * @param biblioteca biblioteca a analizar
   * @return visitante con los resultados
   */
  public VisitanteEstadisticas calcular (Biblioteca biblioteca)
  {
    VisitanteEstadisticas visitante;

    visitante = new VisitanteEstadisticas ();
    if (biblioteca == null)
      {
        return visitante;
      }
    for (Audio audio : biblioteca.getAudios ())
      {
        audio.aceptar (visitante);
      }
    return visitante;
  }
}
