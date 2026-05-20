package com.mentalhealth.mentalhealth_springboot.controller;

import com.mentalhealth.mentalhealth_springboot.model.Konselor;
import com.mentalhealth.mentalhealth_springboot.model.Mahasiswa;
import com.mentalhealth.mentalhealth_springboot.service.KonselorService;
import com.mentalhealth.mentalhealth_springboot.service.MahasiswaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/register")
public class RegisterController {

    private final MahasiswaService mahasiswaService;
    private final KonselorService  konselorService;

    public RegisterController(MahasiswaService mahasiswaService,
                              KonselorService konselorService) {
        this.mahasiswaService = mahasiswaService;
        this.konselorService  = konselorService;
    }

    // ════════════════════════════════════════════════════════════
    //  GET
    // ════════════════════════════════════════════════════════════

    @GetMapping("/mahasiswa")
    public String formMahasiswa(Model model) {
        model.addAttribute("role", "MAHASISWA");
        return "register";
    }

    @GetMapping("/psikolog")
    public String formPsikolog(Model model) {
        model.addAttribute("role", "PSIKOLOG");
        return "register";
    }

    // ════════════════════════════════════════════════════════════
    //  POST — Mahasiswa
    //  Field dari register.html:
    //    name="namaLengkap" → nama
    //    name="username"    → username (dipakai login)
    //    name="kontak"      → kontak
    //    name="password"    → password
    //    name="konfirmasiPassword" → konfirmasiPassword
    //    name="jurusan"     → jurusan
    //    name="semester"    → semester (tidak ada di model, diabaikan)
    // ════════════════════════════════════════════════════════════

    @PostMapping("/mahasiswa")
    public String prosesRegisterMahasiswa(
            @RequestParam("namaLengkap")       String nama,
            @RequestParam("username")          String username,
            @RequestParam("kontak")            String kontak,
            @RequestParam("password")          String password,
            @RequestParam("konfirmasiPassword") String konfirmasiPassword,
            @RequestParam("jurusan")           String jurusan,
            @RequestParam(value = "semester", required = false) String semester, // tidak ada di model, opsional
            Model model,
            RedirectAttributes ra) {

        // ── Validasi password ─────────────────────────────────────
        if (!password.equals(konfirmasiPassword)) {
            model.addAttribute("error", "Password dan konfirmasi password tidak cocok.");
            model.addAttribute("role", "MAHASISWA");
            return "register";
        }

        // ── Validasi username unik (username = kata pertama nama saat login) ──
        boolean usernameSudahAda = mahasiswaService.getAll().stream()
                .anyMatch(m -> m.getNama() != null &&
                               m.getNama().split(" ")[0].equalsIgnoreCase(username.trim()));
        if (usernameSudahAda) {
            model.addAttribute("error", "Username sudah digunakan, coba username lain.");
            model.addAttribute("role", "MAHASISWA");
            return "register";
        }

        // ── Simpan mahasiswa baru ─────────────────────────────────
        // Username dijadikan nama depan agar login bisa cocok dengan logika DashboardController
        // Login logic: nama.split(" ")[0].toLowerCase().equals(username)
        // Maka nama disimpan sebagai: username + " " + namaLengkap
        // supaya kata pertama = username yang diinput
        Mahasiswa m = new Mahasiswa();
        m.setNama(username + " (" + nama + ")"); // Kata pertama = username untuk keperluan login
        m.setJurusan(jurusan);
        m.setKontak(kontak);
        mahasiswaService.save(m);

        ra.addFlashAttribute("sukses",
                "Akun berhasil dibuat! Silakan login dengan username: \""
                + username + "\" dan password: mhs123");
        return "redirect:/login";
    }

    // ════════════════════════════════════════════════════════════
    //  POST — Psikolog
    //  Field dari register.html:
    //    name="namaLengkap"        → nama
    //    name="username"           → username
    //    name="kontak"             → kontak
    //    name="password"           → password
    //    name="konfirmasiPassword" → konfirmasiPassword
    //    name="spesialisasi"       → spesialisasi
    //    name="institusi"          → tidak ada di model Konselor, diabaikan
    // ════════════════════════════════════════════════════════════

@PostMapping("/psikolog")
public String prosesRegisterPsikolog(
        @RequestParam("namaLengkap")        String nama,
        @RequestParam("username")           String username,
        @RequestParam("kontak")             String kontak,
        @RequestParam("password")           String password,
        @RequestParam("konfirmasiPassword") String konfirmasiPassword,
        @RequestParam("spesialisasi")       String spesialisasi,
        @RequestParam(value = "institusi", required = false) String institusi,
        Model model,
        RedirectAttributes ra) {

    if (!password.equals(konfirmasiPassword)) {
        model.addAttribute("error", "Password dan konfirmasi password tidak cocok.");
        model.addAttribute("role", "PSIKOLOG");
        return "register";
    }

    // Validasi username unik
    boolean usernameSudahAda = konselorService.getAll().stream()
            .anyMatch(k -> username.equalsIgnoreCase(k.getUsername()));
    if (usernameSudahAda) {
        model.addAttribute("error", "Username sudah digunakan.");
        model.addAttribute("role", "PSIKOLOG");
        return "register";
    }

    Konselor k = new Konselor();
    k.setNama(nama);
    k.setUsername(username);   // ← simpan username
    k.setPassword(password);   // ← simpan password (plain text)
    k.setSpesialisasi(spesialisasi);
    k.setKontak(kontak);
    konselorService.save(k);

    ra.addFlashAttribute("sukses",
            "Pendaftaran psikolog berhasil! Silakan login dengan username dan password yang didaftarkan.");
    return "redirect:/login";
}

}