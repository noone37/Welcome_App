// package com.tejas.manager.config;

// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.context.ApplicationContext;
// import org.springframework.web.filter.OncePerRequestFilter;

// import com.tejas.manager.service.AgentService;

// import jakarta.servlet.FilterChain;
// import jakarta.servlet.ServletException;
// import jakarta.servlet.http.HttpServletRequest;
// import jakarta.servlet.http.HttpServletResponse;

// public class JwtFilter extends OncePerRequestFilter {

//     @Autowired
//     private ApplicationContext context;

//     @Override
//     protected void doFilterInternal(
//         HttpServletRequest request, HttpServletResponse response,
//         FilterChain filterChain
//     ) throws ServletException, java.io.IOException {

//         String authHeader = request.getHeader("Authorization");
//         String token = null;
//         String email = null;
//         if (authHeader != null && authHeader.startsWith("Bearer ")) {
//             token = authHeader.substring(7);
//             Object semail = context.getBean(AgentService.class).createAgent(null);
//         }

//         filterChain.doFilter(request, response);
//     }

// }
