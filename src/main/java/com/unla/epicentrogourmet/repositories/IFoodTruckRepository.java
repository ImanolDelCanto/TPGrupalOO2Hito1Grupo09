package com.unla.epicentrogourmet.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.unla.epicentrogourmet.entities.FoodTruck;

// Las consultas propias de los Food Trucks. La patente es de la subclase
// (no de UnidadDeVenta), por eso tiene su repositorio.
@Repository("foodTruckRepository")
public interface IFoodTruckRepository extends JpaRepository<FoodTruck, Long> {

	// Verifica si existe un Food Tuck con esa patente. En la base la patente es unica
	public abstract boolean existsByPatente(String patente);

	// Verifica si existe un Food Tuck con esa patente, sin contar a una unidad: para la edicion, asi no choca consigo misma
	public abstract boolean existsByPatenteAndIdUnidadNot(String patente, long idUnidad);
}