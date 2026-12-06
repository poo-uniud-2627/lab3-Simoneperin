// Ultimate Tris — Programmazione Orientata agli Oggetti e Laboratori, Udine, a.a. 2026-27
package tris;

import griglia.Griglia;   // vi servirà

/**
 * Una partita di Ultimate Tris: nove tris piccoli dentro un tris grande, 3 × 3.
 * Una casella si indica con quattro numeri da 0 a 2: rigaGrande e colonnaGrande dicono il tris
 * piccolo, riga e colonna la casella dentro il tris piccolo (dall'alto e da sinistra).
 *
 * Le regole:
 * 1. Comincia X; poi si gioca a turno. Si gioca in una casella vuota.
 * 2. La casella in cui si gioca manda l'altro nel tris piccolo nella stessa posizione: chi gioca
 *    nella casella (riga, colonna) di un tris piccolo manda l'avversario nel tris piccolo
 *    (riga, colonna) del tris grande. Alla prima mossa si gioca dove si vuole.
 * 3. Un tris piccolo lo vince chi ci fa tris per primo; da quel momento lì non si gioca più.
 *    Un tris piccolo pieno senza tris non lo vince nessuno.
 * 4. Se il tris piccolo dove si è mandati è già vinto o pieno, si gioca in qualunque tris piccolo
 *    non vinto e non pieno.
 * 5. Vince la partita chi vince tre tris piccoli in fila (riga, colonna o diagonale del tris grande):
 *    lì la partita finisce, e non si gioca più.
 *    Se non resta nessuna mossa possibile e nessuno ha vinto, la partita finisce pari.
 */
public class UltimateTris {
    /** Il tris grande: nove tris piccoli, uno per casella. */
    private final Griglia<Griglia<Segno>> grande;

    /** Di chi è il turno. */
    private Segno turno;

    /** Il tris piccolo dove deve giocare chi ha il turno: riga e colonna nel tris grande.
     *  -1 (tutti e due) vuol dire «dove si vuole» (all'inizio). Se quel tris piccolo è vinto o pieno,
     *  vale la regola 4: si gioca in qualunque tris piccolo ancora aperto. */
    private int mandatoRiga;
    private int mandatoColonna;

    /** Chi ha vinto la partita e se è finita: cambiano solo dopo una mossa, quindi li calcoliamo in gioca()
     *  e non a ogni domanda (isValida viene chiamata fino a 81 volte per mossa). */
    private Segno vincitorePartita;
    private boolean finita;

