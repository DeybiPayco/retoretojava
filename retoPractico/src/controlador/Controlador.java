package controlador;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Date;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import modelo.Incidencia;
import modelo.IncidenciaDAO;
import vista.VistaPrincipal;

public class Controlador implements ActionListener {

    private final IncidenciaDAO dao;
    private final VistaPrincipal vista;

    public Controlador(IncidenciaDAO dao, VistaPrincipal vista) {
        this.dao = dao;
        this.vista = vista;

        // Registrar los listeners para los botones
        this.vista.btnRegistrar.addActionListener(this);
        this.vista.btnModificar.addActionListener(this);
        this.vista.btnEliminar.addActionListener(this);
        this.vista.btnLimpiar.addActionListener(this);
        this.vista.btnBuscar.addActionListener(this);
        this.vista.btnReportePendientes.addActionListener(this);
        this.vista.btnRecargar.addActionListener(this);

        // Listener para la tabla (cuando se hace clic en una fila)
        this.vista.tablaIncidencias.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                cargarDatosFormulario(e);
            }
        });

        // Cargar la tabla al iniciar
        actualizarTabla();
    }

    // Método principal que maneja los eventos de los botones
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == vista.btnRegistrar) {
            registrar();
        } else if (e.getSource() == vista.btnModificar) {
            modificar();
        } else if (e.getSource() == vista.btnEliminar) {
            eliminar();
        } else if (e.getSource() == vista.btnLimpiar) {
            limpiarFormulario();
        } else if (e.getSource() == vista.btnBuscar) {
            buscar();
        } else if (e.getSource() == vista.btnReportePendientes) {
            generarReportePendientes();
        } else if (e.getSource() == vista.btnRecargar) {
            actualizarTabla(); // Recarga la tabla completa
        }
    }

    // --- MÉTODOS DE ACCIÓN ---

    private void registrar() {
        if (!validarCampos()) {
            return;
        }

        Incidencia inc = new Incidencia();
        inc.setTipo(vista.cboTipo.getSelectedItem().toString());
        inc.setAula(vista.txtAula.getText());
        inc.setFecha(vista.jdcFecha.getDate());
        inc.setEstado(vista.cboEstado.getSelectedItem().toString());
        inc.setDescripcion(vista.txtDescripcion.getText());

        if (dao.registrarIncidencia(inc)) {
            JOptionPane.showMessageDialog(vista, "Incidencia registrada exitosamente.");
            actualizarTabla();
            limpiarFormulario();
        } else {
            JOptionPane.showMessageDialog(vista, "Error al registrar la incidencia.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void modificar() {
        if (vista.txtId.getText().isEmpty()) {
            JOptionPane.showMessageDialog(vista, "Debe seleccionar una incidencia de la tabla.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!validarCampos()) {
            return;
        }

        Incidencia inc = new Incidencia();
        inc.setId(Integer.parseInt(vista.txtId.getText()));
        inc.setTipo(vista.cboTipo.getSelectedItem().toString());
        inc.setAula(vista.txtAula.getText());
        inc.setFecha(vista.jdcFecha.getDate());
        inc.setEstado(vista.cboEstado.getSelectedItem().toString());
        inc.setDescripcion(vista.txtDescripcion.getText());

        if (dao.modificarIncidencia(inc)) {
            JOptionPane.showMessageDialog(vista, "Incidencia modificada exitosamente.");
            actualizarTabla();
            limpiarFormulario();
        } else {
            JOptionPane.showMessageDialog(vista, "Error al modificar la incidencia.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminar() {
        if (vista.txtId.getText().isEmpty()) {
            JOptionPane.showMessageDialog(vista, "Debe seleccionar una incidencia de la tabla.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int id = Integer.parseInt(vista.txtId.getText());
        int confirm = JOptionPane.showConfirmDialog(vista, "¿Está seguro de que desea eliminar la incidencia ID " + id + "?", "Confirmar Eliminación", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            if (dao.eliminarIncidencia(id)) {
                JOptionPane.showMessageDialog(vista, "Incidencia eliminada exitosamente.");
                actualizarTabla();
                limpiarFormulario();
            } else {
                JOptionPane.showMessageDialog(vista, "Error al eliminar la incidencia.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void buscar() {
        String campo = vista.cboBuscarPor.getSelectedItem().toString();
        String valor = vista.txtBuscarValor.getText();

        if (valor.trim().isEmpty()) {
            JOptionPane.showMessageDialog(vista, "Debe ingresar un valor para buscar.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }

        List<Incidencia> resultados = dao.buscarIncidencias(campo, valor);
        if (resultados.isEmpty()) {
            JOptionPane.showMessageDialog(vista, "No se encontraron coincidencias.");
        }

        cargarTabla(resultados); // Carga la tabla solo con los resultados
    }

    private void generarReportePendientes() {
        List<Incidencia> pendientes = dao.reportePendientes();
        if (pendientes.isEmpty()) {
            JOptionPane.showMessageDialog(vista, "No hay incidencias pendientes.");
        }
        cargarTabla(pendientes); // Carga la tabla solo con pendientes
        JOptionPane.showMessageDialog(vista, "Mostrando reporte de incidencias pendientes.", "Reporte", JOptionPane.INFORMATION_MESSAGE);
    }

    // --- MÉTODOS AUXILIARES ---

    // Carga los datos de la fila seleccionada en el formulario
    private void cargarDatosFormulario(MouseEvent e) {
        JTable tabla = (JTable) e.getSource();
        int fila = tabla.rowAtPoint(e.getPoint());
        if (fila < 0) return; // Se hizo clic fuera de una fila

        // Obtener datos del modelo de la tabla
        vista.txtId.setText(tabla.getValueAt(fila, 0).toString());
        vista.cboTipo.setSelectedItem(tabla.getValueAt(fila, 1).toString());
        vista.txtAula.setText(tabla.getValueAt(fila, 2).toString());

        // Convertir la fecha (que puede ser String o Date) a Date
        try {
            Date fecha = (Date) tabla.getValueAt(fila, 3);
            vista.jdcFecha.setDate(fecha);
        } catch (Exception ex) {
            // Manejo por si la fecha viene en formato incorrecto (aunque no debería)
            System.err.println("Error al parsear fecha: " + ex.getMessage());
            vista.jdcFecha.setDate(null);
        }

        vista.cboEstado.setSelectedItem(tabla.getValueAt(fila, 4).toString());
        vista.txtDescripcion.setText(tabla.getValueAt(fila, 5).toString());
    }

    // Limpia los campos del formulario
    private void limpiarFormulario() {
        vista.txtId.setText("");
        vista.cboTipo.setSelectedIndex(0);
        vista.txtAula.setText("");
        vista.jdcFecha.setDate(null); // Limpiar el JDateChooser
        vista.cboEstado.setSelectedIndex(0);
        vista.txtDescripcion.setText("");
        vista.tablaIncidencias.clearSelection();
    }

    // Valida que los campos obligatorios no estén vacíos
    private boolean validarCampos() {
        if (vista.txtAula.getText().trim().isEmpty() ||
                vista.jdcFecha.getDate() == null ||
                vista.txtDescripcion.getText().trim().isEmpty())
        {
            JOptionPane.showMessageDialog(vista, "Los campos Aula, Fecha y Descripción son obligatorios.", "Campos Vacíos", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    // Recarga la tabla con TODOS los datos de la BD
    private void actualizarTabla() {
        List<Incidencia> lista = dao.listarIncidencias();
        cargarTabla(lista);
    }

    // Método genérico para cargar cualquier lista de incidencias en la tabla
    private void cargarTabla(List<Incidencia> lista) {
        DefaultTableModel model = (DefaultTableModel) vista.tablaIncidencias.getModel();
        model.setRowCount(0); // Limpiar la tabla

        for (Incidencia inc : lista) {
            Object[] fila = new Object[6];
            fila[0] = inc.getId();
            fila[1] = inc.getTipo();
            fila[2] = inc.getAula();
            fila[3] = inc.getFecha();
            fila[4] = inc.getEstado();
            fila[5] = inc.getDescripcion();
            model.addRow(fila);
        }
    }
}