package com.mentalhealth.mentalhealth_springboot.model;

import jakarta.persistence.*;
import java.util.Date;

/**
 * Relasi ASOSIASI:
 *   SesiKonseling *----> 1 Mahasiswa (MANY-TO-ONE)
 *   SesiKonseling *----> 1 Konselor  (MANY-TO-ONE)
 */
@Entity
@Table(name = "sesi_konseling")
public class SesiKonseling {

    @Id
    @Column(name = "id_sesi", length = 20)
    private String idKonseling;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "tanggal", nullable = false)
    private Date tanggal;

    @Column(name = "catatan", columnDefinition = "TEXT")
    private String catatan;

    @Column(name = "rekomendasi", columnDefinition = "TEXT")
    private String rekomendasi = "-";

    @Column(name = "status", length = 20)
    private String status = "Menunggu";

    // MANY-TO-ONE ke Mahasiswa
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_mahasiswa", nullable = false)
    private Mahasiswa mahasiswa;

    // MANY-TO-ONE ke Konselor
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_konselor", nullable = false)
    private Konselor konselor;

    public SesiKonseling() {}

    public SesiKonseling(String idKonseling, Date tanggal, String catatan,
                         Mahasiswa mahasiswa, Konselor konselor) {
        this.idKonseling = idKonseling;
        this.tanggal     = tanggal;
        this.catatan     = catatan;
        this.mahasiswa   = mahasiswa;
        this.konselor    = konselor;
    }

    // Getter & Setter
    public String    getIdKonseling()                         { return idKonseling; }
    public void      setIdKonseling(String idKonseling)       { this.idKonseling = idKonseling; }
    public Date      getTanggal()                             { return tanggal; }
    public void      setTanggal(Date tanggal)                 { this.tanggal = tanggal; }
    public String    getCatatan()                             { return catatan; }
    public void      setCatatan(String catatan)               { this.catatan = catatan; }
    public String    getRekomendasi()                         { return rekomendasi; }
    public void      setRekomendasi(String rekomendasi)       { this.rekomendasi = rekomendasi; }
    public String    getStatus()                              { return status; }
    public void      setStatus(String status)                 { this.status = status; }
    public Mahasiswa getMahasiswa()                           { return mahasiswa; }
    public void      setMahasiswa(Mahasiswa mahasiswa)        { this.mahasiswa = mahasiswa; }
    public Konselor  getKonselor()                            { return konselor; }
    public void      setKonselor(Konselor konselor)           { this.konselor = konselor; }

    // Helper untuk view
    public Integer getIdMahasiswa() {
        return mahasiswa != null ? mahasiswa.getIdMahasiswa() : null;
    }
    public String getNamaMahasiswa() {
        return mahasiswa != null ? mahasiswa.getNama() : "-";
    }
    public Integer getIdKonselor() {
        return konselor != null ? konselor.getIdKonselor() : null;
    }
    public String getNamaKonselor() {
        return konselor != null ? konselor.getNama() : "-";
    }
}
