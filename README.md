# HomeSolution – Sistema de Gestión de Proyectos

## Descripción

HomeSolution es un sistema de gestión desarrollado en Java para la administración de proyectos, tareas y empleados dentro de una empresa de servicios.

El proyecto fue diseñado aplicando principios sólidos de Programación Orientada a Objetos (POO), modelado de dominio y análisis formal de complejidad, priorizando claridad arquitectónica y eficiencia en operaciones clave.

El sistema permite gestionar distintos tipos de empleados, asignaciones de tareas, control de retrasos, cálculo de costos y consulta eficiente del estado de los proyectos.

---

## Objetivos del Proyecto

- Modelar correctamente un dominio con reglas de negocio complejas.
- Aplicar herencia, polimorfismo y abstracción.
- Garantizar eficiencia en operaciones específicas (O(1)).
- Implementar estructuras de datos adecuadas según los requerimientos.
- Mantener un diseño extensible ante futuros cambios.

---

## Arquitectura y Modelado

El sistema está estructurado en torno a las siguientes entidades principales:

- `HomeSolution`
- `Proyecto`
- `Tarea`
- `Empleado`
- Distintos tipos de empleados (Contratado y Planta Permanente)
- Estados de proyecto y tarea

Se aplicaron:

- Clases abstractas
- Interfaces
- Sobreescritura de métodos
- Excepciones personalizadas
- Separación de responsabilidades
- Uso eficiente de colecciones (ArrayList, HashMap, etc.)

---

## Funcionalidades Principales

- Registrar empleados
- Registrar proyectos
- Asignar empleados a tareas
- Asignar empleado con menor cantidad de retrasos
- Reasignar empleados en tiempo O(1)
- Registrar retrasos en tareas
- Agregar tareas a proyectos en curso
- Finalizar tareas y proyectos
- Calcular costo total del proyecto según reglas de negocio
- Consultar proyectos finalizados, activos y pendientes
- Consultar historial de empleados y retrasos

---

## Consideraciones de Complejidad

El diseño contempla restricciones de eficiencia específicas:

- Reasignación de empleados en O(1)
- Consulta rápida del estado de proyectos
- Selección optimizada de empleados según historial de retrasos

La complejidad fue justificada formalmente mediante análisis con álgebra de órdenes.

---

## Testing

El sistema fue validado mediante pruebas unitarias con JUnit y ejecuta correctamente junto con un cliente de prueba.

---

## Tecnologías Utilizadas

- Java
- Java Collections Framework
- JUnit

---

## Posibles Mejoras Futuras

- Persistencia en base de datos
- API REST con Spring Boot
- Sistema de autenticación

---

## Autor

Lautaro Fernando Acosta
