package com.mentalhealth.mentalhealth_springboot.repository;

import com.mentalhealth.mentalhealth_springboot.model.TesMental;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TesMentalRepository extends JpaRepository<TesMental, String> {
    List<TesMental> findByMahasiswaIdMahasiswa(Integer idMahasiswa);
}
