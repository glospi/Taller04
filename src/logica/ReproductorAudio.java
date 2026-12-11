package logica;

import dominio.Audio;
import dominio.Cancion;
import dominio.EpisodioPodcast;
import dominio.Playlist;
import dominio.Podcast;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineEvent;
import javax.sound.sampled.LineListener;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import patrones.estrategia.EstrategiaReproduccion;
import patrones.estrategia.Flat;
import patrones.estrategia.ModoNormal;
import patrones.estrategia.Preset;

/**
 * Reproductor basado en Clip.  Mantiene la cola de canciones pendientes,
 * el historial, el preset actual y registra las estadisticas.
 */
public class ReproductorAudio
{
  private Clip pista;
  private Audio actual;
  private List<Cancion> pendientes;
  private List<Audio> historial;
  private EstrategiaReproduccion estrategia;
  private Preset preajuste;
  private byte[] datosOriginales;
  private byte[] datosEcualizados;
  private AudioFormat formato;
  private boolean pausado;
  private GestorEstadisticas estadisticas;
  private LineListener escuchador;

  /**
   * Crea el reproductor con preset Flat y modo Normal.
   *
   * @param estadisticas gestor donde se registran reproducciones y saltos
   */
  public ReproductorAudio (GestorEstadisticas estadisticas)
  {
    this.estadisticas = estadisticas;
    this.pendientes = new ArrayList<Cancion> ();
    this.historial = new ArrayList<Audio> ();
    this.estrategia = new ModoNormal ();
    this.preajuste = new Flat ();
    this.pausado = false;
    this.escuchador = new EscuchadorFin ();
  }

  /**
   * Reproduce un audio suelto, sin cola de playlist.
   *
   * @param audio audio a reproducir
   * @return true si se pudo abrir el archivo de sonido
   */
  public synchronized boolean reproducir (Audio audio)
  {
    if (audio == null)
      {
        return false;
      }
    salirDelAudioActual ();
    pendientes.clear ();
    historial.clear ();
    actual = audio;
    return cargarYReproducir (0, false);
  }

  /**
   * Reproduce una playlist desde el inicio, ordenada por el modo actual.
   *
   * @param listaReproduccion playlist a reproducir
   * @return true si se pudo abrir el primer audio
   */
  public synchronized boolean reproducirPlaylist (Playlist listaReproduccion)
  {
    List<Cancion> orden;

    if (listaReproduccion == null || listaReproduccion.estaVacia ())
      {
        return false;
      }

    orden = estrategia.ordenar (listaReproduccion.getCanciones ());
    if (orden.isEmpty ())
      {
        return false;
      }

    salirDelAudioActual ();
    pendientes.clear ();
    historial.clear ();
    for (Cancion cancion : orden)
      {
        pendientes.add (cancion);
      }
    return cargarPendiente ();
  }

  /**
   * Pausa o reanuda el audio actual.
   */
  public synchronized void pausarReanudar ()
  {
    if (pista == null)
      {
        return;
      }
    if (pausado)
      {
        pausado = false;
        pista.start ();
      }
    else
      {
        pausado = true;
        pista.stop ();
      }
  }

  /**
   * Salta al siguiente audio pendiente.
   */
  public synchronized void siguiente ()
  {
    if (actual == null)
      {
        return;
      }
    registrarSaltoActual ();
    avanzar ();
  }

  /**
   * Vuelve al audio anterior o reinicia el actual si no hay historial.
   */
  public synchronized void anterior ()
  {
    Audio anteriorAudio;
    boolean estabaPausado;

    if (actual == null)
      {
        return;
      }

    estabaPausado = pausado;
    registrarSaltoActual ();
    if (historial.isEmpty ())
      {
        cerrarClip ();
        cargarYReproducir (0, estabaPausado);
        return;
      }

    anteriorAudio = historial.remove (historial.size () - 1);
    if (actual instanceof Cancion)
      {
        pendientes.add (0, (Cancion) actual);
      }
    cerrarClip ();
    actual = anteriorAudio;
    cargarYReproducir (0, estabaPausado);
  }

