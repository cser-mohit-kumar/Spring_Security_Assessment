package com.capgemini.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import com.capgemini.model.entity.Project;
import com.capgemini.model.service.ProjectService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/projects")
public class ProjectController {

    @Autowired
    private ProjectService projectService;

    // Helper: get email of currently authenticated student
    private String getAuthenticatedEmail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication.getName();
    }

    // POST /projects — Create a new project
    @PostMapping
    public ResponseEntity<?> createProject(@Valid @RequestBody Project project) {
        try {
            String email = getAuthenticatedEmail();
            Project created = projectService.createProject(project, email);
            return ResponseEntity.status(HttpStatus.CREATED).body(
                Map.of(
                    "message", "Project created successfully",
                    "data", Map.of(
                        "id", created.getId(),
                        "title", created.getTitle(),
                        "description", created.getDescription() != null ? created.getDescription() : ""
                    )
                )
            );
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                Map.of("error", e.getMessage())
            );
        }
    }

    // GET /projects — Get all projects of logged-in student
    @GetMapping
    public ResponseEntity<?> getAllProjects() {
        try {
            String email = getAuthenticatedEmail();
            List<Project> projects = projectService.getProjectsByStudent(email);
            return ResponseEntity.ok(
                Map.of(
                    "message", "Projects fetched successfully",
                    "data", projects
                )
            );
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                Map.of("error", e.getMessage())
            );
        }
    }

    // PUT /projects/{id} — Update a project (only if owned by student)
    @PutMapping("/{id}")
    public ResponseEntity<?> updateProject(@PathVariable Integer id,
                                           @Valid @RequestBody Project project) {
        try {
            String email = getAuthenticatedEmail();
            Project updated = projectService.updateProject(id, project, email);
            return ResponseEntity.ok(
                Map.of(
                    "message", "Project updated successfully",
                    "data", Map.of(
                        "id", updated.getId(),
                        "title", updated.getTitle(),
                        "description", updated.getDescription() != null ? updated.getDescription() : ""
                    )
                )
            );
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                Map.of("error", e.getMessage())
            );
        }
    }

    // DELETE /projects/{id} — Delete a project (only if owned by student)
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteProject(@PathVariable Integer id) {
        try {
            String email = getAuthenticatedEmail();
            projectService.deleteProject(id, email);
            return ResponseEntity.ok(
                Map.of("message", "Project deleted successfully")
            );
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                Map.of("error", e.getMessage())
            );
        }
    }
}
