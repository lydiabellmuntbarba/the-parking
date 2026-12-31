package presentation.admin;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Vista que dibuixa el grafic de barres de l'ocupació de l'ultima hora.
 * Cada barra representa el nombre de vehicles aparcats en aquell minut.
 * S'actualitza automaticament cada minut i en temps real quan entren o surten vehicles.
 */
public class ChartView extends JPanel {

    // mides del grafic en pixels
    private static final int MAX_BARRES = 60;   // una barra per minut = 1 hora
    private static final int AMPLE_BARRA = 12;
    private static final int MARGE_ESQ = 50;    // espai esquerra per les etiquetes de l'eix Y
    private static final int MARGE_DRT = 15;
    private static final int MARGE_SUP = 35;    // espai superior per el titol
    private static final int MARGE_INF = 28;    // espai inferior per les etiquetes de l'eix X

    // colors: taronja per "ara" i blau per el historic
    private static final Color COLOR_BARRA_ACTUAL = new Color(255, 140, 0);
    private static final Color COLOR_BARRA_HIST = new Color(52, 120, 200);
    private static final Color COLOR_FONS_GRAFIC = new Color(248, 249, 252);
    private static final Color COLOR_GUIA = new Color(220, 225, 235);

    // index 0 = fa 1 minut, index 59 = fa 60 minuts
    private final List<Integer> historial = new ArrayList<>();

    private int ocupacioActual = 0;
    private int maxOcupacio = 1;   // el minim es 1 per no dividir per zero mes avall

    // canviar a 5000 per la demo, a 60000 per entregar
    private static final int INTERVAL_BARRA_MS = 60_000;

    // fem servir javax.swing.Timer i no java.util.Timer perque el swing funciona directament al EDT, aixi funciona tot mes simple y net
    private Timer timerMinut;

    /**
     * Constructor de la view
     */
    public ChartView() {
        setPreferredSize(new Dimension(AMPLE_BARRA * MAX_BARRES + MARGE_ESQ + MARGE_DRT, 320));
        setBackground(Color.WHITE);

        // omplim el historial amb zeros per tenir sempre 60 barres des del principi
        for (int i = 0; i < MAX_BARRES; i++) {
            historial.add(0);
        }
    }

    /**
     * Arranca el timer que fa tick cada minut per desplacar el grafic
     */
    public void startMinuteTimer() {

        // aturem si ja n'hi havia un per no acumular
        stopMinuteTimer();

        timerMinut = new Timer(INTERVAL_BARRA_MS, e -> avançarUnMinut());
        timerMinut.start();
    }

    /**
     * Para el timer de minuts per desplaçar el gràfic
     */
    public void stopMinuteTimer() {

        if (timerMinut != null) {
            timerMinut.stop();
            //per precaucio
            timerMinut = null;
        }
    }

    // es crida cada minut i la dada actual passa a ser historica i fem shift-left
    private void avançarUnMinut() {

        if (historial.size() >= MAX_BARRES) {
            //borrem la de fa 60 min
            historial.remove(historial.size() - 1);
        }
        //inserim la nova al 0
        historial.add(0, ocupacioActual);
        recalcularMaxim();
        repaint();
    }

    /**
     * Actualitza l'ocupacio del minut actual. El controller la crida cada cop que entra o surt un vehicle,
     * aixi la barra taronja sempre mostra el valor real.
     * @param count nombre de vehicles aparcats en aquest moment
     */
    public void updateCurrentOccupancy(int count) {
        this.ocupacioActual = count;
        recalcularMaxim();
        repaint();
    }

    // busquem el valor mes alt de tot el historial per escalar l'eix Y correctament
    // el minim es 1 per evitar divisio per zero quan el parking esta completament buit
    private void recalcularMaxim() {
        maxOcupacio = Math.max(1, ocupacioActual);

        for (int i = 0; i < historial.size(); i++) {

            if (historial.get(i) > maxOcupacio) {
                maxOcupacio = historial.get(i);
            }
        }
    }

    // Swing crida aquest metode cada cop que cal redibuixar el component
    // Esta dividit en subfuncions aixi queda mes net, per la qualitat de codi
    @Override
    protected void paintComponent(Graphics g) {

        // deixem que el pare pinti el fons primer
        super.paintComponent(g);

        // necessitem Graphics2D per poder canviar el grossor de les linies amb setStroke
        Graphics2D g2 = (Graphics2D) g;

        // zona util on dibuixem (descomptem els marges)
        int amplChart = getWidth() - MARGE_ESQ - MARGE_DRT;
        int altChart = getHeight() - MARGE_SUP - MARGE_INF;

        dibuixarFons(g2, amplChart, altChart);
        dibuixarGuies(g2, amplChart, altChart);
        dibuixarEixos(g2, amplChart, altChart);
        dibuixarBarres(g2, amplChart, altChart);
        dibuixarTitol(g2, amplChart);
        dibuixarLlegenda(g2, amplChart);
    }

