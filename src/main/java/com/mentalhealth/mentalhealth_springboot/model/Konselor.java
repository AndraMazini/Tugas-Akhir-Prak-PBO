package com.mentalhealth.mentalhealth_springboot.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "konselor")
public class Konselor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_konselor")
    private Integer idKonselor;

    @Column(name = "nama", nullable = false, length = 100)
    private String nama;

    @Column(name = "username", unique = true, length = 50)
    private String username;

    @Column(name = "password", length = 100)
    private String password;

    @Column(name = "spesialisasi", length = 100)
    private String spesialisasi;

    @Column(name = "kontak", length = 50)
    private String kontak;

    @OneToMany(mappedBy = "konselor")
    private List<SesiKonseling> daftarSesiKonseling = new ArrayList<>();

    public Konselor() {}

    public Konselor(String nama, String spesialisasi, String kontak) {
        this.nama         = nama;
        this.spesialisasi = spesialisasi;
        this.kontak       = kontak;
    }

    // Getter & Setter
    public Integer getIdKonselor()                            { return idKonselor; }
    public void    setIdKonselor(Integer idKonselor)          { this.idKonselor = idKonselor; }
    public String  getNama()                                  { return nama; }
    public void    setNama(String nama)                       { this.nama = nama; }
    public String  getUsername()                              { return username; }
    public void    setUsername(String username)               { this.username = username; }
    public String  getPassword()                              { return password; }
    public void    setPassword(String password)               { this.password = password; }
    public String  getSpesialisasi()                          { return spesialisasi; }
    public void    setSpesialisasi(String spesialisasi)       { this.spesialisasi = spesialisasi; }
    public String  getKontak()                                { return kontak; }
    public void    setKontak(String kontak)                   { this.kontak = kontak; }
    public List<SesiKonseling> getDaftarSesiKonseling()       { return daftarSesiKonseling; }

    @Override
    public String toString() {
        return "Konselor{id=" + idKonselor + ", nama=" + nama + ", spesialisasi=" + spesialisasi + "}";
    }
}