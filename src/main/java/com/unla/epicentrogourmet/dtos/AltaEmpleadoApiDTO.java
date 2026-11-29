package com.unla.epicentrogourmet.dtos;

import jakarta.validation.constraints.NotNull;

// El alta de un empleado por la API REST: los mismos datos y validaciones
// que el formulario de la web, mas la unidad. En la web la unidad sale de
// la sesion del responsable; la API es publica, como en el repo de la
// catedra, asi que tiene que venir en el pedido.
public class AltaEmpleadoApiDTO extends AltaEmpleadoDTO {

	@NotNull(message = "Falta el id de la unidad de venta")
	private Long idUnidad;

	public AltaEmpleadoApiDTO() {
	}

	public Long getIdUnidad() { return idUnidad; }
	public void setIdUnidad(Long idUnidad) { this.idUnidad = idUnidad; }
}