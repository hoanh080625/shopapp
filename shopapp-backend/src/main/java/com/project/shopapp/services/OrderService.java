package com.project.shopapp.services;


import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import com.project.shopapp.dtos.OrderDTO;
import com.project.shopapp.exceptions.DataNotFoundException;
import com.project.shopapp.models.Order;
import com.project.shopapp.models.OrderStatus;
import com.project.shopapp.models.User;
import com.project.shopapp.repositories.OrderRepository;
import com.project.shopapp.repositories.UserRepository;
import com.project.shopapp.response.OrderResponse;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderService implements IOrderService{

    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final ModelMapper modelMapper;

    @Override
    public OrderResponse createOrder(OrderDTO orderDTO) {   
        // tim user_id  co ton tai khong
        User user = userRepository
                    .findById(orderDTO.getUserId())
                    .orElseThrow(()-> new DataNotFoundException(" Cannot find user with id="+ orderDTO.getUserId()));
        
        Order order = modelMapper.map(orderDTO,Order.class);

        order.setUser(user);
        order.setOrderDate(new Date());
        order.setStatus(OrderStatus.PENDING);

        LocalDate shippingDate = Optional.ofNullable(orderDTO.getShippingDate()).orElse(LocalDate.now());
        if(shippingDate.isBefore(LocalDate.now())){
            throw new DataNotFoundException("Shipping date must be today or later");
        }
        order.setShippingDate(shippingDate);
        order.setActive(true);
        
        orderRepository.save(order);
        OrderResponse orderResponse= modelMapper.map(order,OrderResponse.class);
        return orderResponse;
    }

    @Override
    public OrderResponse getOrder(Long id) {
        Order order = orderRepository
                    .findById(id)
                    .orElseThrow(()-> new DataNotFoundException("Cannot find order with id="+ id));
        OrderResponse orderResponse = modelMapper.map(order,OrderResponse.class);
        return orderResponse;
    }

    @Override
    public OrderResponse updateOrder(Long id, OrderDTO orderDTO) {

        Order order = orderRepository
                            .findById(id)
                            .orElseThrow(()-> new DataNotFoundException("Cannot find order with id="+id) );
        User user = userRepository
                            .findById(orderDTO.getUserId())
                            .orElseThrow(()-> new DataNotFoundException("Cannot find user with id="+ orderDTO.getUserId()));
        modelMapper.map(orderDTO,order);
        order.setUser(user);
        orderRepository.save(order);
        OrderResponse orderResponse = modelMapper.map(order, OrderResponse.class);
        return orderResponse;
    }

    // @Override
    // public Order updateOrder(Long id, OrderDTO orderDTO)
    //         throws DataNotFoundException {
    //     Order order = orderRepository.findById(id).orElseThrow(() ->
    //             new DataNotFoundException("Cannot find order with id: " + id));
    //     User existingUser = userRepository.findById(
    //             orderDTO.getUserId()).orElseThrow(() ->
    //             new DataNotFoundException("Cannot find user with id: " + id));
    //     // Tạo một luồng bảng ánh xạ riêng để kiểm soát việc ánh xạ
    //     modelMapper.typeMap(OrderDTO.class, Order.class)
    //             .addMappings(mapper -> mapper.skip(Order::setId));
    //     // Cập nhật các trường của đơn hàng từ orderDTO
    //     modelMapper.map(orderDTO, order);
    //     order.setUser(existingUser);
    //     return orderRepository.save(order);
    // }

    @Override
    public void deleteOrder(Long id) {
        Order order = orderRepository
                                .findById(id)
                                .orElseThrow(()-> new DataNotFoundException("Cannot find order with id="+id));
        order.setActive(false);
        orderRepository.save(order);

    }

    @Override
    public List<OrderResponse> findByUserId(Long UserId) {
        List<Order> orders = orderRepository.findByUserId(UserId);
        // List<OrderResponse> listOrder = modelMapper.map(orders, new TypeToken<List<OrderResponse>>(){}.getType());
        List<OrderResponse> listOrder = orders
                                .stream()
                                .map(order -> modelMapper.map(order,OrderResponse.class))
                                .collect(Collectors.toList());
        return listOrder;
    }
    
}
