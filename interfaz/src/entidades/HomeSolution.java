package entidades;

import java.util.*;

public class HomeSolution implements IHomeSolution {

    private Map<Integer, Empleado> empleados;
    private Map<Integer, Proyecto> proyectos;
    private int contadorEmpleados = 0;
    private int contadorProyectos = 0;

    public HomeSolution() {
        empleados = new HashMap<>();
        proyectos = new HashMap<>();
    }

    @Override
    public void registrarEmpleado(String nombre, double valor) throws IllegalArgumentException {
        if (nombre == null || nombre.isEmpty() || valor <= 0)
            throw new IllegalArgumentException("Datos inválidos para empleado contratado");

        contadorEmpleados++;
        Empleado nuevo = new EmpleadoContratado(contadorEmpleados, nombre, valor);
        empleados.put(contadorEmpleados, nuevo);
    }

    @Override
    public void registrarEmpleado(String nombre, double valor, String categoria) throws IllegalArgumentException {
        if (nombre == null || nombre.isEmpty() || valor <= 0)
            throw new IllegalArgumentException("Datos inválidos para empleado de planta");

        if (!categoria.equalsIgnoreCase("INICIAL") &&
            !categoria.equalsIgnoreCase("TECNICO") &&
            !categoria.equalsIgnoreCase("EXPERTO")) {
            throw new IllegalArgumentException("Categoría no válida");
        }

        contadorEmpleados++;
        Empleado nuevo = new EmpleadoDePlanta(contadorEmpleados, nombre, valor, categoria.toUpperCase());
        empleados.put(contadorEmpleados, nuevo);
    }

    @Override
    public void registrarProyecto(String[] titulos, String[] descripcion, double[] dias, String domicilio, String[] cliente,
            String inicio, String fin) throws IllegalArgumentException {

        if (titulos == null || descripcion == null || dias == null || cliente == null)
            throw new IllegalArgumentException("Datos incompletos para el proyecto.");

        if (titulos.length != descripcion.length || titulos.length != dias.length)
            throw new IllegalArgumentException("Los arrays deben tener la misma longitud.");

        if (domicilio == null || domicilio.isEmpty())
            throw new IllegalArgumentException("Domicilio inválido.");

        // verificar fechas
        if (inicio.compareTo(fin) >= 0)
            throw new IllegalArgumentException("La fecha de inicio debe ser anterior a la de fin.");

        // crear el cliente
        Cliente cli = new Cliente(cliente[0], cliente[1], cliente[2]);

        // crear el proyecto
        contadorProyectos++;
        Proyecto nuevo = new Proyecto(contadorProyectos, cli, domicilio, inicio, fin);

        // agregar las tareas iniciales
        for (int i = 0; i < titulos.length; i++) {
            nuevo.agregarTarea(titulos[i], descripcion[i], dias[i]);
        }

        // guardar el proyecto en el diccionario
        proyectos.put(contadorProyectos, nuevo);
    }

    @Override
    public void asignarResponsableEnTarea(Integer numero, String titulo) throws Exception {
        Proyecto p = proyectos.get(numero);
        if (p == null)
            throw new IllegalArgumentException("Proyecto inexistente.");

        // si el proyecto está finalizado, no se puede asignar
        if (p.obtenerEstado().equalsIgnoreCase(Estado.finalizado))
            throw new IllegalArgumentException("El proyecto ya está finalizado.");

        // buscar primer empleado disponible
        Empleado empleadoLibre = null;
        for (Empleado e : empleados.values()) {
            if (e.estaDisponible()) {
                empleadoLibre = e;
                break;
            }
        }

        if (empleadoLibre == null)
            throw new Exception("No hay empleados disponibles.");

        // asignar al proyecto
        p.asignarEmpleadoLibre(titulo, empleadoLibre);
    }

    @Override
    public void asignarResponsableMenosRetraso(Integer numero, String titulo) throws Exception {
        Proyecto p = proyectos.get(numero);
        if (p == null)
            throw new IllegalArgumentException("Proyecto inexistente.");
        if (p.obtenerEstado().equalsIgnoreCase(Estado.finalizado))
            throw new IllegalArgumentException("El proyecto ya fue finalizado.");

        // Buscar empleado con menos retrasos y disponible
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

        p.asignarEmpleadoLibre(titulo, elegido);
    }

