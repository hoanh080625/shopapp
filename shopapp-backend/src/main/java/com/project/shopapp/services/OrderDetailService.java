package com.project.shopapp.services;

import java.util.List;

import org.springframework.stereotype.Service;

import com.project.shopapp.dtos.OrderDetailDTO;
import com.project.shopapp.exceptions.DataNotFoundException;
import com.project.shopapp.models.Order;
import com.project.shopapp.models.OrderDetail;
import com.project.shopapp.models.Product;
import com.project.shopapp.repositories.OrderDetailRepository;
import com.project.shopapp.repositories.OrderRepository;
import com.project.shopapp.repositories.ProductRepository;

import lombok.RequiredArgsConstructor;


@RequiredArgsConstructor
@Service
public class OrderDetailService implements IOrderDetailService{

    private final OrderRepository  orderRepository;
    private final OrderDetailRepository  orderDetailRepository;
    private final ProductRepository productRepository;

    @Override
    public OrderDetail createOrderDetail(OrderDetailDTO orderDetailDTO) {
        // tim order_id co ton tai khong 
        Order order = orderRepository
                .findById(orderDetailDTO.getOrderId())
                .orElseThrow(()->new DataNotFoundException("Cannot find order with id="+ orderDetailDTO.getOrderId()));
        // tim product_id co ton tai khong 
        Product product = productRepository
                .findById(orderDetailDTO.getProductId())
                .orElseThrow(()-> new DataNotFoundException("Cannot find product with id="+orderDetailDTO.getProductId()));
        
        // OrderDetail orderDetail = modelMapper.map(orderDetailDTO, OrderDetail.class);
        // orderDetail.setOrder(order);
        // orderDetail.setProduct(product);
        // orderDetailRepository.save(orderDetail);
        // return orderDetail;
        OrderDetail orderDetail = OrderDetail
                            .builder()
                            .order(order)
                            .product(product)
                            .price(orderDetailDTO.getPrice())
                            .numberOfProducts(orderDetailDTO.getNumberOfProducts())
                            .totalMoney(orderDetailDTO.getTotalMoney())
                            .color(orderDetailDTO.getColor())
                            .build();
        return orderDetailRepository.save(orderDetail);

    }

    @Override
    public OrderDetail getOrderDetail(Long id) {
        return orderDetailRepository
                .findById(id)
                .orElseThrow(()->new DataNotFoundException("Cannot find orderDetail with id="+ id));
    }

    @Override
    public void deleteOrderDetail(Long id) {
        orderDetailRepository.deleteById(id);
    }

    @Override
    public List<OrderDetail> findByOrderId(Long orderId) {
        return orderDetailRepository.findByOrderId(orderId);
    }

    @Override
    public OrderDetail updateOrderDetail(Long id, OrderDetailDTO orderDetailDTO) {
        // tim orderDetail co ton tai khong
        OrderDetail existingOrderDetail = orderDetailRepository
                                .findById(id)
                                .orElseThrow(()-> new DataNotFoundException("Cannot find orderDetail with id="+ id));
        // tim order_id co ton tai khong
        Order existingOrder = orderRepository
                                .findById(orderDetailDTO.getOrderId())
                                .orElseThrow(()-> new DataNotFoundException("Cannot find order with id="+ orderDetailDTO.getOrderId()));
        // tim product_id co ton tai khong
        Product existingProduct = productRepository
                                .findById(orderDetailDTO.getProductId())
                                .orElseThrow(()-> new DataNotFoundException("Cannot find product with id="+ orderDetailDTO.getProductId()));
    
        // khong dung builder() der update , builder chi phu hop khi create obj
        existingOrderDetail.setOrder(existingOrder);
        existingOrderDetail.setProduct(existingProduct);
        existingOrderDetail.setPrice(orderDetailDTO.getPrice());
        existingOrderDetail.setNumberOfProducts(orderDetailDTO.getNumberOfProducts());
        existingOrderDetail.setTotalMoney(orderDetailDTO.getTotalMoney());
        existingOrderDetail.setColor(orderDetailDTO.getColor());
        return orderDetailRepository.save(existingOrderDetail);
    }
    
}
