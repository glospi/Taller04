package logica;

import javax.sound.sampled.AudioFormat;
import patrones.estrategia.Preset;

/**
 * Procesa las muestras de un audio PCM de 16 bits para ecualizarlo y
 * para obtener sus decibeles.
 */
public class ProcesadorAudio
{
  private static final int BITS_PCM = 16;
  private static final double FRECUENCIA_GRAVES = 250.0;
  private static final double FRECUENCIA_AGUDOS = 4000.0;
  private static final int MAXIMO_SHORT = 32767;
  private static final int MINIMO_SHORT = -32768;
  private static final double DB_MINIMO = -60.0;
  private static final double SEGUNDOS_VENTANA = 0.03;

  private ProcesadorAudio ()
  {
  }

  /**
   * Indica si el formato es PCM de 16 bits, little endian.
   *
   * @param formato formato del audio
   * @return true si se puede ecualizar y graficar
   */
  public static boolean esPcm16 (AudioFormat formato)
  {
    if (formato == null)
      {
        return false;
      }
    return AudioFormat.Encoding.PCM_SIGNED.equals (formato.getEncoding ())
           && formato.getSampleSizeInBits () == BITS_PCM
           && !formato.isBigEndian ();
  }

  /**
   * Aplica un preset a las muestras del audio.
   *
   * <p>Si el formato no es PCM de 16 bits devuelve los datos sin
   * modificar, para que el audio igual se pueda reproducir.</p>
   *
   * @param datos muestras originales
   * @param formato formato de las muestras
   * @param preajuste preset que se aplica
   * @return nuevas muestras ecualizadas
   */
  public static byte[] ecualizar (byte[] datos, AudioFormat formato,
                                  Preset preajuste)
  {
    byte[] salida;
    int canales;
    int canal;
    int i;
    int valor;
    short muestra;
    double x;
    double graves;
    double medios;
    double agudos;
    double y;
    double factorGraves;
    double factorAgudos;
    double[] suaveGraves;
    double[] suaveAgudos;

    if (datos == null || preajuste == null || !esPcm16 (formato))
      {
        return datos;
      }

    salida = new byte[datos.length];
    canales = formato.getChannels ();
    canal = 0;
    suaveGraves = new double[canales];
    suaveAgudos = new double[canales];
    factorGraves = 1 - Math.exp (-2 * Math.PI * FRECUENCIA_GRAVES
                                  / formato.getSampleRate ());
    factorAgudos = 1 - Math.exp (-2 * Math.PI * FRECUENCIA_AGUDOS
                                 / formato.getSampleRate ());

    for (i = 0; i + 1 < datos.length; i += 2)
      {
        muestra = (short) ((datos[i + 1] << 8) | (datos[i] & 0xFF));
        x = muestra;
        suaveGraves[canal] += factorGraves * (x - suaveGraves[canal]);
        suaveAgudos[canal] += factorAgudos * (x - suaveAgudos[canal]);
        graves = suaveGraves[canal];
        agudos = x - suaveAgudos[canal];
        medios = x - graves - agudos;
        y = preajuste.procesar (graves, medios, agudos);
        valor = (int) Math.round (y);
        if (valor > MAXIMO_SHORT)
          {
            valor = MAXIMO_SHORT;
          }
        if (valor < MINIMO_SHORT)
          {
            valor = MINIMO_SHORT;
          }
        salida[i] = (byte) (valor & 0xFF);
        salida[i + 1] = (byte) ((valor >> 8) & 0xFF);
        canal = (canal + 1) % canales;
      }

    if (datos.length % 2 != 0)
      {
        salida[datos.length - 1] = datos[datos.length - 1];
      }
    return salida;
  }

  /**
   * Calcula los decibeles de una ventana de audio que parte en un frame.
   *
   * @param datos muestras ecualizadas
   * @param formato formato de las muestras
   * @param cuadro frame actual del clip
   * @return nivel en dB, con piso de -60
   */
  public static double calcularDecibeles (byte[] datos, AudioFormat formato,
                                          int cuadro)
  {
    int inicio;
    int cantidad;
    int fin;
    int i;
    int muestras;
    short muestra;
    double suma;
    double valorEficaz;
    double decibeles;

    if (datos == null || !esPcm16 (formato) || cuadro < 0)
      {
        return DB_MINIMO;
      }

    inicio = cuadro * formato.getFrameSize ();
    cantidad = (int) (formato.getFrameRate () * SEGUNDOS_VENTANA)
               * formato.getFrameSize ();
    if (inicio < 0 || inicio >= datos.length || cantidad <= 0)
      {
        return DB_MINIMO;
      }

    fin = inicio + cantidad;
    if (fin > datos.length)
      {
        fin = datos.length;
      }

    suma = 0;
    muestras = 0;
    for (i = inicio; i + 1 < fin; i += 2)
      {
        muestra = (short) ((datos[i + 1] << 8) | (datos[i] & 0xFF));
        suma += (double) muestra * muestra;
        muestras++;
      }
    if (muestras == 0)
      {
        return DB_MINIMO;
      }

    valorEficaz = Math.sqrt (suma / muestras);
    if (valorEficaz <= 0)
      {
        return DB_MINIMO;
      }
    decibeles = 20 * Math.log10 (valorEficaz / 32768.0);
    if (decibeles < DB_MINIMO)
      {
        return DB_MINIMO;
      }
    return decibeles;
  }
}
