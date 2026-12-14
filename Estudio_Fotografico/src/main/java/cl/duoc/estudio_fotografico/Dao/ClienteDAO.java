package cl.duoc.estudio_fotografico.Dao;

import cl.duoc.estudio_fotografico.Modelo.Cliente;

import java.util.List;

public interface ClienteDAO {

    List<Cliente> obtenerTodos();

    void insertar(Cliente cliente);

    Cliente buscarRut(String rut);
}
