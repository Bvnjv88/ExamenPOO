package cl.duoc.estudio_fotografico.Modelo;

import java.time.LocalDate;

public class Retrato extends Sesion implements Editable{

    public static final String FONDO_BLANCO = "Blanco";
    public static final String FONDO_COLOR = "Color";
    public static final String FONDO_AMBIENTE = "Ambiente";
    public static final int COSTO_BASE = 5000;

    private String fondo;
    private int fotos;

    public Retrato(String id, int horas, LocalDate fecha, Cliente cliente, String fondo, int fotos) {
        super(id, horas, fecha, cliente);
        setFondo(fondo);
        setFotos(fotos);
    }

    public Retrato(String id, int horas, LocalDate fecha, String estado, Cliente cliente, String fondo, int fotos) {
        super(id, horas, fecha, estado, cliente);
        setFondo(fondo);
        setFotos(fotos);
    }

    public String getFondo() {
        return fondo;
    }

    public void setFondo(String fondo) {
        if(FONDO_BLANCO.equals(fondo) ||  FONDO_COLOR.equals(fondo) ||  FONDO_AMBIENTE.equals(fondo)){
            this.fondo = fondo;
        } else {
            throw new IllegalArgumentException("Tipo de fondo invalido (Blanco, Color, Ambiente)");
        }
    }

    public int getFotos() {
        return fotos;
    }

    public void setFotos(int fotos) {
        if (fotos < 10 || fotos > 50){
            throw new IllegalArgumentException("Para una sesion de retrato se permite una cantidad de fotos de entre 10 a 50");
        }
        this.fotos = fotos;
    }

    @Override
    public void setHoras(int horas) {
        if (horas < 1 || horas > 4){
            throw new IllegalArgumentException("Solo se aceptan entre 1 a 4 horas para la sesion de retrato");
        }
        super.setHoras(horas);
    }

    @Override
    public double calcularCosto(){
        return getHoras() * COSTO_BASE;
    }

    @Override
    public String getTipo() {
        return "Retrato";
    }

    @Override
    public String descripcion() {
        return "La sesion de retrato es con fondo: " +  getFondo() + " y se editaran " + getFotos() + " fotografias." ;
    }
}
