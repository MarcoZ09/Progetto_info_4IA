import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.ArrayList;

public class OthelloGame extends FinestraOthello {
    // Conserva l'avvio diretto di una partita al livello predefinito.
    public OthelloGame(boolean controIA) {
        this(controIA, "medium");
    }

    // Apre la partita richiesta anche quando viene creata senza il menu.
    public OthelloGame(boolean controIA, String difficolta) {
        apriPartita(controIA, difficolta);
    }
}

class PannelloPartita extends JPanel {
    private final FinestraOthello finestra;

    private static final int DIMENSIONE = 8;
    private static final int VUOTO = 0;
    private static final int NERO = 1;   // il giocatore umano
    private static final int BIANCO = 2; // l'IA

    // Direzioni delle 8 caselle vicine (per cercare pezzi da catturare)
    private static final int[] DX = {-1, -1, -1, 0, 0, 1, 1, 1};
    private static final int[] DY = {-1, 0, 1, -1, 1, -1, 0, 1};

    private int[][] tavola = new int[DIMENSIONE][DIMENSIONE];
    private final Casella[][] celle = new Casella[DIMENSIONE][DIMENSIONE];
    private final AnimazioneMossa animazione = new AnimazioneMossa(celle);
    private Timer pausaIA;
    private int turno = NERO; // il nero inizia sempre, come nelle regole ufficiali
    private JLabel statoLabel;
    private boolean controIA; // true = contro IA, false = due giocatori

    private boolean finita;
    private String nomeModalita;
    private JLabel messaggio = Stile.etichetta("Puoi giocare su ogni casella con un puntino.", 15, Stile.ORO);
    private DiffAI ia; // l'IA (facile / medio / difficile)

    // Costruisce la partita dentro la finestra già aperta.
    PannelloPartita(FinestraOthello finestra, boolean controIA, String difficolta) {
        super(new BorderLayout());
        this.finestra = finestra;
        this.controIA = controIA;
        this.ia = new DiffAI(difficolta);
        nomeModalita = "Multigiocatore";
        if (controIA) {
            String livello = "Medio";
            if ("easy".equals(difficolta)) livello = "Facile";
            if ("hard".equals(difficolta)) livello = "Difficile";
            nomeModalita = "Contro IA · " + livello;
        }

        inizializzaTavola();

        JPanel principale = new Sfondo(new BorderLayout());

        // Etichetta in alto con turno e punteggio
        statoLabel = new JLabel("", SwingConstants.CENTER);
        statoLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        statoLabel.setForeground(Stile.TESTO);
        statoLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        principale.add(statoLabel, BorderLayout.NORTH);

        // Griglia di gioco 8x8
        JPanel griglia = new JPanel(new GridLayout(DIMENSIONE, DIMENSIONE, 2, 2));
        griglia.setBackground(new Color(22, 56, 40));
        griglia.setBorder(BorderFactory.createLineBorder(Stile.ORO, 3));
        // Dimensioni uguali per larghezza e altezza: le caselle restano quadrate.
        griglia.setPreferredSize(new Dimension(520, 520));

        for (int r = 0; r < DIMENSIONE; r++) {
            for (int c = 0; c < DIMENSIONE; c++) {
                Casella cella = new Casella(r, c);
                cella.mostra(tavola[r][c]);
                final int riga = r, colonna = c;
                cella.addActionListener(e -> gestisciMossaUmano(riga, colonna));

                celle[r][c] = cella;
                griglia.add(cella);
            }
        }
        JPanel cornice = new JPanel(new BorderLayout(8, 8));
        cornice.setOpaque(false);
        cornice.add(griglia, BorderLayout.CENTER);
        JPanel lettere = new JPanel(new GridLayout(1, 8));
        lettere.setOpaque(false);
        String[] nomiColonne = {"A", "B", "C", "D", "E", "F", "G", "H"};
        for (int c = 0; c < DIMENSIONE; c++) {
            lettere.add(Stile.etichetta(nomiColonne[c], 14, Stile.ORO));
        }
        JPanel numeri = new JPanel(new GridLayout(8, 1));
        numeri.setOpaque(false);
        for (int r = 0; r < DIMENSIONE; r++) {
            numeri.add(Stile.etichetta("" + (r + 1), 14, Stile.ORO));
        }
        lettere.setBorder(BorderFactory.createEmptyBorder(0, numeri.getPreferredSize().width + 8, 0, 0));
        cornice.add(lettere, BorderLayout.NORTH);
        cornice.add(numeri, BorderLayout.WEST);
        JPanel centro = new JPanel(new GridBagLayout());
        centro.setOpaque(false);
        centro.add(cornice);
        principale.add(centro, BorderLayout.CENTER);

        // Pulsante per tornare al menu
        JButton menuButton = new MinecraftButton("Torna al menu");
        menuButton.setPreferredSize(new Dimension(260, 54));
        menuButton.addActionListener(e -> {
            finestra.apriMenu();
        });

        JPanel sud = new JPanel();
        sud.setOpaque(false);
        sud.setBorder(BorderFactory.createEmptyBorder(8, 0, 14, 0));
        sud.add(menuButton);
        JPanel fondo = new JPanel(new BorderLayout());
        fondo.setOpaque(false);
        fondo.add(messaggio, BorderLayout.NORTH);
        fondo.add(sud, BorderLayout.SOUTH);
        principale.add(fondo, BorderLayout.SOUTH);

        add(principale);
        aggiornaSchermo();
    }

