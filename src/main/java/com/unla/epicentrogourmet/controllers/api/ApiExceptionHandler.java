package com.unla.epicentrogourmet.controllers.api;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

// Los errores de la API REST, en JSON y con codigo 400.
// basePackages: solo atiende a los controllers de la API; las pantallas
// de Thymeleaf siguen manejando sus errores como siempre.
@RestControllerAdvice(basePackages = "com.unla.epicentrogourmet.controllers.api")
public class ApiExceptionHandler {

	// las reglas de negocio de los services: DNI repetido, menor de edad...
	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<Map<String, Object>> reglaDeNegocio(IllegalArgumentException e) {
		return error(e.getMessage(), null);
	}

	// las anotaciones del DTO (@NotBlank, @Email...) cuando el body llega con @Valid
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<Map<String, Object>> datosInvalidos(MethodArgumentNotValidException e) {
		Map<String, String> campos = new LinkedHashMap<>();
		e.getBindingResult().getFieldErrors()
				.forEach(f -> campos.put(f.getField(), f.getDefaultMessage()));
		return error("Hay datos inválidos", campos);
	}

	// el JSON no se pudo leer: un tipo o un turno que no existe, una fecha mal
	// escrita... Spring igual responderia 400, pero sin decir el motivo.
	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<Map<String, Object>> jsonIlegible(HttpMessageNotReadableException e) {
		return error("No se pudo leer el JSON: revisá las fechas (aaaa-mm-dd) y los valores de tipo, turno y rolCocina", null);
	}

	private ResponseEntity<Map<String, Object>> error(String mensaje, Map<String, String> campos) {
		Map<String, Object> cuerpo = new LinkedHashMap<>();
		cuerpo.put("error", mensaje);
		if (campos != null)
			cuerpo.put("campos", campos);
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(cuerpo);
	}
}