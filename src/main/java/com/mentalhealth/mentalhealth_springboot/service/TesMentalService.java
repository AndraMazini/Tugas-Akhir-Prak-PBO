package com.mentalhealth.mentalhealth_springboot.service;

import com.mentalhealth.mentalhealth_springboot.model.Mahasiswa;
import com.mentalhealth.mentalhealth_springboot.model.TesMental;
import com.mentalhealth.mentalhealth_springboot.repository.MahasiswaRepository;
import com.mentalhealth.mentalhealth_springboot.repository.TesMentalRepository;
import org.springframework.stereotype.Service;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
public class TesMentalService {

    private final TesMentalRepository tesRepo;
    private final MahasiswaRepository mhsRepo;

    public TesMentalService(TesMentalRepository tesRepo, MahasiswaRepository mhsRepo) {
        this.tesRepo = tesRepo;
        this.mhsRepo = mhsRepo;
    }

    public List<TesMental> getAll()                              { return tesRepo.findAll(); }
    public Optional<TesMental> getById(String id)               { return tesRepo.findById(id); }
    public List<TesMental> getByMahasiswa(Integer idMahasiswa)  { return tesRepo.findByMahasiswaIdMahasiswa(idMahasiswa); }
    public long count()                                          { return tesRepo.count(); }

    /**
     * Buat & simpan TesMental baru.
     * ID di-generate otomatis: T001, T002, dst.
     */
    public TesMental buatTes(Integer idMahasiswa, Integer skor) {
        Mahasiswa mhs = mhsRepo.findById(idMahasiswa)
            .orElseThrow(() -> new IllegalArgumentException("Mahasiswa tidak ditemukan: " + idMahasiswa));

        // Generate ID: cari nomor terbesar dari ID existing
        int nextNum = tesRepo.findAll().stream()
            .map(TesMental::getIdTes)
            .filter(id -> id != null && id.startsWith("T"))
            .mapToInt(id -> {
                try { return Integer.parseInt(id.substring(1)); } catch (Exception e) { return 0; }
            })
            .max().orElse(0) + 1;

        String idTes = "T" + String.format("%03d", nextNum);
        TesMental tes = new TesMental(idTes, new Date(), skor, mhs);
        return tesRepo.save(tes);
    }

    public void deleteById(String id)                           { tesRepo.deleteById(id); }
}
