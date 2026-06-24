package com.example.skripsi;

public class Laporan {

    private String email;
    private String tanggal;
    private String akademik;
    private String karakter;
    private String kegiatan;

    // Constructor
    public Laporan(String email, String tanggal, String akademik, String karakter, String kegiatan) {
        this.email = email;
        this.tanggal = tanggal;
        this.akademik = akademik;
        this.karakter = karakter;
        this.kegiatan = kegiatan;
    }

    // Getter and Setter
    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTanggal() {
        return tanggal;
    }

    public void setTanggal(String tanggal) {
        this.tanggal = tanggal;
    }

    public String getAkademik() {
        return akademik;
    }

    public void setAkademik(String akademik) {
        this.akademik = akademik;
    }

    public String getKarakter() {
        return karakter;
    }

    public void setKarakter(String karakter) {
        this.karakter = karakter;
    }

    public String getKegiatan() {
        return kegiatan;
    }

    public void setKegiatan(String kegiatan) {
        this.kegiatan = kegiatan;
    }
}
