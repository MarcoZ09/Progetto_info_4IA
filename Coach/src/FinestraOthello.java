import java.awt.event.WindowEvent;
import javax.swing.*;

// La finestra resta aperta. A ogni scelta cambia soltanto il pannello al suo interno.
class FinestraOthello extends JFrame {
    private Runnable tornaAllaChiusura;

    // Dimensione e posizione iniziali si impostano una sola volta.
    FinestraOthello() {
        Stile.preparaFinestra(this);
    }

    // Mostra il nuovo contenuto senza spostare o ridimensionare la finestra.
    void mostra(String titolo, JPanel pannello) {
        tornaAllaChiusura = null;
        setTitle(titolo);
        setContentPane(pannello);
        revalidate();
        repaint();
    }

    // Torna al menu iniziale.
    void apriMenu() {
        mostra("Othello - Menu principale", MainMenu.creaPannello(this));
    }

    // Apre la selezione della modalità.
    void apriModalita() {
        mostra("Othello - Scegli la modalità", ModalitaGioco.creaPannello(this));
    }

    // La X della scelta difficoltà riporta alla selezione della modalità.
    void apriDifficolta() {
        mostra("Othello - Scegli la difficoltà", ModalitaGioco.creaDifficolta(this));
        tornaAllaChiusura = this::apriModalita;
    }

    // Avvia una nuova partita con il livello selezionato.
    void apriPartita(boolean controIA, String livello) {
        mostra("Othello - Partita", new PannelloPartita(this, controIA, livello));
    }

    // Dal menu si torna alla selezione. Nell'avvio autonomo si chiude la finestra.
    void apriAllenamento(Runnable chiudi) {
        mostra("Allenamento con Othellity", new PannelloAllenamento(chiudi));
        tornaAllaChiusura = chiudi;
    }

    // Mantiene la funzione della X anche quando allenamento e difficoltà sono pannelli.
    @Override
    protected void processWindowEvent(WindowEvent evento) {
        if (evento.getID() == WindowEvent.WINDOW_CLOSING && tornaAllaChiusura != null) {
            tornaAllaChiusura.run();
            return;
        }
        super.processWindowEvent(evento);
    }
}
