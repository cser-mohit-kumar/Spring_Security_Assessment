package com.capgemini.model.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.capgemini.model.entity.Project;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Integer> {
    List<Project> findByStudentId(Integer studentId);
    Optional<Project> findByIdAndStudentId(Integer id, Integer studentId);
}
