package com.deliverytech.delivery_api.config;

import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ModelMapperConfig {

    @Bean
    public ModelMapper modelMapper() {
        ModelMapper mapper = new ModelMapper();


        // ModelMapper settings for object mapping
        mapper.getConfiguration()
                /* sets the matching strategy to STRICT
                 to ensure only fields with matching names and types
                 are mapped
                */
                .setMatchingStrategy(MatchingStrategies.STRICT)
                /* defines whether field matching is enabled */
                .setFieldMatchingEnabled(true)
                /* defines the access level for fields
                 can be PUBLIC, PRIVATE, PACKAGE, PROTECTED
                 PUBLIC can be accessed from anywhere,
                 PRIVATE only inside the class,
                 PACKAGE only inside the same package,
                 PROTECTED only inside the class and subclasses.
                 it follows the same encapsulation logic as Java
                */
                .setFieldAccessLevel(org.modelmapper.config.
                    Configuration.AccessLevel.PRIVATE);

        return mapper;
    }
}
