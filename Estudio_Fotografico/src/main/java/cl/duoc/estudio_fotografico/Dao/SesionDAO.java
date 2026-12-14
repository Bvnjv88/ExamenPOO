package cl.duoc.estudio_fotografico.Dao;

import cl.duoc.estudio_fotografico.Modelo.Sesion;

import java.util.List;

public interface SesionDAO {

    List<Sesion> obtenerTodos();

    void insertar(Sesion sesion);

    void actualizar(Sesion sesion);

    void eliminar(String id);
}
