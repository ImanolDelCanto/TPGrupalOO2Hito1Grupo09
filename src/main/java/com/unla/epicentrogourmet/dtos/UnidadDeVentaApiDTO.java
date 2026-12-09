package com.unla.epicentrogourmet.dtos;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Getter;

// Una unidad de venta como la devuelve la API REST. No se devuelve la entidad:
// al pasarla a JSON recorreria todas sus relaciones (festival, staff, pedidos...).
// Nunca lleva la clave del responsable.
@Getter
@AllArgsConstructor
public class UnidadDeVentaApiDTO {

	private long idUnidad;
	private String nombreComercial;
	private String codigoUnico;
	private String tipoUnidad;        // "Food Truck" o "Puesto desarmable"
	private double superficie;
	private BigDecimal canon;         // lo calcula cada subclase: getCostoOperativo()
	private String detalle;           // patente y electricidad, o carpas y montaje
	private String festival;
	private String emailResponsable;
}
