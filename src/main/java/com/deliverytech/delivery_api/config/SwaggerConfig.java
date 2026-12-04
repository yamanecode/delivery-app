package com.deliverytech.delivery_api.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.util.List;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                /* 
                 Global information settings for the API.
                 This data appears in the header of the Swagger UI documentation page.
                */
                .info(new Info()
                        /* Sets the application title in the documentation */
                        .title("DeliveryTech API")
                        /* Sets the current API version */
                        .version("0.0.10")
                        /* Short description of the API's purpose and features */
                        .description("Complete REST API for a delivery platform")
                        
                        /* 
                         Sets the contact information of the team responsible for the API,
                         useful so consumers know who to contact if they have questions.
                        */
                        .contact(new Contact()
                                .name("DeliveryTech Team")
                                .email("dev@deliverytech.com")
                                .url("https://deliverytech.com"))
                        
                        /* 
                         Sets the API's usage and distribution license,
                         essential to define the legal limits of use by third parties.
                        */
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")))
                
                /* 
                 Sets the list of servers/environments where the API is hosted.
                 Lets the user test the routes directly from Swagger UI
                 switching between local, staging or production environments.
                */
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8080")
                                .description("Development server"),
                        new Server()
                                .url("https://api.deliverytech.com")
                                .description("Production server")
                ));
    }
}
