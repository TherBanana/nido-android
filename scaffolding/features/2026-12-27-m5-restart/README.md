# Feature: ripartenza dopo riavvio e aggiornamento (M5, passo 1)

- **Stato:** codice pronto; aggiornamento, arresto forzato e riavvio provati su un solo telefono, una volta per ogni condizione in tabella
- **Data apertura:** 2026-12-27
- **Repo / moduli coinvolti:** nido-android (`foreground-service`, `notification-delivery`, `app`)
- **RFC e requisiti:** RFC-005 §5, §8.2, §12; AND-015, AND-016, AND-021
- **Test di accettazione:** AND-T10 provato con la seduta occupata, una volta con il dispositivo che si ricollega e una con il dispositivo lontano, AND-T11 in parte; un solo telefono e dispositivo simulato

## Obiettivo

Dopo un riavvio del telefono o un aggiornamento di Nido il monitoraggio abilitato riparte senza aprire l'app, e l'utente riceve un avviso su `nido.warning`.

## Non-obiettivi

Riavvio senza sblocco (Direct Boot), ripartenza da allarme dopo «Stop», avviso di ripresa quando il processo riparte per altre vie, ibernazione.

## Come funziona

1. `RestartReceiver` riceve `BOOT_COMPLETED` e `MY_PACKAGE_REPLACED`.
2. Il servizio parte appena la configurazione mostra un dispositivo abilitato, senza aspettare l'engine.
3. Si riconcilia, si attende l'esito del servizio e la prontezza, poi si avvisa: «ripreso» solo con il servizio partito, «con limitazioni» se la prontezza è `DEGRADED`, altrimenti «non ripreso».

## Decisioni prese

| Data | Decisione | Motivo |
|---|---|---|
| 2026-12-27 | L'avviso usa la causa registrata, non l'evento ricevuto | Da Android 15 `BOOT_COMPLETED` arriva anche all'uscita da un arresto forzato (documentazione ufficiale): «riavviato» sarebbe falso |
| 2026-12-27 | Avviso a ogni riavvio e aggiornamento con un dispositivo abilitato, anche senza sessione aperta | Nell'intervallo Nido non osservava nulla. Se risulta troppo frequente si rivede con le prove |
| 2026-12-27 | Configurazione persa o illeggibile: avviso «non ripreso» | Non prova che non ci fosse nulla da monitorare |
| 2026-12-27 | Receiver non esportato | Riceve comunque i broadcast del sistema (documentazione di `<receiver>`) |

Regole di piattaforma verificate sulla documentazione ufficiale il 2026-12-27: entrambi gli eventi ammettono l'avvio di un servizio in foreground dal background; `connectedDevice` non è tra i tipi vietati da `BOOT_COMPLETED`.

## Questioni aperte

- **Dispositivo simulato.** Il sensore finto conserva peso, distanza e contatore, ma resta una simulazione: la rilettura di un sensore vero dopo la ripartenza non è provata.
- **Audio.** Un servizio avviato al boot non ha la capability «mentre è in uso»: gli effetti sull'allarme si misurano con AND-T26 (§9.3).
- **Attesa dopo lo sblocco.** Android consegna `BOOT_COMPLETED` alle app un po' alla volta (nel log del primo riavvio altre app lo ricevono nei secondi prima di Nido): nelle quattro prove, per circa 40 s dopo lo sblocco Nido non osserva e non mostra nulla. Prima dello sblocco nemmeno. Decisione del curatore (2026-12-27): non si spiega nell'app, perché il riavvio è raro. Il tempo dipende dal telefono e dalle app installate.
- **Bluetooth acceso tardi.** Se al boot la radio non è ancora accesa entro pochi secondi, l'avviso dice «non ripreso» anche se il monitoraggio riparte poco dopo. Da misurare.
- **Dopo un aggiornamento** la prova dell'avviso va rifatta (§9.5): l'avviso dice sempre «con limitazioni».
- **Valori.** Attese di 1 e 4 s e limite di 8 s sono di simulazione.

