package com.mentalhealth.mentalhealth_springboot.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "mahasiswa")
public class Mahasiswa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_mahasiswa")
    private Integer idMahasiswa;

    @Column(name = "nama", nullable = false, length = 100)
    private String nama;

    @Column(name = "jurusan", length = 100)
    private String jurusan;

    @Column(name = "kontak", length = 50)
    private String kontak;

    // Komposisi ONE-TO-MANY: TesMental tidak bisa hidup tanpa Mahasiswa
    @OneToMany(mappedBy = "mahasiswa", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TesMental> daftarTesMental = new ArrayList<>();

    // Komposisi ONE-TO-MANY: LaporanMental tidak bisa hidup tanpa Mahasiswa
    @OneToMany(mappedBy = "mahasiswa", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<LaporanMental> daftarLaporan = new ArrayList<>();

    // Asosiasi ONE-TO-MANY: SesiKonseling dimiliki bersama Mahasiswa & Konselor
    @OneToMany(mappedBy = "mahasiswa", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SesiKonseling> daftarSesiKonseling = new ArrayList<>();

    public Mahasiswa() {}

    public Mahasiswa(String nama, String jurusan, String kontak) {
        this.nama    = nama;
        this.jurusan = jurusan;
        this.kontak  = kontak;
    }

    // Getter & Setter
    public Integer getIdMahasiswa()                      { return idMahasiswa; }
    public void    setIdMahasiswa(Integer idMahasiswa)   { this.idMahasiswa = idMahasiswa; }
    public String  getNama()                             { return nama; }
    public void    setNama(String nama)                  { this.nama = nama; }
    public String  getJurusan()                          { return jurusan; }
    public void    setJurusan(String jurusan)            { this.jurusan = jurusan; }
    public String  getKontak()                           { return kontak; }
    public void    setKontak(String kontak)              { this.kontak = kontak; }
    public List<TesMental>     getDaftarTesMental()      { return daftarTesMental; }
    public List<LaporanMental> getDaftarLaporan()        { return daftarLaporan; }
    public List<SesiKonseling> getDaftarSesiKonseling()  { return daftarSesiKonseling; }

    @Override
    public String toString() {
        return "Mahasiswa{id=" + idMahasiswa + ", nama=" + nama + ", jurusan=" + jurusan + "}";
    }
}
