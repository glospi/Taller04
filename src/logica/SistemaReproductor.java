package logica;

import dominio.Audio;
import dominio.Biblioteca;
import dominio.Cancion;
import dominio.Playlist;
import java.util.ArrayList;
import java.util.List;
import patrones.estrategia.BassBoost;
import patrones.estrategia.Clasica;
import patrones.estrategia.EstrategiaReproduccion;
import patrones.estrategia.Flat;
import patrones.estrategia.HighBoost;
import patrones.estrategia.Jazz;
import patrones.estrategia.ModoAleatorio;
import patrones.estrategia.ModoNormal;
import patrones.estrategia.ModoPorDuracion;
import patrones.estrategia.Pop;
import patrones.estrategia.Preset;
import patrones.estrategia.Rock;
import patrones.estrategia.Vocal;
import patrones.visitante.VisitanteEstadisticas;

/**
 * Fachada unica del sistema.  Mantiene la biblioteca, las playlists, el
 * reproductor y las estadisticas durante toda la ejecucion.
 */
public class SistemaReproductor
{
  private static SistemaReproductor instancia;

  private Biblioteca biblioteca;
  private List<Playlist> listasReproduccion;
  private ReproductorAudio reproductor;
  private GestorEstadisticas estadisticas;

  private SistemaReproductor ()
  {
    biblioteca = new Biblioteca ();
    listasReproduccion = new ArrayList<Playlist> ();
    estadisticas = new GestorEstadisticas ();
    reproductor = new ReproductorAudio (estadisticas);
  }

  /**
   * Retorna la unica instancia del sistema.
   *
   * @return sistema compartido
   */
  public static SistemaReproductor getInstancia ()
  {
    if (instancia == null)
      {
        instancia = new SistemaReproductor ();
      }
    return instancia;
  }

  /**
   * Carga biblioteca.txt y reemplaza la biblioteca actual.
   *
   * @return resultado con la biblioteca y los errores de carga
   */
  public ResultadoCarga cargarBiblioteca ()
  {
    ResultadoCarga resultado;

    resultado = new CargadorBiblioteca ().cargar ();
    biblioteca = resultado.getBiblioteca ();
    return resultado;
  }

  /**
   * Retorna la biblioteca cargada.
   *
   * @return biblioteca actual
   */
  public Biblioteca getBiblioteca ()
  {
    return biblioteca;
  }

  /**
   * Retorna las playlists creadas.
   *
   * @return lista de playlists
   */
  public List<Playlist> getPlaylists ()
  {
    return listasReproduccion;
  }

  /**
   * Retorna el reproductor de audio.
   *
   * @return reproductor actual
   */
  public ReproductorAudio getReproductor ()
  {
    return reproductor;
  }

  /**
   * Retorna el gestor de estadisticas.
   *
   * @return gestor de estadisticas
   */
  public GestorEstadisticas getEstadisticas ()
  {
    return estadisticas;
  }

  /**
   * Crea una playlist con nombre unico.
   *
   * @param nombre nombre de la playlist
   * @return playlist creada, o null si el nombre esta vacio o repetido
   */
  public Playlist crearPlaylist (String nombre)
  {
    String limpio;
    Playlist listaReproduccion;

    if (nombre == null)
      {
        return null;
      }
    limpio = nombre.trim ();
    if (limpio.length () == 0 || buscarPlaylist (limpio) != null)
      {
        return null;
      }
    listaReproduccion = new Playlist (limpio);
    listasReproduccion.add (listaReproduccion);
    return listaReproduccion;
  }

  /**
   * Busca una playlist por nombre.
   *
   * @param nombre nombre buscado
   * @return playlist encontrada, o null
   */
  public Playlist buscarPlaylist (String nombre)
  {
    if (nombre == null)
      {
        return null;
      }
    for (Playlist listaReproduccion : listasReproduccion)
      {
        if (listaReproduccion.getNombre ().equals (nombre))
          {
            return listaReproduccion;
          }
      }
    return null;
  }

  /**
   * Agrega una cancion a una playlist.
   *
   * @param listaReproduccion playlist destino
   * @param cancion cancion que se agrega
   * @return true si se agrego
   */
  public boolean agregarCancionAPlaylist (Playlist listaReproduccion,
                                          Cancion cancion)
  {
    if (listaReproduccion == null)
      {
        return false;
      }
    return listaReproduccion.agregarCancion (cancion);
  }

  /**
   * Reproduce un audio suelto.
   *
   * @param audio audio a reproducir
   * @return true si se pudo reproducir
   */
  public boolean reproducir (Audio audio)
  {
    return reproductor.reproducir (audio);
  }

  /**
   * Reproduce una playlist completa.
   *
   * @param listaReproduccion playlist a reproducir
   * @return true si se pudo reproducir
   */
  public boolean reproducirPlaylist (Playlist listaReproduccion)
  {
    return reproductor.reproducirPlaylist (listaReproduccion);
  }

  /**
   * Cambia el modo de reproduccion.
   *
   * @param estrategia nuevo modo
   */
  public void setEstrategia (EstrategiaReproduccion estrategia)
  {
    reproductor.setEstrategia (estrategia);
  }

  /**
   * Retorna el modo de reproduccion actual.
   *
   * @return estrategia actual
   */
  public EstrategiaReproduccion getEstrategia ()
  {
    return reproductor.getEstrategia ();
  }

  /**
   * Cambia el preset del ecualizador.
   *
   * @param preajuste nuevo preset
   */
  public void setPreset (Preset preajuste)
  {
    reproductor.setPreset (preajuste);
  }

  /**
   * Retorna el preset actual.
   *
   * @return preset actual
   */
  public Preset getPreset ()
  {
    return reproductor.getPreset ();
  }

  /**
   * Retorna los presets disponibles en el orden de la tabla.
   *
   * @return lista de presets
   */
  public List<Preset> getPresets ()
  {
    List<Preset> preajustes = new ArrayList<Preset> ();

    preajustes.add (new Flat ());
    preajustes.add (new BassBoost ());
    preajustes.add (new HighBoost ());
    preajustes.add (new Vocal ());
    preajustes.add (new Clasica ());
    preajustes.add (new Jazz ());
    preajustes.add (new Pop ());
    preajustes.add (new Rock ());
    return preajustes;
  }

  /**
   * Retorna los modos de reproduccion disponibles.
   *
   * @return lista de modos
   */
  public List<EstrategiaReproduccion> getModos ()
  {
    List<EstrategiaReproduccion> modos;

    modos = new ArrayList<EstrategiaReproduccion> ();
    modos.add (new ModoNormal ());
    modos.add (new ModoAleatorio ());
    modos.add (new ModoPorDuracion ());
    return modos;
  }

  /**
   * Calcula el Wrapped con los datos acumulados.
   *
   * @return visitante con las estadisticas
   */
  public VisitanteEstadisticas calcularEstadisticas ()
  {
    return estadisticas.calcular (biblioteca);
  }
}
