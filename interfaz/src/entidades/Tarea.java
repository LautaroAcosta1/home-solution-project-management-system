package entidades;

public class Tarea {

    private String titulo;
    private String descripcion;
    private double duracionDias;
    private double diasRetraso;
    private Empleado empleadoAsignado;
    private String estado;
    private double costoBase;

    public Tarea(String titulo, String descripcion, double duracionDias) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.duracionDias = duracionDias;
        this.diasRetraso = 0;
        this.empleadoAsignado = null;
        this.estado = Estado.pendiente;
        this.costoBase = 0;
    }

    public void asignarEmpleado(Empleado e) {
        this.empleadoAsignado = e;
        // calcular y almacenar el costo base en el momento de la asignacion
        this.costoBase = e.calcularCostoBase(duracionDias);
    }

    public boolean tieneEmpleado() {
        return empleadoAsignado != null;
    }

    public void registrarRetraso(double dias) {
        this.diasRetraso += dias;
        if (empleadoAsignado != null) {
            empleadoAsignado.registrarRetraso();
        }
    }

    public void finalizarTarea() {
        this.estado = Estado.finalizado;
        if (empleadoAsignado != null) {
            empleadoAsignado.liberar();
        }
    }

    public boolean estaFinalizada() {
        return Estado.finalizado.equalsIgnoreCase(estado);
    }

    public void calcularCostoBase() {
        if (empleadoAsignado != null) {
            this.costoBase = empleadoAsignado.calcularCostoBase(duracionDias);
        }
    }

    public double obtenerDuracionDias() {
        return duracionDias;
    }

    public Empleado obtenerEmpleadoAsignado() {
        return empleadoAsignado;
    }

    public String obtenerTitulo() {
        return titulo;
    }

    public double darCostoBase() {
        return costoBase;
    }

    public double obtenerDiasRetraso() {
        return diasRetraso;
    }

    public void establecerCostoBase(double costo) {
        this.costoBase = costo;
    }

    public void marcarFinalizada() {
        finalizarTarea();
    }

    @Override
    public String toString() {
        return titulo;
    }
}
