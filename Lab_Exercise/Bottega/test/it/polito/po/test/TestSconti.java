/*package it.polito.po.test;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import it.polito.po.exceptions.ArgomentoNonValidoException;
import it.polito.po.sconti.Sconto;
import it.polito.po.sconti.ScontoFisso;
import it.polito.po.sconti.ScontoPercentuale;

class TestSconti {

    @Test
    void scontoPercentuale() throws ArgomentoNonValidoException {
        Sconto s = new ScontoPercentuale(10.0);
        assertEquals(90.0, s.applica(100.0));
        assertEquals(3358.17, s.applica(3731.30));
        assertEquals(0.0, s.applica(0.0));
    }

    @Test
    void scontoPercentualeEstremi() throws ArgomentoNonValidoException {
        assertEquals(100.0, new ScontoPercentuale(0.0).applica(100.0));
        assertEquals(0.0, new ScontoPercentuale(100.0).applica(100.0));
    }

    @Test
    void scontoFisso() throws ArgomentoNonValidoException {
        Sconto s = new ScontoFisso(5.0);
        assertEquals(95.0, s.applica(100.0));
        assertEquals(3726.30, s.applica(3731.30));
    }

    @Test
    void scontoFissoNonVaSottoZero() throws ArgomentoNonValidoException {
        assertEquals(0.0, new ScontoFisso(50.0).applica(20.0));
        assertEquals(0.0, new ScontoFisso(0.0).applica(0.0));
    }

    @Test
    void argomentiNonValidi() {
        assertThrows(ArgomentoNonValidoException.class, () -> new ScontoPercentuale(null));
        assertThrows(ArgomentoNonValidoException.class, () -> new ScontoPercentuale(-1.0));
        assertThrows(ArgomentoNonValidoException.class, () -> new ScontoPercentuale(100.5));
        assertThrows(ArgomentoNonValidoException.class, () -> new ScontoFisso(null));
        assertThrows(ArgomentoNonValidoException.class, () -> new ScontoFisso(-1.0));
    }

    @Test
    void descrizione() throws ArgomentoNonValidoException {
        assertEquals("Sconto Percentuale del 10.0%", new ScontoPercentuale(10.0).toString());
        assertEquals("Sconto Fisso del valore di 5.0€", new ScontoFisso(5.0).toString());
    }

}
*/