package com.project.shopapp.response;

import com.project.shopapp.models.OrderDetail;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OrderDetailResponse {

    private Long orderId;

    private Long productId;

    private Float price;

    private int numberOfProducts;

    private Float totalMoney;

    private String color;

    public static OrderDetailResponse fromOrderDetail(OrderDetail orderDetail){
        return OrderDetailResponse
                                    .builder()
                                    .orderId(orderDetail.getOrder().getId())
                                    .productId(orderDetail.getProduct().getId())
                                    .price(orderDetail.getPrice())
                                    .numberOfProducts(orderDetail.getNumberOfProducts())
                                    .totalMoney(orderDetail.getTotalMoney())
                                    .color(orderDetail.getColor())
                                    .build();
    }
}
