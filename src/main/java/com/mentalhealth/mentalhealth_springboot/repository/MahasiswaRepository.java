// ── MahasiswaRepository.java ──────────────────────────────────
package com.mentalhealth.mentalhealth_springboot.repository;

import com.mentalhealth.mentalhealth_springboot.model.Mahasiswa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MahasiswaRepository extends JpaRepository<Mahasiswa, Integer> {
    List<Mahasiswa> findByNamaContainingIgnoreCase(String nama);
}
