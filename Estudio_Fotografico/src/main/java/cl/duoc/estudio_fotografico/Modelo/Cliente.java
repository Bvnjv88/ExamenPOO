package cl.duoc.estudio_fotografico.Modelo;

public class Cliente {

    private String rut;
    private String nombre;
    private String apellido;
    private String email;
    private String telefono;

    protected Cliente() {}

    public Cliente(String rut, String nombre, String apellido, String email, String telefono) {
        setRut(rut);
        setNombre(nombre);
        setApellido(apellido);
        setEmail(email);
        setTelefono(telefono);
    }

    public String getRut() {
        return rut;
    }

    private void setRut(String rut) {
        if(!rutValido(rut)){
            throw new IllegalArgumentException("Rut invalido, formato correcto: 12345678-9 " + rut);
        }
        this.rut = rut;
    }

    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) {
        if (apellido==null || apellido.length()==0 || apellido.trim().equals("")) {
            throw new IllegalArgumentException("El apellido no debe estar vacio: " + apellido);
        }
        this.apellido = apellido;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre==null || nombre.length()==0 || nombre.trim().equals("")){
            throw new IllegalArgumentException("El nombre no debe estar vacio: " + nombre);
        }
        this.nombre = nombre;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if (email == null || email.length()==0 || !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new IllegalArgumentException("El correo no es valido, formato aceptado: xxxx@dominio.com/cl");
        }
        this.email = email;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono==null || !telefono.matches("^[0-9]{9}$")){
            throw new IllegalArgumentException("El numero debe tener 9 digitos, no olvide anteponer el 9 a su numero: " + telefono);
        }
        this.telefono = telefono;
    }

    private boolean rutValido(String rut) {
        if (rut == null) {
            return false;
        }
        return rut.matches("^[0-9]{7,8}-[0-9kK]$");
    }

    @Override
    public String toString() {
        return "Cliente = " +
                "Rut= " + rut +
                ", Nombre= " + nombre +
                ", Apellido= " + apellido +
                ", Email= " + email +
                ", Telefono= " + telefono;
    }
}
