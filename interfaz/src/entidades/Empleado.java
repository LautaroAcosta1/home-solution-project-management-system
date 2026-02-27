package entidades;

public abstract class Empleado {
    protected String nombre;
    protected int legajo;
    protected boolean disponible;
    protected int retrasos;

    public Empleado(int legajo, String nombre) {
        this.legajo = legajo;
        this.nombre = nombre;
        this.disponible = true;
        this.retrasos = 0;
    }

    public boolean estaDisponible() {
        return disponible;
    }

    public void asignar() {
        this.disponible = false;
    }

    public void liberar() {
        this.disponible = true;
    }

    public void registrarRetraso() {
        this.retrasos++;
    }

    public int obtenerRetrasos() {
        return retrasos;
    }

    public int obtenerLegajo() {
        return legajo;
    }

    public String obtenerNombre() {
        return nombre;
    }

    public abstract double obtenerValorBase(); // valor diario o equivalente (segun implementacion)
    
    public abstract String obtenerCategoria(); // null si no aplica

    // Calcula costo usando la regla de cada subclase (incluye redondeo si corresponde)
    public abstract double calcularCostoBase(double duracionDias);

    @Override
    public String toString() {
        return "Legajo " + legajo + " - " + nombre +
                " | Disponible: " + (disponible ? "Sí" : "No") +
                " | Retrasos: " + retrasos;
    }
}
