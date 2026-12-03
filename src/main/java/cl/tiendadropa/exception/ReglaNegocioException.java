package cl.tiendadropa.exception;

/** Se lanza cuando se viola una regla de negocio (stock insuficiente, email repetido, etc.). */
public class ReglaNegocioException extends RuntimeException {
    public ReglaNegocioException(String mensaje) { super(mensaje); }
}
