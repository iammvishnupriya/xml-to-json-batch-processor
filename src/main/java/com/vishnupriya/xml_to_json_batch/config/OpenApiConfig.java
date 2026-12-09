package com.vishnupriya.xml_to_json_batch.config;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;

@Configuration
public class OpenApiConfig {

    @Value("${app.server.url:http://localhost:8080}")
    private String appServerUrl;

    @Bean
    public OpenAPI xmlToJsonOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("XML to JSON Batch API")
                        .description("Reads large XML files, converts RECORDING elements to JSON with configurable field mapping using Spring Batch.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Vishnupriya")
                                .email("vishnupriya@example.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("http://www.apache.org/licenses/LICENSE-2.0.html")))
                .externalDocs(new ExternalDocumentation()
                        .description("GitHub Repository")
                        .url("https://github.com/iammvishnupriya/xml-to-json-batch-processor"))
                .servers(List.of(
                        new Server()
                                .url(appServerUrl)
                                .description("Dev Server")));
    }
}
