// package com.tejas.manager.config;

// // import org.springframework.beans.factory.annotation.Autowired;
// // import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
// // import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
// import org.springframework.context.annotation.Bean;
// import org.springframework.security.config.Customizer;
// import org.springframework.security.config.annotation.web.builders.HttpSecurity;
// import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
// import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
// import org.springframework.security.web.SecurityFilterChain;


// @EnableWebSecurity
// public class SecurityConfig {

//     // @Autowired
//     // private JwtFilter jwtFilter;

//     @Bean
//     public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
//         return http
//                     .authorizeHttpRequests(auth -> auth
//                             .requestMatchers("/public/**").permitAll()
//                             .anyRequest().authenticated())
//                     // .oauth2Login(Customizer.withDefaults())
//                     // .formLogin(Customizer.withDefaults())
//                     .formLogin(AbstractHttpConfigurer::disable)   // disables form login
//                     .httpBasic(AbstractHttpConfigurer::disable)
//                     .build();
//                 // .oauth2ResourceServer(oauth2 -> oauth2
//                 //         // .jwt(jwt -> jwt.jwtAuthenticationConverter(new JwtAuthenticationConverter()))
//                 //         .jwt(Customizer.withDefaults()))
//                 // .addFilterBefore(
//                 //         jwtFilter,
//                 //         UsernamePasswordAuthenticationFilter.class)
//     }
// }

// // import org.springframework.context.annotation.Bean;
// // import org.springframework.context.annotation.Configuration;
// // import
// // org.springframework.security.config.annotation.web.builders.HttpSecurity;
// // import
// // org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
// // import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
// // import org.springframework.security.web.SecurityFilterChain;
// // // import org.springframework.security.core.userdetails.*;
// // // import
// // org.springframework.security.provisioning.InMemoryUserDetailsManager;
// // // import org.springframework.security.crypto.password.PasswordEncoder;
// // // import static org.springframework.security.config.Customizer.withDefaults;

// // @Configuration
// // @EnableWebSecurity
// // public class SecurityConfig {

// // // BLock API Access
// // // @Bean
// // // public SecurityFilterChain securityFilterChain(HttpSecurity http) throws
// // Exception {
// // // http
// // // .authorizeHttpRequests(auth -> auth
// // // .requestMatchers("/**").hasRole("USER")
// // // )
// // // .formLogin(withDefaults());
// // // return http.build();
// // // }

// // // @Bean
// // // public UserDetailsService userDetailsService(PasswordEncoder
// // passwordEncoder) {
// // // UserDetails user = User.builder()
// // // .username("user")
// // // .password(passwordEncoder.encode("password"))
// // // .roles("USER")
// // // .build();
// // // UserDetails admin = User.builder()
// // // .username("admin")
// // // .password(passwordEncoder.encode("password"))
// // // .roles("ADMIN", "USER")
// // // .build();
// // // return new InMemoryUserDetailsManager(user, admin);
// // // }

// // // Allow all
// // @Bean
// // public SecurityFilterChain securityFilterChain(HttpSecurity http) throws
// // Exception {
// // // Disable default security and allow all requests
// // http
// // .authorizeHttpRequests(auth -> auth
// // .anyRequest().permitAll() // Allow all requests without authentication
// // )
// // .csrf(csrf -> csrf.disable()); // Disable CSRF protection if not needed (be
// // cautious with this in production)
// // return http.build();
// // }

// // @Bean
// // public BCryptPasswordEncoder passwordEncoder() {
// // return new BCryptPasswordEncoder();
// // }
// // }
