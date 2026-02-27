package entidades;

public class EmpleadoDePlanta extends Empleado {

    private double valorDia;
    private String categoria; // INICIAL, TECNICO, EXPERTO

    public EmpleadoDePlanta(int legajo, String nombre, double valorDia, String categoria) {
        super(legajo, nombre);
        this.valorDia = valorDia;
        this.categoria = categoria;
    }

    // Se aplica 1.02 en planta:
    // costo = ceil(dias) * valorDia * 1.02
    // con ceil redondeamos hacia arriba
    
    @Override
    public double calcularCostoBase(double duracionDias) {
        double diasRedondeados = Math.ceil(duracionDias);
        return diasRedondeados * valorDia * 1.02;
    }

    @Override
    public double obtenerValorBase() {
        // valor por dia (sin multiplicador extra)
        return valorDia;
    }

    @Override
    public String obtenerCategoria() {
        return categoria;
    }

    public double obtenerValorDia() {
        return valorDia;
    }
}
