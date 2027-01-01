package it.unisa.nc13.faris.client.per.application;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Verifica i contratti strutturali dello Strategy Pattern di {@code PER} ({@code ODD} §2.1):
 * sia {@link DatiRemoto} sia {@link DatiLocali} estendono {@link LetturaDati}, mentre
 * {@link DatiLocali} non espone alcuna operazione online-only di {@link DatiRemoto}.
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */
public class ContrattiPersistenzaTest {

    @Test
    @DisplayName("Dati locali non espone operazioni applicative di DatiRemoto")
    void datiLocaliNonEsponeOperazioniApplicativeDatiRemoto(){
        Set<String> metodiEsclusiviRemoto = Arrays.stream(DatiRemoto.class.getDeclaredMethods())
                .filter(m -> !m.isSynthetic())
                .map(Method::getName)
                .filter(nome -> !"chiudi".equals(nome))
                .collect(Collectors.toSet());

        Set<String> sovrapposizioni = Arrays.stream(DatiLocali.class.getDeclaredMethods())
                .filter(m -> !m.isSynthetic())
                .map(Method::getName)
                .filter(metodiEsclusiviRemoto::contains)
                .collect(Collectors.toSet());

        assertTrue(sovrapposizioni.isEmpty(),
                () -> "DatiLocali espone metodi online-only di DatiRemoto: " + sovrapposizioni);
    }

}
