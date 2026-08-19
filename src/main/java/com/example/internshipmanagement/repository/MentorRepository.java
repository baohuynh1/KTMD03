package com.example.internshipmanagement.repository;

import com.example.internshipmanagement.entity.Mentor;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MentorRepository extends JpaRepository<Mentor, Long> {
}
