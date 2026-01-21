package org.acme.resource;

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.acme.dto.AuthResponse;
import org.acme.dto.LoginRequest;
import org.acme.dto.RegisterRequest;
import org.acme.entity.User;
import org.acme.service.JwtService;
import org.acme.service.UserService;

@Path("/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AuthResource {
    
    @Inject
    UserService userService;
    
    @Inject
    JwtService jwtService;
    
    @POST
    @Path("/register")
    public Response register(RegisterRequest request) {
        try {
            if (request.username == null || request.password == null || request.email == null) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(new AuthResponse(null, null, "Username, password, and email are required"))
                        .build();
            }
            
            User user = userService.createUser(request.username, request.password, request.email);
            String token = jwtService.generateToken(user);
            
            return Response.status(Response.Status.CREATED)
                    .entity(new AuthResponse(token, user.username, "User registered successfully"))
                    .build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.CONFLICT)
                    .entity(new AuthResponse(null, null, e.getMessage()))
                    .build();
        } catch (Exception e) {
            e.printStackTrace(); // Add logging to see the actual error
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(new AuthResponse(null, null, "Registration failed: " + e.getMessage()))
                    .build();
        }
    }
    
    @POST
    @Path("/login")
    public Response login(LoginRequest request) {
        try {
            if (request.username == null || request.password == null) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(new AuthResponse(null, null, "Username and password are required"))
                        .build();
            }
            
            User user = userService.authenticateUser(request.username, request.password);
            
            if (user == null) {
                return Response.status(Response.Status.UNAUTHORIZED)
                        .entity(new AuthResponse(null, null, "Invalid username or password"))
                        .build();
            }
            
            String token = jwtService.generateToken(user);
            
            return Response.ok(new AuthResponse(token, user.username, "Login successful")).build();
        } catch (Exception e) {
            e.printStackTrace(); // Add logging to see the actual error
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(new AuthResponse(null, null, "Login failed: " + e.getMessage()))
                    .build();
        }
    }
}