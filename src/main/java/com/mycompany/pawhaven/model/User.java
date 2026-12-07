/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.pawhaven.model;

import java.io.Serializable;

/** Identitas dasar dan perilaku masuk yang diwarisi Admin dan Adopter. */
public abstract class User implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Nama akun untuk login. */
    private String username;

    /** Kata sandi akun demo. */
    private String password;

    /** Nama yang ditampilkan. */
    private String nama;

    /**
     * Membuat objek User dengan data yang diberikan.
     *
     * @param username nama akun
     * @param password kata sandi akun
     * @param nama nama yang ditampilkan
     */
    public User(String username, String password, String nama) {
        this.username = username;
        this.password = password;
        this.nama = nama;
    }

    /**
     * Mengembalikan nama akun.
     *
     * @return nama akun
     */
    public String getUsername() {
        return username;
    }

    /**
     * Memperbarui nama akun.
     *
     * @param username nama akun
     */
    public void setUsername(String username) {
        if (username != null && !username.trim().isEmpty()) {
            this.username = username;
        }
    }

    /**
     * Mengembalikan kata sandi akun.
     *
     * @return kata sandi akun
     */
    public String getPassword() {
        return password;
    }

    /**
     * Memperbarui kata sandi akun.
     *
     * @param password kata sandi akun
     */
    public void setPassword(String password) {
        if (password != null && !password.trim().isEmpty()) {
            this.password = password;
        }
    }

    /**
     * Mengembalikan nama yang ditampilkan.
     *
     * @return nama yang ditampilkan
     */
    public String getNama() {
        return nama;
    }

    /**
     * Memperbarui nama yang ditampilkan.
     *
     * @param nama nama yang ditampilkan
     */
    public void setNama(String nama) {
        if (nama != null && !nama.trim().isEmpty()) {
            this.nama = nama;
        }
    }

    /**
     * Mencocokkan kredensial dengan akun ini.
     *
     * @param username nama akun
     * @param password kata sandi akun
     * @return true jika nama akun dan kata sandi cocok
     */
    public boolean login(String username, String password) {
        return this.username.equals(username) && this.password.equals(password);
    }

    /** Menampilkan pilihan menu terminal untuk peran akun ini. */
    public abstract void tampilkanMenu();
}
