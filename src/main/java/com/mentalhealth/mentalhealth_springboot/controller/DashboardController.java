package com.mentalhealth.mentalhealth_springboot.controller;

import com.mentalhealth.mentalhealth_springboot.model.*;
import com.mentalhealth.mentalhealth_springboot.service.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class DashboardController {

    private final MahasiswaService     mahasiswaService;
    private final KonselorService      konselorService;
    private final TesMentalService     tesMentalService;
    private final SesiKonselingService sesiService;
    private final LaporanMentalService laporanService;

    public DashboardController(MahasiswaService mahasiswaService,
                               KonselorService konselorService,
                               TesMentalService tesMentalService,
                               SesiKonselingService sesiService,
                               LaporanMentalService laporanService) {
        this.mahasiswaService = mahasiswaService;
        this.konselorService  = konselorService;
        this.tesMentalService = tesMentalService;
        this.sesiService      = sesiService;
        this.laporanService   = laporanService;
    }

    // ── Helper ───────────────────────────────────────────────────
    private boolean isLoggedIn(HttpSession session) {
        return session.getAttribute("role") != null;
    }

    private String getRole(HttpSession session) {
        Object role = session.getAttribute("role");
        return role != null ? role.toString() : null;
    }

    // ════════════════════════════════════════════════════════════
    //  LOGIN
    // ════════════════════════════════════════════════════════════

    // ✅ GET login — ini yang hilang sebelumnya!
    @GetMapping({"/", "/login"})
    public String loginPage(HttpSession session, Model model) {
        if (isLoggedIn(session)) return "redirect:/dashboard";
        model.addAttribute("title", "Login - MentalCare");
        return "login";
    }

    // ✅ POST login
    @PostMapping("/login")
    public String doLogin(@RequestParam String username,
                          @RequestParam String password,
                          HttpSession session,
                          RedirectAttributes ra) {

        String user = username.trim().toLowerCase();
        String pass = password.trim();

        // ── Admin (hardcode) ──────────────────────────────────────
        if (user.equals("admin") && pass.equals("admin123")) {
            session.setAttribute("role",     "ADMIN");
            session.setAttribute("namaUser", "Admin");
            return "redirect:/dashboard";
        }

        // ── Psikolog dari database ────────────────────────────────
        Konselor foundKonselor = konselorService.getAll().stream()
            .filter(k -> k.getUsername() != null)
            .filter(k -> k.getUsername().equalsIgnoreCase(user))
            .findFirst().orElse(null);

        if (foundKonselor != null) {
            if (foundKonselor.getPassword() != null &&
                foundKonselor.getPassword().equals(pass)) {
                session.setAttribute("role",       "PSIKOLOG");
                session.setAttribute("namaUser",   foundKonselor.getNama());
                session.setAttribute("idKonselor", foundKonselor.getIdKonselor());
                return "redirect:/dashboard";
            } else {
                ra.addFlashAttribute("error", "Password salah.");
                return "redirect:/login";
            }
        }

        // ── Mahasiswa dari database ───────────────────────────────
        if (pass.equals("mhs123")) {
            Mahasiswa found = mahasiswaService.getAll().stream()
                .filter(m -> m.getNama() != null && !m.getNama().isEmpty())
                .filter(m -> m.getNama().split(" ")[0].toLowerCase().equals(user))
                .findFirst().orElse(null);

            if (found != null) {
                session.setAttribute("role",        "MAHASISWA");
                session.setAttribute("namaUser",    found.getNama());
                session.setAttribute("idMahasiswa", found.getIdMahasiswa());
                return "redirect:/dashboard";
            }
        }

        ra.addFlashAttribute("error", "Username atau password salah.");
        return "redirect:/login";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    // ════════════════════════════════════════════════════════════
    //  DASHBOARD
    // ════════════════════════════════════════════════════════════
    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        if (!isLoggedIn(session)) return "redirect:/login";

        model.addAttribute("title",    "Dashboard Utama");
        model.addAttribute("role",     getRole(session));
        model.addAttribute("namaUser", session.getAttribute("namaUser"));
        model.addAttribute("totalMhs",  mahasiswaService.count());
        model.addAttribute("totalK",    konselorService.count());
        model.addAttribute("totalTes",  tesMentalService.count());
        model.addAttribute("totalSesi", sesiService.count());
        model.addAttribute("totalLap",  laporanService.count());

        String role = getRole(session);
        if ("MAHASISWA".equals(role)) {
            Integer idMhs = (Integer) session.getAttribute("idMahasiswa");
            model.addAttribute("daftarTes",  tesMentalService.getByMahasiswa(idMhs));
            model.addAttribute("daftarSesi", sesiService.getByMahasiswa(idMhs));
            model.addAttribute("daftarLap",  laporanService.getByMahasiswa(idMhs));
        }
        return "dashboard";
    }

    // ════════════════════════════════════════════════════════════
    //  MAHASISWA CRUD
    // ════════════════════════════════════════════════════════════
    @GetMapping("/mahasiswa")
    public String listMahasiswa(HttpSession session, Model model) {
        if (!isLoggedIn(session)) return "redirect:/login";
        model.addAttribute("title",          "Manajemen Mahasiswa");
        model.addAttribute("daftarMahasiswa", mahasiswaService.getAll());
        model.addAttribute("newMahasiswa",    new Mahasiswa());
        model.addAttribute("role",            getRole(session));
        model.addAttribute("namaUser",        session.getAttribute("namaUser"));
        return "mahasiswa";
    }

    @PostMapping("/mahasiswa/tambah")
    public String tambahMahasiswa(@ModelAttribute Mahasiswa m, HttpSession session, RedirectAttributes ra) {
        if (!isLoggedIn(session)) return "redirect:/login";
        mahasiswaService.save(m);
        ra.addFlashAttribute("sukses", "Mahasiswa berhasil ditambahkan.");
        return "redirect:/mahasiswa";
    }

    @PostMapping("/mahasiswa/edit/{id}")
    public String editMahasiswa(@PathVariable Integer id, @ModelAttribute Mahasiswa m, HttpSession session, RedirectAttributes ra) {
        if (!isLoggedIn(session)) return "redirect:/login";
        m.setIdMahasiswa(id);
        mahasiswaService.save(m);
        ra.addFlashAttribute("sukses", "Data berhasil diperbarui.");
        return "redirect:/mahasiswa";
    }

    @GetMapping("/mahasiswa/hapus/{id}")
    public String hapusMahasiswa(@PathVariable Integer id, HttpSession session, RedirectAttributes ra) {
        if (!isLoggedIn(session)) return "redirect:/login";
        mahasiswaService.deleteById(id);
        ra.addFlashAttribute("sukses", "Mahasiswa berhasil dihapus.");
        return "redirect:/mahasiswa";
    }

    // ════════════════════════════════════════════════════════════
    //  KONSELOR CRUD
    // ════════════════════════════════════════════════════════════
    @GetMapping("/konselor")
    public String listKonselor(HttpSession session, Model model) {
        if (!isLoggedIn(session)) return "redirect:/login";
        model.addAttribute("title",        "Manajemen Konselor");
        model.addAttribute("daftarKonselor", konselorService.getAll());
        model.addAttribute("newKonselor",    new Konselor());
        model.addAttribute("role",           getRole(session));
        model.addAttribute("namaUser",       session.getAttribute("namaUser"));
        return "konselor";
    }

    @PostMapping("/konselor/tambah")
    public String tambahKonselor(@ModelAttribute Konselor k, HttpSession session, RedirectAttributes ra) {
        if (!isLoggedIn(session)) return "redirect:/login";
        konselorService.save(k);
        ra.addFlashAttribute("sukses", "Konselor berhasil ditambahkan.");
        return "redirect:/konselor";
    }

    @GetMapping("/konselor/hapus/{id}")
    public String hapusKonselor(@PathVariable Integer id, HttpSession session, RedirectAttributes ra) {
        if (!isLoggedIn(session)) return "redirect:/login";
        konselorService.deleteById(id);
        ra.addFlashAttribute("sukses", "Konselor berhasil dihapus.");
        return "redirect:/konselor";
    }

    // ════════════════════════════════════════════════════════════
    //  TES MENTAL
    // ════════════════════════════════════════════════════════════
    @GetMapping("/tes-mental")
    public String listTesMental(HttpSession session, Model model) {
        if (!isLoggedIn(session)) return "redirect:/login";
        String role = getRole(session);
        model.addAttribute("title", "Tes Kesehatan Mental");
        if ("MAHASISWA".equals(role)) {
            Integer idMhs = (Integer) session.getAttribute("idMahasiswa");
            model.addAttribute("daftarTes", tesMentalService.getByMahasiswa(idMhs));
        } else {
            model.addAttribute("daftarTes", tesMentalService.getAll());
        }
        model.addAttribute("daftarMahasiswa", mahasiswaService.getAll());
        model.addAttribute("role",     role);
        model.addAttribute("namaUser", session.getAttribute("namaUser"));
        return "tes-mental";
    }

    @PostMapping("/tes-mental/tambah")
    public String tambahTes(@RequestParam Integer idMahasiswa, @RequestParam Integer skor, HttpSession session, RedirectAttributes ra) {
        if (!isLoggedIn(session)) return "redirect:/login";
        tesMentalService.buatTes(idMahasiswa, skor);
        ra.addFlashAttribute("sukses", "Tes mental berhasil dicatat.");
        return "redirect:/tes-mental";
    }

    // ════════════════════════════════════════════════════════════
    //  SESI KONSELING
    // ════════════════════════════════════════════════════════════
    @GetMapping("/sesi-konseling")
    public String listSesi(HttpSession session, Model model) {
        if (!isLoggedIn(session)) return "redirect:/login";
        String role = getRole(session);
        model.addAttribute("title", "Sesi Konseling");
        if ("MAHASISWA".equals(role)) {
            Integer idMhs = (Integer) session.getAttribute("idMahasiswa");
            model.addAttribute("daftarSesi", sesiService.getByMahasiswa(idMhs));
        } else {
            model.addAttribute("daftarSesi",  sesiService.getAll());
            model.addAttribute("pendingSesi", sesiService.getByStatus("Menunggu"));
        }
        model.addAttribute("daftarMahasiswa", mahasiswaService.getAll());
        model.addAttribute("daftarKonselor",  konselorService.getAll());
        model.addAttribute("role",     role);
        model.addAttribute("namaUser", session.getAttribute("namaUser"));
        return "sesi-konseling";
    }

    @PostMapping("/sesi-konseling/ajukan")
    public String ajukanSesi(@RequestParam Integer idMahasiswa, @RequestParam Integer idKonselor,
                             @RequestParam String catatan, HttpSession session, RedirectAttributes ra) {
        if (!isLoggedIn(session)) return "redirect:/login";
        sesiService.ajukan(idMahasiswa, idKonselor, catatan);
        ra.addFlashAttribute("sukses", "Pengajuan berhasil.");
        return "redirect:/sesi-konseling";
    }

    @PostMapping("/sesi-konseling/approve/{id}")
    public String approveSesi(@PathVariable String id, @RequestParam String status,
                              HttpSession session, RedirectAttributes ra) {
        if (!isLoggedIn(session)) return "redirect:/login";
        sesiService.updateStatus(id, status);
        ra.addFlashAttribute("sukses", "Status sesi diperbarui.");
        return "redirect:/sesi-konseling";
    }

    // ════════════════════════════════════════════════════════════
    //  LAPORAN MENTAL
    // ════════════════════════════════════════════════════════════
    @GetMapping("/laporan")
    public String listLaporan(HttpSession session, Model model) {
        if (!isLoggedIn(session)) return "redirect:/login";
        String role = getRole(session);
        model.addAttribute("title", "Laporan Kesehatan");
        if ("MAHASISWA".equals(role)) {
            Integer idMhs = (Integer) session.getAttribute("idMahasiswa");
            model.addAttribute("daftarLaporan", laporanService.getByMahasiswa(idMhs));
        } else {
            model.addAttribute("daftarLaporan", laporanService.getAll());
        }
        model.addAttribute("daftarMahasiswa", mahasiswaService.getAll());
        model.addAttribute("role",     role);
        model.addAttribute("namaUser", session.getAttribute("namaUser"));
        return "laporan";
    }

    @PostMapping("/laporan/generate")
    public String generateLaporan(@RequestParam Integer idMahasiswa, @RequestParam String ringkasan,
                                  HttpSession session, RedirectAttributes ra) {
        if (!isLoggedIn(session)) return "redirect:/login";
        laporanService.generate(idMahasiswa, ringkasan);
        ra.addFlashAttribute("sukses", "Laporan berhasil dibuat.");
        return "redirect:/laporan";
    }
}