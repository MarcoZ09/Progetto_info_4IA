import javax.swing.*;
import java.awt.*;

public class ModalitaGioco extends FinestraOthello {

    public ModalitaGioco() {
        apriModalita();
    }

    // Collega ogni pulsante al pannello da mostrare nella stessa finestra.
    static JPanel creaPannello(FinestraOthello finestra) {

        JPanel panel = new JPanel(new BorderLayout(0, 30));
        panel.setBackground(Stile.PANNELLO);
        panel.setBorder(
                BorderFactory.createEmptyBorder(35, 40, 35, 40)
        );
        panel.setPreferredSize(new Dimension(620, 600));

        JPanel titoli = new JPanel(new GridLayout(2, 1, 0, 12));
        titoli.setOpaque(false);
        titoli.add(
                Stile.etichetta("SCEGLI LA MODALITA'", 30, Stile.TESTO)
        );
        titoli.add(
                Stile.etichetta(
                        "Sfida il computer, un amico oppure allenati",
                        17,
                        Stile.ORO
                )
        );
        panel.add(titoli, BorderLayout.NORTH);

        // Quattro righe per i quattro pulsanti.
        JPanel pulsanti = new JPanel(new GridLayout(4, 1, 0, 16));
        pulsanti.setOpaque(false);

        JButton iaButton = new MinecraftButton("Gioca contro l'IA");
        JButton multiButton =
                new MinecraftButton("Multigiocatore (2 giocatori)");
        JButton allenamentoButton =
                new MinecraftButton("Allenamento");
        JButton indietroButton = new MinecraftButton("Indietro");

        JButton[] elencoPulsanti = {
                iaButton,
                multiButton,
                allenamentoButton,
                indietroButton
        };

        for (JButton pulsante : elencoPulsanti) {
            pulsante.setPreferredSize(new Dimension(420, 64));
        }

        // Partita contro l'IA.
        iaButton.addActionListener(e -> finestra.apriDifficolta());

        // Partita a due giocatori sullo stesso computer.
        multiButton.addActionListener(e -> finestra.apriPartita(false, "medium"));

        allenamentoButton.addActionListener(e -> finestra.apriAllenamento(finestra::apriModalita));

        // Torna al menu principale.
        indietroButton.addActionListener(e -> finestra.apriMenu());

        pulsanti.add(iaButton);
        pulsanti.add(multiButton);
        pulsanti.add(allenamentoButton);
        pulsanti.add(indietroButton);

        panel.add(pulsanti, BorderLayout.CENTER);
        panel.add(
                Stile.etichetta("Il Nero gioca per primo", 15, Stile.ORO),
                BorderLayout.SOUTH
        );

        return Stile.centra(panel);
    }

    // La scelta del livello usa la stessa finestra della partita.
    static JPanel creaDifficolta(FinestraOthello finestra) {
        JPanel livelli = new JPanel(new GridLayout(0, 1, 0, 14));
        livelli.setOpaque(false);
        livelli.add(Stile.etichetta("SCEGLI LA DIFFICOLTÀ", 28, Stile.TESTO));
        String[] nomi = {"Facile", "Medio", "Difficile"};
        String[] codici = {"easy", "medium", "hard"};
        for (int i = 0; i < nomi.length; i++) {
            String codice = codici[i];
            JButton livello = new MinecraftButton(nomi[i]);
            livello.setPreferredSize(new Dimension(360, 54));
            livello.addActionListener(e -> finestra.apriPartita(true, codice));
            livelli.add(livello);
        }
        JButton indietro = new MinecraftButton("Indietro");
        indietro.addActionListener(e -> finestra.apriModalita());
        livelli.add(indietro);
        JPanel pannello = Stile.centra(livelli);
        pannello.registerKeyboardAction(e -> finestra.apriModalita(), KeyStroke.getKeyStroke("ESCAPE"),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        return pannello;
    }
}
