package com.mentalhealth.mentalhealth_springboot.service;

import com.mentalhealth.mentalhealth_springboot.model.LaporanMental;
import com.mentalhealth.mentalhealth_springboot.model.Mahasiswa;
import com.mentalhealth.mentalhealth_springboot.repository.LaporanMentalRepository;
import com.mentalhealth.mentalhealth_springboot.repository.MahasiswaRepository;
import org.springframework.stereotype.Service;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
public class LaporanMentalService {

    private final LaporanMentalRepository laporanRepo;
    private final MahasiswaRepository     mhsRepo;

    public LaporanMentalService(LaporanMentalRepository laporanRepo, MahasiswaRepository mhsRepo) {
        this.laporanRepo = laporanRepo;
        this.mhsRepo     = mhsRepo;
    }

    public List<LaporanMental> getAll()                           { return laporanRepo.findAll(); }
    public Optional<LaporanMental> getById(String id)            { return laporanRepo.findById(id); }
    public List<LaporanMental> getByMahasiswa(Integer idMhs)     { return laporanRepo.findByMahasiswaIdMahasiswa(idMhs); }
    public long count()                                           { return laporanRepo.count(); }

    public LaporanMental generate(Integer idMahasiswa, String ringkasan) {
        Mahasiswa mhs = mhsRepo.findById(idMahasiswa)
            .orElseThrow(() -> new IllegalArgumentException("Mahasiswa tidak ditemukan"));

        int nextNum = laporanRepo.findAll().stream()
            .map(LaporanMental::getIdLaporan)
            .filter(id -> id != null && id.startsWith("L"))
            .mapToInt(id -> {
                try { return Integer.parseInt(id.substring(1)); } catch (Exception e) { return 0; }
            })
            .max().orElse(0) + 1;

        String idLaporan = "L" + String.format("%03d", nextNum);
        LaporanMental laporan = new LaporanMental(idLaporan, new Date(), new Date(), ringkasan, mhs);
        return laporanRepo.save(laporan);
    }

    public void deleteById(String id)                            { laporanRepo.deleteById(id); }
}
