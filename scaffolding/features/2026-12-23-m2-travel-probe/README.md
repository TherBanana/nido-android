# Feature: sonda di viaggio (M2, passo 5)

- **Stato:** strumento pronto, **prime misure su un solo telefono**: due viaggi in auto e una camminata. Non bastano per scegliere la sorgente
- **Data apertura:** 2026-12-23
- **Repo / moduli coinvolti:** nido-android (`tools/travel-probe`)
- **RFC e requisiti:** RFC-005 §6.3; AND-013, AND-023, H-34
- **Test di accettazione:** nessuno coperto; prepara AND-T45, AND-T46 e il ritardo di AND-T43

## Prime misure

Pixel 9a, Android 17, dicembre 2026, una sola persona. Resoconti pubblicati con il suo consenso. Soglie della prova (`TEST_POLICY`), non proposte. Ogni viaggio comprende due tratti in auto e una camminata.

**In auto**

| Prova | Candidato | Minuti | `VEHICLE_MOVING` | `STATIONARY` | `ON_FOOT` | `UNKNOWN` | Riconosciuto | Ritardo (s) | Riconferma max (s) |
|---|---|---|---|---|---|---|---|---|---|
| Viaggio 1 | `ACTIVITY` | 27 | 78% | 1% | 7% | 14% | 2/2 | 40–48 | 11 |
| Viaggio 1 | `SPEED` | 27 | 42% | – | – | 58% | 2/2 | 65–143 | 10 |
| Viaggio 1 | `BOTH` | 27 | 42% | 40% | 7% | 11% | 2/2 | 65–143 | 10 |
| Viaggio 2 | `ACTIVITY` | 14 | 79% | – | 7% | 15% | 2/2 | 0–49 | 10 |
| Viaggio 2 | `SPEED` | 14 | 40% | – | – | 60% | 2/2 | 76–112 | 10 |
| Viaggio 2 | `BOTH` | 14 | 40% | 43% | 7% | 9% | 2/2 | 76–112 | 10 |

**A piedi**

| Prova | Candidato | Minuti | `VEHICLE_MOVING` | `STATIONARY` | `ON_FOOT` | `UNKNOWN` | Riconosciuto | Ritardo (s) | Falsi in auto |
|---|---|---|---|---|---|---|---|---|---|
| Viaggio 1 | `ACTIVITY` | 4 | 4% | 7% | 67% | 22% | 1/1 | 25 | 0 |
| Viaggio 1 | `SPEED` | 4 | – | – | – | 100% | 0/1 | – | 0 |
| Viaggio 1 | `BOTH` | 4 | – | 6% | 67% | 28% | 1/1 | 25 | 0 |
| Solo camminata | `ACTIVITY` | 10 | – | 0% | 90% | 10% | 1/1 | 0 | 0 |
| Solo camminata | `SPEED` | 10 | – | – | – | 100% | 0/1 | – | 0 |
| Solo camminata | `BOTH` | 10 | – | – | 90% | 10% | 1/1 | 0 | 0 |
| Viaggio 2 (sporca) | `ACTIVITY` | 12 | 1% | 3% | 71% | 25% | 1/1 | 8 | 1 |
| Viaggio 2 (sporca) | `SPEED` | 12 | – | – | – | 100% | 0/1 | – | 0 |
| Viaggio 2 (sporca) | `BOTH` | 12 | – | 4% | 71% | 25% | 1/1 | 8 | 0 |

Riconferma massima di «in auto» a piedi, solo `ACTIVITY`: 10 s nel viaggio 1, 9 s nel viaggio 2.

Come leggerle:

