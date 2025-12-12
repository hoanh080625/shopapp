package com.project.shopapp.controllers;

import com.project.shopapp.dtos.*;
import com.project.shopapp.models.Order;
import com.project.shopapp.response.OrderResponse;
import com.project.shopapp.services.IOrderService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("${api.prefix}/orders")
public class OrderController {

    // @PostMapping("")
    // public ResponseEntity<?> createOrder(
    //         @Valid @RequestBody OrderDTO orderDTO,
    //         BindingResult result
    // ) {
    //     try {
    //         if(result.hasErrors()) {
    //             List<String> errorMessages = result.getFieldErrors()
    //                     .stream()
    //                     .map(FieldError::getDefaultMessage)
    //                     .toList();
    //             return ResponseEntity.badRequest().body(errorMessages);
    //         }
    //         return ResponseEntity.ok("createOrder successfully");
    //     } catch (Exception e) {
    //         return ResponseEntity.badRequest().body(e.getMessage());
    //     }
    // }

    private final IOrderService iOrderService;

    @PostMapping("")
    public ResponseEntity<?> createOrder(@Valid @RequestBody OrderDTO orderDTO) {
        OrderResponse orderResponse = iOrderService.createOrder(orderDTO);
        return ResponseEntity.ok(orderResponse);
    }

    @GetMapping("/order/{user_id}")
    public ResponseEntity<?> getOrders(@Valid @PathVariable("user_id") Long userId) {
        List<OrderResponse> orders =  iOrderService.findByUserId(userId);
        return ResponseEntity.ok(orders);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getOrder(@Valid @PathVariable("id") Long id) {
        OrderResponse orderResponse = iOrderService.getOrder(id);
        return ResponseEntity.ok(orderResponse);
    }
    

    @PutMapping("/{id}")
    //công việc của admin
    public ResponseEntity<?> updateOrder(@PathVariable long id, @Valid @RequestBody OrderDTO orderDTO) {
        OrderResponse orderResponse = iOrderService.updateOrder(id,orderDTO);
        // Order orderResponse = iOrderService.updateOrder(id,orderDTO);
        return ResponseEntity.ok(orderResponse);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteOrder(@PathVariable Long id) {
        //xóa mềm => cập nhật trường active = false
        iOrderService.deleteOrder(id);
        return ResponseEntity.ok("Order deleted successfully.");
    }
    
}
