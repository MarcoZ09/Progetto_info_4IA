import javax.swing.*;
import java.awt.*;

public class ModalitaGioco extends JFrame {

    public ModalitaGioco() {
        setTitle("Othello - Scegli la modalita'");
        Stile.preparaFinestra(this);

        JPanel panel = new JPanel(new BorderLayout(0, 30));
        panel.setBackground(Stile.PANNELLO);
        panel.setBorder(BorderFactory.createEmptyBorder(35, 40, 35, 40));
        panel.setPreferredSize(new Dimension(620, 600));

        JPanel titoli = new JPanel(new GridLayout(2, 1, 0, 12));
        titoli.setOpaque(false);
        titoli.add(Stile.etichetta("SCEGLI LA MODALITA'", 30, Stile.TESTO));
        titoli.add(Stile.etichetta(
                "Sfida il computer, un amico oppure allenati", 17, Stile.ORO));
        panel.add(titoli, BorderLayout.NORTH);

        JPanel pulsanti = new JPanel(new GridLayout(4, 1, 0, 16));
        pulsanti.setOpaque(false);

        JButton iaButton = new MinecraftButton("Gioca contro l'IA");
        JButton multiButton = new MinecraftButton("Multigiocatore (2 giocatori)");
        JButton allenamentoButton = new MinecraftButton("Allenamento");
        JButton indietroButton = new MinecraftButton("Indietro");

        JButton[] elencoPulsanti = {iaButton, multiButton, allenamentoButton, indietroButton};
        for (JButton pulsante : elencoPulsanti) {
            pulsante.setPreferredSize(new Dimension(420, 64));
        }

        // Apre una schermata personalizzata per scegliere la difficolta' dell'IA.
        iaButton.addActionListener(e -> {
            int scelta = mostraDifficoltaPersonalizzata();
            String[] codici = {"easy", "medium", "hard"};
            if (scelta >= 0) {
                Stile.cambiaSchermata(this, new OthelloGame(true, codici[scelta]));
            }
        });

        multiButton.addActionListener(e -> Stile.cambiaSchermata(this, new OthelloGame(false)));

        allenamentoButton.addActionListener(e -> {
            Allenamento lezione = new Allenamento();
            lezione.setBounds(getBounds());
            lezione.setExtendedState(getExtendedState());
            lezione.setVisible(true);
        });

        indietroButton.addActionListener(e -> Stile.cambiaSchermata(this, new MainMenu()));

        pulsanti.add(iaButton);
        pulsanti.add(multiButton);
        pulsanti.add(allenamentoButton);
        pulsanti.add(indietroButton);
        panel.add(pulsanti, BorderLayout.CENTER);
        panel.add(Stile.etichetta("Il Nero gioca per primo", 15, Stile.ORO), BorderLayout.SOUTH);
        add(Stile.centra(panel));
    }

    private int mostraDifficoltaPersonalizzata() {
        final int[] scelta = {-1};
        JDialog dialog = new JDialog(this, "Othello - Difficolta' IA", true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel sfondo = new JPanel(new BorderLayout(18, 18));
        sfondo.setBackground(Stile.PANNELLO);
        sfondo.setBorder(BorderFactory.createEmptyBorder(25, 28, 22, 28));

        JPanel intestazione = new JPanel(new GridLayout(2, 1, 0, 8));
        intestazione.setOpaque(false);
        intestazione.add(Stile.etichetta("SCEGLI LA DIFFICOLTA'", 28, Stile.TESTO));
        intestazione.add(Stile.etichetta("Quanto vuoi impegnare il computer?", 16, Stile.ORO));
        sfondo.add(intestazione, BorderLayout.NORTH);

        JPanel cards = new JPanel(new GridLayout(1, 3, 14, 0));
        cards.setOpaque(false);
        String[] nomi = {"FACILE", "MEDIO", "DIFFICILE"};
        String[] descrizioni = {
            "Per imparare\ne provare nuove mosse.",
            "Una sfida equilibrata\ne ragionata.",
            "Per mettere alla prova\nla tua strategia."
        };
        String[] simboli = {"\u25cb", "\u25cf", "\u25c8"};

        for (int i = 0; i < 3; i++) {
            final int livello = i;
            JPanel card = new JPanel();
            card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
            card.setBackground(new Color(18, 65, 43));
            card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Stile.ORO, 2),
                    BorderFactory.createEmptyBorder(10, 10, 10, 10)));

            JLabel nome = Stile.etichetta(nomi[i], 22, Stile.ORO);
            JLabel simbolo = Stile.etichetta(simboli[i], 40, Stile.TESTO);
            JLabel descrizione = new JLabel("<html><div style='text-align:center;'>"
                    + descrizioni[i].replace("\n", "<br>") + "</div></html>",
                    SwingConstants.CENTER);
            descrizione.setFont(new Font("SansSerif", Font.PLAIN, 14));
            descrizione.setForeground(Stile.TESTO);
            nome.setHorizontalAlignment(SwingConstants.CENTER);
            simbolo.setHorizontalAlignment(SwingConstants.CENTER);
            descrizione.setHorizontalAlignment(SwingConstants.CENTER);
            nome.setAlignmentX(Component.CENTER_ALIGNMENT);
            descrizione.setAlignmentX(Component.CENTER_ALIGNMENT);
            simbolo.setAlignmentX(Component.CENTER_ALIGNMENT);

            JButton gioca = new MinecraftButton("GIOCA");
            gioca.setPreferredSize(new Dimension(190, 52));
            gioca.setAlignmentX(Component.CENTER_ALIGNMENT);
            gioca.addActionListener(ev -> {
                scelta[0] = livello;
                dialog.dispose();
            });

            card.add(nome);
            card.add(Box.createVerticalStrut(6));
            card.add(descrizione);
            card.add(Box.createVerticalStrut(8));
            card.add(gioca);
            card.add(Box.createVerticalStrut(2));
            card.add(simbolo);
            cards.add(card);
        }
        sfondo.add(cards, BorderLayout.CENTER);

        JButton annulla = new MinecraftButton("TORNA INDIETRO");
        annulla.addActionListener(e -> dialog.dispose());
        JPanel basso = new JPanel();
        basso.setOpaque(false);
        basso.add(annulla);
        sfondo.add(basso, BorderLayout.SOUTH);

        dialog.setContentPane(sfondo);
        dialog.setSize(780, 480);
        dialog.setMinimumSize(new Dimension(720, 450));
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
        return scelta[0];
    }
}
