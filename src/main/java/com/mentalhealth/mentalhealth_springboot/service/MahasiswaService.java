package com.mentalhealth.mentalhealth_springboot.service;

import com.mentalhealth.mentalhealth_springboot.model.Mahasiswa;
import com.mentalhealth.mentalhealth_springboot.repository.MahasiswaRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class MahasiswaService {

    private final MahasiswaRepository repo;

    public MahasiswaService(MahasiswaRepository repo) {
        this.repo = repo;
    }

    public List<Mahasiswa> getAll()                          { return repo.findAll(); }
    public Optional<Mahasiswa> getById(Integer id)           { return repo.findById(id); }
    public Mahasiswa save(Mahasiswa m)                       { return repo.save(m); }
    public void deleteById(Integer id)                       { repo.deleteById(id); }
    public boolean existsById(Integer id)                    { return repo.existsById(id); }
    public long count()                                      { return repo.count(); }
}
