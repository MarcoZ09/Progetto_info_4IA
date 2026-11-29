import javax.swing.*;
import java.awt.*;
import java.awt.geom.Area;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

public class Allenamento extends FinestraOthello {
    // Conserva l'avvio diretto dell'allenamento, anche senza passare dal menu.
    public Allenamento() {
        setMinimumSize(new Dimension(760, 590));
        setSize(1024, 780);
        setLocationRelativeTo(null);
        apriAllenamento(this::dispose);
    }

    // Avvia solo la lezione in una finestra autonoma.
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Allenamento().setVisible(true));
    }
}

class PannelloAllenamento extends JPanel {

    // 0 = vuoto, 1 = giocatore nero, 2 = bot bianco.
    private int[][] tavola = new int[8][8];
    private final Casella[][] celle = new Casella[8][8];
    private final AnimazioneMossa animazione = new AnimazioneMossa(celle);

    private JTextArea fumetto = new JTextArea();
    private JLabel titoloFumetto = new JLabel();
    private JLabel casellaFumetto = new JLabel("", SwingConstants.CENTER);
    private JButton leggiSubito = new JButton("Leggi subito");
    private final JButton pulsanteAiuto = creaPulsanteFondo("Help");
    private final JLabel messaggioTurno = new JLabel();
    private static final Color VERDE = new Color(44, 100, 65);
    private static final Color AMBRA = new Color(134, 75, 19);
    private static final Color BLU = new Color(49, 83, 111);
    private JLabel stato = new JLabel();
    private JLabel puntiNero = new JLabel("", SwingConstants.CENTER);
    private JLabel puntiBianco = new JLabel("", SwingConstants.CENTER);

    private ImageIcon felice = caricaGif("Happy");
    private ImageIcon arrabbiata = caricaGif("Angry");
    private ImageIcon neutra = caricaGif("Neutral");
    private JLabel mascotte = new JLabel(neutra, SwingConstants.CENTER);

    // Carica una delle espressioni di Othellity dalle immagini del progetto.
    private ImageIcon caricaGif(String nome) {
        ImageIcon gif = new ImageIcon(Allenamento.class.getResource("/Immagini/Othellity-" + nome + ".gif"));
        int lato = gif.getIconWidth() * 5 / 2;
        return new ImageIcon(gif.getImage().getScaledInstance(lato, lato, Image.SCALE_REPLICATE));
    }

    private JPanel spazioNuvola = new JPanel(new BorderLayout());
    private Timer scrittura = new Timer(20, e -> avanzaFumetto());
    private String frase;
    private int lettereVisibili;
    private int scatto;
    private boolean animaFumetto;
    private Timer timer;

    private boolean attesa = false;
    private boolean finita = false;

    // Senza una richiesta di aiuto nessuna casella ha il bordo dorato.
    private Move mossaEvidenziata;

    private Color oro = new Color(219, 188, 116);
    private Color sfondo = new Color(19, 38, 34);

