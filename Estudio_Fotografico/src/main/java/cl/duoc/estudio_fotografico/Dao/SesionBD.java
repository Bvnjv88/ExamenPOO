package cl.duoc.estudio_fotografico.Dao;

import cl.duoc.estudio_fotografico.Config.ConexionBD;
import cl.duoc.estudio_fotografico.Exception.PersistenciaException;
import cl.duoc.estudio_fotografico.Modelo.Cliente;
import cl.duoc.estudio_fotografico.Modelo.Evento;
import cl.duoc.estudio_fotografico.Modelo.Retrato;
import cl.duoc.estudio_fotografico.Modelo.Sesion;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static java.sql.Date.valueOf;

public class SesionBD implements SesionDAO {

    private final ClienteBD clienteBD;

    public SesionBD(ClienteBD clienteBD) {
        this.clienteBD = clienteBD;
    }


    private ClienteDAO clienteDAO = new ClienteBD();
    @Override
    public List<Sesion> obtenerTodos() {
        List<Sesion> sesiones = new ArrayList<>();
        String sql = "SELECT id, tipo, fecha, horas, estado, rut_cliente, tipo_fondo, fotos_editadas, cantidad_fotografos, tipo_evento FROM sesion ORDER BY id ASC";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String id = rs.getString("id");
                String tipo = rs.getString("tipo");
                LocalDate fecha = rs.getDate("fecha").toLocalDate();
                int horas = rs.getInt("horas");
                String estado = rs.getString("estado");
                String rutCliente = rs.getString("rut_cliente");
                Cliente cliente = clienteDAO.buscarRut(rutCliente);
                if ("Retrato".equals(tipo)) {
                    String fondo = rs.getString("tipo_fondo");
                    int fotos = rs.getInt("fotos_editadas");
                    Retrato retrato = new Retrato(id, horas, fecha, estado, cliente, fondo, fotos);
                    sesiones.add(retrato);
                } else if ("Evento".equals(tipo)) {
                    int fotografos = rs.getInt("cantidad_fotografos");
                    String tipo_evento = rs.getString("tipo_evento");
                    Evento evento = new Evento(id, horas, fecha, estado, cliente, fotografos, tipo_evento);
                    sesiones.add(evento);
                } else {
                    throw new SQLException("Tipo de sesion desconocido: " + tipo);
                }
            }
            return sesiones;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo listar las sesiones", e);
        }
    }

    @Override
    public void insertar(Sesion sesion) {
        String sql = "INSERT INTO sesion (id, tipo, fecha, horas, estado, rut_cliente, tipo_fondo, fotos_editadas, cantidad_fotografos, tipo_evento) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, sesion.getId());
            ps.setDate(3, valueOf(sesion.getFecha()));
            ps.setInt(4, sesion.getHoras());
            ps.setString(5, sesion.getEstado());
            ps.setString(6, sesion.getCliente().getRut());
            if (sesion instanceof Retrato retrato) {
                ps.setString(2, "Retrato");
                ps.setString(7, retrato.getFondo());
                ps.setInt(8, retrato.getFotos());
                ps.setNull(9, Types.NUMERIC);
                ps.setNull(10, Types.VARCHAR);
            } else if (sesion instanceof Evento evento) {
                ps.setString(2, "Evento");
                ps.setNull(7, Types.VARCHAR);
                ps.setNull(8, Types.NUMERIC);
                ps.setInt(9, evento.getFotografos());
                ps.setString(10, evento.getTipoEvento());
            }

            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas == 0) {
                throw new PersistenciaException("No se encontró ninguna sesión con el ID " + sesion.getId(), null);
            }


        } catch (SQLException e) {
            throw new PersistenciaException("Error al guardar la sesión " + sesion.getId() + ": " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(Sesion sesion) {
        String sql = "UPDATE sesion SET tipo = ?, fecha = ?, horas = ?, estado = ?, rut_cliente = ?, tipo_fondo = ?, fotos_editadas = ?, cantidad_fotografos = ?, tipo_evento = ? WHERE id = ?";

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(2, valueOf(sesion.getFecha()));
            ps.setInt(3, sesion.getHoras());
            ps.setString(4, sesion.getEstado());
            ps.setString(5, sesion.getCliente().getRut());
            if (sesion instanceof Retrato retrato) {
                ps.setString(1, "Retrato");
                ps.setString(6, retrato.getFondo());
                ps.setInt(7, retrato.getFotos());
                ps.setNull(8, Types.NUMERIC);
                ps.setNull(9, Types.VARCHAR);
            } else if (sesion instanceof Evento evento) {
                ps.setString(1, "Evento");
                ps.setNull(6, java.sql.Types.VARCHAR);
                ps.setNull(7, java.sql.Types.INTEGER);
                ps.setInt(8, evento.getFotografos());
                ps.setString(9, evento.getTipoEvento());
            }
            ps.setString(10, sesion.getId());
            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas == 0) {
                throw new PersistenciaException("No se encontró ninguna sesión con el ID " + sesion.getId() + " para actualizar.", null);
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar la sesión " + sesion.getId() + ": " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(String id) {
        String sql = "DELETE FROM sesion WHERE id = ?";

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, id);

            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas == 0) {
                throw new PersistenciaException("No se encontró ninguna sesión con el ID " + id + " para eliminar.", null);
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar la sesión " + id + ": " + e.getMessage(), e);
        }
    }

}
