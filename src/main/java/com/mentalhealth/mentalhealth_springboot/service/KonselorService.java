package com.mentalhealth.mentalhealth_springboot.service;

import com.mentalhealth.mentalhealth_springboot.model.Konselor;
import com.mentalhealth.mentalhealth_springboot.repository.KonselorRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class KonselorService {

    private final KonselorRepository repo;

    public KonselorService(KonselorRepository repo) {
        this.repo = repo;
    }

    public List<Konselor> getAll()                           { return repo.findAll(); }
    public Optional<Konselor> getById(Integer id)            { return repo.findById(id); }
    public Konselor save(Konselor k)                         { return repo.save(k); }
    public void deleteById(Integer id)                       { repo.deleteById(id); }
    public long count()                                      { return repo.count(); }
}
