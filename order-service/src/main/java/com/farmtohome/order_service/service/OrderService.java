package com.farmtohome.order_service.service;

import com.farmtohome.order_service.entity.Order;
import com.farmtohome.order_service.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.farmtohome.order_service.dto.ProductDTO;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Service
public class OrderService {

    @Autowired
    private OrderRepository repository;

    @Autowired
    private RestTemplate restTemplate;

    public Order addOrder(Order order) {

        // Call Product Service to get product details
        ProductDTO product = restTemplate.getForObject(
                "http://localhost:8081/products/" + order.getProductId(),
                ProductDTO.class
        );

        // Calculate total price automatically
        double totalPrice = product.getPrice() * order.getQuantity();

        // Set calculated values
        order.setTotalPrice(totalPrice);
        order.setStatus("PENDING");

        // Save order
        return repository.save(order);
    }

    public List<Order> getAllOrders() {
        return repository.findAll();
    }

    public Order getOrderById(Long id) {
        return repository.findById(id).orElse(null);
    }

    public Order updateOrder(Long id, Order updatedOrder) {
        Order existingOrder = repository.findById(id).orElse(null);

        if (existingOrder != null) {
            existingOrder.setProductId(updatedOrder.getProductId());
            existingOrder.setCustomerName(updatedOrder.getCustomerName());
            existingOrder.setQuantity(updatedOrder.getQuantity());
            existingOrder.setTotalPrice(updatedOrder.getTotalPrice());
            existingOrder.setStatus(updatedOrder.getStatus());

            return repository.save(existingOrder);
        }

        return null;
    }

    public void deleteOrder(Long id) {
        repository.deleteById(id);
    }
}