    /** Una partita nuova: tutte le caselle vuote, tocca a X, si gioca dove si vuole. */
    public UltimateTris() {
        grande = new Griglia<>(3, 3);
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                grande.metti(r, c, new Griglia<>(3, 3));
            }
        }
        turno = Segno.X;
        mandatoRiga = -1;
        mandatoColonna = -1;
        vincitorePartita = null;
        finita = false;
    }

    /** Chi deve giocare adesso: X o O. */
    public Segno getTurno() {
        return turno;
    }

    /** Il segno nella casella, o null se è vuota. Se uno dei numeri non è fra 0 e 2 lancia IllegalArgumentException. */
    public Segno get(int rigaGrande, int colonnaGrande, int riga, int colonna) {
        if (!sonoDentro(rigaGrande, colonnaGrande, riga, colonna)) {
            throw new IllegalArgumentException("casella fuori dal tris");
        }
        return grande.get(rigaGrande, colonnaGrande).get(riga, colonna);
    }

    /** Chi ha vinto il tris piccolo (rigaGrande, colonnaGrande), o null se non l'ha vinto nessuno. Se fuori, IllegalArgumentException. */
    public Segno getVincitore(int rigaGrande, int colonnaGrande) {
        if (!dentro(rigaGrande) || !dentro(colonnaGrande)) {
            throw new IllegalArgumentException("tris piccolo fuori dal tris grande");
        }
        return grande.get(rigaGrande, colonnaGrande).tris();
    }

    /** Chi ha vinto la partita, o null se non l'ha vinta nessuno (ancora, o perché è finita pari). */
    public Segno getVincitore() {
        return vincitorePartita;
    }

    /** Calcola chi ha vinto la partita guardando i tris piccoli. */
    private Segno calcolaVincitore() {
        // le otto linee del tris grande: tre righe, tre colonne, due diagonali
        for (int i = 0; i < 3; i++) {
            Segno s = linea(i, 0, i, 1, i, 2);          // riga i
            if (s != null) return s;
            s = linea(0, i, 1, i, 2, i);                // colonna i
            if (s != null) return s;
        }
        Segno s = linea(0, 0, 1, 1, 2, 2);              // diagonale principale
        if (s != null) return s;
        return linea(0, 2, 1, 1, 2, 0);                 // altra diagonale
    }

    /** Vero se la partita è finita: qualcuno l'ha vinta, o non resta nessuna mossa possibile. */
    public boolean isFinita() {
        return finita;
    }

    /** Vero se nessun tris piccolo è più aperto: non resta nessuna mossa possibile. */
    private boolean nessunoAperto() {
        // se esiste un tris piccolo aperto c'è almeno una mossa (o nel tris mandato, o in un altro)
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                if (aperto(r, c)) return false;
            }
        }
        return true;
    }

    /**
     * Vero se chi ha il turno può giocare in quella casella, secondo le regole: i numeri fra 0 e 2,
     * la partita non finita, la casella vuota, il tris piccolo non vinto, e quello dove si è mandati
     * (o uno qualunque non vinto e non pieno, se quello dove si è mandati è vinto o pieno).
     */
    public boolean isValida(int rigaGrande, int colonnaGrande, int riga, int colonna) {
        // prima i numeri: get della griglia con numeri fuori lancia
        if (!sonoDentro(rigaGrande, colonnaGrande, riga, colonna)) return false;
        if (isFinita()) return false;
        if (!aperto(rigaGrande, colonnaGrande)) return false;                       // vinto o pieno
        if (grande.get(rigaGrande, colonnaGrande).get(riga, colonna) != null) return false; // casella piena
        if (mandatoRiga >= 0 && aperto(mandatoRiga, mandatoColonna)) {              // regola 2
            return rigaGrande == mandatoRiga && colonnaGrande == mandatoColonna;
        }
        return true;                                                                // prima mossa o regola 4
    }

    /**
     * Mette il segno di chi ha il turno nella casella, e passa il turno all'altro.
     * Se la mossa non è valida (isValida è falso) lancia IllegalArgumentException, e la partita non cambia.
     */
    public void gioca(int rigaGrande, int colonnaGrande, int riga, int colonna) {
        if (!isValida(rigaGrande, colonnaGrande, riga, colonna)) {
            throw new IllegalArgumentException("mossa non valida");
        }
        grande.get(rigaGrande, colonnaGrande).metti(riga, colonna, turno);
        mandatoRiga = riga;
        mandatoColonna = colonna;
        turno = (turno == Segno.X) ? Segno.O : Segno.X;
        vincitorePartita = calcolaVincitore();
        finita = vincitorePartita != null || nessunoAperto();
    }

    // ---- metodi di aiuto ----

    private static boolean dentro(int n) {
        return n >= 0 && n <= 2;
    }

    private static boolean sonoDentro(int rigaGrande, int colonnaGrande, int riga, int colonna) {
        return dentro(rigaGrande) && dentro(colonnaGrande) && dentro(riga) && dentro(colonna);
    }

    /** Vero se in quel tris piccolo (numeri già controllati) si può ancora giocare: non vinto e non pieno. */
    private boolean aperto(int rigaGrande, int colonnaGrande) {
        Griglia<Segno> piccola = grande.get(rigaGrande, colonnaGrande);
        if (piccola.tris() != null) return false;
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                if (piccola.get(r, c) == null) return true;   // c'è una casella vuota
            }
        }
        return false;                                         // pieno senza tris
    }

    /** Il vincitore comune ai tre tris piccoli indicati, o null se non li ha vinti tutti lo stesso giocatore. */
    private Segno linea(int r1, int c1, int r2, int c2, int r3, int c3) {
        Segno a = getVincitore(r1, c1);
        if (a != null && a == getVincitore(r2, c2) && a == getVincitore(r3, c3)) return a;
        return null;
    }
}