package com.project.shopapp.response;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;



@Data
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class OrderResponse {

    private Long userId;

    private String fullName;

    private String email;

    private String phoneNumber;

    private String address;

    private String note;

    private Float totalMoney;

    private String shippingMethod;

    private String shippingAddress;

    private String paymentMethod;
}