  /**
   * Cambia el modo de reproduccion y reordena solo lo pendiente.
   *
   * @param estrategia nuevo modo
   */
  public synchronized void setEstrategia (EstrategiaReproduccion estrategia)
  {
    List<Cancion> orden;

    if (estrategia == null)
      {
        return;
      }
    this.estrategia = estrategia;
    if (pendientes.isEmpty ())
      {
        return;
      }
    orden = estrategia.ordenar (pendientes);
    pendientes.clear ();
    for (Cancion cancion : orden)
      {
        pendientes.add (cancion);
      }
  }

  /**
   * Cambia el preset sin reiniciar el audio actual.
   *
   * @param preajuste nuevo preset
   */
  public synchronized void setPreset (Preset preajuste)
  {
    long posicion;
    boolean estabaPausado;

    if (preajuste == null)
      {
        return;
      }
    this.preajuste = preajuste;
    if (pista == null || actual == null || datosOriginales == null)
      {
        return;
      }

    posicion = pista.getMicrosecondPosition ();
    estabaPausado = pausado;
    pista.removeLineListener (escuchador);
    pista.stop ();
    pista.close ();
    pista = null;
    datosEcualizados = ProcesadorAudio.ecualizar (datosOriginales, formato,
                                                   preajuste);
    abrirClip (datosEcualizados, formato, posicion, estabaPausado);
  }

  /**
   * Detiene todo y descarta la cola y el historial.
   */
  public synchronized void detener ()
  {
    salirDelAudioActual ();
    pendientes.clear ();
    historial.clear ();
  }

  /**
   * Retorna el audio actual.
   *
   * @return audio actual, o null si no hay ninguno
   */
  public Audio getActual ()
  {
    return actual;
  }

  /**
   * Retorna el modo de reproduccion actual.
   *
   * @return estrategia actual
   */
  public EstrategiaReproduccion getEstrategia ()
  {
    return estrategia;
  }

  /**
   * Retorna el preset actual.
   *
   * @return preset actual
   */
  public Preset getPreset ()
  {
    return preajuste;
  }

  /**
   * Indica si el audio actual esta pausado.
   *
   * @return true si esta pausado
   */
  public boolean estaPausado ()
  {
    return pausado;
  }

  /**
   * Indica si hay un audio sonando.
   *
   * @return true si el clip esta en ejecucion
   */
  public boolean estaReproduciendo ()
  {
    return pista != null && pista.isRunning ();
  }

  /**
   * Retorna la posicion actual del audio.
   *
   * @return microsegundos transcurridos
   */
  public long getPosicionMicros ()
  {
    if (pista == null)
      {
        return 0;
      }
    return pista.getMicrosecondPosition ();
  }

  /**
   * Retorna el frame actual del clip.
   *
   * @return frame actual, o 0 si no hay audio
   */
  public int getFrameActual ()
  {
    if (pista == null)
      {
        return 0;
      }
    return pista.getFramePosition ();
  }

  /**
   * Retorna la duracion del audio actual.
   *
   * @return duracion en microsegundos
   */
  public long getDuracionMicros ()
  {
    if (pista != null)
      {
        return pista.getMicrosecondLength ();
      }
    if (actual != null)
      {
        return actual.getDuracionMicros ();
      }
    return 0;
  }

  /**
   * Retorna las muestras ecualizadas que se estan usando.
   *
   * @return muestras ecualizadas, o null si no hay audio
   */
  public byte[] getDatosEcualizados ()
  {
    return datosEcualizados;
  }

  /**
   * Retorna el formato del audio actual.
   *
   * @return formato del audio, o null si no hay audio
   */
  public AudioFormat getFormato ()
  {
    return formato;
  }

  private void salirDelAudioActual ()
  {
    if (actual != null)
      {
        registrarSaltoActual ();
        actual = null;
      }
    cerrarClip ();
  }

  private void registrarSaltoActual ()
  {
    if (actual != null && pista != null)
      {
        estadisticas.registrarSalto (actual, pista.getMicrosecondPosition ());
      }
  }

  private void avanzar ()
  {
    Audio siguiente;
    Podcast podcast;

    if (!pendientes.isEmpty ())
      {
        historial.add (actual);
        cerrarClip ();
        cargarPendiente ();
        return;
      }

    if (actual instanceof EpisodioPodcast)
      {
        podcast = ((EpisodioPodcast) actual).getPodcast ();
        if (podcast == null)
          {
            siguiente = null;
          }
        else
          {
            siguiente = podcast.getEpisodioSiguiente
              ((EpisodioPodcast) actual);
          }
      }
    else
      {
        siguiente = null;
      }

    if (siguiente == null)
      {
        cerrarClip ();
        actual = null;
        return;
      }

    historial.add (actual);
    cerrarClip ();
    actual = siguiente;
    cargarYReproducir (0, false);
  }

