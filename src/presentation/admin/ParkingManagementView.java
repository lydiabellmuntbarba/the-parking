package presentation.admin;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;


/**
 * Vista per gestionar les places de parking: crear, editar i eliminar.
 * Conte un formulari per les dades de la plaça i una taula amb totes les places existents.
 * Nomes accessible per l'administrador.
 */
public class ParkingManagementView extends JPanel {

    // columnes de la taula de places
    private static final String[] COLUMNES_TAULA = {"Numero", "Pis", "Tipus", "Estat", "Reserva"};

    private final JTable taulaPlaces;

    private final DefaultTableModel modelTaula;

    // camps del formulari per crear/editar
    private final JTextField campNumero;
    private final JTextField campPis;
    private final JComboBox<String> combotipus;

    // botons d'accio
    private final JButton botoCrea;
    private final JButton botoEdita;
    private final JButton botoElimina;
    private final JButton botoNova;
    private final JButton botoTorna;

    // guardem la fila seleccionada per saber quin spot editem
    private int spotSeleccionat = -1;


    /**
     * Crea el panell de gestio de places amb el formulari i la taula d'existents.
     */
    public ParkingManagementView() {

        setLayout(new BorderLayout(10, 10));

        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // titol de la pantalla
        JLabel titol = new JLabel("Gestio de Places de Parking", SwingConstants.CENTER);
        titol.setFont(new Font("Arial", Font.BOLD, 18));
        add(titol, BorderLayout.NORTH);

        // panel central amb la taula i el formulari
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(400);
        splitPane.setResizeWeight(0.6);

        // costat esquerra: taula de places
        modelTaula = new DefaultTableModel(COLUMNES_TAULA, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        taulaPlaces = new JTable(modelTaula);
        taulaPlaces.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        taulaPlaces.getTableHeader().setReorderingAllowed(false);

        // he provat amb flowlayout pero queda millor amb border
        JScrollPane scrollTaula = new JScrollPane(taulaPlaces);
        scrollTaula.setBorder(BorderFactory.createTitledBorder("Places existents"));
        splitPane.setLeftComponent(scrollTaula);

        // costat dret: formulari
        JPanel panellFormulari = new JPanel(new GridBagLayout());
        panellFormulari.setBorder(BorderFactory.createTitledBorder("Dades de la plaça"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;

        // camp numero de placa
        gbc.gridx = 0; gbc.gridy = 0;
        panellFormulari.add(new JLabel("Numero placa:"), gbc);
        gbc.gridx = 1;
        campNumero = new JTextField(10);
        panellFormulari.add(campNumero, gbc);

        // camp pis
        gbc.gridx = 0; gbc.gridy = 1;
        panellFormulari.add(new JLabel("Pis:"), gbc);
        gbc.gridx = 1;
        campPis = new JTextField(10);
        panellFormulari.add(campPis, gbc);

        // combo de tipus de vehicle
        gbc.gridx = 0; gbc.gridy = 2;
        panellFormulari.add(new JLabel("Tipus vehicle:"), gbc);
        gbc.gridx = 1;
        combotipus = new JComboBox<>(new String[]{"CAR", "MOTORCYCLE", "LARGE_VEHICLE"});
        panellFormulari.add(combotipus, gbc);

        // separador
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        panellFormulari.add(new JSeparator(), gbc);
        gbc.gridwidth = 1;

        // fila de botons: Crear | Editar | Eliminar en horitzontal
        botoCrea = new JButton("Crear");
        botoCrea.setPreferredSize(new Dimension(90, 30));

        botoEdita = new JButton("Editar");
        botoEdita.setPreferredSize(new Dimension(90, 30));
        botoEdita.setEnabled(false);

        botoElimina = new JButton("Eliminar");
        botoElimina.setPreferredSize(new Dimension(90, 30));
        botoElimina.setEnabled(false);
        botoElimina.setForeground(Color.RED);

        JPanel panellBotons = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        panellBotons.add(botoCrea);
        panellBotons.add(botoEdita);
        panellBotons.add(botoElimina);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        panellFormulari.add(panellBotons, gbc);
        gbc.gridwidth = 1;

        // boto nova plaça per deseleccionar i tornar al mode crear
        botoNova = new JButton("Nova plaça");
        botoNova.setPreferredSize(new Dimension(210, 30));
        botoNova.setEnabled(false);
        botoNova.addActionListener(e -> netejaFormulari());

        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        gbc.insets = new Insets(4, 6, 6, 6);
        panellFormulari.add(botoNova, gbc);
        gbc.gridwidth = 1;
        gbc.insets = new Insets(6, 6, 6, 6);

        // un panel per omplir l'espai sobrant
        gbc.gridx = 0; gbc.gridy = 6; gbc.weighty = 1.0; gbc.gridwidth = 2;
        panellFormulari.add(new JPanel(), gbc);

        splitPane.setRightComponent(panellFormulari);
        add(splitPane, BorderLayout.CENTER);

        // boto de tornar enrere a baix
        JPanel panellBaix = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botoTorna = new JButton("Tornar");
        panellBaix.add(botoTorna);
        add(panellBaix, BorderLayout.SOUTH);

        // listener per la seleccio de fila a la taula
        taulaPlaces.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()) {

                int filaSeleccionada = taulaPlaces.getSelectedRow();

                if (filaSeleccionada >= 0) {

                    // omplim el formulari amb les dades de la fila seleccionada
                    spotSeleccionat = (int) modelTaula.getValueAt(filaSeleccionada, 0);
                    campNumero.setText(String.valueOf(spotSeleccionat));
                    campNumero.setEditable(false); // no podem canviar el numero al editar
                    campPis.setText(modelTaula.getValueAt(filaSeleccionada, 1).toString());
                    String tipusFila = (String) modelTaula.getValueAt(filaSeleccionada, 2);
                    combotipus.setSelectedItem(tipusFila);

                    // activem els botons d'editar, eliminar i nova plaça
                    botoEdita.setEnabled(true);
                    botoElimina.setEnabled(true);
                    botoNova.setEnabled(true);

                } else {

                    spotSeleccionat = -1;
                    campNumero.setEditable(true);
                    botoEdita.setEnabled(false);
                    botoElimina.setEnabled(false);
                    botoNova.setEnabled(false);
                }
            }
        });
    }


