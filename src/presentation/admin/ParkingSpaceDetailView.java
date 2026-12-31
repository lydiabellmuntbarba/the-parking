package presentation.admin;

import javax.swing.*;
import java.awt.*;


/**
 * Dialeg que mostra la informació detallada d'una plaça concreta.
 * S'obre quan l'admin fa doble-click a una fila del dashboard. Si la plaça esta reservada,
 * mostra les dades de l'usuari que la te reservada i un botó per cancelar la reserva.
 */
public class ParkingSpaceDetailView extends JDialog {

    // etiquetes on es mostraran les dades
    private final JLabel lblNumero;
    private final JLabel lblPis;
    private final JLabel lblTipus;
    private final JLabel lblEstat;
    private final JLabel lblReserva;
    private final JLabel lblUsuariReserva;

    // panel de reserva (nomes visible si la plaça esta reservada)
    private final JPanel panellReservaInfo;

    // boto per cancelar la reserva (nomes admin, nomes si hi ha reserva)
    private final JButton botoCancellaReserva;

    // boto per tancar el dialeg
    private final JButton botoTanca;

    // guardem el numero de plaça per usar-lo al controller
    private int numberSpot;


    /**
     * Crea el dialeg de detall de plaça. Es modal respecte al frame pare.
     * @param parent frame pare per posicionar el dialeg
     */
    public ParkingSpaceDetailView(Frame parent) {
        super(parent, "Detall de la Plaça", true); // modal
        setLayout(new BorderLayout(10, 10));
        setSize(400, 350);
        setLocationRelativeTo(parent);
        setResizable(false);

        // panel principal amb totes les dades
        JPanel panellDades = new JPanel(new GridBagLayout());
        panellDades.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        // --- dades basiques de la plaça ---
        Font fontNegreta = new Font("Arial", Font.BOLD, 13);
        Font fontNormal = new Font("Arial", Font.PLAIN, 13);

        gbc.gridx = 0; gbc.gridy = 0;
        JLabel titNum = new JLabel("Numero de plaça:");
        titNum.setFont(fontNegreta);
        panellDades.add(titNum, gbc);
        gbc.gridx = 1;
        lblNumero = new JLabel("-");
        lblNumero.setFont(fontNormal);
        panellDades.add(lblNumero, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        JLabel titPis = new JLabel("Pis:");
        titPis.setFont(fontNegreta);
        panellDades.add(titPis, gbc);
        gbc.gridx = 1;
        lblPis = new JLabel("-");
        lblPis.setFont(fontNormal);
        panellDades.add(lblPis, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        JLabel titTipus = new JLabel("Tipus vehicle:");
        titTipus.setFont(fontNegreta);
        panellDades.add(titTipus, gbc);
        gbc.gridx = 1;
        lblTipus = new JLabel("-");
        lblTipus.setFont(fontNormal);
        panellDades.add(lblTipus, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        JLabel titEstat = new JLabel("Estat actual:");
        titEstat.setFont(fontNegreta);
        panellDades.add(titEstat, gbc);
        gbc.gridx = 1;
        lblEstat = new JLabel("-");
        lblEstat.setFont(fontNormal);
        panellDades.add(lblEstat, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        JLabel titReserva = new JLabel("Estat reserva:");
        titReserva.setFont(fontNegreta);
        panellDades.add(titReserva, gbc);
        gbc.gridx = 1;
        lblReserva = new JLabel("-");
        lblReserva.setFont(fontNormal);
        panellDades.add(lblReserva, gbc);

        // --- info de la reserva (si existeix) ---
        // posem el panell de reserva amb un separator
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2; gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 5, 5, 5);
        panellDades.add(new JSeparator(), gbc);
        gbc.gridwidth = 1; gbc.fill = GridBagConstraints.NONE;
        gbc.insets = new Insets(5, 5, 5, 5);

        // panel informatiu de la reserva
        panellReservaInfo = new JPanel(new GridBagLayout());
        panellReservaInfo.setVisible(false); // nomes visible si hi ha reserva
        GridBagConstraints gbcRes = new GridBagConstraints();
        gbcRes.insets = new Insets(3, 5, 3, 5);
        gbcRes.anchor = GridBagConstraints.WEST;

        gbcRes.gridx = 0; gbcRes.gridy = 0;
        JLabel titUsuari = new JLabel("Reservat per:");
        titUsuari.setFont(fontNegreta);
        panellReservaInfo.add(titUsuari, gbcRes);
        gbcRes.gridx = 1;
        lblUsuariReserva = new JLabel("-");
        lblUsuariReserva.setFont(fontNormal);
        panellReservaInfo.add(lblUsuariReserva, gbcRes);

        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2;
        panellDades.add(panellReservaInfo, gbc);

        // boto per cancelar la reserva (nomes admin)
        gbc.gridy = 7; gbc.gridwidth = 2;
        gbc.insets = new Insets(8, 5, 5, 5);
        botoCancellaReserva = new JButton("Cancel·lar Reserva");
        botoCancellaReserva.setForeground(Color.RED);
        botoCancellaReserva.setVisible(false); // nomes visible si hi ha reserva i es admin
        panellDades.add(botoCancellaReserva, gbc);

        add(panellDades, BorderLayout.CENTER);

        // boto de tancar a baix
        JPanel panellBaix = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botoTanca = new JButton("Tancar");
        botoTanca.addActionListener(e -> dispose());
        panellBaix.add(botoTanca);
        add(panellBaix, BorderLayout.SOUTH);
    }


    /**
     * Omple els labels del dialeg amb les dades de la placa.
     * @param numberSpot numero de la plaça
     * @param pis pis on es troba
     * @param tipus tipus de vehicle (CAR, MOTORCYCLE o LARGE_VEHICLE)
     * @param available true si la placa esta lliure (sense vehicle aparcat)
     * @param reserved true si la placa te una reserva activa
     */
    public void mostrarDades(int numberSpot, int pis, String tipus, boolean available, boolean reserved) {
        this.numberSpot = numberSpot;

        lblNumero.setText(String.valueOf(numberSpot));
        lblPis.setText(String.valueOf(pis));
        lblTipus.setText(tipusLegible(tipus));
        if (available) {
            lblEstat.setText("Lliure");
            lblEstat.setForeground(new Color(0, 128, 0));
        } else {
            lblEstat.setText("Ocupada");
            lblEstat.setForeground(Color.RED);
        }

        if (reserved) {
            lblReserva.setText("Reservada");
            lblReserva.setForeground(new Color(200, 100, 0));
        } else {
            lblReserva.setText("Disponible");
            lblReserva.setForeground(Color.GRAY);
        }
    }


    /**
     * Mostra la informacio de l'usuari que te la reserva. Si {@code nomUsuari} es null o buit amaga el panell.
     * @param nomUsuari nom de l'usuari que ha fet la reserva, o null si no n'hi ha
     */
    public void mostrarInfoReserva(String nomUsuari) {
        if (nomUsuari != null && !nomUsuari.isEmpty()) {
            lblUsuariReserva.setText(nomUsuari);
            panellReservaInfo.setVisible(true);
        } else {
            panellReservaInfo.setVisible(false);
        }
    }


    /**
     * Mostra o amaga el boto de cancelar reserva. Nomes hauria de ser visible per l'admin.
     * @param mostrar true per mostrar el boto, false per amagar-lo
     */
    public void mostrarBotoCancellaReserva(boolean mostrar) {
        botoCancellaReserva.setVisible(mostrar);
        // redimensionem el dialeg si cal
        pack();
        // posem una mida minima raonable
        if (getWidth() < 400) setSize(400, getHeight());
    }


    /**
     * @return el {@code JButton} de cancelar reserva
     */
    public JButton getBotoCancellaReserva() {
        return botoCancellaReserva;
    }

    /**
     * @return numero de la plaça que s'esta visualitzant en aquest dialeg
     */
    public int getNumberSpot() {
        return numberSpot;
    }


    // convertim el nom intern del tipus a quelcom mes llegible
    private String tipusLegible(String tipus) {
        if (tipus == null) return "Desconegut";
        switch (tipus) {
            case "CAR": return "Cotxe";
            case "MOTORCYCLE": return "Moto";
            case "LARGE_VEHICLE": return "Vehicle gran";
            // no se si pot arribar aqui, pero per si de cas
            default: return tipus;
        }
    }

}