## Misure sul telefono

Pixel 9a, Android 17, 2026-12-27, build `af0828f` (riavvii e allarme ascoltato: `a3f2f7e`, unita come `4acb435`; riavvio con il dispositivo lontano: `1236640`), dispositivo simulato, telefono in carica salvo dove indicato (righe «non in carica»: build `1236640`), `adb` via Wi-Fi. Una sola prova per riga: non sono statistiche.

| Prova | Risultato |
|---|---|
| Aggiornamento, nulla di abilitato | Nessun servizio, nessun avviso |
| Aggiornamento, dispositivo abilitato | Servizio e avviso circa 0,8 s dopo l'avvio del processo |
| Come sopra, senza esenzione dalla batteria | Servizio ammesso con motivo `PACKAGE_REPLACED` |
| Aggiornamento con Bluetooth spento | «Non è ripreso»; dopo la riaccensione il servizio riprende, l'avviso resta |
| Riavvio e sblocco, senza aprire Nido | Processo avviato 39,6 s dopo lo sblocco, servizio dopo 41,0 s; avviso «ripreso, con limitazioni», causa «riavviato» |
| Riavvio con la seduta occupata (AND-T10) | Servizio 40,6 s dopo lo sblocco, causa `DEVICE_REBOOT`. Sessione ancora aperta, `EMPTY_OBSERVED` non ripristinato, seduta «non disponibile». Il dispositivo finto si ricollega ma le sue letture sono scartate: `SENSOR_STATE_UNKNOWN` dopo 5 s e avviso, non allarme critico, come da RFC-003 §9 |
| Riavvio con la seduta occupata e il dispositivo lontano (AND-T10), senza aprire Nido | Servizio 39,3 s dopo lo sblocco. Allarme critico da solo 48,5 s dopo lo sblocco, cioè 10 s dopo la prima lettura delle condizioni del Bluetooth (`recoveryGraceMs`): suono, vibrazione e notifica attivi secondo `dumpsys`, nessuna attenuazione; suono e vibrazione percepiti da una persona |
| Circa un minuto dopo la ripresa, a grazia di ripristino scaduta e con Nido aperta: collegamento perso | Allarme critico entro 1 s, senza una nuova attesa |
| Riavvio con Bluetooth spento | Processo avviato 37,6 s dopo lo sblocco, servizio dopo 38,8 s; avviso «non è ripreso» dopo circa 43 s |
| Arresto forzato e riapertura | `BOOT_COMPLETED` arriva senza riavvio; l'avviso dice «era stata arrestata» |
| Perdita del collegamento, schermo acceso | Allarme dopo circa 3,1 s (soglia di simulazione 3 s): suono, vibrazione, notifica |
| Perdita del collegamento, schermo spento e Doze forzato | Come sopra; emergenza dopo 60 s; scadenze in ritardo di 7–19 ms, tutte dal timer |
| Allarme ascoltato da una persona, volume 4 su 7, schermo acceso | Suono e vibrazione percepiti, suono costante (nessuna attenuazione in `dumpsys` mentre suonava la notifica); la vibrazione è sembrata aumentare dopo circa 10 s |
| Non in carica, schermo spento: collegamento perso | Allarme dopo circa 3,1 s: suono, vibrazione, notifica |
| Non in carica, Doze forzato: allarme preso in carico e collegamento ancora perso | L'allarme torna dopo 60 s, in ritardo di 23 ms, dal timer. La CPU era rimasta sveglia: non prova gli allarmi di sistema |
| Non in carica: processo interrotto mentre l'allarme suona | Android riavvia Nido dopo circa 1,6 s; al controllo, 12 s dopo, l'allarme suona di nuovo |
| Non disturbare «priorità» e «solo sveglie» | Suono e vibrazione continuano |
| Non disturbare «silenzio totale» | Suono e vibrazione soppressi dal sistema |

