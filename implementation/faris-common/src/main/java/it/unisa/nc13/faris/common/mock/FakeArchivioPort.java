package it.unisa.nc13.faris.common.mock;

import it.unisa.nc13.faris.common.domain.Ruolo;
import it.unisa.nc13.faris.common.domain.StatoSincronizzazione;
import it.unisa.nc13.faris.common.dto.auth.SessioneDTO;
import it.unisa.nc13.faris.common.dto.bacheca.InteresseDTO;
import it.unisa.nc13.faris.common.dto.bacheca.NotaEspertoDTO;
import it.unisa.nc13.faris.common.dto.bacheca.NotiziaDTO;
import it.unisa.nc13.faris.common.dto.feed.SorgenteFeedDTO;
import it.unisa.nc13.faris.common.dto.utente.ModificaProfiloRequest;
import it.unisa.nc13.faris.common.dto.utente.RegistrazioneRequest;
import it.unisa.nc13.faris.common.dto.utente.UtenteDTO;
import it.unisa.nc13.faris.common.exception.*;
import it.unisa.nc13.faris.common.port.ArchivioPort;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Implementazione in-memory di {@link ArchivioPort} per lo sviluppo
 * della UI client prima dell'integrazione di {@code SRV} e {@code PER}.
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */
public class FakeArchivioPort implements ArchivioPort{

    private final Map<Integer, UtenteDTO> utenti = new ConcurrentHashMap<>();
    private final Map<String, String> passwordPerUsername = new ConcurrentHashMap<>();
    private final Map<String, SessioneDTO> sessioni = new ConcurrentHashMap<>();
    private final Map<Integer, Set<Integer>> sorgentiPerUtente = new ConcurrentHashMap<>();
    private final Map<Integer, SorgenteFeedDTO> sorgenti = new ConcurrentHashMap<>();
    private final Map<Integer, NotiziaDTO> notizie = new ConcurrentHashMap<>();
    private final Map<Integer, NotaEspertoDTO> note = new ConcurrentHashMap<>();
    private final Set<String> tokenDisponibili = ConcurrentHashMap.newKeySet();
    private final List<InteresseDTO> catalogoInteressi;


    private final AtomicInteger seqId = new AtomicInteger(10);
    private volatile boolean online = true;

    /**
     * Crea un'istanza dell'archivio fittizio precaricata con dati
     * (un lettore, un esperto, due sorgenti predefinite, due notizie e una nota).
     */
    public FakeArchivioPort(){
        catalogoInteressi = List.of(
                new InteresseDTO("ATTUALITA", "Attualità", null),
                new InteresseDTO("SPORT", "Sport", null),
                new InteresseDTO("SERIE_A", "Serie A", "SPORT"),
                new InteresseDTO("TECNOLOGIA", "Tecnologia", null),
                new InteresseDTO("JAVA", "Java Architecture", "TECNOLOGIA")
        );

        //SORGENTI PREDEFINITE
        sorgenti.put(1, new SorgenteFeedDTO(1, "https://www.ansa.it/sito/notizie/cronaca/cronaca_rss.xml", "ANSA", LocalDateTime.now().minusMinutes(10), true));
        sorgenti.put(2, new SorgenteFeedDTO(2, "https://www.animenewsnetwork.com/all/rss.xml?ann-edition=w", "ANIMENEWSNETWORK", LocalDateTime.now().minusMinutes(5), true));

        //UTENTI
        utenti.put(1, new UtenteDTO(1, "sabryterm", "Sabrina", "Terminiello", LocalDate.of(2004, 6, 16), "Italia", Ruolo.LETTORE, Set.of("ANIME", "Anime & Manga")));
        passwordPerUsername.put("sabryterm", "sabrina123");
        sorgentiPerUtente.put(1, ConcurrentHashMap.newKeySet());
        sorgentiPerUtente.get(2).addAll(Set.of(1,2));

        utenti.put(2, new UtenteDTO(2, "nicoletta", "Nicoletta", "Carbone", LocalDate.of(1994, 11, 22), "Italia", Ruolo.ESPERTO, Set.of("ATTUALITA", "TECNOLOGIA")));
        passwordPerUsername.put("nicoletta", "esperto123");
        sorgentiPerUtente.put(2, ConcurrentHashMap.newKeySet());
        sorgentiPerUtente.get(2).addAll(Set.of(1,2));

        //TOKEN ESPERTO
        tokenDisponibili.add("ILM-001");

        //Notizie e Nota
        notizie.put(1, new NotiziaDTO(1, 2, "ANIMENEWSNETWORK", "ANIME",
                "https://www.animenewsnetwork.com/all/rss.xml?ann-edition=w", "Nuovi anime",
                "Questa è la descrizione della nota", LocalDateTime.now().minusHours(2), null, List.of()));

        notizie.put(2, new NotiziaDTO(2, 1, "ANSA", "SPORT", "https://www.ansa.it/sport/demo",
                "Risultati della giornata di campionato", "Sintesi delle partite del weekend.",
                LocalDateTime.now().minusHours(3), null, List.of()));

        note.put(1, new NotaEspertoDTO(1, "Nota di prova dell'esperto sulla notizia tecnica.",
                LocalDateTime.now().minusHours(1), 2, "Nicoletta", 1));
    }

