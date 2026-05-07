package com.mentalhealth.mentalhealth_springboot.repository;

import com.mentalhealth.mentalhealth_springboot.model.SesiKonseling;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface SesiKonselingRepository extends JpaRepository<SesiKonseling, String> {
    List<SesiKonseling> findByMahasiswaIdMahasiswa(Integer idMahasiswa);
    List<SesiKonseling> findByStatus(String status);
}