    @Override
    public void registrarRetrasoEnTarea(Integer numero, String titulo, double cantidadDias) throws IllegalArgumentException {
        Proyecto p = proyectos.get(numero);
        if (p == null)
            throw new IllegalArgumentException("Proyecto inexistente.");
        if (p.obtenerEstado().equalsIgnoreCase(Estado.finalizado))
            throw new IllegalArgumentException("El proyecto ya fue finalizado.");

        if (cantidadDias <= 0)
            throw new IllegalArgumentException("Cantidad de días inválida.");

        p.registrarRetraso(titulo, cantidadDias);
    }

    @Override
    public void agregarTareaEnProyecto(Integer numero, String titulo, String descripcion, double dias)
            throws IllegalArgumentException {
        Proyecto p = proyectos.get(numero);
        if (p == null)
            throw new IllegalArgumentException("Proyecto inexistente.");
        if (p.obtenerEstado().equalsIgnoreCase(Estado.finalizado))
            throw new IllegalArgumentException("No se puede agregar tarea a proyecto finalizado.");

        if (titulo == null || titulo.isEmpty())
            throw new IllegalArgumentException("Título inválido.");
        if (dias <= 0)
            throw new IllegalArgumentException("Duración inválida.");

        p.agregarTarea(titulo, descripcion, dias);
    }

    @Override
    public void finalizarTarea(Integer numero, String titulo) throws Exception {
        Proyecto p = proyectos.get(numero);
        if (p == null)
            throw new IllegalArgumentException("Proyecto inexistente.");
        if (p.obtenerEstado().equalsIgnoreCase(Estado.finalizado))
            throw new IllegalArgumentException("El proyecto ya fue finalizado.");

        // delegar en Proyecto (Proyecto.finalizarTarea debe liberar empleado y actualizar historial)
        p.finalizarTarea(titulo);
    }

    @Override
    public void finalizarProyecto(Integer numero, String fin) throws IllegalArgumentException {
        Proyecto p = proyectos.get(numero);
        if (p == null)
            throw new IllegalArgumentException("Proyecto inexistente.");

        // la fecha no puede ser anterior al inicio
        if (fin.compareTo(p.obtenerFechaInicio()) < 0)
            throw new IllegalArgumentException("Fecha de finalización anterior a la de inicio.");

        // la fecha no puede ser anterior a la estimada
        if (fin.compareTo(p.obtenerFechaFinEstimada()) < 0)
            throw new IllegalArgumentException("Fecha de finalización anterior a la estimada.");

        // finalizar el proyecto
        p.finalizar(fin);
        p.liberarEmpleados();
    }

    @Override
    public void reasignarEmpleadoEnProyecto(Integer numero, Integer legajo, String titulo) throws Exception {
        Proyecto p = proyectos.get(numero);
        if (p == null)
            throw new IllegalArgumentException("Proyecto inexistente.");

        if (p.obtenerEstado().equalsIgnoreCase(Estado.finalizado))
            throw new IllegalArgumentException("El proyecto está finalizado.");

        Empleado nuevo = empleados.get(legajo);
        if (nuevo == null)
            throw new IllegalArgumentException("Empleado inexistente.");

        if (!nuevo.estaDisponible())
            throw new Exception("El empleado no está disponible.");

        // Obtener la tarea
        Tarea t = null;
        for (Tarea tx : p.obtenerTareas()) {
            if (tx.obtenerTitulo().equalsIgnoreCase(titulo)) {
                t = tx;
                break;
            }
        }
        if (t == null)
            throw new IllegalArgumentException("Tarea inexistente.");

        // Debe tener un empleado asignado actualmente
        Empleado anterior = t.obtenerEmpleadoAsignado();
        if (anterior == null)
            throw new Exception("La tarea no tiene un empleado asignado.");

        // liberar anterior
        anterior.liberar();

        // marcar nuevo como no disponible
        nuevo.asignar();

        // actualizar tarea
        t.asignarEmpleado(nuevo);

        // actualizar historial del proyecto
        p.reemplazarEmpleado(anterior, nuevo);
    }


    @Override
    public void reasignarEmpleadoConMenosRetraso(Integer numero, String titulo) throws Exception {
        Proyecto p = proyectos.get(numero);
        if (p == null)
            throw new IllegalArgumentException("Proyecto inexistente.");
        if (p.obtenerEstado().equalsIgnoreCase(Estado.finalizado))
            throw new IllegalArgumentException("No se puede reasignar en proyecto finalizado.");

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

        p.reasignarEmpleado(titulo, elegido);
    }

