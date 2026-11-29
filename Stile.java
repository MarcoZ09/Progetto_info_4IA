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
        JDialog dialogo = new JDialog(proprietario, "Scegli la difficolta'", true);
        dialogo.setUndecorated(true);
        dialogo.setResizable(false);

        JPanel pannello = new JPanel(new BorderLayout(0, 22));
        pannello.setBackground(new Color(17, 43, 33));
        pannello.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ORO, 3),
                BorderFactory.createEmptyBorder(25, 28, 22, 28)));

        JPanel intestazione = new JPanel(new GridLayout(2, 1, 0, 8));
        intestazione.setOpaque(false);
        intestazione.add(etichetta("SCEGLI LA DIFFICOLTA'", 29, TESTO));
        intestazione.add(etichetta("Sfida il computer al tuo livello", 16, ORO));
        pannello.add(intestazione, BorderLayout.NORTH);

        JPanel opzioni = new JPanel(new GridLayout(1, 3, 14, 0));
        opzioni.setOpaque(false);
        final int[] scelta = {-1};
        String[] livelli = {"FACILE", "MEDIO", "DIFFICILE"};
        String[] descrizioni = {
                "Per imparare e\nprovare nuove mosse",
                "Una sfida equilibrata\nper giocare con strategia",
                "Una sfida impegnativa\nper esperti"
        };
        Color[] colori = {
                new Color(65, 130, 82),
                new Color(174, 133, 52),
                new Color(157, 83, 54)
        };

        for (int i = 0; i < livelli.length; i++) {
            final int indice = i;
            JPanel scheda = new JPanel(new BorderLayout(0, 15));
            scheda.setBackground(new Color(26, 59, 45));
            scheda.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(colori[i], 2),
                    BorderFactory.createEmptyBorder(18, 12, 16, 12)));

            scheda.add(etichetta(livelli[i], 20, colori[i]), BorderLayout.NORTH);

            JPanel centroScheda = new JPanel(new BorderLayout(0, 12));
            centroScheda.setOpaque(false);
            JPanel pedine = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 8));
            pedine.setOpaque(false);
            pedine.add(new PedinaDecorativa(Color.BLACK));
            pedine.add(new PedinaDecorativa(new Color(245, 239, 220)));
            centroScheda.add(pedine, BorderLayout.NORTH);

            JLabel descrizione = new JLabel("<html><div style='text-align:center;'>"
                    + descrizioni[i].replace("\n", "<br>") + "</div></html>", SwingConstants.CENTER);
            descrizione.setFont(new Font("SansSerif", Font.PLAIN, 14));
            descrizione.setForeground(TESTO);
            centroScheda.add(descrizione, BorderLayout.CENTER);
            scheda.add(centroScheda, BorderLayout.CENTER);

            JButton gioca = new MinecraftButton("GIOCA");
            gioca.setPreferredSize(new Dimension(170, 52));
            gioca.addActionListener(e -> {
                scelta[0] = indice;
                dialogo.dispose();
            });
            scheda.add(gioca, BorderLayout.SOUTH);
            opzioni.add(scheda);
        }
        pannello.add(opzioni, BorderLayout.CENTER);

        JButton indietro = new MinecraftButton("TORNA INDIETRO");
        indietro.setPreferredSize(new Dimension(240, 50));
        indietro.addActionListener(e -> dialogo.dispose());
        JPanel piede = new JPanel(new FlowLayout(FlowLayout.CENTER));
        piede.setOpaque(false);
        piede.add(indietro);
        pannello.add(piede, BorderLayout.SOUTH);

        dialogo.getContentPane().add(pannello);
        dialogo.pack();
        dialogo.setLocationRelativeTo(proprietario);
        dialogo.getRootPane().registerKeyboardAction(
                e -> dialogo.dispose(), KeyStroke.getKeyStroke("ESCAPE"),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        dialogo.setVisible(true);
        return scelta[0];
    }

    // Piccole pedine decorative per la schermata di scelta.
    private static class PedinaDecorativa extends JPanel {
        private final Color colore;
        PedinaDecorativa(Color colore) {
            this.colore = colore;
            setOpaque(false);
            setPreferredSize(new Dimension(52, 52));
        }
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(0, 0, 0, 90));
            g2.fillOval(4, 6, 44, 44);
            g2.setColor(colore);
            g2.fillOval(3, 2, 44, 44);
            g2.setColor(new Color(ORO.getRed(), ORO.getGreen(), ORO.getBlue(), 150));
            g2.drawOval(3, 2, 44, 44);
            g2.dispose();
        }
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