Limiti: gli allarmi di sistema non sono stati messi alla prova. In carica la CPU può non sospendersi; non in carica Nido la tiene sveglia durante la finestra critica (`nido:critical-window`), e gli allarmi di sistema sono solo la riserva. Tranne che nella prova ascoltata e nel riavvio con il dispositivo lontano, suono e vibrazione sono letti da `dumpsys`. Nella prova ascoltata il servizio era partito al riavvio, ma Nido era aperta. Nel riavvio con il dispositivo lontano Nido non è stata aperta prima dell'allarme. In quella prova il processo è stato interrotto 0,6 s dopo aver scelto «Lontano», per non aprire l'allarme critico prima del riavvio, e poi il telefono è stato riavviato; durante lo spegnimento Nido è ripartita per poco e ha registrato solo `RADIO_OFF` con un avviso. Secondo il codice, il `RADIO_OFF` salvato fa ripartire la grazia dalla prima lettura che mostra il Bluetooth acceso; senza, la grazia parte dal ripristino. Questo secondo caso non è stato provato sul telefono. L'audit mostra che l'incidente critico è nato dopo il riavvio.

### Difetti trovati

- **La notifica critica attenua l'allarme.** Il canale `nido.critical` ha il suono predefinito: per circa 2,4 s prende l'audio focus e Android abbassa il suono dell'allarme (al 20%), all'inizio e a ogni ripetizione. Il focus esclusivo (`AUDIOFOCUS_GAIN_TRANSIENT_EXCLUSIVE`) **non basta**: misurato, l'attenuazione resta. **Corretto e rimisurato** (build del ramo `fix/alarm-audible`, una prova, schermo acceso): con `setWillPauseWhenDucked(true)` il sistema avvisa Nido invece di abbassare, e Nido continua a suonare. Il suono della notifica si sovrappone all'allarme.
- **Silenzio totale non rilevato.** Suono e vibrazione sono soppressi, ma Nido non lo segnala. **Corretto e rimisurato** (stesso ramo): si rilegge quando Android annuncia un cambio di Non disturbare; silenzio totale, o «priorità» senza sveglie, danno `ALARM_VOLUME_MUTED` (`DEGRADED`). Sul telefono il silenzio totale compare e sparisce in Diagnostica in meno di 2 s, senza riaprire l'app; per «priorità» senza sveglie è provata nei test solo la regola di decisione, non il telefono. Limiti: prima di Android 15 una seconda regola che esclude le sveglie, con «priorità» già attiva, può non essere annunciata; riammettendo le sveglie la limitazione può restare fino alla rilettura successiva. I cambi di solo volume restano senza ascoltatore.
- **Simulatore dopo una ripartenza.** Il contatore del dispositivo finto ripartiva da zero nella stessa epoca: il Core scartava le letture (`OBSOLETE_SEQUENCE`) finché non superava il valore salvato. **Corretto nel simulatore:** peso e distanza si salvano, e il contatore salta in avanti a ogni avvio. Resta da chiarire che cosa succede con un sensore vero che azzera il contatore senza dichiararlo: Nido avvisa (`SENSOR_STATE_UNKNOWN`) ma non legge più la seduta.
- **Vibrazione che aumenta.** Nido chiede sempre lo stesso ritmo. Nella prova ascoltata le ultime vibrazioni avevano `adaptiveScale=1.80`; in una seconda prova il valore è rimasto 1.00 per le prime cinque (25 s) e la persona non ha sentito aumenti. Il fattore lo decide Android e cambia da una volta all'altra: probabilmente è la vibrazione adattiva, ma il passaggio da un valore all'altro non è stato registrato.

## Misure da fare

Riavvio con la seduta occupata e il dispositivo vicino con il simulatore corretto (`1236640`): le letture devono essere accettate. Riavvio con il dispositivo lontano senza `RADIO_OFF` salvato. Ripetere il riavvio per avere una distribuzione dei tempi; allarmi di sistema con il telefono non in carica e la CPU sospesa, negando il wake lock prima della presa in carico.
