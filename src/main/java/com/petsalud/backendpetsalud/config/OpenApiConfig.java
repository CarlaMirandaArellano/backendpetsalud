package com.petsalud.backendpetsalud.config;

import com.petsalud.backendpetsalud.dto.ErrorResponse;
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
                        .addResponses(NO_AUTENTICADO, error(
                                "Falta el token JWT, es inválido o expiró.",
                                401, "Unauthorized", "Se requiere un token válido. Inicie sesión en /api/auth/login.",
                                "/api/mascotas/1"))
                        .addResponses(SIN_PERMISO, error(
                                "El rol del usuario no permite la operación, o el recurso no le pertenece (CLIENTE).",
                                403, "Forbidden", "No tiene permisos para acceder a este recurso.",
                                "/api/citas/1/estado")));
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