    private void dibuixarFons(Graphics2D g2, int amplChart, int altChart) {
        g2.setColor(COLOR_FONS_GRAFIC);
        g2.fillRect(MARGE_ESQ, MARGE_SUP, amplChart, altChart);
    }

    // linia de guia, esta al 59%
    private void dibuixarGuies(Graphics2D g2, int amplChart, int altChart) {

        int yMig = MARGE_SUP + altChart / 2;

        g2.setColor(COLOR_GUIA);
        g2.setStroke(new BasicStroke(0.8f));
        g2.drawLine(MARGE_ESQ, yMig, MARGE_ESQ + amplChart, yMig);

        // posem el valor del 50% al costat esquerre
        g2.setFont(new Font("Arial", Font.PLAIN, 9));
        g2.setColor(Color.GRAY);
        String lbl50 = String.valueOf(maxOcupacio / 2);
        g2.drawString(lbl50, MARGE_ESQ - g2.getFontMetrics().stringWidth(lbl50) - 4, yMig + 4);

        // tornem al grossor per defecte
        g2.setStroke(new BasicStroke(1f));
    }

    // els dos eixos principals i les etiquetes de maxim i 0 a l'eix Y
    private void dibuixarEixos(Graphics2D g2, int amplChart, int altChart) {

        g2.setColor(new Color(100, 100, 110));
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawLine(MARGE_ESQ, MARGE_SUP, MARGE_ESQ, MARGE_SUP + altChart);  // vertical
        g2.drawLine(MARGE_ESQ, MARGE_SUP + altChart, MARGE_ESQ + amplChart, MARGE_SUP + altChart);  // horitzontal
        g2.setStroke(new BasicStroke(1f));

        g2.setFont(new Font("Arial", Font.PLAIN, 9));
        g2.setColor(Color.GRAY);

        String lblMax = String.valueOf(maxOcupacio);
        g2.drawString(lblMax, MARGE_ESQ - g2.getFontMetrics().stringWidth(lblMax) - 4, MARGE_SUP + 4);
        g2.drawString("0", MARGE_ESQ - 12, MARGE_SUP + altChart);
    }

    // dibuixa les 60 barres de dreta a esquerra (i=0 es la barra "ara", la taronja)
    private void dibuixarBarres(Graphics2D g2, int amplChart, int altChart) {

        int totalBarres = Math.min(historial.size() + 1, MAX_BARRES);

        for (int i = 0; i < totalBarres; i++) {

            int valor;

            if (i == 0) {
                valor = ocupacioActual;
            } else {
                valor = historial.get(i - 1);
            }

            // l'alcada de la barra es proporcional al maxim de tot el historial aixi queda millor
            int altBarra = (int) ((double) valor / maxOcupacio * altChart);
            int x = MARGE_ESQ + amplChart - (i + 1) * AMPLE_BARRA;
            int y = MARGE_SUP + altChart - altBarra;

            if (i == 0) {
                g2.setColor(COLOR_BARRA_ACTUAL);
            } else {
                g2.setColor(COLOR_BARRA_HIST);
            }

            g2.fillRect(x, y, AMPLE_BARRA - 2, altBarra);

            // etiquetes de temps: "ara" a la barra actual, "-10m" "-20m"... cada 10 barres
            g2.setFont(new Font("Arial", Font.PLAIN, 9));

            g2.setColor(Color.GRAY);
            if (i == 0) {
                g2.drawString("ara", x - 1, MARGE_SUP + altChart + 14);
            } else if (i % 10 == 0) {
                String lbl = i + "m";
                g2.drawString(lbl, x - g2.getFontMetrics().stringWidth(lbl) / 2, MARGE_SUP + altChart + 14);
            }
        }
    }

    private void dibuixarTitol(Graphics2D g2, int amplChart) {
        g2.setColor(new Color(40, 40, 50));
        g2.setFont(new Font("Arial", Font.BOLD, 12));
        g2.drawString("Ocupacio ultima hora", MARGE_ESQ, MARGE_SUP - 8);
    }

    // dues cajetes de color per explicar que significa cada color de barra
    private void dibuixarLlegenda(Graphics2D g2, int amplChart) {
        int x = MARGE_ESQ + amplChart - 160;
        int y = MARGE_SUP - 8;

        g2.setColor(COLOR_BARRA_ACTUAL);
        g2.fillRect(x, y - 9, 10, 10);
        g2.setColor(new Color(60, 60, 60));
        g2.setFont(new Font("Arial", Font.PLAIN, 10));
        g2.drawString("Ara", x + 13, y);

        g2.setColor(COLOR_BARRA_HIST);
        g2.fillRect(x + 45, y - 9, 10, 10);
        g2.setColor(new Color(60, 60, 60));
        g2.drawString("Historic", x + 58, y);
    }
}
