package com.petsalud.backendpetsalud.config;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.petsalud.backendpetsalud.dto.ErrorResponse;
import org.springdoc.core.customizers.OpenApiCustomizer;
import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.examples.Example;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.LinkedHashMap;
import java.util.Map;

@Configuration
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        description = "Token JWT obtenido en POST /api/auth/login."
)
public class OpenApiConfig {

    /**
     * Respuestas de error reutilizables (401 y 403), referenciadas desde los controladores con
     * ref = "#/components/responses/...". Los 400 se documentan en cada operación con el esquema ErrorResponse.
     */
    public static final String NO_AUTENTICADO = "NoAutenticado";
    public static final String SIN_PERMISO = "SinPermiso";

    @Bean
    public OpenAPI petSaludOpenAPI() {
        Schema<?> errorSchema = ModelConverters.getInstance()
                .readAllAsResolvedSchema(ErrorResponse.class).schema;

        return new OpenAPI()
                .info(new Info()
                        .title("API PetSalud")
                        .description("API REST para la gestión de usuarios, mascotas, citas y servicios de la clínica PetSalud.")
                        .version("1.0.0"))
                .components(new Components()
                        .addSchemas("ErrorResponse", errorSchema)
                        .addResponses("SolicitudInvalida", error(
                                "Datos inválidos o regla de negocio incumplida.",
                                400, "Bad Request", "El producto ya existe", null))
                        .addResponses("NoEncontrado", error(
                                "El recurso solicitado o referenciado no existe.",
                                404, "Not Found", "Mascota no encontrada", null))
                        .addResponses(NO_AUTENTICADO, error(
                                "Falta el token JWT, es inválido o expiró.",
                                401, "Unauthorized", "Se requiere un token válido. Inicie sesión en /api/auth/login.",
                                "/api/mascotas/1"))
                        .addResponses(SIN_PERMISO, error(
                                "El rol del usuario no permite la operación, o el recurso no le pertenece (CLIENTE).",
                                403, "Forbidden", "No tiene permisos para acceder a este recurso.",
                                "/api/citas/1/estado")));
    }

    /** Agrega ejemplos de respuesta HATEOAS sin reemplazar los esquemas generados. */
    @Bean
    public OpenApiCustomizer ejemplosHateoas() {
        return openApi -> {
            ejemplo(openApi, "/api/citas/{id}", """
                    {"id":1,"fechaHora":"2026-12-15T10:30:00","estado":"Agendada","motivo":"Control anual",
                     "_links":{"self":{"href":"http://localhost:8080/api/citas/1"},
                               "mascota":{"href":"http://localhost:8080/api/mascotas/1"}}}""");
            ejemplo(openApi, "/api/ventas", """
                    {"_embedded":{"ventas":[{"id":1,"total":25990,
                       "_links":{"self":{"href":"http://localhost:8080/api/ventas/1"}}}]},
                     "_links":{"self":{"href":"http://localhost:8080/api/ventas"}}}""");
            ejemplo(openApi, "/api/expedientes", """
                    {"_embedded":{"expedientes":[{"id":1,"diagnostico":"Buen estado general",
                       "_links":{"self":{"href":"http://localhost:8080/api/expedientes/1"},
                                 "mascota":{"href":"http://localhost:8080/api/mascotas/1"}}}]},
                     "_links":{"self":{"href":"http://localhost:8080/api/expedientes"}}}""");
        };
    }

    private static void ejemplo(OpenAPI openApi, String ruta, String json) {
        if (openApi.getPaths() == null || openApi.getPaths().get(ruta) == null) {
            return;
        }
        var operacion = openApi.getPaths().get(ruta).getGet();
        if (operacion == null || operacion.getResponses().get("200") == null
                || operacion.getResponses().get("200").getContent() == null) {
            return;
        }
        operacion.getResponses().get("200").getContent().values().forEach(media -> {
            try {
                media.setExample(new ObjectMapper().readTree(json));
            } catch (JsonProcessingException e) {
                throw new IllegalStateException("Ejemplo OpenAPI inválido para " + ruta, e);
            }
        });
    }

    private static ApiResponse error(String descripcion, int status, String error, String mensaje, String ruta) {
        Map<String, Object> ejemplo = new LinkedHashMap<>();
        ejemplo.put("timestamp", "2026-12-08T00:24:41.113Z");
        ejemplo.put("status", status);
        ejemplo.put("error", error);
        ejemplo.put("mensaje", mensaje);
        if (ruta != null) {
            ejemplo.put("ruta", ruta);
        }
        return new ApiResponse()
                .description(descripcion)
                .content(new Content().addMediaType("application/json", new MediaType()
                        .schema(new Schema<>().$ref("#/components/schemas/ErrorResponse"))
                        .addExamples("ejemplo", new Example().value(ejemplo))));
    }
}
