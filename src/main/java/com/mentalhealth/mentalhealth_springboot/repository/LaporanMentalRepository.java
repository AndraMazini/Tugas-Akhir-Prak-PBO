package com.mentalhealth.mentalhealth_springboot.repository;

import com.mentalhealth.mentalhealth_springboot.model.LaporanMental;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface LaporanMentalRepository extends JpaRepository<LaporanMental, String> {
    List<LaporanMental> findByMahasiswaIdMahasiswa(Integer idMahasiswa);
}
