package iuh.fit.services;

import iuh.fit.model.Order;
import iuh.fit.model.OrderLine;
import iuh.fit.repositories.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class OrderService {
    @Autowired
    private OrderRepository orderRepository;

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public Order getOrderById(Integer id) {
        return orderRepository.getOrderById(id);
    }

    public List<OrderLine> getOrderDetailById(Integer id){
        return orderRepository.getOrderLinesByOrderId(id);
    }

    public List<Order> findOrdersByCustomerId(int id) {
        return orderRepository.findOrdersByCustomerId(id);
    }





    public void deleteOrder(Integer id) {
        orderRepository.deleteOrderById(id);
    }
}
