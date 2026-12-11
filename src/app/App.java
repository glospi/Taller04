// Lucas Ramirez || 22.325.313-k || ITI
package app;

import gui.VentanaPrincipal;
import javax.swing.SwingUtilities;

/**
 * Punto de entrada de SPOOtify.
 */
public class App
{
  /**
   * Crea el punto de entrada.
   */
  public App ()
  {
  }

  /**
   * Abre la ventana principal en el hilo de eventos de Swing.
   *
   * @param args argumentos de la linea de comandos, no se usan
   */
  public static void main (String[] args)
  {
    SwingUtilities.invokeLater (new Runnable ()
      {
        public void run ()
        {
          VentanaPrincipal ventana;

          ventana = new VentanaPrincipal ();
          ventana.setVisible (true);
        }
      });
  }
}