    // Posiziona i 4 pezzi iniziali al centro, come nelle regole ufficiali
    private void inizializzaTavola() {
        for (int r = 0; r < DIMENSIONE; r++) {
            for (int c = 0; c < DIMENSIONE; c++) {
                tavola[r][c] = VUOTO;
            }
        }
        tavola[3][3] = BIANCO;
        tavola[3][4] = NERO;
        tavola[4][3] = NERO;
        tavola[4][4] = BIANCO;
    }

    // Chiamato quando il giocatore umano clicca su una cella
    private void gestisciMossaUmano(int riga, int colonna) {
        if (finita || animazione.inCorso()) return;
        if (controIA && turno != NERO) return; // contro IA: il giocatore e' solo il Nero
        if (!mossaValida(riga, colonna, turno)) {
            messaggio.setText("Scegli una casella vuota che chiuda almeno una pedina avversaria.");
            return;
        }

        giocaMossa(riga, colonna);
    }

    private void giocaMossa(int riga, int colonna) {
        String colore = turno == NERO ? "Nero" : "Bianco";
        messaggio.setText(colore + " gioca in " + (char) ('A' + colonna) + (riga + 1) + ".");
        eseguiMossa(riga, colonna, turno);
        aggiornaMosseVisibili(false);
        animazione.avvia(tavola, riga, colonna, () -> {
            turno = (turno == NERO) ? BIANCO : NERO;
            procediTurno();
        });
    }

    // Controlla chi deve giocare, gestisce i turni saltati e la fine partita
    private void procediTurno() {
        if (verificaFinePartita()) {
            mostraRisultato();
            return;
        }

        if (!esisteMossaValida(turno)) {
            String colore = turno == NERO ? "Il Nero" : "Il Bianco";
            messaggio.setText(colore + " passa perché non ha mosse disponibili.");
            turno = (turno == NERO) ? BIANCO : NERO;
        }

        aggiornaSchermo();

        if (controIA && turno == BIANCO) {
            // piccola pausa per dare l'impressione che l'IA stia "pensando"
            pausaIA = new Timer(500, e -> mossaIA());
            pausaIA.setRepeats(false);
            pausaIA.start();
        }
    }

    // L'IA sceglie la mossa usando la classe DiffAI (in base alla difficolta')
    private void mossaIA() {
        // Elenco delle mosse legali del Bianco
        List<Move> mosseValide = new ArrayList<>();
        for (int r = 0; r < DIMENSIONE; r++) {
            for (int c = 0; c < DIMENSIONE; c++) {
                if (mossaValida(r, c, BIANCO)) {
                    mosseValide.add(new Move(r, c));
                }
            }
        }

        // Regole di gioco che DiffAI usa per simulare le mosse
        GameLogic logica = (board, riga, colonna, colore) ->
                pezziDaGirare(riga, colonna, colore == 'O' ? BIANCO : NERO);

        Move mossa = ia.getBestMove(tavolaComeChar(), 'O', mosseValide, logica);
        if (mossa != null) {
            giocaMossa(mossa.getRow(), mossa.getCol());
        } else {
            turno = NERO;
            procediTurno();
        }
    }

    // Converte la scacchiera in char[][] per DiffAI: 'X' = Nero, 'O' = Bianco, '.' = vuoto
    private char[][] tavolaComeChar() {
        char[][] copia = new char[DIMENSIONE][DIMENSIONE];
        for (int r = 0; r < DIMENSIONE; r++) {
            for (int c = 0; c < DIMENSIONE; c++) {
                if (tavola[r][c] == NERO) copia[r][c] = 'X';
                else if (tavola[r][c] == BIANCO) copia[r][c] = 'O';
                else copia[r][c] = '.';
            }
        }
        return copia;
    }

