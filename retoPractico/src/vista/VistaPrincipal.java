package vista;

import com.toedter.calendar.JDateChooser;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class VistaPrincipal extends JFrame {

    // --- Componentes del Formulario ---
    public JPanel panelFormulario;
    public JLabel lblId, lblTipo, lblAula, lblFecha, lblEstado, lblDescripcion;
    public JTextField txtId, txtAula;
    public JComboBox<String> cboTipo, cboEstado;
    public JDateChooser jdcFecha; // Componente de calendario
    public JTextArea txtDescripcion;

    // --- Botones CRUD ---
    public JPanel panelBotonesCRUD;
    public JButton btnRegistrar, btnModificar, btnEliminar, btnLimpiar;

    // --- Componentes de Búsqueda y Reporte ---
    public JPanel panelBusqueda;
    public JLabel lblBuscarPor, lblBuscarValor;
    public JComboBox<String> cboBuscarPor;
    public JTextField txtBuscarValor;
    public JButton btnBuscar, btnReportePendientes, btnRecargar;

    // --- Tabla de Datos ---
    public JScrollPane scrollPaneTabla;
    public JTable tablaIncidencias;
    public DefaultTableModel modeloTabla;

    public VistaPrincipal() {
        this.setTitle("Sistema de Registro de Incidencias Técnicas");
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setSize(900, 700);
        this.setLayout(new BorderLayout()); // Layout principal

        // --- 1. Panel Superior (Formulario y Botones CRUD) ---
        JPanel panelSuperior = new JPanel(new BorderLayout());

        // --- 1.1. Formulario ---
        panelFormulario = new JPanel();
        panelFormulario.setBorder(BorderFactory.createTitledBorder("Datos de la Incidencia"));
        panelFormulario.setLayout(new GridLayout(6, 2, 10, 10)); // Grid para el formulario

        lblId = new JLabel("ID:");
        txtId = new JTextField();
        txtId.setEditable(false); // El ID no se edita manualmente

        lblTipo = new JLabel("Tipo:");
        cboTipo = new JComboBox<>(new String[]{"PC", "Proyector", "Conectividad", "Impresora", "Otro"});

        lblAula = new JLabel("Aula / Ambiente:");
        txtAula = new JTextField();

        lblFecha = new JLabel("Fecha Reporte:");
        jdcFecha = new JDateChooser(); // Instanciamos el JDateChooser
        jdcFecha.setDateFormatString("yyyy-MM-dd"); // Formato de fecha

        lblEstado = new JLabel("Estado:");
        cboEstado = new JComboBox<>(new String[]{"Pendiente", "Procesando", "Resuelto"});

        lblDescripcion = new JLabel("Descripción:");
        txtDescripcion = new JTextArea(3, 20); // 3 filas, 20 columnas

        panelFormulario.add(lblId);
        panelFormulario.add(txtId);
        panelFormulario.add(lblTipo);
        panelFormulario.add(cboTipo);
        panelFormulario.add(lblAula);
        panelFormulario.add(txtAula);
        panelFormulario.add(lblFecha);
        panelFormulario.add(jdcFecha);
        panelFormulario.add(lblEstado);
        panelFormulario.add(cboEstado);
        panelFormulario.add(lblDescripcion);
        panelFormulario.add(new JScrollPane(txtDescripcion)); // Scroll para la descripción

        // --- 1.2. Botones CRUD ---
        panelBotonesCRUD = new JPanel();
        panelBotonesCRUD.setLayout(new BoxLayout(panelBotonesCRUD, BoxLayout.Y_AXIS)); // Botones en vertical
        panelBotonesCRUD.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        btnRegistrar = new JButton("Registrar");
        btnModificar = new JButton("Modificar");
        btnEliminar = new JButton("Eliminar");
        btnLimpiar = new JButton("Limpiar Formulario");

        // Añadir espacio entre botones
        Dimension btnSize = new Dimension(150, 30);
        btnRegistrar.setPreferredSize(btnSize);
        btnModificar.setPreferredSize(btnSize);
        btnEliminar.setPreferredSize(btnSize);
        btnLimpiar.setPreferredSize(btnSize);

        panelBotonesCRUD.add(btnRegistrar);
        panelBotonesCRUD.add(javax.swing.Box.createRigidArea(new Dimension(0, 10)));
        panelBotonesCRUD.add(btnModificar);
        panelBotonesCRUD.add(javax.swing.Box.createRigidArea(new Dimension(0, 10)));
        panelBotonesCRUD.add(btnEliminar);
        panelBotonesCRUD.add(javax.swing.Box.createRigidArea(new Dimension(0, 10)));
        panelBotonesCRUD.add(btnLimpiar);

        panelSuperior.add(panelFormulario, BorderLayout.CENTER);
        panelSuperior.add(panelBotonesCRUD, BorderLayout.EAST);

        this.add(panelSuperior, BorderLayout.NORTH);

        // --- 2. Panel Central (Búsqueda y Reportes) ---
        panelBusqueda = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelBusqueda.setBorder(BorderFactory.createTitledBorder("Búsqueda y Reportes"));

        lblBuscarPor = new JLabel("Buscar por:");
        cboBuscarPor = new JComboBox<>(new String[]{"Tipo", "Aula", "Estado"});
        lblBuscarValor = new JLabel("Valor:");
        txtBuscarValor = new JTextField(15);
        btnBuscar = new JButton("Buscar");
        btnRecargar = new JButton("Recargar Tabla");
        btnReportePendientes = new JButton("Reporte Pendientes");

        panelBusqueda.add(lblBuscarPor);
        panelBusqueda.add(cboBuscarPor);
        panelBusqueda.add(lblBuscarValor);
        panelBusqueda.add(txtBuscarValor);
        panelBusqueda.add(btnBuscar);
        panelBusqueda.add(btnRecargar);
        panelBusqueda.add(btnReportePendientes);

        // --- 3. Panel Inferior (Tabla) ---
        // Combinamos búsqueda y tabla en un panel central
        JPanel panelCentral = new JPanel(new BorderLayout());
        panelCentral.add(panelBusqueda, BorderLayout.NORTH);

        // Modelo de la tabla
        modeloTabla = new DefaultTableModel();
        modeloTabla.addColumn("ID");
        modeloTabla.addColumn("Tipo");
        modeloTabla.addColumn("Aula");
        modeloTabla.addColumn("Fecha");
        modeloTabla.addColumn("Estado");
        modeloTabla.addColumn("Descripción");

        tablaIncidencias = new JTable(modeloTabla);
        scrollPaneTabla = new JScrollPane(tablaIncidencias);
        scrollPaneTabla.setBorder(BorderFactory.createTitledBorder("Listado de Incidencias"));

        panelCentral.add(scrollPaneTabla, BorderLayout.CENTER);

        this.add(panelCentral, BorderLayout.CENTER);

        this.setLocationRelativeTo(null); // Centrar en pantalla
    }

    // (Opcional) Getter para facilitar el acceso en el Controlador
    // ... puedes añadir getters para cada componente si lo prefieres ...
}