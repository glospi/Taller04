package gui;

import java.awt.Color;
import java.awt.Graphics;
import javax.swing.JPanel;

/**
 * Panel que dibuja el historial de decibeles como una onda en
 * movimiento.
 */
public class PanelVisualizador extends JPanel
{
  /** Cantidad de puntos guardados (unos 5 segundos).  */
  private static final int MAXIMO_PUNTOS = 150;
  /** Nivel minimo representado en el grafico.  */
  private static final double DB_MINIMO = -60.0;

  /** Historial circular de niveles.  */
  private double[] historial;
  /** Cantidad de puntos validos en el historial.  */
  private int cantidad;
  /** Fondo del panel.  */
  private Color fondo;

  /**
   * Crea el visualizador sin puntos.
   */
  public PanelVisualizador ()
  {
    super ();
    historial = new double[MAXIMO_PUNTOS];
    cantidad = 0;
    fondo = new Color (20, 20, 30);
    setBackground (fondo);
  }

  /**
   * Borra el historial para reiniciar la onda.
   */
  public void reiniciar ()
  {
    cantidad = 0;
    repaint ();
  }

  /**
   * Agrega un nivel al final de la onda.
   *
   * @param decibeles nivel en decibeles
   */
  public void agregarNivel (double decibeles)
  {
    int i;

    if (cantidad < historial.length)
      {
        historial[cantidad] = decibeles;
        cantidad++;
      }
    else
      {
        for (i = 1; i < historial.length; i++)
          {
            historial[i - 1] = historial[i];
          }
        historial[historial.length - 1] = decibeles;
      }
    repaint ();
  }

  public void paintComponent (Graphics g)
  {
    int ancho;
    int alto;
    int i;
    int x1;
    int y1;
    int x2;
    int y2;

    super.paintComponent (g);
    ancho = getWidth ();
    alto = getHeight ();

    g.setColor (fondo);
    g.fillRect (0, 0, ancho, alto);
    g.setColor (new Color (70, 70, 90));
    for (i = 1; i < 4; i++)
      {
        g.drawLine (0, alto * i / 4, ancho, alto * i / 4);
      }

    if (cantidad < 2)
      {
        g.setColor (Color.LIGHT_GRAY);
        g.drawString ("Visualizador", 10, 20);
        return;
      }

    g.setColor (new Color (80, 220, 180));
    for (i = 1; i < cantidad; i++)
      {
        x1 = (i - 1) * ancho / (historial.length - 1);
        x2 = i * ancho / (historial.length - 1);
        y1 = alto - altura (historial[i - 1], alto);
        y2 = alto - altura (historial[i], alto);
        g.drawLine (x1, y1, x2, y2);
      }
    g.setColor (Color.LIGHT_GRAY);
    g.drawString ("0 dB", 5, 15);
    g.drawString ("-60 dB", 5, alto - 5);
  }

  private int altura (double decibeles, int alto)
  {
    double proporcion;

    if (decibeles < DB_MINIMO)
      {
        decibeles = DB_MINIMO;
      }
    proporcion = (decibeles - DB_MINIMO) / (0.0 - DB_MINIMO);
    return (int) (proporcion * (alto - 20));
  }
}
