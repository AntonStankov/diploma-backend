package org.acme.resource;

import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import org.acme.dto.TaskRequest;
import org.acme.entity.Task;
import org.acme.entity.User;
import org.acme.service.TaskService;
import org.acme.service.UserService;
import java.util.List;

@Path("/tasks")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RolesAllowed("user")
public class TaskResource {
    
    @Inject
    TaskService taskService;
    
    @Inject
    UserService userService;
    
    @Context
    SecurityContext securityContext;
    
    private User getCurrentUser() {
        String username = securityContext.getUserPrincipal().getName();
        return userService.findByUsername(username);
    }
    
    @GET
    public Response getAllTasks(@QueryParam("status") Task.TaskStatus status) {
        try {
            User user = getCurrentUser();
            List<Task> tasks;
            
            if (status != null) {
                tasks = taskService.getUserTasksByStatus(user, status);
            } else {
                tasks = taskService.getUserTasks(user);
            }
            
            return Response.ok(tasks).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Failed to fetch tasks")
                    .build();
        }
    }
    
    @GET
    @Path("/{id}")
    public Response getTask(@PathParam("id") Long id) {
        try {
            User user = getCurrentUser();
            Task task = taskService.getTaskById(id, user);
            
            if (task == null) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity("Task not found")
                        .build();
            }
            
            return Response.ok(task).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Failed to fetch task")
                    .build();
        }
    }
    
    @POST
    public Response createTask(TaskRequest request) {
        try {
            if (request.title == null || request.title.trim().isEmpty()) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity("Task title is required")
                        .build();
            }
            
            User user = getCurrentUser();
            Task task = taskService.createTask(request.title, request.description, user);
            
            return Response.status(Response.Status.CREATED).entity(task).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Failed to create task")
                    .build();
        }
    }
    
    @PUT
    @Path("/{id}")
    public Response updateTask(@PathParam("id") Long id, TaskRequest request) {
        try {
            User user = getCurrentUser();
            Task task = taskService.updateTask(id, request.title, request.description, 
                                             request.status, request.dueDate, user);
            
            return Response.ok(task).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(e.getMessage())
                    .build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Failed to update task")
                    .build();
        }
    }
    
    @DELETE
    @Path("/{id}")
    public Response deleteTask(@PathParam("id") Long id) {
        try {
            User user = getCurrentUser();
            boolean deleted = taskService.deleteTask(id, user);
            
            if (!deleted) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity("Task not found")
                        .build();
            }
            
            return Response.noContent().build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Failed to delete task")
                    .build();
        }
    }
}