    // Verifica se piazzare un pezzo in (riga, colonna) e' una mossa legale
    private boolean mossaValida(int riga, int colonna, int giocatore) {
        if (riga < 0 || riga >= DIMENSIONE || colonna < 0 || colonna >= DIMENSIONE) return false;
        if (tavola[riga][colonna] != VUOTO) return false;

        int avversario = (giocatore == NERO) ? BIANCO : NERO;

        for (int d = 0; d < 8; d++) {
            int r = riga + DX[d];
            int c = colonna + DY[d];
            boolean trovatoAvversario = false;

            while (r >= 0 && r < DIMENSIONE && c >= 0 && c < DIMENSIONE && tavola[r][c] == avversario) {
                trovatoAvversario = true;
                r += DX[d];
                c += DY[d];
            }

            if (trovatoAvversario && r >= 0 && r < DIMENSIONE && c >= 0 && c < DIMENSIONE
                    && tavola[r][c] == giocatore) {
                return true;
            }
        }
        return false;
    }

    // Restituisce la lista dei pezzi avversari che verrebbero catturati con questa mossa
    private List<int[]> pezziDaGirare(int riga, int colonna, int giocatore) {
        int avversario = (giocatore == NERO) ? BIANCO : NERO;
        List<int[]> totale = new ArrayList<>();

        for (int d = 0; d < 8; d++) {
            int r = riga + DX[d];
            int c = colonna + DY[d];
            List<int[]> linea = new ArrayList<>();

            while (r >= 0 && r < DIMENSIONE && c >= 0 && c < DIMENSIONE && tavola[r][c] == avversario) {
                linea.add(new int[]{r, c});
                r += DX[d];
                c += DY[d];
            }

            if (!linea.isEmpty() && r >= 0 && r < DIMENSIONE && c >= 0 && c < DIMENSIONE
                    && tavola[r][c] == giocatore) {
                totale.addAll(linea);
            }
        }
        return totale;
    }

    // Piazza il pezzo e gira tutti i pezzi avversari catturati
    private void eseguiMossa(int riga, int colonna, int giocatore) {
        tavola[riga][colonna] = giocatore;
        int avversario = (giocatore == NERO) ? BIANCO : NERO;

        for (int d = 0; d < 8; d++) {
            int r = riga + DX[d];
            int c = colonna + DY[d];
            List<int[]> daGirare = new ArrayList<>();

            while (r >= 0 && r < DIMENSIONE && c >= 0 && c < DIMENSIONE && tavola[r][c] == avversario) {
                daGirare.add(new int[]{r, c});
                r += DX[d];
                c += DY[d];
            }

            if (!daGirare.isEmpty() && r >= 0 && r < DIMENSIONE && c >= 0 && c < DIMENSIONE
                    && tavola[r][c] == giocatore) {
                for (int[] cella : daGirare) {
                    tavola[cella[0]][cella[1]] = giocatore;
                }
            }
        }
    }

    private boolean esisteMossaValida(int giocatore) {
        for (int r = 0; r < DIMENSIONE; r++) {
            for (int c = 0; c < DIMENSIONE; c++) {
                if (mossaValida(r, c, giocatore)) return true;
            }
        }
        return false;
    }

    private boolean verificaFinePartita() {
        return !esisteMossaValida(NERO) && !esisteMossaValida(BIANCO);
    }

    // Ferma animazione e risposta dell'IA se si lascia la partita.
    @Override
    public void removeNotify() {
        animazione.ferma();
        if (pausaIA != null) pausaIA.stop();
        super.removeNotify();
    }

    private void aggiornaSchermo() {
        aggiornaMosseVisibili(!controIA || turno == NERO);
        int pezziNeri = contaPezzi(NERO);
        int pezziBianchi = contaPezzi(BIANCO);
        String turnoTesto;
        if (controIA) {
            turnoTesto = (turno == NERO) ? "Il tuo turno (Nero)" : "Turno dell'IA (Bianco)";
        } else {
            turnoTesto = (turno == NERO) ? "Turno del Nero" : "Turno del Bianco";
        }
        statoLabel.setText(turnoTesto + "   |   Nero: " + pezziNeri + "   Bianco: " + pezziBianchi);
    }

    // Dopo un cambio di turno ricalcola i puntini con la stessa regola che convalida i clic.
    private void aggiornaMosseVisibili(boolean mostra) {
        for (int riga = 0; riga < DIMENSIONE; riga++) {
            for (int colonna = 0; colonna < DIMENSIONE; colonna++) {
                celle[riga][colonna].segnaGiocabile(mostra && mossaValida(riga, colonna, turno));
            }
        }
    }

    private int contaPezzi(int giocatore) {
        int conteggio = 0;
        for (int r = 0; r < DIMENSIONE; r++) {
            for (int c = 0; c < DIMENSIONE; c++) {
                if (tavola[r][c] == giocatore) conteggio++;
            }
        }
        return conteggio;
    }

    private void mostraRisultato() {
        finita = true;
        String messaggio = Archivio.risultato(contaPezzi(NERO), contaPezzi(BIANCO), controIA);
        Archivio.registra(this, nomeModalita, messaggio);
        this.messaggio.setText("Partita terminata.");
        statoLabel.setText(messaggio);
        Stile.mostraEsito(finestra, messaggio);
    }
}
