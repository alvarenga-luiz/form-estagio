package br.edu.fatec.form_estagio.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI estagioOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Form Estágio API")
                        .description("API REST para gerenciamento de alunos, contratos, cursos, empresas e escolas")
                        .version("v1.0.0")
                        .contact(new Contact()
                                .name("Fatec - Gestão de Estágios")
                                .email("estagios@fatec.sp.gov.br")))
                .tags(Arrays.asList(
                        new Tag().name("Alunos").description("Operações relacionadas a alunos"),
                        new Tag().name("Contratos").description("Operações relacionadas a contratos de estágio"),
                        new Tag().name("Cursos").description("Operações relacionadas a cursos"),
                        new Tag().name("Empresas").description("Operações relacionadas a empresas"),
                        new Tag().name("Escolas").description("Operações relacionadas a escolas")
                ));
    }
}