    /**
     * Imposta lo stato di connettività simulato per testare il passaggio online/offline.
     *
     * @param online {@code true} per simulare la modalità online, {@code false} per la modalità offline
     */
    public void setOnline(boolean online){
        this.online = online;
    }

    // ============= AUTENTICAZIONE =================

    @Override
    public boolean isOnline() {
        return online;
    }

    @Override
    public void sincronizzaCopiaLocale(Integer idUtente){
        checkOnline();
        trovaUtente(idUtente);
    }

    @Override
    public SessioneDTO loginOnline(String username, String password){
        checkOnline();
        return autentica(username, password);
    }

    @Override
    public SessioneDTO loginOffline(String username, String password){
        return autentica(username, password);
    }

    @Override
    public void logout(String tokenSessione){
        if(tokenSessione != null){
            sessioni.remove(tokenSessione);
        }
    }

    @Override
    public boolean verificaValiditaSessione(String tokenSessione){
        SessioneDTO s = (tokenSessione != null) ? sessioni.get(tokenSessione) : null;
        return s != null && s.scadenza().isAfter(Instant.now());
    }

    // ========= GESTIONE UTENTE ==========
    @Override
    public boolean isUsernameDisponibile(String username){
        checkOnline();
        return username != null && tokenDisponibili.contains(username.trim());
    }

    @Override
    public boolean isTokenEspertoDisponibile(String codiceToken){
        checkOnline();
        return codiceToken != null && tokenDisponibili.contains(codiceToken.trim());
    }

    @Override
    public SessioneDTO registraUtente(RegistrazioneRequest r){
        checkOnline();
        if(passwordPerUsername.containsKey(r.username())){
            throw new ConflittoDatiException("Username già esistente: " + r.username());
        }
        Ruolo ruolo = Ruolo.LETTORE;
        if(r.codiceToken() != null && !r.codiceToken().isBlank()){
            if(!tokenDisponibili.remove(r.codiceToken().trim())){
                throw new TokenNonValidoException("Token non valido o già utilizzato");
            }
            ruolo = Ruolo.ESPERTO;
        }

        int id = seqId.incrementAndGet();
        UtenteDTO nuovo = new UtenteDTO(id, r.username(), r.nome(), r.cognome(), r.dataNascita(),
                r.nazione(), ruolo, Set.copyOf(r.tagInteressi()));
        utenti.put(id, nuovo);
        passwordPerUsername.put(r.username(), r.password());
        sorgentiPerUtente.put(id, new HashSet<>(sorgenti.keySet()));
        return creaSessione(nuovo);
    }

    @Override
    public UtenteDTO getProfiloUtente(Integer idUtente){
        return trovaUtente(idUtente);
    }

    @Override
    public UtenteDTO modificaProfilo(Integer idUtente, ModificaProfiloRequest r){
        checkOnline();
        UtenteDTO u = trovaUtente(idUtente);
        if(r.nuovaPassword() != null && !r.nuovaPassword().isBlank()){
            passwordPerUsername.put(u.username(), r.nuovaPassword());
        }
        UtenteDTO aggiornato = new UtenteDTO(u.idUtente(), u.username(), r.nome(), r.cognome(),
                r.dataNascita(), r.nazione(), u.ruolo(), u.tagInteressi());
        utenti.put(idUtente, aggiornato);
        return aggiornato;
    }


    // ======== UTILS =========
    private void checkOnline(){
        if(!online) {
            throw new OfflineModeException("Operazione non consentita in modalità offline.");
        }
    }

    private SessioneDTO autentica(String username, String password){
        String saved = (username != null) ? passwordPerUsername.get(username.trim()) : null;
        if(saved == null || !saved.equals(password)){
            throw new AutenticazioneException("Credenziali non valide");
        }
        UtenteDTO u = utenti.values().stream()
                .filter(x -> x.username().equals(username.trim()))
                .findFirst()
                .orElseThrow(() -> new AutenticazioneException("Utente non trovato"));
        return creaSessione(u);
    }

    private SessioneDTO creaSessione(UtenteDTO u){
        String token = "fake-" + UUID.randomUUID();
        SessioneDTO s = new SessioneDTO(token, u.idUtente(), u.username(), u.ruolo(), Instant.now().plus(Duration.ofHours(24)));
        sessioni.put(token, s);
        return s;
    }

    private UtenteDTO trovaUtente(Integer idUtente){
        UtenteDTO u = (idUtente != null) ? utenti.get(idUtente) : null;
        if(u == null){
            throw new RisorsaNonTrovataException("Utente non trovato: " + idUtente);
        }
        return u;
    }


}
