package com.unla.epicentrogourmet.services;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.unla.epicentrogourmet.dtos.AltaEmpleadoApiDTO;
import com.unla.epicentrogourmet.dtos.AltaEmpleadoDTO;
import com.unla.epicentrogourmet.dtos.EmpleadoDeStaffDTO;
import com.unla.epicentrogourmet.dtos.ModificarEmpleadoDTO;
import com.unla.epicentrogourmet.dtos.TipoPersonal;
import com.unla.epicentrogourmet.entities.Personal;

public interface IPersonalService {

	// El staff activo de la unidad del responsable, filtrado por apellido y
	// por puesto. Sin filtros (apellido vacio y tipo en null) es el listado
	// completo: es el mismo metodo.
	Page<EmpleadoDeStaffDTO> buscarEnStaff(String emailResponsable, String apellido, TipoPersonal tipo,
			Pageable pageable);

	// los que estan dados de baja en esa misma unidad
	List<EmpleadoDeStaffDTO> bajasDeResponsable(String emailResponsable);

	// Da de alta un empleado en la unidad del responsable. Si el DNI ya existe
	// dado de baja, NO crea otro: reactiva el que estaba.
	Personal altaEmpleado(String emailResponsable, AltaEmpleadoDTO dto);

	// los datos actuales de un empleado, para prellenar el formulario
	ModificarEmpleadoDTO datosDe(String emailResponsable, long idPersonal);

	Personal modificarEmpleado(String emailResponsable, ModificarEmpleadoDTO dto);

	// baja logica: la fila queda, el usuario deja de poder entrar
	void bajaEmpleado(String emailResponsable, long idPersonal);

	// Le genera una clave nueva al empleado y se la manda por mail.
	// Para cuando perdio el mail del alta: la clave vieja no se puede
	// recuperar de la base porque esta hasheada.
	void reenviarCredenciales(String emailResponsable, long idPersonal);

	// ---------- API REST ----------

	// El staff activo de una unidad, filtrado por puesto y antiguedad minima.
	// tipo en null trae los dos puestos; antiguedadMinima en null es 0.
	List<EmpleadoDeStaffDTO> buscarParaApi(Long idUnidad, TipoPersonal tipo, Integer antiguedadMinima);

	// El alta por la API: las mismas reglas que la web, pero la unidad viene
	// en el pedido porque la API no tiene sesion.
	EmpleadoDeStaffDTO altaPorApi(AltaEmpleadoApiDTO dto);
}