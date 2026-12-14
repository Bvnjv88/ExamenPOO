package cl.duoc.estudio_fotografico.Modelo;

import java.time.LocalDate;

public class Evento extends Sesion implements Editable{

    public static final String TIPO_CUMPLEANIOS = "Cumpleaños";
    public static final String TIPO_MATRIMONIO = "Matrimonio";
    public static final String TIPO_CORPORATIVO = "Corporativo";
    public static final int COSTO_BASE = 20000;

    private int fotografos;
    private String tipoEvento;

    public Evento(String id, int horas, LocalDate fecha, Cliente cliente, int fotografos, String tipoEvento) {
        super(id, horas, fecha, cliente);
        setFotografos(fotografos);
        setTipoEvento(tipoEvento);
    }

    public Evento(String id, int horas, LocalDate fecha, String estado, Cliente cliente, int fotografos, String tipoEvento) {
        super(id, horas, fecha, estado, cliente);
        setFotografos(fotografos);
        setTipoEvento(tipoEvento);
    }

    public int getFotografos() {
        return fotografos;
    }

    public void setFotografos(int fotografos) {
        if (fotografos < 1 || fotografos > 3) {
            throw new IllegalArgumentException("Se pude asignar como minimo 1 fotografo y un maximo de 3.");
        }
        this.fotografos = fotografos;
    }

    public String getTipoEvento() {
        return tipoEvento;
    }

    public void setTipoEvento(String tipoEvento) {
        if(TIPO_CUMPLEANIOS.equals(tipoEvento) || TIPO_MATRIMONIO.equals(tipoEvento) || TIPO_CORPORATIVO.equals(tipoEvento)){
            this.tipoEvento = tipoEvento;
        } else {
            throw new IllegalArgumentException("Tipo de evento invalido (Cumpleaños,  Matrimonio, Corporativo)");
        }
    }

    @Override
    public void setHoras(int horas) {
        if (horas < 5 || horas > 10){
            throw new IllegalArgumentException("Solo se aceptan entre 5 a 10 horas para un evento.");
        }
        super.setHoras(horas);
    }

    @Override
    public double calcularCosto(){
        return (getHoras() * COSTO_BASE) * getFotografos();
    }

    @Override
    public String getTipo() {
        return "Evento";
    }

    @Override
    public String descripcion() {
        return "El evento a cubrir es de tipo: " +  getTipoEvento() + " y se solicitaron " + getFotografos() + " fotografos." ;
    }
}
