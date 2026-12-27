# Feature: ripartenza dopo riavvio e aggiornamento (M5, passo 1)

- **Stato:** codice pronto, **mai provato su un telefono**
- **Data apertura:** 2026-12-27
- **Repo / moduli coinvolti:** nido-android (`foreground-service`, `notification-delivery`, `app`)
- **RFC e requisiti:** RFC-005 §5, §8.2, §12; AND-015, AND-016, AND-021
- **Test di accettazione:** prepara AND-T10 e AND-T11; nessuno coperto finché non si misura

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

- **Dispositivo simulato.** Dopo la ripartenza il sensore finto è di nuovo da muovere: la prova sul telefono verifica servizio, prontezza e avviso, non la rilettura di un sensore vero.
- **Audio.** Un servizio avviato al boot non ha la capability «mentre è in uso»: gli effetti sull'allarme si misurano con AND-T26 (§9.3).
- **Bluetooth acceso tardi.** Se al boot la radio non è ancora accesa entro pochi secondi, l'avviso dice «non ripreso» anche se il monitoraggio riparte poco dopo. Da misurare.
- **Dopo un aggiornamento** la prova dell'avviso va rifatta (§9.5): l'avviso dice sempre «con limitazioni».
- **Valori.** Attese di 1 e 4 s e limite di 8 s sono di simulazione.

## Misure da fare

Con il dispositivo simulato abilitato: riavvio e sblocco, senza aprire Nido; `adb install -r` di una nuova build; riavvio con Bluetooth spento; arresto forzato e riapertura (Android 15+). Si guardano tempo fino alla notifica del servizio e testo dell'avviso.
