package cl.duoc.estudio_fotografico.Modelo;

import java.time.LocalDate;

public abstract class Sesion {

    public static final String ESTADO_AGENDADA = "Agendada";
    public static final String ESTADO_REALIZADA = "Realizada";
    public static final String ESTADO_EN_EDICION = "En Edición";
    public static final String ESTADO_ENTREGADA = "Entregada";

    private String id;
    private int horas;
    private LocalDate fecha;
    private String estado;
    private Cliente cliente;

    public Sesion(String id, int horas, LocalDate fecha, Cliente cliente){
        setId(id);
        setHoras(horas);
        setFecha(fecha);
        setCliente(cliente);
        this.estado = ESTADO_AGENDADA;
    }

    public Sesion(String id, int horas, LocalDate fecha, String estado, Cliente cliente) {
        setId(id);
        setHoras(horas);
        setFecha(fecha);
        setEstado(estado);
        setCliente(cliente);

    }

    public String getId() {
        return id;
    }

    private void setId(String id) {
        if (id == null || !id.matches("^SES-[0-9]{4}$")){
            throw new IllegalArgumentException("El id debe tener el formato SES-0001. " + id);
        }
        this.id = id;
    }

    public int getHoras() {
        return horas;
    }

    public void setHoras(int horas) {
        if (horas < 1 || horas > 10){
            throw new IllegalArgumentException("La cantidad de horas debe variar entre 1 a 10 horas.");
        }
        this.horas = horas;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        if (fecha == null){
            throw new IllegalArgumentException("Se debe ingresar una fecha valida.");
        }
        this.fecha = fecha;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if ((ESTADO_AGENDADA.equals(estado)) || (ESTADO_REALIZADA.equals(estado)) || (ESTADO_EN_EDICION.equals(estado)) || (ESTADO_ENTREGADA.equals(estado))) {
            this.estado = estado;
        } else {
            throw new IllegalArgumentException("Estado no válido: " + estado);
        }
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null){
            throw new IllegalArgumentException("Se debe asignar a un cliente. ");
        }
        this.cliente = cliente;
    }

    public abstract double calcularCosto();

    public abstract String getTipo();
}
