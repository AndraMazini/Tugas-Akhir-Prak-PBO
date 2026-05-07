package com.mentalhealth.mentalhealth_springboot.model;

import jakarta.persistence.*;
import java.util.Date;

/**
 * Relasi KOMPOSISI: LaporanMental *--◆-- 1 Mahasiswa
 * Laporan tidak bisa ada tanpa Mahasiswa
 */
@Entity
@Table(name = "laporan_mental")
public class LaporanMental {

    @Id
    @Column(name = "id_laporan", length = 20)
    private String idLaporan;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "periode_mulai", nullable = false)
    private Date periodeMulai;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "periode_selesai", nullable = false)
    private Date periodeSelesai;

    @Column(name = "ringkasan_kondisi", columnDefinition = "TEXT")
    private String ringkasanKondisi;

    // MANY-TO-ONE ke Mahasiswa (FK: id_mahasiswa)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_mahasiswa", nullable = false)
    private Mahasiswa mahasiswa;

    public LaporanMental() {}

    public LaporanMental(String idLaporan, Date periodeMulai, Date periodeSelesai,
                         String ringkasanKondisi, Mahasiswa mahasiswa) {
        this.idLaporan        = idLaporan;
        this.periodeMulai     = periodeMulai;
        this.periodeSelesai   = periodeSelesai;
        this.ringkasanKondisi = ringkasanKondisi;
        this.mahasiswa        = mahasiswa;
    }

    // Getter & Setter
    public String    getIdLaporan()                           { return idLaporan; }
    public void      setIdLaporan(String idLaporan)           { this.idLaporan = idLaporan; }
    public Date      getPeriodeMulai()                        { return periodeMulai; }
    public void      setPeriodeMulai(Date periodeMulai)       { this.periodeMulai = periodeMulai; }
    public Date      getPeriodeSelesai()                      { return periodeSelesai; }
    public void      setPeriodeSelesai(Date periodeSelesai)   { this.periodeSelesai = periodeSelesai; }
    public String    getRingkasanKondisi()                    { return ringkasanKondisi; }
    public void      setRingkasanKondisi(String r)            { this.ringkasanKondisi = r; }
    public Mahasiswa getMahasiswa()                           { return mahasiswa; }
    public void      setMahasiswa(Mahasiswa mahasiswa)        { this.mahasiswa = mahasiswa; }

    // Helper untuk view
    public Integer getIdMahasiswa() {
        return mahasiswa != null ? mahasiswa.getIdMahasiswa() : null;
    }
    public String getNamaMahasiswa() {
        return mahasiswa != null ? mahasiswa.getNama() : "-";
    }
}
