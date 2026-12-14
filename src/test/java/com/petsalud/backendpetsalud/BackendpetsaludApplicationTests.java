package com.petsalud.backendpetsalud;

import org.springframework.http.MediaType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasItems;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Prueba de arranque completo con una base H2 aislada para tests. */
@SpringBootTest(properties = {
		"spring.datasource.url=jdbc:h2:mem:backendpetsalud_context_test;DB_CLOSE_DELAY=-1",
		"spring.datasource.username=sa",
		"spring.datasource.password=",
		"spring.datasource.driver-class-name=org.h2.Driver",
		"spring.jpa.hibernate.ddl-auto=create-drop",
		"spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
		"jwt.secret=Y2xhdmUtZGUtcHJ1ZWJhLWRlLTMyLWJ5dGVzLW1pbiE="
})
@AutoConfigureMockMvc
class BackendpetsaludApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void contextLoads() {
		// Arrange: @SpringBootTest configura el contexto de la aplicacion.
		// Act: Spring intenta iniciar el contexto antes de ejecutar este metodo.
		// Assert: la prueba pasa si la inicializacion no lanza una excepcion.
	}

	@Test
	void openApiSpecificationIsPublicAndDescribesSecuredEndpoints() throws Exception {
		mockMvc.perform(get("/v3/api-docs"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.info.title").value("API PetSalud"))
				.andExpect(jsonPath("$.paths['/api/auth/login'].post.summary").value("Iniciar sesión"))
				.andExpect(jsonPath("$.paths['/api/citas'].post.security[0].bearerAuth").exists())
				.andExpect(jsonPath("$.paths['/api/citas'].post.responses['401']").exists())
				.andExpect(jsonPath("$.paths['/api/expedientes'].post.summary").value("Agregar registro médico"))
				.andExpect(jsonPath("$.components.securitySchemes.bearerAuth.scheme").value("bearer"));
	}

	@Test
	void erroresDeCitaYMascotaUsanElEsquemaReutilizableErrorResponse() throws Exception {
		mockMvc.perform(get("/v3/api-docs"))
				.andExpect(status().isOk())
				// Modelo de error y respuestas reutilizables en components
				.andExpect(jsonPath("$.components.schemas.ErrorResponse.properties.mensaje").exists())
				.andExpect(jsonPath("$.components.responses.NoAutenticado.content['application/json'].schema['$ref']")
						.value("#/components/schemas/ErrorResponse"))
				// Las operaciones referencian esas respuestas en lugar de repetir el modelo de la entidad
				.andExpect(jsonPath("$.paths['/api/mascotas/{id}'].get.responses['401']['$ref']")
						.value("#/components/responses/NoAutenticado"))
				.andExpect(jsonPath("$.paths['/api/citas/{id}/estado'].put.responses['403']['$ref']")
						.value("#/components/responses/SinPermiso"))
				.andExpect(jsonPath("$.paths['/api/citas'].post.responses['400'].content['application/json'].schema['$ref']")
						.value("#/components/schemas/ErrorResponse"))
				.andExpect(jsonPath("$.paths['/api/mascotas/{id}'].put.responses['400'].content['application/json'].schema['$ref']")
						.value("#/components/schemas/ErrorResponse"))
				.andExpect(jsonPath("$.paths['/api/citas/{id}/estado'].put.responses['400'].content['application/json'].schema['$ref']")
						.value("#/components/schemas/ErrorResponse"))
				// Mascota ya no expone sus listas (evita el ciclo en el JSON)
				.andExpect(jsonPath("$.components.schemas.Mascota.properties.citas").doesNotExist());
	}

	@Test
	void swaggerUiIsPublic() throws Exception {
		mockMvc.perform(get("/swagger-ui.html"))
				.andExpect(status().is3xxRedirection());
	}

	@Test
	void elContratoExigeLosCamposObligatorios() throws Exception {
		mockMvc.perform(get("/v3/api-docs"))
				.andExpect(jsonPath("$.components.schemas.MascotaRequest.required",
						hasItems("nombre", "especie")))
				.andExpect(jsonPath("$.components.schemas.CitaRequest.required",
						hasItems("mascotaId", "veterinarioId", "fechaHora", "motivo")));
	}

	@Test
	void recursoInexistenteResponde404ConErrorResponse() throws Exception {
		mockMvc.perform(get("/api/mascotas/999").with(user("gerente").roles("GERENTE")))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.mensaje").value("Mascota no encontrada"));
	}

	@Test
	void mascotaSinNombreResponde400() throws Exception {
		mockMvc.perform(post("/api/mascotas/propietario/1").with(user("gerente").roles("GERENTE"))
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"especie\":\"Perro\"}"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.mensaje").exists());
	}

}
