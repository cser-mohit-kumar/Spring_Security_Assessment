package com.capgemini.model.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.capgemini.model.entity.Project;
import com.capgemini.model.entity.Student;
import com.capgemini.model.repository.ProjectRepository;

@Service
public class ProjectService {

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private StudentService studentService;

    public Project createProject(Project project, String studentEmail) {
        Student student = studentService.findByEmail(studentEmail);
        project.setStudent(student);
        return projectRepository.save(project);
    }

    public List<Project> getProjectsByStudent(String studentEmail) {
        Student student = studentService.findByEmail(studentEmail);
        return projectRepository.findByStudentId(student.getId());
    }

    public Project updateProject(Integer projectId, Project updatedProject, String studentEmail) {
        Student student = studentService.findByEmail(studentEmail);
        Project existingProject = projectRepository.findByIdAndStudentId(projectId, student.getId())
                .orElseThrow(() -> new RuntimeException("Project not found or you are not authorized to update it"));

        existingProject.setTitle(updatedProject.getTitle());
        existingProject.setDescription(updatedProject.getDescription());

        return projectRepository.save(existingProject);
    }

    public void deleteProject(Integer projectId, String studentEmail) {
        Student student = studentService.findByEmail(studentEmail);
        Project project = projectRepository.findByIdAndStudentId(projectId, student.getId())
                .orElseThrow(() -> new RuntimeException("Project not found or you are not authorized to delete it"));
        projectRepository.delete(project);
    }
}
