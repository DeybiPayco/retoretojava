package modelo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

public class IncidenciaDAO {

    Conexion conectar = new Conexion();
    Connection con;
    PreparedStatement ps;
    ResultSet rs;

    // 1. Método para LISTAR (READ)
    public List<Incidencia> listarIncidencias() {
        List<Incidencia> lista = new ArrayList<>();
        String sql = "SELECT * FROM incidencia ORDER BY fecha DESC";
        try {
            con = conectar.getConexion();
            ps = con.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                Incidencia inc = new Incidencia();
                inc.setId(rs.getInt("id"));
                inc.setTipo(rs.getString("tipo"));
                inc.setAula(rs.getString("aula"));
                inc.setFecha(rs.getDate("fecha"));
                inc.setEstado(rs.getString("estado"));
                inc.setDescripcion(rs.getString("descripcion"));
                lista.add(inc);
            }
        } catch (SQLException e) {
            System.err.println("Error al listar incidencias: " + e);
        } finally {
            cerrarRecursos();
        }
        return lista;
    }

    // 2. Método para REGISTRAR (CREATE)
    public boolean registrarIncidencia(Incidencia inc) {
        String sql = "INSERT INTO incidencia (tipo, aula, fecha, estado, descripcion) VALUES (?, ?, ?, ?, ?)";
        try {
            con = conectar.getConexion();
            ps = con.prepareStatement(sql);
            ps.setString(1, inc.getTipo());
            ps.setString(2, inc.getAula());
            // Convertir java.util.Date a java.sql.Date
            ps.setDate(3, new java.sql.Date(inc.getFecha().getTime()));
            ps.setString(4, inc.getEstado());
            ps.setString(5, inc.getDescripcion());

            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Error al registrar incidencia: " + e);
            return false;
        } finally {
            cerrarRecursos();
        }
    }

    // 3. Método para MODIFICAR (UPDATE)
    public boolean modificarIncidencia(Incidencia inc) {
        String sql = "UPDATE incidencia SET tipo=?, aula=?, fecha=?, estado=?, descripcion=? WHERE id=?";
        try {
            con = conectar.getConexion();
            ps = con.prepareStatement(sql);
            ps.setString(1, inc.getTipo());
            ps.setString(2, inc.getAula());
            ps.setDate(3, new java.sql.Date(inc.getFecha().getTime()));
            ps.setString(4, inc.getEstado());
            ps.setString(5, inc.getDescripcion());
            ps.setInt(6, inc.getId());

            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Error al modificar incidencia: " + e);
            return false;
        } finally {
            cerrarRecursos();
        }
    }

    // 4. Método para ELIMINAR (DELETE)
    public boolean eliminarIncidencia(int id) {
        String sql = "DELETE FROM incidencia WHERE id=?";
        try {
            con = conectar.getConexion();
            ps = con.prepareStatement(sql);
            ps.setInt(1, id);

            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Error al eliminar incidencia: " + e);
            return false;
        } finally {
            cerrarRecursos();
        }
    }

    // 5. Método para BUSCAR
    public List<Incidencia> buscarIncidencias(String campo, String valor) {
        List<Incidencia> lista = new ArrayList<>();
        // Prevenir inyección SQL validando el campo
        String campoSql = "";
        switch (campo) {
            case "Tipo":
                campoSql = "tipo";
                break;
            case "Aula":
                campoSql = "aula";
                break;
            case "Estado":
                campoSql = "estado";
                break;
            default:
                return lista; // Si el campo no es válido, retorna lista vacía
        }

        String sql = "SELECT * FROM incidencia WHERE " + campoSql + " LIKE ?";

        try {
            con = conectar.getConexion();
            ps = con.prepareStatement(sql);
            ps.setString(1, "%" + valor + "%"); // Búsqueda flexible con LIKE

            rs = ps.executeQuery();
            while (rs.next()) {
                Incidencia inc = new Incidencia();
                inc.setId(rs.getInt("id"));
                inc.setTipo(rs.getString("tipo"));
                inc.setAula(rs.getString("aula"));
                inc.setFecha(rs.getDate("fecha"));
                inc.setEstado(rs.getString("estado"));
                inc.setDescripcion(rs.getString("descripcion"));
                lista.add(inc);
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar incidencias: " + e);
        } finally {
            cerrarRecursos();
        }
        return lista;
    }

    // 6. Método para REPORTE (Incidencias Pendientes)
    public List<Incidencia> reportePendientes() {
        List<Incidencia> lista = new ArrayList<>();
        String sql = "SELECT * FROM incidencia WHERE estado = 'Pendiente' ORDER BY fecha";
        try {
            con = conectar.getConexion();
            ps = con.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                Incidencia inc = new Incidencia();
                inc.setId(rs.getInt("id"));
                inc.setTipo(rs.getString("tipo"));
                inc.setAula(rs.getString("aula"));
                inc.setFecha(rs.getDate("fecha"));
                inc.setEstado(rs.getString("estado"));
                inc.setDescripcion(rs.getString("descripcion"));
                lista.add(inc);
            }
        } catch (SQLException e) {
            System.err.println("Error al generar reporte de pendientes: " + e);
        } finally {
            cerrarRecursos();
        }
        return lista;
    }

    // Método utilitario para cerrar PreparedStatement y ResultSet
    private void cerrarRecursos() {
        try {
            if (rs != null) rs.close();
            if (ps != null) ps.close();
            // Dejamos la conexión abierta si la gestiona la clase Conexion
            // (Si usamos un pool de conexiones, esto sería diferente)
            if (con != null) con.close();
        } catch (SQLException e) {
            System.err.println("Error al cerrar recursos: " + e);
        }
    }
}