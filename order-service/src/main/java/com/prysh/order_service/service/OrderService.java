package com.prysh.order_service.service;

import com.prysh.order_service.client.ProductClient;
import com.prysh.order_service.client.ProductFeignClient;
import com.prysh.order_service.dto.request.OrderItemRequest;
import com.prysh.order_service.dto.request.OrderRequest;
import com.prysh.order_service.dto.response.OrderItemResponse;
import com.prysh.order_service.dto.response.OrderResponse;
import com.prysh.order_service.dto.response.ProductResponse;
import com.prysh.order_service.entity.Order;
import com.prysh.order_service.entity.OrderItem;
import com.prysh.order_service.enums.OrderStatus;
import com.prysh.order_service.exception.OrderNotFoundException;
import com.prysh.order_service.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductClient productClient;
    private final ProductFeignClient productFeignClient;

    @Transactional
    public OrderResponse createOrder(OrderRequest request){
        Order order=new Order();
        order.setUserId(request.userId());
        order.setStatus(OrderStatus.PENDING);
        order.setCreatedAt(LocalDateTime.now());
        BigDecimal totalAmount=BigDecimal.ZERO;
        for(OrderItemRequest itemRequest:request.items()){
            ProductResponse product=productFeignClient.getProductById(itemRequest.productId());
            OrderItem item=new OrderItem();
            item.setProductId(itemRequest.productId());
            item.setQuantity(itemRequest.quantity());
            item.setUnitPrice(product.price());
            BigDecimal lineTotal=product.price().multiply(BigDecimal.valueOf(itemRequest.quantity()));
            item.setLineTotal(lineTotal);
            order.addItem(item);
            totalAmount=totalAmount.add(lineTotal);
        }
        order.setTotalAmount(totalAmount);

        Order savedOrder=orderRepository.save(order);
        return mapToResponse(savedOrder);

    }

    public List<OrderResponse> getAllOrders(){
        return orderRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public OrderResponse getOrderById(Long id){
        Order order=orderRepository.findById(id)
                .orElseThrow(
                        ()->new OrderNotFoundException("Order Not Found with id: "+id)
                        );
        return mapToResponse(order);
    }
    @Transactional
    public OrderResponse updateOrderStatus(Long id,OrderStatus status){
        Order order=orderRepository.findById(id)
                .orElseThrow(()->
                        new OrderNotFoundException("Order Not Found with id: "+id));
        order.setStatus(status);
        return mapToResponse(order);
    }

    public OrderResponse mapToResponse(Order order){
        List<OrderItemResponse> orderItemResponses=order.getItems()
                .stream()
                .map(item->new OrderItemResponse(
                        item.getProductId(),
                        item.getQuantity(),
                        item.getUnitPrice(),
                        item.getLineTotal()
                )).toList();

        return new OrderResponse(
                order.getId(),
                order.getUserId(),
                orderItemResponses,
                order.getTotalAmount(),
                order.getStatus(),
                order.getCreatedAt()
        );
    }
}
