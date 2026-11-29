package com.unla.epicentrogourmet.controllers.api.v1;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.unla.epicentrogourmet.dtos.AltaEmpleadoApiDTO;
import com.unla.epicentrogourmet.dtos.EmpleadoDeStaffDTO;
import com.unla.epicentrogourmet.dtos.TipoPersonal;
import com.unla.epicentrogourmet.services.IPersonalService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

// La API REST del staff. Es una puerta nueva al mismo PersonalService que
// usa la web: las validaciones, la factory y el mail no se repiten aca.
@RestController
@RequestMapping("/api/v1/empleados")
@Tag(name = "Empleados", description = "El staff de las unidades de venta (Imanol Del Canto)")
public class PersonalRestController {

	// el ejemplo que Swagger carga en el POST al apretar "Try it out"
	private static final String EJEMPLO_ALTA = """
			{
			  "idUnidad": 6,
			  "nombre": "Juan",
			  "apellido": "Perez",
			  "dni": "40111222",
			  "fechaNacimiento": "2000-05-10",
			  "fechaIngreso": "2024-03-01",
			  "email": "empleado@example.com",
			  "tipo": "CAJERO",
			  "turno": "NOCHE"
			}""";

	private final IPersonalService personalService;

	public PersonalRestController(IPersonalService personalService) {
		this.personalService = personalService;
	}

	// GET /api/v1/empleados?idUnidad=1&tipo=CAJERO&antiguedadMinima=2
	@Operation(summary = "Buscar empleados",
			description = "El staff activo de una unidad, filtrado por puesto y antigüedad mínima.")
	@ApiResponse(responseCode = "200", description = "La lista; vacía si nadie cumple los filtros")
	@ApiResponse(responseCode = "400", description = "La unidad no existe o un filtro es inválido", content = @Content)
	@GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<List<EmpleadoDeStaffDTO>> buscar(
			@Parameter(description = "Id de la unidad de venta", example = "1")
			@RequestParam Long idUnidad,
			@Parameter(description = "COCINERO o CAJERO. Vacío trae los dos")
			@RequestParam(required = false) TipoPersonal tipo,
			@Parameter(description = "Años de antigüedad mínimos. Vacío es 0", example = "2")
			@RequestParam(required = false) Integer antiguedadMinima) {

		return new ResponseEntity<>(personalService.buscarParaApi(idUnidad, tipo, antiguedadMinima), HttpStatus.OK);
	}

	// POST /api/v1/empleados
	@Operation(summary = "Dar de alta un empleado",
			description = "Las mismas reglas que el alta de la web: mayor de edad, DNI único y clave por mail.",
			requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
					content = @Content(examples = @ExampleObject(value = EJEMPLO_ALTA))))
	@ApiResponse(responseCode = "201", description = "Empleado creado")
	@ApiResponse(responseCode = "400", description = "Datos inválidos o una regla del negocio que no se cumple", content = @Content)
	@PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<EmpleadoDeStaffDTO> alta(@Valid @RequestBody AltaEmpleadoApiDTO alta) {
		return new ResponseEntity<>(personalService.altaPorApi(alta), HttpStatus.CREATED);
	}
}