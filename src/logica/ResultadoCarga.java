package logica;

import dominio.Biblioteca;
import java.util.List;

/**
 * Resultado de cargar la biblioteca, con los errores encontrados.
 */
public class ResultadoCarga
{
  private Biblioteca biblioteca;
  private List<String> errores;

  /**
   * Guarda el resultado de una carga.
   *
   * @param biblioteca biblioteca cargada
   * @param errores mensajes de las lineas o rutas invalidas
   */
  public ResultadoCarga (Biblioteca biblioteca, List<String> errores)
  {
    this.biblioteca = biblioteca;
    this.errores = errores;
  }

  /**
   * Retorna la biblioteca cargada.
   *
   * @return biblioteca cargada
   */
  public Biblioteca getBiblioteca ()
  {
    return biblioteca;
  }

  /**
   * Retorna los errores encontrados durante la carga.
   *
   * @return lista de mensajes de error
   */
  public List<String> getErrores ()
  {
    return errores;
  }
}
