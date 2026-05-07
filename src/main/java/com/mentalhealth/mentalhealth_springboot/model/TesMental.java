package com.mentalhealth.mentalhealth_springboot.model;

import jakarta.persistence.*;
import java.util.Date;

/**
 * Relasi KOMPOSISI: TesMental *--◆-- 1 Mahasiswa
 * Kardinalitas: MANY-TO-ONE (banyak tes milik 1 mahasiswa)
 */
@Entity
@Table(name = "tes_mental")
public class TesMental {

    @Id
    @Column(name = "id_tes", length = 20)
    private String idTes;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "tanggal_tes", nullable = false)
    private Date tanggalTes;

    @Column(name = "skor", nullable = false)
    private Integer skor;

    @Column(name = "kondisi", length = 20)
    private String kategoriKondisi;

    // MANY-TO-ONE ke Mahasiswa (FK: id_mahasiswa)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_mahasiswa", nullable = false)
    private Mahasiswa mahasiswa;

    public TesMental() {}

    public TesMental(String idTes, Date tanggalTes, Integer skor, Mahasiswa mahasiswa) {
        this.idTes       = idTes;
        this.tanggalTes  = tanggalTes;
        this.skor        = skor;
        this.mahasiswa   = mahasiswa;
        this.kategoriKondisi = hitungKategori(skor);
    }

    /** 80-100 = Normal | 60-79 = Ringan | 40-59 = Sedang | 0-39 = Berat */
    public String hitungKategori(int skor) {
        if (skor >= 80)      return "Normal";
        else if (skor >= 60) return "Ringan";
        else if (skor >= 40) return "Sedang";
        else                 return "Berat";
    }

    public boolean perluKonseling() {
        return skor != null && skor < 60;
    }

    // Getter & Setter
    public String    getIdTes()                               { return idTes; }
    public void      setIdTes(String idTes)                   { this.idTes = idTes; }
    public Date      getTanggalTes()                          { return tanggalTes; }
    public void      setTanggalTes(Date tanggalTes)           { this.tanggalTes = tanggalTes; }
    public Integer   getSkor()                                { return skor; }
    public void      setSkor(Integer skor) {
        this.skor = skor;
        if (skor != null) this.kategoriKondisi = hitungKategori(skor);
    }
    public String    getKategoriKondisi()                     { return kategoriKondisi; }
    public void      setKategoriKondisi(String k)             { this.kategoriKondisi = k; }
    public Mahasiswa getMahasiswa()                           { return mahasiswa; }
    public void      setMahasiswa(Mahasiswa mahasiswa)        { this.mahasiswa = mahasiswa; }

    // Helper untuk view (menghindari LazyInit di Thymeleaf)
    public Integer getIdMahasiswa() {
        return mahasiswa != null ? mahasiswa.getIdMahasiswa() : null;
    }
    public String getNamaMahasiswa() {
        return mahasiswa != null ? mahasiswa.getNama() : "-";
    }
}
