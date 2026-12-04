package com.deliverytech.delivery_api.config;

import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;

import com.deliverytech.delivery_api.dto.res.OrderResDTO;
import com.deliverytech.delivery_api.model.Order;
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

        /*
         With STRICT, "flattened" fields (client.id -> clientId) are NOT
         mapped automatically; that's why we declare the mapping explicitly.
         */
        mapper.typeMap(Order.class, OrderResDTO.class).addMappings(m -> {
            m.map(src -> src.getClient().getId(), OrderResDTO::setClientId);
            m.map(src -> src.getClient().getName(), OrderResDTO::setClientName);
            m.map(src -> src.getRestaurant().getId(), OrderResDTO::setRestaurantId);
            m.map(src -> src.getRestaurant().getName(), OrderResDTO::setRestaurantName);
        });

        return mapper;
    }
}
