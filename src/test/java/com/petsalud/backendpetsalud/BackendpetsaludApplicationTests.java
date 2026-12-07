package com.petsalud.backendpetsalud;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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
<<<<<<< Updated upstream
=======
				.andExpect(jsonPath("$.paths['/api/expedientes'].post.summary").value("Agregar registro médico"))
>>>>>>> Stashed changes
				.andExpect(jsonPath("$.components.securitySchemes.bearerAuth.scheme").value("bearer"));
	}

	@Test
	void swaggerUiIsPublic() throws Exception {
		mockMvc.perform(get("/swagger-ui.html"))
				.andExpect(status().is3xxRedirection());
	}

}
