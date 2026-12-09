package com.unla.epicentrogourmet.controllers.api.v1;

import java.math.BigDecimal;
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

import com.unla.epicentrogourmet.dtos.RegistroUnidadDTO;
import com.unla.epicentrogourmet.dtos.TipoUnidad;
import com.unla.epicentrogourmet.dtos.UnidadDeVentaApiDTO;
import com.unla.epicentrogourmet.services.IUnidadDeVentaService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;

// La API REST de las unidades de venta. Es otra puerta al mismo UnidadDeVentaService que usa la web: el registro, 
// sus validaciones, la Factory y el mail de bienvenida no se repiten.
@RestController
@RequestMapping("/api/v1/unidades")
@Tag(name = "Unidades de venta", description = "Las unidades de cada festival y su registro (Erika Baez)")
public class UnidadDeVentaRestController {

	// el ejemplo que Swagger carga en el POST al apretar "Try it out"
	private static final String EJEMPLO_REGISTRO = """
			{
			  "email": "tacos@example.com",
			  "password": "tacos123",
			  "nombreComercial": "Tacos Norteños",
			  "codigoUnico": "FT-TACOS01",
			  "superficie": 15,
			  "idFestival": 3,
			  "tipo": "FOOD_TRUCK",
			  "patente": "AC456DE",
			  "requiereElectricidad": true
			}""";

    // lo que devuelve el GET con idFestival=2 y canonMaximo=12000 (datos de prueba)
	private static final String EJEMPLO_LISTA = """
			[
			  {
			    "idUnidad": 1,
			    "nombreComercial": "La Parrilla Rodante",
			    "codigoUnico": "FT-PARRI01",
			    "tipoUnidad": "Food Truck",
			    "superficie": 20.0,
			    "canon": 12000.00,
			    "detalle": "patente: AB123CD, requiere electricidad: si",
			    "festival": "Epicentro Primavera",
			    "emailResponsable": "laura@epicentro.com"
			  },
			  {
			    "idUnidad": 4,
			    "nombreComercial": "Sushi al Paso",
			    "codigoUnico": "FT-SUSHI01",
			    "tipoUnidad": "Food Truck",
			    "superficie": 12.0,
			    "canon": 6000.00,
			    "detalle": "patente: CD789EF, requiere electricidad: no",
			    "festival": "Epicentro Primavera",
			    "emailResponsable": "tomas@epicentro.com"
			  }
			]""";

	// lo que devuelve el POST con el ejemplo de registro
	private static final String EJEMPLO_CREADA = """
			{
			  "idUnidad": 7,
			  "nombreComercial": "Tacos Norteños",
			  "codigoUnico": "FT-TACOS01",
			  "tipoUnidad": "Food Truck",
			  "superficie": 15.0,
			  "canon": 9500.00,
			  "detalle": "patente: AC456DE, requiere electricidad: si",
			  "festival": "Noches de Invierno",
			  "emailResponsable": "tacos@example.com"
			}""";        

	private final IUnidadDeVentaService unidadDeVentaService;

	public UnidadDeVentaRestController(IUnidadDeVentaService unidadDeVentaService) {
		this.unidadDeVentaService = unidadDeVentaService;
	}

	// GET /api/v1/unidades?idFestival=2&tipo=FOOD_TRUCK&canonMaximo=12000
	@Operation(summary = "Buscar unidades de un festival",
			description = "Las unidades de un festival, filtradas por tipo y por el canon máximo que pagan. "
					+ "Sirve para ver qué unidades entran en un presupuesto. "
					+ "El canon no se guarda: lo calcula cada tipo de unidad.")
	@ApiResponse(responseCode = "200", description = "La lista; vacía si ninguna cumple los filtros",
			content = @Content(mediaType = "application/json",
					array = @ArraySchema(schema = @Schema(implementation = UnidadDeVentaApiDTO.class)),
					examples = @ExampleObject(value = EJEMPLO_LISTA)))
	@ApiResponse(responseCode = "400", description = "El festival no existe o un filtro es inválido", content = @Content)
	@GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<List<UnidadDeVentaApiDTO>> buscar(
			@Parameter(description = "Id del festival (2 = Epicentro Primavera, 3 = Noches de Invierno)", example = "2")
			@RequestParam Long idFestival,
			@Parameter(description = "FOOD_TRUCK o PUESTO. Vacío trae los dos")
			@RequestParam(required = false) TipoUnidad tipo,
			@Parameter(description = "Canon máximo que paga la unidad en pesos. Vacío no limita", example = "12000")
			@RequestParam(required = false) BigDecimal canonMaximo) {

		return new ResponseEntity<>(unidadDeVentaService.buscarParaApi(idFestival, tipo, canonMaximo), HttpStatus.OK);
	}

	// POST /api/v1/unidades
	@Operation(summary = "Registrar una unidad de venta con su responsable",
			description = "Las mismas reglas que el registro de la web: email, código y patente no repetidos, "
					+ "código FT- o PD- según el tipo, festival no terminado y mail de bienvenida.",
			requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
					content = @Content(examples = @ExampleObject(value = EJEMPLO_REGISTRO))))
	@ApiResponse(responseCode = "201", description = "Unidad registrada; devuelve sus datos con el canon calculado",
			content = @Content(mediaType = "application/json",
					schema = @Schema(implementation = UnidadDeVentaApiDTO.class),
					examples = @ExampleObject(value = EJEMPLO_CREADA)))
	@ApiResponse(responseCode = "400", description = "Datos inválidos o una regla del negocio que no se cumple", content = @Content)
	@PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<UnidadDeVentaApiDTO> registrar(@Valid @RequestBody RegistroUnidadDTO registro) {
		return new ResponseEntity<>(unidadDeVentaService.registrarPorApi(registro), HttpStatus.CREATED);
	}
}
