package org.acme.resource;

import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import org.acme.entity.User;
import org.acme.service.UserService;

@Path("/users")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RolesAllowed("user")
public class UserResource {
    
    @Inject
    UserService userService;
    
    @Context
    SecurityContext securityContext;
    
    @GET
    @Path("/profile")
    public Response getProfile() {
        try {
            String username = securityContext.getUserPrincipal().getName();
            User user = userService.findByUsername(username);
            
            if (user == null) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity("User not found")
                        .build();
            }
            
            // Create a safe response without password
            var userProfile = new Object() {
                public final Long id = user.id;
                public final String username = user.username;
                public final String email = user.email;
                public final String roles = user.roles;
                public final java.time.LocalDateTime createdAt = user.createdAt;
            };
            
            return Response.ok(userProfile).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Failed to fetch profile")
                    .build();
        }
    }
}