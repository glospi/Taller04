package dominio;

import patrones.visitante.VisitanteAudio;

/**
 * Contenido de audio reproducible dentro de la biblioteca.
 *
 * <p>Agrupa los datos comunes a canciones y episodios de podcast y
 * mantiene los contadores que usan las estadisticas.</p>
 */
public abstract class Audio
{
  private String titulo;
  private String rutaSonido;
  private String rutaPortada;
  private long duracionMicros;
  private long microsEscuchados;
  private int reproducciones;
  private int saltos;

  /**
   * Crea un audio con sus datos comunes.
   *
   * @param titulo nombre visible del audio
   * @param rutaSonido ruta del archivo .wav
   * @param rutaPortada ruta de la imagen de portada
   * @param duracionMicros duracion total en microsegundos
   */
  public Audio (String titulo, String rutaSonido, String rutaPortada,
                long duracionMicros)
  {
    this.titulo = titulo;
    this.rutaSonido = rutaSonido;
    this.rutaPortada = rutaPortada;
    this.duracionMicros = duracionMicros;
    this.microsEscuchados = 0;
    this.reproducciones = 0;
    this.saltos = 0;
  }

  /**
   * Acepta un visitante segun el tipo concreto del audio.
   *
   * @param visitante visitante que procesa el audio
   */
  public abstract void aceptar (VisitanteAudio visitante);

  /**
   * Retorna el artista o el podcast al que pertenece el audio.
   *
   * @return artista o nombre del podcast
   */
  public abstract String getArtistaOPodcast ();

  /**
   * Retorna el titulo visible del audio.
   *
   * @return titulo del audio
   */
  public String getTitulo ()
  {
    return titulo;
  }

  /**
   * Retorna la ruta del archivo de sonido.
   *
   * @return ruta del archivo .wav
   */
  public String getRutaSonido ()
  {
    return rutaSonido;
  }

  /**
   * Retorna la ruta de la imagen de portada.
   *
   * @return ruta de la portada
   */
  public String getRutaPortada ()
  {
    return rutaPortada;
  }

  /**
   * Retorna la duracion total del audio.
   *
   * @return duracion en microsegundos
   */
  public long getDuracionMicros ()
  {
    return duracionMicros;
  }

  /**
   * Retorna cuantos microsegundos se escucharon realmente del audio.
   *
   * @return microsegundos escuchados
   */
  public long getMicrosEscuchados ()
  {
    return microsEscuchados;
  }

  /**
   * Suma tiempo escuchado al audio.
   *
   * @param microsegundos microsegundos escuchados
   */
  public void sumarMicrosEscuchados (long microsegundos)
  {
    if (microsegundos > 0)
      {
        microsEscuchados += microsegundos;
      }
  }

  /**
   * Retorna cuantas veces se reprodujo el audio completo.
   *
   * @return cantidad de reproducciones
   */
  public int getReproducciones ()
  {
    return reproducciones;
  }

  /**
   * Retorna cuantas veces se salto el audio antes de terminar.
   *
   * @return cantidad de saltos
   */
  public int getSaltos ()
  {
    return saltos;
  }

  /**
   * Suma una reproduccion completa al audio.
   */
  public void incrementarReproducciones ()
  {
    reproducciones++;
  }

  /**
   * Suma un salto al audio.
   */
  public void registrarSalto ()
  {
    saltos++;
  }

  @Override
  public String toString ()
  {
    return titulo + " - " + getArtistaOPodcast ();
  }
}
