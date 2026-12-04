package com.deliverytech.delivery_api.config;

import com.deliverytech.delivery_api.model.Client;
import com.deliverytech.delivery_api.model.Product;
import com.deliverytech.delivery_api.model.Restaurant;
import com.deliverytech.delivery_api.repository.ClientRepository;
import com.deliverytech.delivery_api.repository.OrderRepository;
import com.deliverytech.delivery_api.repository.ProductRepository;
import com.deliverytech.delivery_api.repository.RestaurantRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.test.context.event.annotation.BeforeTestMethod;

import java.math.BigDecimal;

/*
 * Integration test data, recreated before each test.
 * Result: exactly 1 client, 1 restaurant and 1 product (from that restaurant),
 * so that findAll().get(0) in the tests is deterministic.
 */
@TestConfiguration
public class TestDataConfiguration {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private RestaurantRepository restaurantRepository;

    @Autowired
    private ProductRepository productRepository;

    @BeforeTestMethod
    public void setupTestData() {
        // Clean up in FK order: order (and items, via cascade) -> product -> restaurant/client.
        // Also removes whatever data.sql inserted.
        orderRepository.deleteAll();
        productRepository.deleteAll();
        restaurantRepository.deleteAll();
        clientRepository.deleteAll();

        Client client = new Client();
        client.setName("Test Client");
        client.setEmail("client.test@gmail.com");
        client.setPhone("11123456789");
        client.setAddress("1 Test Street - Downtown");
        client.setActive(true);
        clientRepository.save(client);

        Restaurant restaurant = new Restaurant();
        restaurant.setName("Test Restaurant");
        restaurant.setCategory("Test Category");
        restaurant.setAddress("100 Test Avenue - Downtown");
        restaurant.setPhone("1130001111");
        restaurant.setDeliveryFee(BigDecimal.valueOf(5.00));
        restaurant.setActive(true);
        restaurantRepository.save(restaurant);

        Product product = new Product();
        product.setName("Test Product");
        product.setDescription("Test Product description");
        product.setCategory("Test Category");
        product.setPrice(BigDecimal.valueOf(10.99));
        // primitive boolean: without this the product starts unavailable
        product.setAvailable(true);
        product.setRestaurant(restaurant);
        productRepository.save(product);
    }

}
