package cl.duoc.estudio_fotografico.Repository;

import cl.duoc.estudio_fotografico.Dao.ClienteDAO;
import cl.duoc.estudio_fotografico.Dao.SesionDAO;
import cl.duoc.estudio_fotografico.Modelo.Cliente;
import cl.duoc.estudio_fotografico.Modelo.Sesion;

import java.util.ArrayList;
import java.util.List;

public class SesionRepository {
    private final SesionDAO sesionDAO;
    private final ClienteDAO clienteDAO;
    private final List<Sesion> sesiones;

    public SesionRepository(SesionDAO sesionDAO, ClienteDAO clienteDAO) {
        this.sesionDAO = sesionDAO;
        this.clienteDAO = clienteDAO;
        this.sesiones = new ArrayList<>(sesionDAO.obtenerTodos());
    }

    public List<Sesion> obtenerTodas() {
        return sesiones;
    }

    public List<Cliente> obtenerClientes() {
        return clienteDAO.obtenerTodos();
    }

    public void registrarCliente(Cliente c) {
        if (c == null) {
            throw new IllegalArgumentException("El cliente no puede ser nulo.");
        }
        if (clienteDAO.buscarRut(c.getRut()) != null) {
            throw new IllegalArgumentException("Ya existe un cliente con ese RUT (" + c.getRut() + ").");
        }
        clienteDAO.insertar(c);
    }

    public void registrar(Sesion s) {
        if (s == null) {
            throw new IllegalArgumentException("La sesión no puede ser nula.");
        }

        for (Sesion existente : sesiones) {
            if (existente.getId().equalsIgnoreCase(s.getId())) {
                throw new IllegalArgumentException("Ya existe una sesión registrada con el ID " + s.getId() + ".");
            }
        }

        int contadorSesionesCliente = 0;
        String rutClienteNuevo = s.getCliente().getRut();

        for (Sesion existente : sesiones) {
            if (existente.getCliente().getRut().equals(rutClienteNuevo)) {
                contadorSesionesCliente++;
            }
        }

        if (contadorSesionesCliente >= 5) {
            throw new IllegalArgumentException(
                    "El cliente con RUT " + rutClienteNuevo + " ya alcanzó el límite máximo de 5 sesiones permitidas."
            );
        }
        if (clienteDAO.buscarRut(rutClienteNuevo) == null) {
            clienteDAO.insertar(s.getCliente());
        }
        sesionDAO.insertar(s);
        sesiones.add(s);
    }

    public void actualizar(Sesion s) {
        if (s == null) {
            throw new IllegalArgumentException("La sesión a actualizar no puede ser nula.");
        }
        sesionDAO.actualizar(s);
        for (int i = 0; i < sesiones.size(); i++) {
            if (sesiones.get(i).getId().equals(s.getId())) {
                sesiones.set(i, s);
                break;
            }
        }
    }

    public void eliminar(String id) {
        sesionDAO.eliminar(id);
        sesiones.removeIf(sesion -> sesion.getId().equals(id));
    }

    public List<Sesion> buscar() {
        return new ArrayList<>(sesiones);
    }

    public List<Sesion> buscar(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            return buscar();
        }

        String filtro = texto.trim().toLowerCase();
        List<Sesion> resultados = new ArrayList<>();

        for (Sesion s : sesiones) {
            Cliente c = s.getCliente();
            boolean coincideId = s.getId().toLowerCase().contains(filtro);
            boolean coincideRut = c.getRut().toLowerCase().contains(filtro);
            boolean coincideNombre = c.getNombre().toLowerCase().contains(filtro);
            boolean coincideApellido = c.getApellido().toLowerCase().contains(filtro);

            if (coincideId || coincideRut || coincideNombre || coincideApellido) {
                resultados.add(s);
            }
        }

        return resultados;
    }
}