  private boolean cargarPendiente ()
  {
    while (!pendientes.isEmpty ())
      {
        actual = pendientes.remove (0);
        if (cargarYReproducir (0, false))
          {
            return true;
          }
      }
    actual = null;
    return false;
  }

  private synchronized void manejarFin ()
  {
    Audio terminado;
    boolean eraPodcast;
    EpisodioPodcast siguienteEpisodio;
    Podcast podcast;

    terminado = actual;
    if (terminado == null)
      {
        return;
      }

    cerrarClip ();
    estadisticas.registrarReproduccion (terminado);
    historial.add (terminado);

    eraPodcast = terminado instanceof EpisodioPodcast;
    if (eraPodcast)
      {
        podcast = ((EpisodioPodcast) terminado).getPodcast ();
        siguienteEpisodio = null;
        if (podcast != null)
          {
            siguienteEpisodio =
              podcast.getEpisodioSiguiente ((EpisodioPodcast) terminado);
          }
        if (siguienteEpisodio != null)
          {
            actual = siguienteEpisodio;
            cargarYReproducir (0, false);
          }
        else
          {
            actual = null;
          }
        return;
      }

    if (pendientes.isEmpty ())
      {
        actual = null;
        return;
      }
    cargarPendiente ();
  }

  private boolean cargarYReproducir (long posicion, boolean mantenerPausa)
  {
    AudioInputStream flujo;

    flujo = null;
    try
      {
        flujo = AudioSystem.getAudioInputStream
          (new File (actual.getRutaSonido ()));
        formato = flujo.getFormat ();
        datosOriginales = flujo.readAllBytes ();
      }
    catch (IOException e)
      {
        actual = null;
        return false;
      }
    catch (UnsupportedAudioFileException e)
      {
        actual = null;
        return false;
      }
    catch (IllegalArgumentException e)
      {
        actual = null;
        return false;
      }
    finally
      {
        cerrarFlujo (flujo);
      }

    datosEcualizados = ProcesadorAudio.ecualizar (datosOriginales, formato,
                                                   preajuste);
    return abrirClip (datosEcualizados, formato, posicion, mantenerPausa);
  }

  private void cerrarFlujo (AudioInputStream flujo)
  {
    if (flujo != null)
      {
        try
          {
            flujo.close ();
          }
        catch (IOException e)
          {
            // No hay nada que hacer al cerrar.
          }
      }
  }

  private boolean abrirClip (byte[] datos, AudioFormat formato,
                             long posicion, boolean mantenerPausa)
  {
    try
      {
        pista = AudioSystem.getClip ();
        pista.addLineListener (escuchador);
        pista.open (formato, datos, 0, datos.length);
        if (posicion > 0 && posicion < pista.getMicrosecondLength ())
          {
            pista.setMicrosecondPosition (posicion);
          }
        pausado = mantenerPausa;
        if (!pausado)
          {
            pista.start ();
          }
        return true;
      }
    catch (LineUnavailableException e)
      {
        pista = null;
        actual = null;
        pausado = false;
        return false;
      }
    catch (IllegalArgumentException e)
      {
        pista = null;
        actual = null;
        pausado = false;
        return false;
      }
    catch (SecurityException e)
      {
        pista = null;
        actual = null;
        pausado = false;
        return false;
      }
  }

  private void cerrarClip ()
  {
    if (pista == null)
      {
        return;
      }
    pista.removeLineListener (escuchador);
    pista.stop ();
    pista.close ();
    pista = null;
    pausado = false;
  }

  private class EscuchadorFin implements LineListener
  {
    public void update (LineEvent evento)
    {
      if (evento.getType () != LineEvent.Type.STOP || pausado)
        {
          return;
        }
      if (pista == null)
        {
          return;
        }
      if (pista.getMicrosecondPosition ()
          + 100000 < pista.getMicrosecondLength ())
        {
          return;
        }
      manejarFin ();
    }
  }
}