    /**
     * Carrega la llista de places a la taula. Format: [numberSpot, floor, type, available, reserved].
     * @param llistaPlaces llista de places a mostrar
     */
    public void carregarPlaces(List<Object[]> llistaPlaces) {
        modelTaula.setRowCount(0);

        for (Object[] dades : llistaPlaces) {
            int num = (int) dades[0];
            int pis = (int) dades[1];
            String tipus = (String) dades[2];
            boolean lliure = (boolean) dades[3];
            boolean reservada = (boolean) dades[4];

            // convertim els booleans a text per mostrar a la taula
            String estat;
            if (lliure) {
                estat = "Lliure";
            } else {
                estat = "Ocupada";
            }
            String reserva;
            if (reservada) {
                reserva = "Reservada";
            } else {
                reserva = "Disponible";
            }

            modelTaula.addRow(new Object[]{num, pis, tipus, estat, reserva});
        }
    }


    /**
     * Neteja el formulari i deselecciona la fila per tornar al mode de crear una nova placa.
     */
    public void netejaFormulari() {
        campNumero.setText("");
        campNumero.setEditable(true);
        campPis.setText("");
        combotipus.setSelectedIndex(0);
        taulaPlaces.clearSelection();
        spotSeleccionat = -1;
        botoEdita.setEnabled(false);
        botoElimina.setEnabled(false);
        botoNova.setEnabled(false);
    }


    /**
     * Retorna les dades actuals del formulari.
     * @return array {@code String[]} amb [numero, pis, tipus]
     */
    public String[] getDadesFormulari() {
        return new String[]{
            campNumero.getText().trim(),
            campPis.getText().trim(),
            (String) combotipus.getSelectedItem()
        };
    }


    /**
     * @return numero de la placa seleccionada a la taula, o {@code -1} si no n'hi ha cap
     */
    public int getSpotSeleccionat() {
        return spotSeleccionat;
    }


    // getters dels botons per que el controller pugui afegir listeners
    /** @return el {@code JButton} de crear placa */
    public JButton getBotoCrea() { return botoCrea; }
    /** @return el {@code JButton} d'editar placa */
    public JButton getBotoEdita() { return botoEdita; }
    /** @return el {@code JButton} d'eliminar placa */
    public JButton getBotoElimina() { return botoElimina; }
    /** @return el {@code JButton} de tornar enrere */
    public JButton getBotoTorna() { return botoTorna; }

}
