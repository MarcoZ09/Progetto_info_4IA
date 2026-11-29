import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;

class Archivio {
    private static final Path CARTELLA = Paths.get(System.getProperty("user.home"), "Othello4IA");
    private static final Path PARTITE = CARTELLA.resolve("partite.txt");

    static String risultato(int nero, int bianco, boolean controComputer) {
        String esito = "Pareggio!";
        if (nero != bianco && controComputer) {
            boolean giocatoreHaVinto = nero > bianco;
            esito = giocatoreHaVinto
                    ? "Hai vinto!"
                    : "Hai perso. Vince il Bianco.";
        } else if (nero > bianco) {
            esito = "Vince il Nero!";
        } else if (bianco > nero) {
            esito = "Vince il Bianco!";
        }
        return esito + "   Nero " + nero + " · Bianco " + bianco;
    }

    static void registra(Component finestra, String modalita, String risultato) {
        String data = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
        String riga = data + "   |   " + modalita + "   |   " + risultato;
        try {
            Files.createDirectories(CARTELLA);
            Files.write(PARTITE, Collections.singletonList(riga), StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            avvisa(finestra, "Impossibile salvare la partita in cronologia.");
        }
    }

    static void cronologia(Component finestra) {
        try {
            List<String> partite = Files.exists(PARTITE)
                    ? Files.readAllLines(PARTITE, StandardCharsets.UTF_8)
                    : Collections.<String>emptyList();
            Collections.reverse(partite);

            Window proprietario = SwingUtilities.getWindowAncestor(finestra);
            JDialog dialogo = new JDialog(proprietario, "Cronologia partite",
                    Dialog.ModalityType.APPLICATION_MODAL);
            dialogo.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

            JPanel pannello = new JPanel(new BorderLayout(0, 18));
            pannello.setBackground(Stile.PANNELLO);
            pannello.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Stile.ORO, 2),
                    BorderFactory.createEmptyBorder(24, 28, 22, 28)));

            JPanel intestazione = new JPanel(new GridLayout(2, 1, 0, 6));
            intestazione.setOpaque(false);
            intestazione.add(Stile.etichetta("CRONOLOGIA PARTITE", 26, Stile.TESTO));
            String sottotitolo = partite.isEmpty()
                    ? "Le partite concluse appariranno qui"
                    : partite.size() + " partite salvate · le più recenti per prime";
            intestazione.add(Stile.etichetta(sottotitolo, 15, Stile.ORO));
            pannello.add(intestazione, BorderLayout.NORTH);

            JPanel elenco = new JPanel();
            elenco.setLayout(new BoxLayout(elenco, BoxLayout.Y_AXIS));
            elenco.setBackground(new Color(18, 65, 43));
            elenco.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            for (String partita : partite) {
                String[] dettagli = partita.split("\\s*\\|\\s*", 3);
                JPanel scheda = new JPanel(new BorderLayout(0, 6));
                scheda.setBackground(Stile.PANNELLO);
                scheda.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(Stile.VERDE_BOTTONE),
                        BorderFactory.createEmptyBorder(9, 12, 9, 12)));

                if (dettagli.length == 3) {
                    JPanel metadati = new JPanel(new BorderLayout(8, 0));
                    metadati.setOpaque(false);
                    JLabel data = new JLabel(dettagli[0].trim());
                    data.setFont(new Font("SansSerif", Font.PLAIN, 13));
                    data.setForeground(Stile.ORO);
                    JLabel modalita = new JLabel(dettagli[1].trim());
                    modalita.setFont(new Font("SansSerif", Font.BOLD, 14));
                    modalita.setForeground(Stile.TESTO);
                    metadati.add(data, BorderLayout.WEST);
                    metadati.add(modalita, BorderLayout.EAST);

                    JLabel risultato = new JLabel(dettagli[2].trim());
                    risultato.setFont(new Font("SansSerif", Font.BOLD, 16));
                    risultato.setForeground(Stile.TESTO);
                    scheda.add(metadati, BorderLayout.NORTH);
                    scheda.add(risultato, BorderLayout.CENTER);
                } else {
                    JLabel testo = new JLabel(partita);
                    testo.setFont(new Font("SansSerif", Font.PLAIN, 14));
                    testo.setForeground(Stile.TESTO);
                    scheda.add(testo, BorderLayout.CENTER);
                }

                scheda.setAlignmentX(Component.LEFT_ALIGNMENT);
                scheda.setMaximumSize(new Dimension(Integer.MAX_VALUE, 74));
                elenco.add(scheda);
                elenco.add(Box.createVerticalStrut(8));
            }

            JScrollPane scorrimento = new JScrollPane(elenco);
            scorrimento.setPreferredSize(new Dimension(560, 300));
            scorrimento.setBorder(BorderFactory.createLineBorder(Stile.VERDE_BOTTONE));
            scorrimento.getViewport().setBackground(new Color(18, 65, 43));

            if (partite.isEmpty()) {
                JPanel statoVuoto = new JPanel(new GridLayout(2, 1, 0, 8));
                statoVuoto.setOpaque(false);
                statoVuoto.add(Stile.etichetta("NESSUNA PARTITA", 20, Stile.TESTO));
                statoVuoto.add(Stile.etichetta(
                        "Gioca una partita per vedere qui il risultato.", 14, Stile.ORO));
                JPanel contenitoreVuoto = new JPanel(new GridBagLayout());
                contenitoreVuoto.setBackground(new Color(18, 65, 43));
                contenitoreVuoto.add(statoVuoto);
                scorrimento.setViewportView(contenitoreVuoto);
            }
            pannello.add(scorrimento, BorderLayout.CENTER);

            JButton chiudi = new MinecraftButton("CHIUDI");
            chiudi.setPreferredSize(new Dimension(170, 50));
            chiudi.addActionListener(e -> dialogo.dispose());
            JPanel piede = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
            piede.setOpaque(false);
            piede.add(chiudi);
            pannello.add(piede, BorderLayout.SOUTH);

            dialogo.setContentPane(pannello);
            dialogo.getRootPane().setDefaultButton(chiudi);
            dialogo.getRootPane().registerKeyboardAction(
                    e -> dialogo.dispose(), KeyStroke.getKeyStroke("ESCAPE"),
                    JComponent.WHEN_IN_FOCUSED_WINDOW);
            dialogo.pack();
            dialogo.setResizable(false);
            dialogo.setLocationRelativeTo(finestra);
            dialogo.setVisible(true);
        } catch (IOException e) {
            avvisa(finestra, "Impossibile leggere la cronologia.");
        }
    }

    private static void avvisa(Component finestra, String testo) {
        JOptionPane.showMessageDialog(finestra, testo, "Archivio Othello", JOptionPane.WARNING_MESSAGE);
    }
}