- **Viaggio 2, a piedi: dati sporchi.** Al rientro è rimasto attivo «Ora: a piedi» per un primo pezzo di guida, corretto con una sosta. Spiega quasi certamente il «falso in auto» e il ritardo di 0 s nel tratto successivo; le percentuali di quelle tre righe non descrivono una camminata. Anche alle righe «in auto» del viaggio 2 manca quel pezzo di guida: minuti, percentuali e ritardi sono incerti.
- **«In auto» rimasto dopo la discesa (H-34).** Nel viaggio 1 `ACTIVITY` ha dato `VEHICLE_MOVING` per il 4% della camminata, circa 10 s; `SPEED` e `BOTH` mai. È il numero più importante, perché in quel tempo l'allarme critico sarebbe rinviato. «Falsi in auto» resta 0 perché conta solo i valori comparsi da capo, non quelli rimasti dal tratto prima. Il tocco è arrivato a camminata iniziata: il residuo vero può essere più lungo.
- **I ritardi a piedi sono sottostimati.** Il tocco su «a piedi» è arrivato qualche metro dopo essere scesi, non al primo passo: 8 e 25 s non sono il ritardo di AND-T43. Lo 0 della sola camminata vale «già riconosciuto al tocco».
- **`ON_FOOT` al 7% in auto, in entrambi i viaggi** (circa 2 minuti e 1 minuto). «In auto» si tocca poco prima di partire e «a piedi» dopo essere scesi: una parte è camminata vera, un'altra può essere il valore precedente che resta finché l'auto non è riconosciuta. È un'ipotesi: i totali non dicono quando è successo. Se accadesse durante la guida, interromperebbe il contesto di viaggio e una perdita del collegamento darebbe l'allarme critico.

Indicazioni provvisorie, da confermare:

- `ACTIVITY` è il più promettente per riconoscere l'auto: per più tempo e prima. È però l'unico che ha tenuto «in auto» dopo la discesa, cioè il caso di H-34; senza velocità, inoltre, non distingue un'auto ferma da una in movimento.
- `SPEED` da sola non riconosce chi cammina e copre meno della metà del tempo in auto.
- `BOTH`, con queste regole e soglie, dà «fermo» per il 40–43% del tempo in auto: una sosta lunga interrompe il contesto di viaggio. In cambio non ha mai dato «in auto» a piedi.

**Da fare:** altri viaggi con «in auto» toccato da seduti subito prima di partire e «a piedi» prima di aprire la portiera, per isolare il 7% (così il ritardo a piedi comprende la discesa ed è sovrastimato: per AND-T43 vale il tocco al primo passo, come nel README della sonda); misurare il residuo «in auto» dopo la discesa; traffico, corsa, bici e mezzi (AND-T45); altri telefoni. La scelta della sorgente resta al curatore.

## Decisioni prese

| Data | Decisione | Motivo |
|---|---|---|
| 2026-12-23 | Google Play services solo in questa app | Approvato dal curatore. Se entra in Nido si decide con le misure |
| 2026-12-23 | Velocità dal GPS della piattaforma, non dal servizio di Google | Un candidato deve poter funzionare senza Google Play services |
| 2026-12-23 | Si salvano solo totali | La sequenza delle categorie descrive gli spostamenti di una persona (§6.3) |
| 2026-12-23 | Un valore non riconfermato scade come nel Core | Si misura ciò che il Core userebbe davvero |
| 2026-12-23 | Servizio di tipo `location`, avviato dalla schermata | La posizione è un permesso «mentre è in uso» |
| 2026-12-23 | `play-services-location` 21.3.0 | La 21.4.0 è compilata con Kotlin 2.3: il nostro 2.0.21 non la legge. Si aggiorna insieme a Kotlin |
| 2026-12-24 | Kotlin 2.5.0 | Il limite sulla 21.4.0 non c'è più: la propone Dependabot |

## Da tenere presente per la decisione

- **Avvio dal background.** Un servizio `location` avviato dal background richiede anche il permesso di posizione in background (documentazione ufficiale, 2026-12-23). Con l'attivazione automatica la velocità dal GPS costa quindi un permesso in più, molto invasivo e soggetto a revisione su Play. Il riconoscimento dell'attività non chiede la posizione.
- Il riconoscimento dell'attività non esiste sui telefoni senza Google Play services: lì il contesto resta `UNKNOWN` e vale l'allarme critico.
- I timer si fermano a CPU sospesa: nella prova lo si vede in `riconferma_max_s`.
