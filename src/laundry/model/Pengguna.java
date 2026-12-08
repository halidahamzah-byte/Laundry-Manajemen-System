package laundry.model;

public abstract class Pengguna {

    // Atribut pengguna (Encapsulation)
    private String nama;
    private String username;
    private String password;

    // Constructor
    public Pengguna(String nama, String username, String password) {
        this.nama = nama;
        this.username = username;
        this.password = password;
    }

    // Getter nama
    public String getNama() {
        return nama;
    }

    // Getter username
    public String getUsername() {
        return username;
    }

    // Getter password
    public String getPassword() {
        return password;
    }

    // Method abstract untuk menentukan hak akses
    public abstract String getHakAkses();
}