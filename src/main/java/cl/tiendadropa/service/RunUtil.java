package cl.tiendadropa.service;

/** Validación de RUN chileno (módulo 11). Acepta formatos como 19011022K o 19.011.022-K. */
public final class RunUtil {
    private RunUtil() {}

    public static String normalizar(String run) {
        return run == null ? "" : run.replace(".", "").replace("-", "").trim().toUpperCase();
    }

    public static boolean esValido(String run) {
        String r = normalizar(run);
        if (!r.matches("\\d{7,8}[0-9K]")) return false;
        String cuerpo = r.substring(0, r.length() - 1);
        char dv = r.charAt(r.length() - 1);
        int suma = 0, factor = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(cuerpo.charAt(i)) * factor;
            factor = factor == 7 ? 2 : factor + 1;
        }
        int resto = 11 - (suma % 11);
        char esperado = resto == 11 ? '0' : resto == 10 ? 'K' : (char) ('0' + resto);
        return dv == esperado;
    }
}
