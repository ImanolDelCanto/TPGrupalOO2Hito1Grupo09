package com.unla.epicentrogourmet.services;


import java.util.List;
import java.util.Optional;
import java.math.BigDecimal;

import com.unla.epicentrogourmet.entities.UnidadDeVenta;
import com.unla.epicentrogourmet.dtos.ModificarUnidadDTO;
import com.unla.epicentrogourmet.dtos.RegistroUnidadDTO;
import com.unla.epicentrogourmet.dtos.TipoUnidad;
import com.unla.epicentrogourmet.dtos.UnidadDeVentaApiDTO;

public interface IUnidadDeVentaService {

	List<UnidadDeVenta> getAll();

	List<UnidadDeVenta> findByFestival(Long idFestival);

	Optional<UnidadDeVenta> findByResponsable(String email);

	UnidadDeVenta registrarConResponsable(RegistroUnidadDTO dto);

	// para el admin: la unidad que se edita, con su festival y su tipo
	UnidadDeVenta buscarPorId(long idUnidad);

	// los datos actuales de la unidad, para llenar el formulario de edicion
	ModificarUnidadDTO datosDe(long idUnidad);

	// guarda los cambios que hace el admin, con sus validaciones
	UnidadDeVenta modificarUnidad(ModificarUnidadDTO dto);

	// API REST :
	// Las unidades de venta de un festival, filtradas por tipo y por canon maximo.
	// tipo en null trae los dos tipos; canonMaximo en null no limita.
	List<UnidadDeVentaApiDTO> buscarParaApi(Long idFestival, TipoUnidad tipo, BigDecimal canonMaximo);

	// Registro: mismo que la web, devuelto como DTO
	UnidadDeVentaApiDTO registrarPorApi(RegistroUnidadDTO dto);

}
