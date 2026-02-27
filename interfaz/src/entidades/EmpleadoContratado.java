package entidades;

public class EmpleadoContratado extends Empleado {

    private double valorHora;

    public EmpleadoContratado(int legajo, String nombre, double valorHora) {
        super(legajo, nombre);
        this.valorHora = valorHora;
    }


    // redondeamos los dias:
    // costo = ceil(dias) * valorHora * 8
    // con ceil redondeamos hacia arriba
    
    @Override
    public double calcularCostoBase(double duracionDias) {
        double diasRedondeados = Math.ceil(duracionDias);
        return diasRedondeados * valorHora * 8.0;
    }

    @Override
    public double obtenerValorBase() {
        // valor diario equivalente (8 horas)
        return valorHora * 8.0;
    }

    @Override
    public String obtenerCategoria() {
        return null; // contratado no tiene categoria de planta
    }

    public double obtenerValorHora() {
        return valorHora;
    }
}
