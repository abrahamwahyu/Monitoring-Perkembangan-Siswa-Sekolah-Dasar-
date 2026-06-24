package com.example.skripsi;

public class User {
    private String email;
    private String role;
    private String kelas;

    public User(String email, String role, String kelas) {
        this.email = email;
        this.role = role;
        this.kelas = kelas;
    }

    public String getEmail() {
        return email;
    }

    public String getRole() {
        return role;
    }

    public String getKelas() { return kelas; }
}
