package com.javatechnology.springboot.employees.security;


import org.springframework.boot.autoconfigure.security.SecurityProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.security.provisioning.UserDetailsManager;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;

import javax.sql.DataSource;
import java.net.http.HttpRequest;

@Configuration
public class SecurityConfig {

//   hardcoded users
  /*  @Bean
    public InMemoryUserDetailsManager userDetailsManager() {
        UserDetails Govind = User.builder().username("Govind").password("{noop}Pass@123456").roles("EMPLOYEE").build();
        UserDetails Rishabh = User.builder().username("Rishabh").password("{noop}Pass@123456").roles("EMPLOYEE", "MANAGER").build();
        UserDetails Vicky = User.builder().username("Vicky").password("{noop}Pass@123456").roles("EMPLOYEE", "MANAGER", "ADMIN").build();
        return new InMemoryUserDetailsManager(Govind, Rishabh, Vicky);

    }*/


    //add support  for jdbc no more hardcoded users
   /* @Bean
    public UserDetailsManager userDetailsManager(DataSource datasource)
    {
        return new JdbcUserDetailsManager(datasource);
    }*/


    @Bean
    public UserDetailsManager userDetailsManager(DataSource datasource)
    {
        JdbcUserDetailsManager jdbcUserDetailsManager=new JdbcUserDetailsManager(datasource);
        //define query to retrieve a user by username
        jdbcUserDetailsManager.setUsersByUsernameQuery("select user_id,password,active from system_users where user_id=?");
        //define query to retrieve a roles/authorities by username

        jdbcUserDetailsManager.setAuthoritiesByUsernameQuery("select user_id,role from roles where user_id=?");

        return jdbcUserDetailsManager;
    }


    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(configurer -> configurer.
                requestMatchers(HttpMethod.GET, "/h2-console/**").permitAll().
                requestMatchers(HttpMethod.POST, "/h2-console/**").permitAll().
                requestMatchers("/docs/**", "/swagger-ui/**", "/v3/api-docs/**", "/swagger-ui.html").permitAll().
                requestMatchers(HttpMethod.GET, "/api/employees").hasRole("EMPLOYEE").
                requestMatchers(HttpMethod.GET, "/api/employees/**").hasRole("EMPLOYEE").
                requestMatchers(HttpMethod.POST, "/api/employees").hasRole("MANAGER").
                requestMatchers(HttpMethod.PUT, "/api/employees/**").hasRole("MANAGER").
                requestMatchers(HttpMethod.DELETE, "/api/employees/**").hasRole("ADMIN")

        );
        http.httpBasic(httpBasicCustomizer -> httpBasicCustomizer.disable());
        //use http basic authentication
        http.httpBasic(Customizer.withDefaults());
        http.csrf(csrf -> csrf.disable());
        http.exceptionHandling(exceptionHandling -> exceptionHandling.authenticationEntryPoint(authenticationEntryPoint()));
        http.headers(header -> header.frameOptions(frameOptions -> frameOptions.disable()));

        return http.build();
    }


    @Bean
    public AuthenticationEntryPoint authenticationEntryPoint() {
        return ((request, response, authException) -> {
            //send 401 unauthorized status without triggering a basic auth
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            response.setContentType("application/json");
            //removes the WWW-Authenticate header to prevent browser popup
            response.setHeader("WWW-Authenticate", "");
            response.getWriter().write("{\"error\":\"Unauthorized access\"}");
        });

    }
}
