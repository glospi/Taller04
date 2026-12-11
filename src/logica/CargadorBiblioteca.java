package logica;

import dominio.Audio;
import dominio.Biblioteca;
import dominio.EpisodioPodcast;
import dominio.Podcast;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.UnsupportedAudioFileException;
import patrones.fabrica.FabricaAudio;

/**
 * Carga la biblioteca desde biblioteca.txt, tolerando lineas invalidas.
 */
public class CargadorBiblioteca
{
  private static final String[] RUTAS =
    { "biblioteca.txt", "src/txt/biblioteca.txt" };
  private static final int CAMPOS_POR_LINEA = 6;

  private FabricaAudio fabrica;

  /**
   * Crea el cargador con su fabrica de audios.
   */
  public CargadorBiblioteca ()
  {
    this.fabrica = new FabricaAudio ();
  }

  /**
   * Lee la primera biblioteca.txt disponible.
   *
   * @return biblioteca cargada y lista de errores encontrados
   */
  public ResultadoCarga cargar ()
  {
    Biblioteca biblioteca;
    List<String> errores;
    Scanner lector;
    String linea;
    int numeroLinea;

    biblioteca = new Biblioteca ();
    errores = new ArrayList<String> ();
    lector = abrir ();

    if (lector == null)
      {
        errores.add ("No se encontro biblioteca.txt.");
        return new ResultadoCarga (biblioteca, errores);
      }

    numeroLinea = 0;
    while (lector.hasNextLine ())
      {
        linea = lector.nextLine ();
        numeroLinea++;
        procesarLinea (linea, numeroLinea, biblioteca, errores);
      }
    lector.close ();
    return new ResultadoCarga (biblioteca, errores);
  }

  private Scanner abrir ()
  {
    int i;
    File archivo;

    for (i = 0; i < RUTAS.length; i++)
      {
        try
          {
            archivo = new File (RUTAS[i]);
            return new Scanner (archivo, "UTF-8");
          }
        catch (FileNotFoundException e)
          {
            // Se prueba la siguiente ruta.
          }
      }
    return null;
  }

  private void procesarLinea (String linea, int numeroLinea,
                              Biblioteca biblioteca, List<String> errores)
  {
    String[] campos;
    Audio audio;
    long duracion;
    int i;

    if (linea.trim ().length () == 0)
      {
        return;
      }

    campos = linea.split (";", -1);
    if (campos.length != CAMPOS_POR_LINEA)
      {
        errores.add ("Linea " + numeroLinea
                     + ": se esperaban 6 campos.");
        return;
      }
    for (i = 0; i < campos.length; i++)
      {
        campos[i] = campos[i].trim ();
      }

    if (!FabricaAudio.esTipoValido (campos[0]))
      {
        errores.add ("Linea " + numeroLinea + ": tipo desconocido.");
        return;
      }
    if (campos[1].length () == 0 || campos[4].length () == 0)
      {
        errores.add ("Linea " + numeroLinea
                     + ": titulo o ruta de sonido vacios.");
        return;
      }
    if (FabricaAudio.TIPO_PODCAST.equalsIgnoreCase (campos[0])
        && campos[2].length () == 0)
      {
        errores.add ("Linea " + numeroLinea
                     + ": podcast sin nombre.");
        return;
      }

    duracion = obtenerDuracion (campos[4]);
    audio = fabrica.crear (campos, duracion);
    if (audio == null)
      {
        errores.add ("Linea " + numeroLinea + ": datos invalidos.");
        return;
      }

    biblioteca.agregarAudio (audio);
    if (audio instanceof EpisodioPodcast)
      {
        Podcast podcast = buscarPodcast (biblioteca, campos[2]);

        podcast.agregarEpisodio ((EpisodioPodcast) audio);
      }
  }

  private Podcast buscarPodcast (Biblioteca biblioteca, String nombre)
  {
    Podcast nuevo;

    for (Podcast podcast : biblioteca.getPodcasts ())
      {
        if (podcast.getNombre ().equals (nombre))
          {
            return podcast;
          }
      }
    nuevo = new Podcast (nombre);
    biblioteca.agregarPodcast (nuevo);
    return nuevo;
  }

  private long obtenerDuracion (String ruta)
  {
    AudioInputStream flujo;
    long cuadros;
    double cuadrosPorSegundo;

    flujo = null;
    try
      {
        flujo = AudioSystem.getAudioInputStream (new File (ruta));
        cuadros = flujo.getFrameLength ();
        cuadrosPorSegundo = flujo.getFormat ().getFrameRate ();
        if (cuadros <= 0 || cuadrosPorSegundo <= 0)
          {
            return 0;
          }
        return (long) (cuadros / cuadrosPorSegundo * 1000000.0);
      }
    catch (IOException e)
      {
        return 0;
      }
    catch (UnsupportedAudioFileException e)
      {
        return 0;
      }
    catch (IllegalArgumentException e)
      {
        return 0;
      }
    finally
      {
        cerrar (flujo);
      }
  }

  private void cerrar (AudioInputStream flujo)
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
}
