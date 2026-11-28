import javax.swing.*;
import java.awt.*;

// Colori e piccoli metodi comuni alle schermate. Solo Swing e AWT.
public class Stile {
    public static final Color SFONDO = new Color(19, 38, 34);
    public static final Color PANNELLO = new Color(29, 54, 47);
    public static final Color TESTO = new Color(242, 239, 222);
    public static final Color ORO = new Color(219, 188, 116);
    public static final Color VERDE_BOTTONE = new Color(48, 83, 68);

    public static void preparaFinestra(JFrame finestra) {
        finestra.setSize(960, 780);
        finestra.setMinimumSize(new Dimension(800, 780));
        finestra.setLocationRelativeTo(null);
        finestra.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    public static void cambiaSchermata(JFrame attuale, JFrame nuova) {
        nuova.setBounds(attuale.getBounds());
        nuova.setExtendedState(attuale.getExtendedState());
        nuova.setVisible(true);
        attuale.dispose();
    }

    public static JLabel etichetta(String testo, int dimensione, Color colore) {
        JLabel label = new JLabel(testo, SwingConstants.CENTER);
        label.setFont(new Font("SansSerif", Font.BOLD, dimensione));
        label.setForeground(colore);
        return label;
    }

    // GridBagLayout senza vincoli mantiene il pannello al centro della finestra.
    public static JPanel centra(JPanel contenuto) {
        JPanel sfondo = new Sfondo(new GridBagLayout());
        sfondo.add(contenuto);
        return sfondo;
    }

    public static int mostraSceltaDifficolta(JFrame proprietario) {
        JDialog dialogo = new JDialog(proprietario, "Difficolta'", true);
        dialogo.setUndecorated(true);
        dialogo.setResizable(false);

        JPanel pannello = new JPanel(new BorderLayout(0, 24));
        pannello.setBackground(PANNELLO);
        pannello.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ORO, 2),
                BorderFactory.createEmptyBorder(28, 38, 28, 38)));

        JPanel intestazione = new JPanel(new GridLayout(2, 1, 0, 8));
        intestazione.setOpaque(false);
        intestazione.add(etichetta("SCEGLI LA DIFFICOLTA'", 25, TESTO));
        intestazione.add(etichetta("Quanto vuoi essere sfidato?", 16, ORO));
        pannello.add(intestazione, BorderLayout.NORTH);

        JPanel opzioni = new JPanel(new GridLayout(3, 1, 0, 12));
        opzioni.setOpaque(false);

        final int[] scelta = {-1};
        String[] livelli = {"Facile", "Medio", "Difficile"};
        for (int i = 0; i < livelli.length; i++) {
            final int indice = i;
            JButton pulsante = new MinecraftButton(livelli[i]);
            pulsante.setPreferredSize(new Dimension(410, 58));
            pulsante.addActionListener(e -> {
                scelta[0] = indice;
                dialogo.dispose();
            });
            opzioni.add(pulsante);
        }

        pannello.add(opzioni, BorderLayout.CENTER);
        dialogo.getContentPane().add(pannello);
        dialogo.pack();
        dialogo.setLocationRelativeTo(proprietario);

        dialogo.getRootPane().registerKeyboardAction(
                e -> dialogo.dispose(),
                KeyStroke.getKeyStroke("ESCAPE"),
                JComponent.WHEN_IN_FOCUSED_WINDOW);

        dialogo.setVisible(true);
        return scelta[0];
    }

    public static void mostraEsito(Component proprietario, String messaggio) {
        JFrame finestra = proprietario instanceof JFrame
                ? (JFrame) proprietario
                : null;
        JDialog dialogo = new JDialog(finestra, "Partita terminata", true);
        dialogo.setUndecorated(true);
        dialogo.setResizable(false);

        String esito = messaggio;
        String punteggio = "";
        int separatore = messaggio.indexOf("   Nero ");
        if (separatore >= 0) {
            esito = messaggio.substring(0, separatore);
            punteggio = messaggio.substring(separatore).trim();
        }

        JPanel pannello = new JPanel(new BorderLayout(0, 18));
        pannello.setBackground(PANNELLO);
        pannello.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ORO, 2),
                BorderFactory.createEmptyBorder(30, 38, 26, 38)));

        JLabel titolo = etichetta(esito, 30, TESTO);
        pannello.add(titolo, BorderLayout.NORTH);

        JPanel corpo = new JPanel(new BorderLayout(0, 12));
        corpo.setOpaque(false);
        JLabel punteggioLabel = etichetta(
                punteggio.isEmpty() ? "Partita conclusa" : punteggio,
                19,
                ORO);
        corpo.add(punteggioLabel, BorderLayout.CENTER);

        JButton ok = new MinecraftButton("Torna alla partita");
        ok.setPreferredSize(new Dimension(310, 58));
        ok.addActionListener(e -> dialogo.dispose());
        JPanel contenitoreOk = new JPanel(new GridBagLayout());
        contenitoreOk.setOpaque(false);
        contenitoreOk.add(ok);
        corpo.add(contenitoreOk, BorderLayout.SOUTH);
        pannello.add(corpo, BorderLayout.CENTER);

        dialogo.getContentPane().add(pannello);
        dialogo.pack();
        dialogo.setLocationRelativeTo(proprietario);
        dialogo.getRootPane().registerKeyboardAction(
                e -> dialogo.dispose(),
                KeyStroke.getKeyStroke("ESCAPE"),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        dialogo.setVisible(true);
    }
}

