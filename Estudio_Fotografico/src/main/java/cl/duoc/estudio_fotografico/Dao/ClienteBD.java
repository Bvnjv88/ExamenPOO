package cl.duoc.estudio_fotografico.Dao;

import cl.duoc.estudio_fotografico.Config.ConexionBD;
import cl.duoc.estudio_fotografico.Exception.PersistenciaException;
import cl.duoc.estudio_fotografico.Modelo.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteBD implements ClienteDAO {
    @Override
        public List<Cliente> obtenerTodos() {
            List<Cliente> clientes = new ArrayList<>();
            String sql = "SELECT rut, nombre, apellido, email, telefono FROM cliente ORDER BY nombre ASC";
            try(Connection con = ConexionBD.conectar();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {

                    String rut = rs.getString("rut");
                    String nombre = rs.getString("nombre");
                    String apellido = rs.getString("apellido");
                    String email = rs.getString("email");
                    String telefono = rs.getString("telefono");
                    Cliente cliente = new Cliente(rut, nombre, apellido, email, telefono);
                    clientes.add(cliente);
                }
            } catch (SQLException e){
                throw new PersistenciaException("Error en listar a los clientes. " + e.getMessage(), e);
            }
            return clientes;
    }


    @Override
    public void insertar(Cliente cliente) {
        String sql = "INSERT INTO cliente (rut, nombre, apellido, email, telefono)  VALUES (?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql);){
            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getApellido());
            ps.setString(4, cliente.getEmail());
            ps.setString(5, cliente.getTelefono());
            ps.executeUpdate();
        } catch (SQLException e){
            throw new PersistenciaException("Error al guardar al nuevo cliente. " + e.getMessage(), e);
        }
    }


    @Override
    public Cliente buscarRut(String rut) {
        String sql = "SELECT rut, nombre, apellido, email, telefono FROM cliente WHERE rut = ?";

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, rut);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Cliente(
                            rs.getString("rut"),
                            rs.getString("nombre"),
                            rs.getString("apellido"),
                            rs.getString("email"),
                            rs.getString("telefono")
                    );
                }
                return null;
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar el cliente con RUT " + rut + ": " + e.getMessage(), e);
        }
    }

}

