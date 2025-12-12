package com.project.shopapp.configuration;

import org.modelmapper.ModelMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.project.shopapp.dtos.OrderDTO;
import com.project.shopapp.dtos.OrderDetailDTO;
import com.project.shopapp.models.Order;
import com.project.shopapp.models.OrderDetail;
import com.project.shopapp.response.OrderResponse;

@Configuration
public class MapperConfiguration {
    
    @Bean
    public ModelMapper modelMapper() {
        ModelMapper mapper = new ModelMapper();
        // 🔥 TẮT implicit mapping để ModelMapper không tự map lung tung
        // mapper.getConfiguration().setImplicitMappingEnabled(true);
        setupMapper(mapper); // cấu hình TypeMap toàn cục
        return mapper;
    }


    private void setupMapper(ModelMapper mapper) {
        // Ví dụ ánh xạ Order -> OrderResponse
        mapper.createTypeMap(Order.class, OrderResponse.class)
              .addMappings(m -> {
                  m.map(src -> src.getUser().getId(), OrderResponse::setUserId);
              });

        // Skip ID khi map OrderDTO → Order
        mapper.createTypeMap(OrderDTO.class, Order.class)
                .addMappings(m -> m.skip(Order::setId));
        
        // mapper.typeMap(OrderDetailDTO.class, OrderDetail.class)
        // .addMappings(m -> {
        //     m.skip(OrderDetail::setId);   // id do DB sinh ra
        //     m.skip(OrderDetail::setOrder);  // tự map ở service
        //     m.skip(OrderDetail::setProduct); // tự map ở service
        // });

        // Có thể thêm nhiều TypeMap khác nếu cần
    }
}
