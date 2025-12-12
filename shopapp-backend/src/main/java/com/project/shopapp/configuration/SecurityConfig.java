package com.project.shopapp.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.project.shopapp.repositories.UserRepository;

import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final UserRepository userRepository;

    // Spring Security cần UserDetailsService để lấy thông tin user từ database theo username (ở đây là phoneNumber).
    // Trong quá trình login, DaoAuthenticationProvider sẽ gọi userDetailsService.loadUserByUsername().
    @Bean
    public UserDetailsService userDetailsService(){
        return phoneNumber ->
                        userRepository.findByPhoneNumber(phoneNumber)
                            .orElseThrow(()->
                                new UsernameNotFoundException("Cannot user with phone number: "+ phoneNumber));
    
    }

    // Mã hóa và kiểm tra mật khẩu
    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }

    // @Bean
    // public AuthenticationProvider authenticationProvider( UserDetailsService userDetailsService
    //                                                      ,PasswordEncoder passwordEncoder){
    //     DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
    //     authProvider.setUserDetailsService(userDetailsService());
    //     authProvider.setPasswordEncoder(passwordEncoder());
    //     return authProvider;
    // }

    // Nơi xử lý logic xác thực
    // DaoAuthenticationProvider = Dùng UserDetailsService + PasswordEncoder để xác thực user.
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService());
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    // Điều phối quá trình
    // AuthenticationManager Nhận UsernamePasswordAuthenticationToken từ AuthenticationFilter
    //  Chuyển token đó cho AuthenticationProvider thích hợp (ở đây là DaoAuthenticationProvider)
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception{
        return config.getAuthenticationManager();
    } 

    // xem lai: 
    // https://docs.spring.io/spring-security/reference/servlet/authentication/passwords/dao-authentication-provider.html
}