    @Override
    public double costoProyecto(Integer numero) {
        Proyecto p = proyectos.get(numero);
        if (p == null) throw new IllegalArgumentException("Proyecto inexistente.");

        // Usar el costo que ya fue almacenado en cada tarea (p.obtenerCostoBaseProyecto())
        double costoBase = p.obtenerCostoBaseProyecto();

        // Aplicar multiplicador final: si hubo retrasos = 1.25, si no = 1.35
        if (p.tieneRetrasos()) {
            return costoBase * 1.25;
        } else {
            return costoBase * 1.35;
        }
    }

    @Override
    public List<Tupla<Integer, String>> proyectosFinalizados() {
        List<Tupla<Integer, String>> lista = new ArrayList<>();
        for (Proyecto p : proyectos.values()) {
            if (p.obtenerEstado().equalsIgnoreCase(Estado.finalizado)) {
                lista.add(new Tupla<>(p.obtenerNumero(), p.obtenerDomicilio()));
            }
        }
        return lista;
    }

    @Override
    public List<Tupla<Integer, String>> proyectosPendientes() {
        List<Tupla<Integer, String>> lista = new ArrayList<>();
        for (Proyecto p : proyectos.values()) {
            if (p.obtenerEstado().equalsIgnoreCase(Estado.pendiente)) {
                lista.add(new Tupla<>(p.obtenerNumero(), p.obtenerDomicilio()));
            }
        }
        return lista;
    }

    @Override
    public List<Tupla<Integer, String>> proyectosActivos() {
        List<Tupla<Integer, String>> lista = new ArrayList<>();
        for (Proyecto p : proyectos.values()) {
            if (p.obtenerEstado().equalsIgnoreCase(Estado.activo)) {
                lista.add(new Tupla<>(p.obtenerNumero(), p.obtenerDomicilio()));
            }
        }
        return lista;
    }

    @Override
    public Object[] empleadosNoAsignados() {
        List<Integer> libres = new ArrayList<>();
        for (Empleado e : empleados.values()) {
            if (e.estaDisponible()) libres.add(e.obtenerLegajo());
        }
        return libres.toArray();
    }

    @Override
    public boolean estaFinalizado(Integer numero) {
        Proyecto p = proyectos.get(numero);
        if (p == null) throw new IllegalArgumentException("Proyecto inexistente.");
        return p.obtenerEstado().equalsIgnoreCase(Estado.finalizado);
    }

    @Override
    public int consultarCantidadRetrasosEmpleado(Integer legajo) {
        Empleado e = empleados.get(legajo);
        if (e == null) throw new IllegalArgumentException("Empleado no registrado");
        return e.obtenerRetrasos();
    }

    @Override
    public List<Tupla<Integer, String>> empleadosAsignadosAProyecto(Integer numero) {
        Proyecto p = proyectos.get(numero);
        if (p == null) throw new IllegalArgumentException("Proyecto inexistente.");
        return p.empleadosAsignados();
    }

    @Override
    public Object[] tareasProyectoNoAsignadas(Integer numero) {
        Proyecto p = proyectos.get(numero);
        if (p == null) throw new IllegalArgumentException("Proyecto inexistente.");
        // si el proyecto esta finalizado, se espera un IllegalArgumentException
        if (p.obtenerEstado().equalsIgnoreCase(Estado.finalizado))
            throw new IllegalArgumentException("Proyecto finalizado.");
        List<Tarea> sinAsignar = p.tareasNoAsignadas();
        return sinAsignar.toArray();
    }

    @Override
    public Object[] tareasDeUnProyecto(Integer numero) {
        Proyecto p = proyectos.get(numero);
        if (p == null) throw new IllegalArgumentException("Proyecto inexistente.");
        return p.todasLasTareas().toArray();
    }

    @Override
    public String consultarDomicilioProyecto(Integer numero) {
        Proyecto p = proyectos.get(numero);
        if (p == null) throw new IllegalArgumentException("Proyecto inexistente.");
        return p.obtenerDomicilio();
    }

    @Override
    public boolean tieneRestrasos(Integer legajo) {
        Empleado e = empleados.get(legajo);
        if (e == null)
            throw new IllegalArgumentException("Empleado inexistente.");
        return e.obtenerRetrasos() > 0;
    }

    @Override
    public List<Tupla<Integer, String>> empleados() {
        List<Tupla<Integer, String>> lista = new ArrayList<>();
        for (Empleado e : empleados.values()) {
            lista.add(new Tupla<>(e.obtenerLegajo(), e.obtenerNombre()));
        }
        return lista;
    }

    @Override
    public String consultarProyecto(Integer numero) {
        Proyecto p = proyectos.get(numero);
        if (p == null) throw new IllegalArgumentException("Proyecto inexistente.");
        return p.toString();
    }

}
