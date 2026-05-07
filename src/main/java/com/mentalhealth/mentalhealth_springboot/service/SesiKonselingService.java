package com.mentalhealth.mentalhealth_springboot.service;

import com.mentalhealth.mentalhealth_springboot.model.Konselor;
import com.mentalhealth.mentalhealth_springboot.model.Mahasiswa;
import com.mentalhealth.mentalhealth_springboot.model.SesiKonseling;
import com.mentalhealth.mentalhealth_springboot.repository.KonselorRepository;
import com.mentalhealth.mentalhealth_springboot.repository.MahasiswaRepository;
import com.mentalhealth.mentalhealth_springboot.repository.SesiKonselingRepository;
import org.springframework.stereotype.Service;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
public class SesiKonselingService {

    private final SesiKonselingRepository sesiRepo;
    private final MahasiswaRepository     mhsRepo;
    private final KonselorRepository      kRepo;

    public SesiKonselingService(SesiKonselingRepository sesiRepo,
                                MahasiswaRepository mhsRepo,
                                KonselorRepository kRepo) {
        this.sesiRepo = sesiRepo;
        this.mhsRepo  = mhsRepo;
        this.kRepo    = kRepo;
    }

    public List<SesiKonseling> getAll()                           { return sesiRepo.findAll(); }
    public Optional<SesiKonseling> getById(String id)            { return sesiRepo.findById(id); }
    public List<SesiKonseling> getByStatus(String status)        { return sesiRepo.findByStatus(status); }
    public List<SesiKonseling> getByMahasiswa(Integer idMhs)     { return sesiRepo.findByMahasiswaIdMahasiswa(idMhs); }
    public long count()                                           { return sesiRepo.count(); }

    /** Buat sesi baru dengan status "Menunggu" */
    public SesiKonseling ajukan(Integer idMahasiswa, Integer idKonselor, String catatan) {
        Mahasiswa mhs = mhsRepo.findById(idMahasiswa)
            .orElseThrow(() -> new IllegalArgumentException("Mahasiswa tidak ditemukan"));
        Konselor k = kRepo.findById(idKonselor)
            .orElseThrow(() -> new IllegalArgumentException("Konselor tidak ditemukan"));

        int nextNum = sesiRepo.findAll().stream()
            .map(SesiKonseling::getIdKonseling)
            .filter(id -> id != null && id.startsWith("S"))
            .mapToInt(id -> {
                try { return Integer.parseInt(id.substring(1)); } catch (Exception e) { return 0; }
            })
            .max().orElse(0) + 1;

        String idSesi = "S" + String.format("%03d", nextNum);
        SesiKonseling sesi = new SesiKonseling(idSesi, new Date(), catatan, mhs, k);
        sesi.setStatus("Menunggu");
        return sesiRepo.save(sesi);
    }

    /** Psikolog setujui / tolak sesi */
    public SesiKonseling updateStatus(String idSesi, String status) {
        SesiKonseling sesi = sesiRepo.findById(idSesi)
            .orElseThrow(() -> new IllegalArgumentException("Sesi tidak ditemukan"));
        sesi.setStatus(status);
        return sesiRepo.save(sesi);
    }

    /** Psikolog simpan rekomendasi */
    public SesiKonseling simpanRekomendasi(String idSesi, String rekomendasi) {
        SesiKonseling sesi = sesiRepo.findById(idSesi)
            .orElseThrow(() -> new IllegalArgumentException("Sesi tidak ditemukan"));
        sesi.setRekomendasi(rekomendasi);
        return sesiRepo.save(sesi);
    }

    public void deleteById(String id)                            { sesiRepo.deleteById(id); }
}
