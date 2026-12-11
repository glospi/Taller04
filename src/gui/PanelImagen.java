package gui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.JPanel;
import java.awt.image.BufferedImage;

/**
 * Panel que dibuja la portada del audio y usa una imagen por defecto
 * cuando la ruta no existe o no se puede leer.
 */
public class PanelImagen extends JPanel
{
  /** Imagen de portada cargada.  */
  private BufferedImage imagen;
  /** Texto que se muestra cuando no hay portada.  */
  private String mensaje;
  /** Color de fondo del panel.  */
  private Color fondo;

  /**
   * Crea el panel de portada sin imagen.
   */
  public PanelImagen ()
  {
    imagen = null;
    mensaje = "Sin portada";
    fondo = new Color (230, 230, 230);
    setPreferredSize (new Dimension (220, 220));
  }

  /**
   * Carga la portada desde una ruta.
   *
   * @param ruta ruta de la imagen .png o .jpg
   */
  public void cargar (String ruta)
  {
    imagen = null;
    mensaje = "Sin portada";

    if (ruta != null && ruta.length () > 0)
      {
        try
          {
            imagen = ImageIO.read (new File (ruta));
            if (imagen == null)
              {
                mensaje = "Portada no disponible";
              }
          }
        catch (IOException e)
          {
            mensaje = "Portada no disponible";
          }
        catch (IllegalArgumentException e)
          {
            mensaje = "Portada no disponible";
          }
      }
    repaint ();
  }

  public void paintComponent (Graphics g)
  {
    super.paintComponent (g);

    if (imagen != null)
      {
        g.drawImage (imagen, 0, 0, getWidth (), getHeight (), this);
        return;
      }

    g.setColor (fondo);
    g.fillRect (0, 0, getWidth (), getHeight ());
    g.setColor (Color.DARK_GRAY);
    g.drawRect (0, 0, getWidth () - 1, getHeight () - 1);
    g.drawString (mensaje, 20, getHeight () / 2);
  }
}
