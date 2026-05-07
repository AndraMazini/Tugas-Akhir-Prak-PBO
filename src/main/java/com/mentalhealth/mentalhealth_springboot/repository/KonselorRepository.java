package com.mentalhealth.mentalhealth_springboot.repository;

import com.mentalhealth.mentalhealth_springboot.model.Konselor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface KonselorRepository extends JpaRepository<Konselor, Integer> {
}
