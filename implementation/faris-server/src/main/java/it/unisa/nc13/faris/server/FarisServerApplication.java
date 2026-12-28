package it.unisa.nc13.faris.server;

import it.unisa.nc13.faris.server.config.FarisServerProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Punto di ingresso dell'applicazione server FARIS ({@code SRV} e {@code SYNC}).
 *
 * <p>Abilita l'esecuzione asincrona delle sincronizzazioni su richiesta e la
 * pianificazione periodica di sincronizzazione feed (ogni 30 minuti) e backup giornaliero.</p>
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */
@SpringBootApplication
@EnableConfigurationProperties(FarisServerProperties.class)
@EnableScheduling
@EnableAsync
public class FarisServerApplication {

    /**
     * Avvia Spring Boot sul Server FARIS.
     *
     * @param args argomenti da riga di comando
     */
    public static void main(String[] args) {
        SpringApplication.run(FarisServerApplication.class, args);
    }

}
