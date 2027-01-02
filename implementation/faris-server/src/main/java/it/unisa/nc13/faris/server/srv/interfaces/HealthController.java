package it.unisa.nc13.faris.server.srv.interfaces;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Endpoint pubblico di health-check del Server FARIS interrogato da
 * {@code ConnettivitaChecker} sul client ({@code UCBC_01}, {@code UCBC_03}).
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */
@RestController
@RequestMapping("/api/health")
public class HealthController {

    /**
     * Conferma che il Server FARIS è attivo e pronto a ricevere richieste.
     *
     * @return risposta HTTP 200 con stato operativo {@code UP}
     */
    @GetMapping
    public ResponseEntity stato(){
        return ResponseEntity.ok(Map.of("status", "UP"));
    }

}
