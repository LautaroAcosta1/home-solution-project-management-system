package entidades;

public class Cliente {

    private String nombre;
    private String telefono;
    private String email;

    public Cliente(String nombre, String telefono, String email) {
        this.nombre = nombre;
        this.telefono = telefono;
        this.email = email;
    }

    public String obtenerNombre() {
        return nombre;
    }

    public String obtenerTelefono() {
        return telefono;
    }

    public String obtenerEmail() {
        return email;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Cliente: ").append(nombre);
        if (telefono != null && !telefono.isEmpty()) {
            sb.append(" - Tel: ").append(telefono);
        }
        if (email != null && !email.isEmpty()) {
            sb.append(" - Email: ").append(email);
        }
        return sb.toString();
    }
}
