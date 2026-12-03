package cl.tiendadropa;

import cl.tiendadropa.service.RunUtil;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RunUtilTest {
    @Test
    void aceptaRunValidoConPuntosYGuion() {
        assertTrue(RunUtil.esValido("12.345.678-5"));
        assertTrue(RunUtil.esValido("123456785"));
    }

    @Test
    void rechazaDigitoVerificadorIncorrecto() {
        assertFalse(RunUtil.esValido("12345678-9"));
    }

    @Test
    void rechazaTextoYVacios() {
        assertFalse(RunUtil.esValido(null));
        assertFalse(RunUtil.esValido("abc"));
        assertFalse(RunUtil.esValido(""));
    }
}
