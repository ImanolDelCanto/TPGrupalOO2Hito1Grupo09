package com.unla.epicentrogourmet.repositories;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.unla.epicentrogourmet.entities.Personal;

@Repository("personalRepository")
public interface IPersonalRepository extends JpaRepository<Personal, Long> {

	// el empleado que corresponde al usuario logueado
	public abstract Optional<Personal> findByUsuarioEmail(String email);

	public abstract List<Personal> findAllByUsuarioEmail(String email);

	public abstract Optional<Personal> findByDni(String dni);

	// El staff activo de una unidad, filtrando por apellido. Con apellido
	// vacio el LIKE '%%' los trae a todos, asi que el listado sin filtros
	// es el mismo metodo: no hacen falta dos consultas.
	// El "UsuarioActivoTrue" es la baja logica: los eliminados no vuelven.
	public abstract List<Personal> findByUnidadIdUnidadAndUsuarioActivoTrueAndApellidoContainingIgnoreCaseOrderByApellidoAsc(
			Long idUnidad, String apellido);

	// La misma busqueda pero de a una pagina. Es un metodo NUEVO, no un cambio.
	public abstract Page<Personal> findByUnidadIdUnidadAndUsuarioActivoTrueAndApellidoContainingIgnoreCaseOrderByApellidoAsc(
			Long idUnidad, String apellido, Pageable pageable);

	// La busqueda de la API REST: el staff activo de una unidad que ingreso,
	// como tarde, en fechaLimite. "Antiguedad minima N" es "ingreso antes de
	// hoy menos N anios", asi que el filtro lo hace la base.
	public abstract List<Personal> findByUnidadIdUnidadAndUsuarioActivoTrueAndFechaIngresoLessThanEqualOrderByApellidoAsc(
			Long idUnidad, LocalDate fechaLimite);

	// los dados de baja de esa unidad
	public abstract List<Personal> findByUnidadIdUnidadAndUsuarioActivoFalseOrderByApellidoAsc(Long idUnidad);
}