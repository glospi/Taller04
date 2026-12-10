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

  public ResultadoCarga (Biblioteca biblioteca, List<String> errores)
  {
    this.biblioteca = biblioteca;
    this.errores = errores;
  }

  public Biblioteca getBiblioteca ()
  {
    return biblioteca;
  }

  public List<String> getErrores ()
  {
    return errores;
  }
}
