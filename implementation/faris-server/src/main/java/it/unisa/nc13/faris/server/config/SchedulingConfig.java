package it.unisa.nc13.faris.server.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Abilita la pianificazione periodica Spring ({@code SYNC} ogni 30 min e backup giornaliero {@code SRV})
 *
 * <p>Può essere disabilitata nei test tramite {@code faris.scheduling.enabled=false}</p>
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */
@Configuration
@EnableScheduling
@ConditionalOnProperty(name = "faris.scheduling.enabled", havingValue = "true", matchIfMissing = true)
public class SchedulingConfig {
}
