package it.unisa.nc13.faris.client.mock;

import it.unisa.nc13.faris.common.domain.Ruolo;
import it.unisa.nc13.faris.common.domain.StatoSincronizzazione;
import it.unisa.nc13.faris.common.dto.auth.SessioneDTO;
import it.unisa.nc13.faris.common.dto.bacheca.InteresseDTO;
import it.unisa.nc13.faris.common.dto.bacheca.NotaEspertoDTO;
import it.unisa.nc13.faris.common.dto.bacheca.NotaRequest;
import it.unisa.nc13.faris.common.dto.bacheca.NotiziaDTO;
import it.unisa.nc13.faris.common.dto.feed.NuovaSorgenteRequest;
import it.unisa.nc13.faris.common.dto.feed.SorgenteFeedDTO;
import it.unisa.nc13.faris.common.dto.feed.StatoSincronizzazioneDTO;
import it.unisa.nc13.faris.common.dto.utente.AbilitaEspertoRequest;
import it.unisa.nc13.faris.common.dto.utente.ModificaProfiloRequest;
import it.unisa.nc13.faris.common.dto.utente.RegistrazioneRequest;
import it.unisa.nc13.faris.common.dto.utente.UtenteDTO;
import it.unisa.nc13.faris.common.exception.*;
import it.unisa.nc13.faris.client.per.application.ArchivioPort;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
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
                new InteresseDTO("JAVA", "Java Architecture", "TECNOLOGIA"),
                new InteresseDTO("ANIME", "Anime & Manga", null)
        );

        //SORGENTI PREDEFINITE
        sorgenti.put(1, new SorgenteFeedDTO(1, "https://www.ansa.it/sito/notizie/cronaca/cronaca_rss.xml", "ANSA", LocalDateTime.now().minusMinutes(10), true));
        sorgenti.put(2, new SorgenteFeedDTO(2, "https://www.animenewsnetwork.com/all/rss.xml?ann-edition=w", "ANIMENEWSNETWORK", LocalDateTime.now().minusMinutes(5), true));

        //UTENTI
        utenti.put(1, new UtenteDTO(1, "sabryterm", "Sabrina", "Terminiello", LocalDate.of(2004, 6, 16), "Italia", Ruolo.LETTORE, Set.of("ANIME", "SPORT")));
        passwordPerUsername.put("sabryterm", "sabrina123");
        sorgentiPerUtente.put(1, ConcurrentHashMap.newKeySet());
        sorgentiPerUtente.get(1).addAll(Set.of(1,2));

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

        notizie.put(3, new NotiziaDTO(3, 1, "ANSA", "ATTUALITA", "https://www.ansa.it/attualita/demo",
                "Nuovo piano nazionale per la mobilità sostenibile",
                "Sintesi delle misure approvate per trasporti e infrastrutture",
                LocalDateTime.now().minusHours(4), null, List.of()));

        note.put(1, new NotaEspertoDTO(1, "Nota di prova dell'esperto sulla notizia tecnica.",
                LocalDateTime.now().minusHours(1), 2, "nicoletta", 1));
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
        return username != null && !passwordPerUsername.containsKey(username.trim());
    }

    @Override
    public boolean isTokenEspertoDisponibile(String codiceToken){
        checkOnline();
        return codiceToken != null && tokenDisponibili.contains(codiceToken.trim());
    }

    @Override
    public SessioneDTO registraUtente(RegistrazioneRequest r){
        checkOnline();
        String username = r.username().trim();
        if(passwordPerUsername.containsKey(username)){
            throw new ConflittoDatiException("Username già esistente: " + username);
        }
        Ruolo ruolo = Ruolo.LETTORE;
        if(r.codiceToken() != null && !r.codiceToken().isBlank()){
            if(!tokenDisponibili.remove(r.codiceToken().trim())){
                throw new TokenNonValidoException("Token non valido o già utilizzato");
            }
            ruolo = Ruolo.ESPERTO;
        }

        int id = seqId.incrementAndGet();
        UtenteDTO nuovo = new UtenteDTO(id, username, r.nome(), r.cognome(), r.dataNascita(),
                r.nazione(), ruolo, Set.copyOf(r.tagInteressi()));
        utenti.put(id, nuovo);
        passwordPerUsername.put(username, r.password());
        Set<Integer> predefinite = ConcurrentHashMap.newKeySet();
        sorgenti.values().stream()
                .filter(SorgenteFeedDTO::predefinita)
                .map(SorgenteFeedDTO::idSorgente)
                .forEach(predefinite::add);
        sorgentiPerUtente.put(id, predefinite);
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

    @Override
    public void aggiornaInteressiUtente(Integer idUtente, Set<String> tagInteressi){
        checkOnline();
        UtenteDTO u = trovaUtente(idUtente);
        utenti.put(idUtente, new UtenteDTO(u.idUtente(), u.username(), u.nome(), u.cognome(),
                u.dataNascita(), u.nazione(), u.ruolo(), Set.copyOf(tagInteressi)));
    }

    @Override
    public UtenteDTO abilitaRuoloEsperto(Integer idUtente, AbilitaEspertoRequest r){
        checkOnline();
        UtenteDTO u = trovaUtente(idUtente);
        if(r == null || r.codiceToken() == null || !tokenDisponibili.remove(r.codiceToken().trim())){
            throw new TokenNonValidoException("Token non valido o già utilizzato");
        }
        UtenteDTO esperto = new UtenteDTO(u.idUtente(), u.username(), u.nome(), u.cognome(),
                u.dataNascita(), u.nazione(), Ruolo.ESPERTO, u.tagInteressi());
        utenti.put(idUtente, esperto);
        return esperto;
    }

    @Override
    public void cancellaAccount(Integer idUtente){
        checkOnline();
        UtenteDTO u = trovaUtente(idUtente);
        utenti.remove(idUtente);
        passwordPerUsername.remove(u.username());
        sorgentiPerUtente.remove(idUtente);
        sessioni.values().removeIf(s -> s.idUtente().equals(idUtente));
        note.values().removeIf(n -> n.idUtente().equals(idUtente));
    }

    // ========== SORGENTI FEED E SYNC ===========

    @Override
    public List<SorgenteFeedDTO> getSorgentiSeguite(Integer idUtente){
        trovaUtente(idUtente);
        return sorgentiPerUtente.getOrDefault(idUtente, Set.of()).stream()
                .map(sorgenti::get)
                .filter(s-> !(s == null))
                .toList();
    }

    @Override
    public StatoSincronizzazioneDTO aggiungiSorgente(Integer idUtente, NuovaSorgenteRequest r){
        checkOnline();
        trovaUtente(idUtente);
        String urlNormalizzato = r.url().trim();
        boolean giaSeguita = sorgentiPerUtente.getOrDefault(idUtente, Set.of()).stream()
                .map(sorgenti::get)
                .filter(Objects::nonNull)
                .anyMatch(s -> s.url().trim().equalsIgnoreCase(urlNormalizzato));
        if(giaSeguita){
            throw new ConflittoDatiException("Sorgente già seguita: " + urlNormalizzato);
        }
        int id = seqId.incrementAndGet();
        sorgenti.put(id, new SorgenteFeedDTO(id, urlNormalizzato, r.nome(), LocalDateTime.now(), false));
        sorgentiPerUtente.computeIfAbsent(idUtente, k -> ConcurrentHashMap.newKeySet()).add(id);
        return new StatoSincronizzazioneDTO(seqId.incrementAndGet(), StatoSincronizzazione.COMPLETATA, 0, null);
    }

    @Override
    public void eliminaSorgente(Integer idUtente, Integer idSorgente){
        checkOnline();
        trovaUtente(idUtente);
        Set<Integer> seguite = sorgentiPerUtente.get(idUtente);
        if(seguite == null || !seguite.remove(idSorgente)){
            throw new RisorsaNonTrovataException("Sorgente non seguita: " + idSorgente);
        }
    }

    @Override
    public StatoSincronizzazioneDTO avviaSincronizzazioneManuale(Integer idUtente){
        checkOnline();
        trovaUtente(idUtente);
        return new StatoSincronizzazioneDTO(seqId.incrementAndGet(), StatoSincronizzazione.COMPLETATA, 0, null);
    }

    @Override
    public StatoSincronizzazioneDTO getStatoSincronizzazione(Integer idSincronizzazione){
        checkOnline();
        return new StatoSincronizzazioneDTO(idSincronizzazione, StatoSincronizzazione.COMPLETATA, 0, null);
    }

    // ========== BACHECA E NOTE ESPERTO =============

    @Override
    public List<InteresseDTO> getCatalogoInteressi(){
        return catalogoInteressi;
    }

    @Override
    public List<NotiziaDTO> getNotizieBacheca(Integer idUtente){
        UtenteDTO u = trovaUtente(idUtente);
        Set<Integer> seguite = sorgentiPerUtente.getOrDefault(idUtente, Set.of());
        return notizie.values().stream()
                .filter(n -> seguite.contains(n.idSorgente()))
                .filter(n -> !"ALTRO".equalsIgnoreCase(n.tagInteresse()))
                .filter(n -> u.tagInteressi().stream()
                        .anyMatch(tagSeguito -> appartieneA(n.tagInteresse(), tagSeguito)))
                .map(this::conNote)
                .toList();
    }

    @Override
    public List<NotiziaDTO> getNotizieBacheca(Integer idUtente, String tagInteresse){
        if(tagInteresse == null || tagInteresse.isBlank()){
            return getNotizieBacheca(idUtente);
        }
        trovaUtente(idUtente);
        String filtro = tagInteresse.trim();
        Set<Integer> seguite = sorgentiPerUtente.getOrDefault(idUtente, Set.of());
        return notizie.values().stream()
                .filter(n -> seguite.contains(n.idSorgente()))
                .filter(n -> !"ALTRO".equalsIgnoreCase(n.tagInteresse()))
                .filter(n -> appartieneA(n.tagInteresse(), filtro))
                .map(this::conNote)
                .toList();
    }

    @Override
    public NotiziaDTO getDettaglioNotizia(Integer idNotizia){
        NotiziaDTO n = notizie.get(idNotizia);
        if(n == null){
            throw new RisorsaNonTrovataException("Notizia non trovata: " + idNotizia);
        }
        return conNote(n);
    }

    @Override
    public NotaEspertoDTO inserisciNota(Integer idUtente, Integer idNotizia, NotaRequest r){
        checkOnline();
        UtenteDTO autore = verificaEsperto(idUtente);
        if(!notizie.containsKey(idNotizia)){
            throw new RisorsaNonTrovataException("Notizia non trovata: " + idNotizia);
        }
        int id = seqId.incrementAndGet();
        NotaEspertoDTO nuova = new NotaEspertoDTO(id, r.testo(), LocalDateTime.now(), idUtente, autore.username(), idNotizia);
        note.put(id, nuova);
        return nuova;
    }

    @Override
    public NotaEspertoDTO modificaNota(Integer idUtente, Integer idNota, NotaRequest r){
        checkOnline();
        verificaEsperto(idUtente);
        NotaEspertoDTO vecchia = trovaNotaProprietaria(idUtente, idNota);
        NotaEspertoDTO aggiornata = new NotaEspertoDTO(idNota, r.testo(), vecchia.dataPubblicazione(),
                idUtente, vecchia.autoreUsername(), vecchia.idNotizia());
        note.put(idNota, aggiornata);
        return aggiornata;
    }

    @Override
    public void eliminaNota(Integer idUtente, Integer idNota){
        checkOnline();
        verificaEsperto(idUtente);
        trovaNotaProprietaria(idUtente, idNota);
        note.remove(idNota);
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

    private UtenteDTO verificaEsperto(Integer idUtente){
        UtenteDTO u = trovaUtente(idUtente);
        if(u.ruolo() != Ruolo.ESPERTO){
            throw new AutorizzazioneException("Operazione riservata ad utenti Esperti");
        }
        return u;
    }

    private NotaEspertoDTO trovaNotaProprietaria(Integer idUtente, Integer idNota){
        NotaEspertoDTO n = note.get(idNota);
        if(n == null){
            throw new RisorsaNonTrovataException("Nota non trovata: " + idNota);
        }
        if(!n.idUtente().equals(idUtente)){
            throw new AutorizzazioneException("Non puoi modificare o eliminare note di altri esperti");
        }
        return n;
    }

    private NotiziaDTO conNote(NotiziaDTO n){
        List<NotaEspertoDTO> noteNotizia = note.values().stream()
                .filter(nota -> nota.idNotizia().equals(n.idNotizia()))
                .toList();
        return new NotiziaDTO(n.idNotizia(), n.idSorgente(), n.nomeSorgente(), n.tagInteresse(),
                n.url(), n.titolo(), n.descrizione(), n.dataPubblicazione(), n.immagine(), noteNotizia);
    }

    private boolean appartieneA(String tagNotizia, String tagRiferimento){
        if (tagNotizia == null || tagRiferimento == null){
            return false;
        }
        if(tagNotizia.equalsIgnoreCase(tagRiferimento)){
            return true;
        }
        String corrente = tagNotizia;
        Set<String> visitati = new HashSet<>();
        while(corrente != null && visitati.add(corrente)){
            String padre = trovaPadre(corrente);
            if(padre != null && padre.equalsIgnoreCase(tagRiferimento)){
                return true;
            }
            corrente = padre;
        }
        return false;
    }

    private String trovaPadre(String tag){
        return catalogoInteressi.stream()
                .filter(i -> i.tag().equalsIgnoreCase(tag))
                .map(InteresseDTO::parentTag)
                .filter(Objects::nonNull)
                .findFirst()
                .orElse(null);
    }

}