    // Prepara la lezione e dispone le quattro pedine iniziali.
    PannelloAllenamento(Runnable chiudiLezione) {
        super(new BorderLayout());
        Archivio.caricaImpostazioni(this);
        animaFumetto = Archivio.animaFumetto;

        JPanel principale = new Sfondo(new BorderLayout(0, 12));
        principale.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));

        JPanel fascia = new JPanel(new BorderLayout(16, 0));
        fascia.setOpaque(false);
        fascia.add(pannelloPunteggio(), BorderLayout.WEST);
        fascia.add(pannelloMaestro(), BorderLayout.CENTER);
        principale.add(fascia, BorderLayout.NORTH);
        principale.add(pannelloTavola(), BorderLayout.CENTER);

        JButton chiudi = creaPulsanteFondo("Chiudi allenamento");
        chiudi.addActionListener(e -> chiudiLezione.run());
        JPanel fondo = new JPanel(new BorderLayout(10, 0));
        fondo.setOpaque(false);
        pulsanteAiuto.addActionListener(e -> mostraSuggerimento());
        fondo.add(pulsanteAiuto, BorderLayout.WEST);
        messaggioTurno.setForeground(oro);
        messaggioTurno.setHorizontalAlignment(SwingConstants.CENTER);
        fondo.add(messaggioTurno, BorderLayout.CENTER);
        fondo.add(chiudi, BorderLayout.EAST);
        principale.add(fondo, BorderLayout.SOUTH);
        add(principale);

        // Posizione iniziale.
        tavola[3][3] = 2;
        tavola[4][4] = 2;
        tavola[3][4] = 1;
        tavola[4][3] = 1;
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) celle[r][c].mostra(tavola[r][c]);
        }

        parla("Tocca a te", "", BLU,
                "Cominci tu con il Nero. I puntini mostrano dove puoi giocare. Vuoi un indizio? Premi Help.");
        aggiorna();

    }

    // Usa i pulsanti del menu in formato compatto per lasciare spazio al messaggio del turno.
    private static JButton creaPulsanteFondo(String testo) {
        JButton pulsante = new MinecraftButton(testo);
        pulsante.setFont(pulsante.getFont().deriveFont(15f));
        pulsante.setMargin(new Insets(4, 12, 4, 12));
        int larghezzaTesto = pulsante.getFontMetrics(pulsante.getFont()).stringWidth(testo);
        pulsante.setPreferredSize(new Dimension(Math.max(76, larghezzaTesto + 36), 38));
        return pulsante;
    }

    // Mostra il turno e il numero di pedine dei due colori.
    private JPanel pannelloPunteggio() {
        JPanel info = new JPanel(new GridLayout(3, 1, 0, 6));
        info.setOpaque(false);
        info.setBorder(BorderFactory.createEmptyBorder(22, 2, 22, 6));
        JLabel titolo = new JLabel("Allenamento");
        titolo.setFont(new Font("SansSerif", Font.BOLD, 25));
        titolo.setForeground(Stile.TESTO);
        stato.setFont(new Font("SansSerif", Font.BOLD, 16));
        stato.setForeground(oro);
        info.add(titolo);
        info.add(stato);

        JPanel punti = new JPanel(new GridLayout(1, 2, 5, 0));
        punti.setOpaque(false);
        puntiNero.setOpaque(true);
        puntiNero.setBackground(new Color(30, 40, 37));
        puntiNero.setForeground(Stile.TESTO);
        puntiBianco.setOpaque(true);
        puntiBianco.setBackground(Stile.TESTO);
        puntiBianco.setForeground(sfondo);
        punti.add(puntiNero);
        punti.add(puntiBianco);
        info.add(punti);
        info.setPreferredSize(new Dimension(202, 196));
        return info;
    }

    // Affianca la mascotte al fumetto in cui appaiono consigli e giudizi.
    private JPanel pannelloMaestro() {
        JPanel maestro = new JPanel(new BorderLayout(4, 0));
        maestro.setOpaque(false);
        maestro.setPreferredSize(new Dimension(530, 196));

        JPanel ritratto = new JPanel(new BorderLayout()) {
            // Disegna la cornice dietro la mascotte.
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D penna = (Graphics2D) g.create();
                penna.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                int y = (getHeight() - 102) / 2;
                penna.setColor(new Color(58, 85, 67));
                penna.fillRoundRect(0, y, 102, 102, 24, 24);
                penna.setColor(new Color(90, 117, 88));
                penna.drawRoundRect(0, y, 101, 101, 24, 24);
                penna.dispose();
            }
        };
        ritratto.setOpaque(false);
        ritratto.setPreferredSize(new Dimension(102, 102));
        // Centra la parte visibile del personaggio nel fotogramma trasparente.
        mascotte.setBorder(BorderFactory.createEmptyBorder(46, 0, 0, 0));
        ritratto.add(mascotte);
        maestro.add(ritratto, BorderLayout.WEST);

        JPanel nuvola = new JPanel(new BorderLayout(0, 8)) {
            // Disegna il fumetto con una punta rivolta verso la mascotte.
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D penna = (Graphics2D) g.create();
                penna.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                int centro = getHeight() / 2;
                Area forma = new Area(new RoundRectangle2D.Double(
                        12, 2, getWidth() - 13, getHeight() - 7, 24, 24));
                Path2D punta = new Path2D.Double();
                punta.moveTo(14, centro - 10);
                punta.lineTo(0, centro);
                punta.lineTo(14, centro + 10);
                punta.closePath();
                forma.add(new Area(punta));
                penna.translate(0, 3);
                penna.setColor(new Color(0, 0, 0, 60));
                penna.fill(forma);
                penna.translate(0, -3);
                penna.setColor(new Color(250, 248, 240));
                penna.fill(forma);
                penna.setColor(titoloFumetto.getForeground());
                penna.setStroke(new BasicStroke(1.5f));
                penna.draw(forma);
                penna.dispose();
            }
        };
        nuvola.setOpaque(false);
        nuvola.setBorder(BorderFactory.createEmptyBorder(16, 30, 17, 17));
        JPanel testata = new JPanel(new BorderLayout(0, 5));
        testata.setOpaque(false);
        JPanel firma = new JPanel(new BorderLayout());
        firma.setOpaque(false);
        JLabel nome = new JLabel("Othellity");
        nome.setFont(new Font("SansSerif", Font.BOLD, 14));
        nome.setForeground(new Color(77, 85, 72));
        firma.add(nome, BorderLayout.WEST);
        leggiSubito.setMargin(new Insets(1, 8, 1, 8));
        firma.setPreferredSize(new Dimension(1, leggiSubito.getPreferredSize().height));
        leggiSubito.addActionListener(e -> completaFumetto());
        firma.add(leggiSubito, BorderLayout.EAST);
        testata.add(firma, BorderLayout.NORTH);

        JPanel giudizio = new JPanel(new BorderLayout(8, 0));
        giudizio.setOpaque(false);
        casellaFumetto.setOpaque(true);
        casellaFumetto.setForeground(Color.WHITE);
        casellaFumetto.setFont(new Font("SansSerif", Font.BOLD, 16));
        casellaFumetto.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));
        giudizio.add(casellaFumetto, BorderLayout.WEST);
        titoloFumetto.setFont(new Font("SansSerif", Font.BOLD, Archivio.testoGrande ? 22 : 19));
        giudizio.add(titoloFumetto, BorderLayout.CENTER);
        testata.add(giudizio, BorderLayout.CENTER);
        nuvola.add(testata, BorderLayout.NORTH);
        fumetto.setEditable(false);
        fumetto.setLineWrap(true);
        fumetto.setWrapStyleWord(true);
        fumetto.setFont(new Font("SansSerif", Font.PLAIN, Archivio.testoGrande ? 21 : 17));
        fumetto.setForeground(new Color(42, 47, 40));
        fumetto.setOpaque(false);
        JScrollPane testo = new JScrollPane(fumetto);
        testo.setBorder(null);
        testo.setOpaque(false);
        testo.getViewport().setOpaque(false);
        testo.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        nuvola.add(testo, BorderLayout.CENTER);
        spazioNuvola.setOpaque(false);
        spazioNuvola.add(nuvola, BorderLayout.CENTER);
        maestro.add(spazioNuvola, BorderLayout.CENTER);
        return maestro;
    }

    // Prepara le caselle cliccabili, le lettere e i numeri della scacchiera.
    private JPanel pannelloTavola() {
        JPanel griglia = new JPanel(new GridLayout(8, 8, 2, 2));
        griglia.setBackground(new Color(31, 60, 49));
        griglia.setBorder(BorderFactory.createLineBorder(new Color(80, 108, 85), 2));
        JPanel lettere = new JPanel(new GridLayout(1, 8));
        lettere.setOpaque(false);
        lettere.setBorder(BorderFactory.createEmptyBorder(0, 24, 4, 0));
        JPanel numeri = new JPanel(new GridLayout(8, 1));
        numeri.setOpaque(false);
        numeri.setPreferredSize(new Dimension(24, 1));
        for (int c = 0; c < 8; c++) {
            lettere.add(etichetta("" + (char) ('A' + c)));
        }
        for (int r = 0; r < 8; r++) {
            numeri.add(etichetta("" + (r + 1)));
            for (int c = 0; c < 8; c++) {
                celle[r][c] = new Casella(r, c);
                final int riga = r;
                final int colonna = c;
                celle[r][c].addActionListener(e -> gioca(riga, colonna));
                griglia.add(celle[r][c]);
            }
        }
        JPanel tavolaConCoordinate = new JPanel(new BorderLayout());
        tavolaConCoordinate.setOpaque(false);
        lettere.setPreferredSize(new Dimension(1, 24));
        tavolaConCoordinate.add(lettere, BorderLayout.NORTH);
        tavolaConCoordinate.add(numeri, BorderLayout.WEST);
        tavolaConCoordinate.add(griglia, BorderLayout.CENTER);

        // Usa il lato piu' corto: la scacchiera rimane quadrata anche a schermo intero.
        JPanel spazio = new JPanel(null) {
            // Centra la scacchiera nello spazio disponibile.
            @Override
            public void doLayout() {
                int lato = Math.min(getWidth(), getHeight());
                tavolaConCoordinate.setBounds((getWidth() - lato) / 2,
                        (getHeight() - lato) / 2, lato, lato);
            }
        };
        spazio.setOpaque(false);
        spazio.add(tavolaConCoordinate);
        return spazio;
    }

    // Crea una scritta dorata per le coordinate della tavola.
    private JLabel etichetta(String testo) {
        JLabel label = new JLabel(testo, SwingConstants.CENTER);
        label.setForeground(oro);
        return label;
    }

    // Controlla che riga e colonna siano dentro la tavola.
    private boolean dentro(int r, int c) {
        return r >= 0 && r < 8 && c >= 0 && c < 8;
    }

    // Conta le pedine avversarie chiuse tra la mossa e una pedina dello stesso colore.
    private int cattureInLinea(int r, int c, int colore, int dr, int dc) {
        r += dr;
        c += dc;
        int numero = 0;
        while (dentro(r, c) && tavola[r][c] == 3 - colore) {
            numero++;
            r += dr;
            c += dc;
        }
        if (dentro(r, c) && tavola[r][c] == colore) return numero;
        return 0;
    }

    /*
     * Se applica è false, conta soltanto le catture.
     * Se applica è true, gira anche le pedine.
     * La nuova pedina viene posizionata dopo questo metodo.
     */
    private int catture(
            int riga, int colonna, int colore, boolean applica
    ) {
        if (tavola[riga][colonna] != 0) {
            return 0;
        }

        int totale = 0;

        // Controlla tutte le otto direzioni.
        for (int dr = -1; dr <= 1; dr++) {
            for (int dc = -1; dc <= 1; dc++) {
                if (dr == 0 && dc == 0) {
                    continue;
                }

                int numero = cattureInLinea(riga, colonna, colore, dr, dc);
                totale += numero;
                if (applica) {
                    for (int i = 1; i <= numero; i++) {
                        tavola[riga + dr * i][colonna + dc * i] = colore;
                    }
                }
            }
        }

        return totale;
    }

    // Riconosce le quattro caselle agli angoli.
    private boolean angolo(int r, int c) {
        return (r == 0 || r == 7) && (c == 0 || c == 7);
    }

    // Controlla se la casella è vicina a un angolo vuoto.
    private boolean rischio(int r, int c) {
        for (int a = 0; a <= 7; a += 7) {
            for (int b = 0; b <= 7; b += 7) {
                if (!angolo(r, c)
                        && tavola[a][b] == 0
                        && Math.abs(r - a) <= 1
                        && Math.abs(c - b) <= 1) {
                    return true;
                }
            }
        }

        return false;
    }

    // Lo stesso criterio guida il bot bianco e i consigli per il Nero.
    private int calcolaPunteggioMossa(int riga, int colonna, int pedineGirate) {
        int valore = pedineGirate;

        if (angolo(riga, colonna)) {
            valore += 100;
        } else if (rischio(riga, colonna)) {
            valore -= 50;
        } else if (sulBordo(riga, colonna)) {
            valore += 10;
        }

        return valore;
    }

    // Riconosce la prima e l'ultima riga o colonna.
    private boolean sulBordo(int riga, int colonna) {
        return riga == 0 || riga == 7 || colonna == 0 || colonna == 7;
    }

    // Converte gli indici della matrice in una coordinata, per esempio D3.
    private String nome(int r, int c) {
        return "" + (char) ('A' + c) + (r + 1);
    }

    // Indica per nome l'angolo quando si parla di una casella rischiosa.
    private String nomeAngoloVicino(int riga, int colonna) {
        int rigaAngolo = riga < 4 ? 0 : 7;
        int colonnaAngolo = colonna < 4 ? 0 : 7;
        return nome(rigaAngolo, colonnaAngolo);
    }

    // Ogni situazione ricorda la prossima frase da usare, anche se fra due mosse ne capitano altre.
    private final java.util.Map<String, Integer> prossimaFrase = new java.util.HashMap<>();

    // Esaurisce le varianti di un argomento prima di riprendere dalla prima.
    private String alterna(String argomento, String... frasi) {
        int indice = prossimaFrase.getOrDefault(argomento, 0);
        prossimaFrase.put(argomento, (indice + 1) % frasi.length);
        return frasi[indice];
    }

    // Legge le linee di cattura prima che cambino colore e sceglie un dettaglio da raccontare.
    private String raccontaPresa(int riga, int colonna, int girate, boolean giaGiocata) {
        String partenza = nome(riga, colonna);
        int direzioni = 0;
        String primoAppoggio = "";
        String appoggio = "";
        String primaBianca = "";
        String linea = "";
        for (int dr = -1; dr <= 1; dr++) {
            for (int dc = -1; dc <= 1; dc++) {
                if (dr == 0 && dc == 0) continue;
                int prese = cattureInLinea(riga, colonna, 1, dr, dc);
                if (prese > 0) {
                    direzioni++;
                    primaBianca = nome(riga + dr, colonna + dc);
                    appoggio = nome(riga + (prese + 1) * dr, colonna + (prese + 1) * dc);
                    if (direzioni == 1) primoAppoggio = appoggio;
                    if (dr == 0) linea = "riga";
                    else if (dc == 0) linea = "colonna";
                    else linea = "diagonale";
                }
            }
        }
        if (direzioni > 1) {
            if (giaGiocata) {
                return alterna("più prese",
                        "Hai chiuso " + direzioni + " file con una sola mossa. Due arrivano fino a " + primoAppoggio + " e " + appoggio + ".",
                        "Con una pedina sola ne hai girate " + girate + ". Il trucco era chiudere più file insieme.",
                        "Segui le nere da " + primoAppoggio + " a " + partenza + ", poi da " + partenza + " a " + appoggio + ". La tua mossa ha chiuso entrambe le file.");
            }
            return alterna("indizio multiplo",
                    "Hai già due appoggi in " + primoAppoggio + " e " + appoggio + ". Con " + partenza + " li sfrutti entrambi.",
                    "Conta le file che puoi chiudere da " + partenza + ". Sono " + direzioni + ", per un totale di " + numeroPedine(girate) + ".",
                    "Parti da " + primoAppoggio + " e cerca una presa in " + partenza + ". Poi guarda da lì verso " + appoggio + ": c’è una seconda presa.");
        }
        if (girate == 1 && giaGiocata) {
            return alterna("presa singola",
                    "La tua nera in " + appoggio + " ha chiuso la presa. Ecco perché " + primaBianca + " ha cambiato colore.",
                    "La bianca in " + primaBianca + " è rimasta in mezzo. Adesso la " + linea + " è nera da " + partenza + " a " + appoggio + ".",
                    "Hai visto la presa sulla " + linea + ". Il pezzo che hai appena girato è quello in " + primaBianca + ".",
                    "Parti da " + appoggio + " e ripercorri la presa al contrario. Arrivi proprio alla tua nuova pedina in " + partenza + ".");
        }
        if (giaGiocata) {
            return alterna("presa lunga",
                    "Tutta la fila fino a " + appoggio + " è diventata nera. Hai girato " + numeroPedine(girate) + " in una sola direzione.",
                    "Hai sfruttato la " + linea + " fino in fondo. Tra " + partenza + " e " + appoggio + " c’erano " + numeroPedine(girate) + " bianche.",
                    "La nera in " + appoggio + " faceva da sponda. Con " + partenza + " hai chiuso l’altra estremità.");
        }
        return alterna("indizio di linea",
                "Segui la " + linea + " da " + primaBianca + " fino alla tua nera in " + appoggio + ". Se giochi in " + partenza + ", chiudi la presa.",
                "Parti dalla nera in " + appoggio + " e attraversa le bianche fino a " + partenza + ". Lungo quella " + linea + " puoi girare " + numeroPedine(girate) + ".",
                "Quale nera ti fa da sponda qui? È quella in " + appoggio + ". Prova a contare le bianche tra lei e " + partenza + ".");
    }

    // Per angoli e bordi alterna un dettaglio della posizione a una spiegazione della regola.
    private String spiegaMossa(int riga, int colonna, int girate, boolean giaGiocata) {
        String casella = nome(riga, colonna);
        String presa = numeroPedine(girate);
        if (angolo(riga, colonna)) {
            if (giaGiocata) return alterna("angolo preso",
                    "Puoi già contare " + casella + " nel tuo punteggio finale. Quella pedina resterà nera.",
                    "Hai preso " + casella + ". Da qui hai un appoggio sicuro su entrambi i bordi.",
                    "L’angolo è tuo. Al prossimo turno guarda se puoi allungare la fila nera lungo un lato.");
            return alterna("indizio angolo",
                    "C’è un angolo libero in " + casella + ". Il Bianco non potrà mai chiudere una pedina da entrambi i lati lì.",
                    "Con " + casella + " giri " + presa + " e ti assicuri una nera fino a fine partita.",
                    "Segui i due bordi fino a " + casella + ". Lì puoi piazzare un appoggio che resterà tuo.");
        }
        if (rischio(riga, colonna)) {
            String angoloVuoto = nomeAngoloVicino(riga, colonna);
            if (giaGiocata) return alterna("vicino all’angolo",
                    "Hai girato " + presa + ". Adesso controlla se il Bianco ha una strada verso " + angoloVuoto + ".",
                    "La tua nuova nera confina con " + angoloVuoto + ". Tieni d’occhio quell’angolo finché resta libero.",
                    "È una presa da " + presa + ". Nei prossimi turni controlla chi può arrivare per primo in " + angoloVuoto + ".");
            return alterna("indizio rischio",
                    "La mia scelta è " + casella + ", dove giri " + presa + ". Prima del clic guarda anche l’angolo libero in " + angoloVuoto + ".",
                    "Vale la pena confrontare questa presa con le altre. In " + casella + " raccogli " + presa + ", ma giochi a un passo da " + angoloVuoto + ".",
                    "Prova " + casella + " tenendo d’occhio " + angoloVuoto + ". Una pedina vicino a un angolo vuoto può aiutare il Bianco a raggiungerlo.");
        }
        if (sulBordo(riga, colonna)) {
            if (giaGiocata) return alterna("bordo preso",
                    "Hai messo una nera sul bordo. Per riprendersi " + casella + ", il Bianco dovrà giocare lungo quel lato.",
                    "Guarda " + casella + " e segui il bordo nei due sensi. Sono le sole direzioni da cui quella pedina può essere girata.",
                    "Hai raccolto " + presa + " e preso posto sul lato esterno. Al prossimo turno guarda se puoi collegarti a un’altra nera sul bordo.");
            return alterna("indizio bordo",
                    "Sul bordo c’è " + casella + ". Da lì puoi girare " + presa + " e la tua nuova nera sarà attaccabile solo lungo quel lato.",
                    "Dai un’occhiata al bordo. Puoi arrivare in " + casella + " con una presa da " + presa + ".",
                    "In " + casella + " nessuna diagonale può intrappolare la tua nuova pedina. È un buon motivo per scegliere il bordo.");
        }
        return raccontaPresa(riga, colonna, girate, giaGiocata);
    }

    // Spiega quale vantaggio offriva l'alternativa sulla tavola prima della mossa.
    private String confrontaScelte(int riga, int colonna, int girate, Move migliore, int cattureMigliori) {
        int altraRiga = migliore.getRow();
        int altraColonna = migliore.getCol();
        String alternativa = nome(altraRiga, altraColonna);
        String scelta = nome(riga, colonna);
        String prese = numeroPedine(cattureMigliori);
        if (angolo(altraRiga, altraColonna) && !angolo(riga, colonna)) {
            return alterna("angolo mancato",
                    "Ti è sfuggito " + alternativa + ". Una pedina in quell’angolo sarebbe rimasta nera fino alla fine.",
                    "Prima di scegliere una presa, dai un’occhiata ai quattro angoli. Stavolta potevi entrare in " + alternativa + ".",
                    "Io avrei preso " + alternativa + ". Da quell’angolo avresti avuto un punto fermo su due bordi.",
                    "Con " + scelta + " hai girato " + numeroPedine(girate) + ". In " + alternativa + " c’era anche un angolo da mettere al sicuro.");
        }
        if (rischio(riga, colonna) && !rischio(altraRiga, altraColonna)) {
            String angoloVuoto = nomeAngoloVicino(riga, colonna);
            return alterna("rischio evitabile",
                    "Da " + scelta + " sei a un passo dall’angolo vuoto in " + angoloVuoto + ". Avrei preferito " + alternativa + ".",
                    "In " + alternativa + " giravi " + prese + " senza lasciare una nuova nera accanto a " + angoloVuoto + ".",
                    "Terrei d’occhio " + angoloVuoto + ". Finché resta vuoto, preferisco una presa lontana da lì, come " + alternativa + ".");
        }
        if (sulBordo(altraRiga, altraColonna) && !sulBordo(riga, colonna) && !rischio(altraRiga, altraColonna)) {
            return alterna("bordo mancato",
                    "Sul bordo avevi " + alternativa + ". La presa valeva " + prese + " e ti dava posto sul lato esterno.",
                    "Io avrei giocato in " + alternativa + ". Per girare una pedina lì, il Bianco deve chiuderla lungo il bordo.",
                    "Dopo aver guardato il centro, controlla anche i lati. Questa volta la presa sul bordo era in " + alternativa + ".");
        }
        return alterna("confronto prese",
                "Potevi raccogliere di più in " + alternativa + ". Da lì avresti girato " + prese + ".",
                "Con " + scelta + " hai girato " + numeroPedine(girate) + ". Conta le bianche raggiungibili da " + alternativa + " e ne trovi " + cattureMigliori + ".",
                "Ti è sfuggita " + alternativa + ". Valeva " + numeroPedine(cattureMigliori - girate) + " in più.",
                "Io avrei scelto " + alternativa + " per la presa da " + prese + ".");
    }

    // Usa il singolare o il plurale nel testo del fumetto.
    private String numeroPedine(int numero) {
        if (numero == 1) {
            return "1 pedina";
        }
        return numero + " pedine";
    }

    // Scrive il titolo e avvia la lettura del testo secondo le impostazioni.
    private void parla(String titolo, String casella, Color colore, String testo) {
        scrittura.stop();
        titoloFumetto.setText(titolo);
        titoloFumetto.setForeground(colore);
        casellaFumetto.setText(casella);
        casellaFumetto.setBackground(colore);
        casellaFumetto.setVisible(!casella.isEmpty());
        frase = testo;
        lettereVisibili = 0;
        scatto = 0;
        if (animaFumetto) {
            leggiSubito.setVisible(true);
            avanzaFumetto();
            scrittura.start();
        } else {
            completaFumetto();
        }
    }

    // Il fumetto entra di lato per i primi otto scatti. Il testo continua al suo ritmo.
    private void avanzaFumetto() {
        scatto++;
        if (scatto <= 8) {
            int margine = (8 - scatto) * (8 - scatto) / 2;
            spazioNuvola.setBorder(BorderFactory.createEmptyBorder(0, margine, 0, 0));
        }
        if (scatto % 2 == 1 && lettereVisibili < frase.length()) {
            int spazio = frase.indexOf(' ', lettereVisibili);
            int fine = spazio < 0 ? frase.length() : spazio + 1;
            if (lettereVisibili == 0) fumetto.setText("");
            fumetto.append(frase.substring(lettereVisibili, fine));
            lettereVisibili = fine;
            fumetto.setCaretPosition(0);
        }
        if (scatto >= 8 && lettereVisibili == frase.length()) completaFumetto();
    }

    // Mostra subito il testo completo e ferma la sua animazione.
    private void completaFumetto() {
        scrittura.stop();
        spazioNuvola.setBorder(null);
        leggiSubito.setVisible(false);
        fumetto.setText(frase);
        fumetto.setCaretPosition(0);
    }

    // Cerca tra le mosse legali. In caso di parità conserva la prima incontrata.
    private Move trovaMigliorMossa(int colore) {
        Move migliore = null;
        int punteggioMigliore = Integer.MIN_VALUE;
        for (int riga = 0; riga < 8; riga++) {
            for (int colonna = 0; colonna < 8; colonna++) {
                int girate = catture(riga, colonna, colore, false);
                if (girate == 0) {
                    continue;
                }
                int punteggio = calcolaPunteggioMossa(riga, colonna, girate);
                if (punteggio > punteggioMigliore) {
                    punteggioMigliore = punteggio;
                    migliore = new Move(riga, colonna);
                }
            }
        }
        return migliore;
    }

    // Help evidenzia una casella e ne spiega il motivo. Il giocatore decide dove cliccare.
    private void mostraSuggerimento() {
        if (attesa || finita || animazione.inCorso()) {
            return;
        }
        mossaEvidenziata = trovaMigliorMossa(1);
        if (mossaEvidenziata == null) {
            return;
        }
        int riga = mossaEvidenziata.getRow();
        int colonna = mossaEvidenziata.getCol();
        int girate = catture(riga, colonna, 1, false);
        mascotte.setIcon(neutra);
        String indizio;
        if (conta(1) + conta(2) == 4) {
            // Nella posizione iniziale le quattro aperture sono simmetriche.
            indizio = alterna("prima mossa",
                    "Prova D3. La bianca in D4 si troverà tra due nere, D3 e D5.",
                    "Vedi i quattro puntini? Ognuno gira una pedina. D3 è una delle quattro aperture alla pari.",
                    "Parti dalla tua nera in D5 e risali la colonna. Oltre la bianca in D4 trovi D3, il punto dove chiudere la fila.");
        } else {
            indizio = spiegaMossa(riga, colonna, girate, false);
        }
        parla("Il mio consiglio", nome(riga, colonna), VERDE, indizio);
        aggiorna();
    }

    // Basta trovare una sola casella legale per sapere che il colore può giocare.

    private boolean puoMuovere(int colore) {
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                if (catture(r, c, colore, false) > 0) {
                    return true;
                }
            }
        }

        return false;
    }

    // Legge solo la posizione reale, dopo il clic. Se non c'è un fatto speciale si commenta la presa.
    private String osservaRispostaBianco() {
        int risposte = 0;
        String casella = "";
        String angoloLibero = "";
        for (int riga = 0; riga < 8; riga++) {
            for (int colonna = 0; colonna < 8; colonna++) {
                if (catture(riga, colonna, 2, false) > 0) {
                    risposte++;
                    casella = nome(riga, colonna);
                    if (angolo(riga, colonna)) angoloLibero = casella;
                }
            }
        }
        if (risposte == 0) {
            if (!puoMuovere(1)) {
                return "Era l’ultima mossa. Il Nero chiude con " + numeroPedine(conta(1))
                        + " e il Bianco con " + conta(2) + ".";
            }
            return alterna("passa il Bianco",
                    "Il Bianco deve passare. Puoi giocare due volte di fila.",
                    "Non ho prese disponibili. La prossima pedina la posi ancora tu.");
        }
        if (risposte == 1 && !angoloLibero.isEmpty()) {
            return alterna("unico angolo", "Mi resta una sola risposta, proprio nell’angolo in " + casella + ".",
                    "Solo " + casella + " mi permette una presa. Il mio prossimo pezzo finirà in quell’angolo.");
        }
        if (risposte == 1) {
            return alterna("risposta obbligata",
                    "Mi hai lasciato un solo punto in cui giocare, " + casella + ".",
                    "La mia risposta è obbligata. Solo in " + casella + " posso chiudere una fila.");
        }
        if (!angoloLibero.isEmpty()) {
            return alterna("angolo al Bianco",
                    "Ora posso prendere l’angolo in " + angoloLibero + ".",
                    "Guarda " + angoloLibero + ". In quell’angolo il Bianco ha già una presa.",
                    "Fra le mie risposte c’è " + angoloLibero + ". Una bianca lì resterebbe mia fino alla fine.");
        }
        return "";
    }

    // Sceglie il giudizio e l'espressione della mascotte dopo aver posato la pedina.
    private void commentaMossa(int riga, int colonna, int differenza, String testo) {
        String giudizio;
        Color colore;
        // Due caselle con lo stesso punteggio meritano lo stesso giudizio.
        if (differenza == 0) {
            giudizio = "Ottima mossa!";
            colore = VERDE;
            mascotte.setIcon(felice);
        } else if (differenza <= 2) {
            giudizio = "Mossa buona";
            colore = VERDE;
            mascotte.setIcon(neutra);
        } else if (differenza <= 10) {
            giudizio = "Mossa debole";
            colore = AMBRA;
            mascotte.setIcon(neutra);
        } else {
            giudizio = "Errore";
            colore = AMBRA;
            mascotte.setIcon(arrabbiata);
        }
        parla(giudizio, nome(riga, colonna), colore, testo);
    }

    // Descrive la presa prima di girare le pedine, quando le due scelte sono ancora confrontabili.
    private String descriviScelta(int riga, int colonna, int girate, Move migliore, int cattureMigliori, int differenza) {
        if (differenza > 0) {
            return confrontaScelte(riga, colonna, girate, migliore, cattureMigliori);
        }
        return spiegaMossa(riga, colonna, girate, true);
    }

    // Controlla il clic, commenta la scelta e solo dopo aggiorna la scacchiera.
    private void gioca(int riga, int colonna) {
        if (attesa || finita || animazione.inCorso()) {
            return;
        }

        int pedineGirate = catture(riga, colonna, 1, false);
        if (pedineGirate == 0) {
            String messaggio;
            if (tavola[riga][colonna] != 0) {
                messaggio = alterna("casella occupata", "Lì c’è già una pedina. Scegli un puntino libero.",
                        "Per posare una nuova pedina serve una casella vuota.",
                        "Prova a partire da un puntino. Questa casella è occupata.");
            } else {
                messaggio = alterna("presa assente", "Da qui non chiudi nessuna bianca. Prova uno dei puntini.",
                        "Per fare una presa ti serve una nera dall’altro lato della fila.",
                        "Guarda i puntini e segui una fila di bianche fino a una tua pedina.");
            }
            parla("Riprova", nome(riga, colonna), AMBRA, messaggio);
            return;
        }

        // Prima del clic la mossa giocata e quella suggerita partono dalla stessa posizione.
        Move migliore = trovaMigliorMossa(1);
        int altraRiga = migliore.getRow();
        int altraColonna = migliore.getCol();
        int cattureMigliori = catture(altraRiga, altraColonna, 1, false);
        int differenza = calcolaPunteggioMossa(altraRiga, altraColonna, cattureMigliori)
                - calcolaPunteggioMossa(riga, colonna, pedineGirate);
        String testo = descriviScelta(riga, colonna, pedineGirate, migliore, cattureMigliori, differenza);
        String alternativa = nome(altraRiga, altraColonna);
        boolean sceltaAllaPari = differenza == 0 && mossaEvidenziata != null
                && (riga != altraRiga || colonna != altraColonna);
        attesa = true;
        mossaEvidenziata = null;
        messaggioTurno.setText("");
        catture(riga, colonna, 1, true);
        tavola[riga][colonna] = 1;
        // Dopo il clic si vede quali risposte sono davvero disponibili al Bianco.
        String risposta = osservaRispostaBianco();
        if (!risposta.isEmpty()) {
            testo = risposta;
            if (differenza > 0) {
                testo += alterna("altra scelta", " Io avrei scelto " + alternativa + ".",
                        " Prima del clic preferivo " + alternativa + ".",
                        " La mia alternativa era " + alternativa + ".");
            }
        }
        if (sceltaAllaPari) {
            testo = alterna("alternativa alla pari", "Vale quanto " + alternativa + ". ",
                    "Anche questa è alla pari con " + alternativa + ". ") + testo;
        }
        commentaMossa(riga, colonna, differenza, testo);
        aggiorna();
        animazione.avvia(tavola, riga, colonna, () -> prossimoTurno(2));
    }

    // Gestisce il cambio di colore, il passaggio obbligato e la fine della partita.
    private void prossimoTurno(int colore) {
        if (!puoMuovere(colore)) {
            colore = 3 - colore;
            if (!puoMuovere(colore)) {
                finita = true;
                attesa = false;
                String risultato = Archivio.risultato(conta(1), conta(2), true);
                // Il risultato va in basso, così si può ancora leggere l'ultimo giudizio.
                messaggioTurno.setText(risultato);
                aggiorna();
                Archivio.registra(this, "Allenamento", risultato);
                return;
            }
            if (colore == 1) {
                messaggioTurno.setText("Il Coach passa. Gioca ancora il Nero.");
            } else {
                messaggioTurno.setText(messaggioTurno.getText() + " Il Nero passa.");
            }
        }

        attesa = colore == 2;
        aggiorna();
        if (attesa) {
            timer = new Timer(1800, e -> giocaCoach());
            timer.setRepeats(false);
            timer.start();
        }
    }

    // Il Bianco usa la stessa ricerca usata dal pulsante Help per il Nero.
    private void giocaCoach() {
        if (finita || !isDisplayable()) {
            return;
        }
        // prossimoTurno ha già verificato che il Bianco possa giocare.
        Move scelta = trovaMigliorMossa(2);
        int riga = scelta.getRow();
        int colonna = scelta.getCol();
        int girate = catture(riga, colonna, 2, true);
        tavola[riga][colonna] = 2;
        String casella = nome(riga, colonna);
        if (angolo(riga, colonna)) {
            messaggioTurno.setText("Il Bianco conquista l’angolo in " + casella + ".");
        } else {
            messaggioTurno.setText(alterna("risposta del Coach",
                    "Il Bianco ha giocato in " + casella + ".",
                    "La mia risposta è " + casella + ". Giro " + numeroPedine(girate) + ".",
                    "Ho scelto " + casella + ". Ora ho " + numeroPedine(conta(2)) + "."));
        }
        aggiorna();
        stato.setText("Mossa del Bianco");
        animazione.avvia(tavola, riga, colonna, () -> prossimoTurno(1));
    }

    // Conta le pedine del colore richiesto.

    private int conta(int colore) {
        int numero = 0;

        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                if (tavola[r][c] == colore) {
                    numero++;
                }
            }
        }

        return numero;
    }

    // Aggiorna turno, punti e bordo dorato dopo un clic o un cambio di turno.
    private void aggiorna() {
        String turno;

        if (attesa) {
            turno = "Il Coach sta pensando";
        } else {
            turno = "Tocca a te (Nero)";
        }

        if (finita) {
            turno = "Partita terminata";
        }

        stato.setText(turno);
        pulsanteAiuto.setEnabled(!attesa && !finita);
        puntiNero.setText("Nero  " + conta(1));
        puntiBianco.setText("Bianco  " + conta(2));

        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                boolean evidenziata = mossaEvidenziata != null
                        && r == mossaEvidenziata.getRow() && c == mossaEvidenziata.getCol();
                celle[r][c].suggerisci(evidenziata);
                celle[r][c].segnaGiocabile(!attesa && !finita && catture(r, c, 1, false) > 0);
            }
        }
    }

    // Ferma i timer anche quando si esce dalla lezione per tornare al menu.
    @Override
    public void removeNotify() {
        scrittura.stop();
        animazione.ferma();
        if (timer != null) {
            timer.stop();
        }

        super.removeNotify();
    }
}
