package entidades;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Proyecto {

	private int numero;
	private Cliente cliente;
	private String domicilio;
	private String fechaInicio;
	private String fechaFinEstimada;
	private String fechaFinReal;
	private Map<String, Tarea> tareas; // la clave es el idTarea y el valor es el objeto Tarea
	private List<Empleado> empleadosAsignados; // guarda legajos de empleados que trabajaron en el proyecto
    private String estado;
	private double costoFinal; // para realizar en O(1) punto 11.

	 public Proyecto(Integer numero, Cliente cliente, String domicilio, String fechaInicio, String fechaFinEstimada) {
        this.numero = numero;
        this.cliente = cliente;
        this.domicilio = domicilio;
        this.fechaInicio = fechaInicio;
        this.fechaFinEstimada = fechaFinEstimada;
        this.fechaFinReal = null;
        this.tareas = new HashMap<>();
        this.empleadosAsignados = new ArrayList<>();
        this.estado = Estado.pendiente; //  usa Estado
        this.costoFinal = 0;
    }

	// agrega una nueva tarea al proyecto
	public void agregarTarea(String titulo, String descripcion, double duracionDias) {
		tareas.put(titulo, new Tarea(titulo, descripcion, duracionDias));
	}
	
	// Asigna el primer empleado disponible a la tarea indicada
    public void asignarEmpleadoLibre(String titulo, Empleado e) throws Exception {
        Tarea t = tareas.get(titulo);
        if (t == null)
            throw new IllegalArgumentException("Tarea inexistente.");

        if (t.tieneEmpleado())
            throw new Exception("La tarea ya tiene un empleado asignado.");

        t.asignarEmpleado(e);
        empleadosAsignados.add(e);
        e.asignar(); // lo marcamos como no disponible
        this.estado = Estado.activo;
    }

	// Asigna el empleado libre con menos retrasos (priorizando los sin retrasos)
    public void asignarResponsableMenosRetraso(String titulo, Map<Integer, Empleado> empleados) throws Exception {

        Tarea t = tareas.get(titulo);
        if (t == null)
            throw new IllegalArgumentException("Tarea inexistente.");

        if (t.tieneEmpleado())
            throw new Exception("La tarea ya tiene un empleado asignado.");

        // buscar empleados disponibles
        Empleado elegido = null;

        for (Empleado e : empleados.values()) {
            if (e.estaDisponible()) {
                if (elegido == null || e.obtenerRetrasos() < elegido.obtenerRetrasos()) {
                    elegido = e;
                }
            }
        }

        if (elegido == null)
            throw new Exception("No hay empleados disponibles.");

        // asignar empleado
        t.asignarEmpleado(elegido);
        elegido.asignar(); // se marca como ocupado
        empleadosAsignados.add(elegido);

        // si asignamos al menos uno, el proyecto pasa a activo
        this.estado = Estado.activo;
    }

	// registrar dias de retraso en la tarea indicada
	public void registrarRetraso(String titulo, double dias) {
	    Tarea t = tareas.get(titulo);
	    if (t == null)
	        throw new IllegalArgumentException("Tarea inexistente.");

	    t.registrarRetraso(dias);
	}
	
	public void reemplazarEmpleado(Empleado anterior, Empleado nuevo) {
	    empleadosAsignados.remove(anterior);
	    empleadosAsignados.add(nuevo);
	}

	// cambia estado a FINALIZADA, libera empleado y lo agrega al historial 
	public void finalizarTarea(String titulo) throws Exception {

	    Tarea t = tareas.get(titulo);
	    if (t == null)
	        throw new IllegalArgumentException("Tarea inexistente.");

	    if (!t.tieneEmpleado())
	        throw new Exception("La tarea no tiene empleado asignado.");

	    if (t.estaFinalizada())
	        throw new Exception("La tarea ya está finalizada.");

	    // calcula costo base segun el empleado asignado
	    Empleado emp = t.obtenerEmpleadoAsignado();
	    double costo = emp.calcularCostoBase(t.obtenerDuracionDias());

	    t.establecerCostoBase(costo);

	    // liberar empleado
	    emp.liberar();

	    // marcar como finalizada
	    t.marcarFinalizada();
	}

	// marca el proyecto como finalizado 
    public void finalizar(String fin) {
        this.fechaFinReal = fin;
        this.estado = Estado.finalizado;
    }
	
    // se libera empleado
    public void liberarEmpleados() {
        for (Empleado e : empleadosAsignados) {
            e.liberar();
        }
        empleadosAsignados.clear();
    }
	
	// reasigna empleado a una tarea determinada dentro del proyecto
    public void reasignarEmpleado(String titulo, Empleado nuevo) throws Exception {
        Tarea t = tareas.get(titulo);
        if (t == null)
            throw new IllegalArgumentException("Tarea inexistente.");

        if (t.estaFinalizada())
            throw new Exception("No se puede reasignar una tarea finalizada.");

        // liberar y remover al anterior
        Empleado anterior = t.obtenerEmpleadoAsignado();
        if (anterior != null) {
            anterior.liberar();
            empleadosAsignados.remove(anterior);
        }

        // asignar nuevo empleado
        nuevo.asignar();
        t.asignarEmpleado(nuevo);
        empleadosAsignados.add(nuevo);

        // el proyecto pasa a activo
        this.estado = Estado.activo;
    }


    
    // reasigna empleado con menos retrasos
    public void reasignarEmpleadoEficiente(String titulo, Map<Integer, Empleado> empleados) throws Exception {

        Tarea t = tareas.get(titulo);
        if (t == null)
            throw new IllegalArgumentException("Tarea inexistente.");

        if (t.estaFinalizada())
            throw new Exception("No se puede reasignar una tarea finalizada.");

        // Elegir empleado libre con menos retrasos
        Empleado elegido = null;
        for (Empleado e : empleados.values()) {
            if (e.estaDisponible()) {
                if (elegido == null || e.obtenerRetrasos() < elegido.obtenerRetrasos()) {
                    elegido = e;
                }
            }
        }

        if (elegido == null)
            throw new Exception("No hay empleados disponibles.");

        reasignarEmpleado(titulo, elegido);
    }


    
    public boolean tieneRetrasos() {
        // Si alguna tarea tiene dias de retraso = true
        for (Tarea t : tareas.values()) {
            if (t.obtenerDiasRetraso() > 0)
                return true;
        }
        
        // Si la fecha real existe y es posterior a la estimada = true
        if (fechaFinReal != null && fechaFinEstimada != null) {
            if (fechaFinReal.compareTo(fechaFinEstimada) > 0) {
                return true;
            }
        }

        return false;
    }


  
    public boolean estaFinalizado() {
    	return estado.equalsIgnoreCase(Estado.finalizado);
    }

    public boolean estaPendiente() {
        return estado.equalsIgnoreCase(Estado.pendiente);
    }

    public boolean estaActivo() {
        return estado.equalsIgnoreCase(Estado.activo);
    }

    // obtener costo base del proyecto (suma los costos ya guardados en cada tarea)
    public double obtenerCostoBaseProyecto() {
        double costo = 0;
        for (Tarea t : tareas.values()) {
            // si la tarea tiene costoBase calculado lo sumamos
            costo += t.darCostoBase();
        }
        return costo;
    }


    public List<Tupla<Integer, String>> empleadosAsignados() {
        List<Tupla<Integer, String>> lista = new ArrayList<>();
        for (Empleado e : empleadosAsignados) {
            lista.add(new Tupla<>(e.obtenerLegajo(), e.obtenerNombre()));
        }
        return lista;
    }

    public List<Tarea> tareasNoAsignadas() {
        List<Tarea> sinAsignar = new ArrayList<>();
        for (Tarea t : tareas.values()) {
            if (!t.tieneEmpleado()) {
                sinAsignar.add(t);
            }
        }
        return sinAsignar;
    }

    public List<Tarea> todasLasTareas() {
        return new ArrayList<>(tareas.values());
    }
    
    public Integer obtenerNumero() {
        return numero;
    }

    public String obtenerDomicilio() {
        return domicilio;
    }
    
    public String obtenerEstado() {
        return estado;
    }

    public Cliente obtenerCliente() {
        return cliente;
    }

    public String obtenerFechaInicio() {
        return fechaInicio;
    }

    public String obtenerFechaFinEstimada() {
        return fechaFinEstimada;
    }

    public String obtenerFechaFinReal() {
        return fechaFinReal;
    }

    public Collection<Tarea> obtenerTareas() {
        return tareas.values();
    }


    public List<Empleado> obtenerHistorialEmpleados() {
        return new ArrayList<>(empleadosAsignados);
    }


    public double obtenerCostoFinal() {
        return costoFinal;
    }
    
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Proyecto N° ").append(numero)
          .append(" - Domicilio: ").append(domicilio)
          .append("\nCliente: ").append(cliente.obtenerNombre())
          .append("\nEstado: ").append(estaFinalizado() ? "Finalizado" : "En curso")
          .append("\nTareas: ");

        for (Tarea t : tareas.values()) {
            sb.append("\n - ").append(t); 
            // devuelve solo el titulo de cada tarea
        }

        return sb.toString();
    }

}
