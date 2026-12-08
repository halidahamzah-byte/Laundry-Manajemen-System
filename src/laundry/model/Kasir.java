package laundry.model;

import laundry.interfaces.Login;

public class Kasir extends Pengguna implements Login {

    public Kasir(String nama, String username, String password) {
        super(nama, username, password);
    }

    @Override
    public boolean masuk(String username, String password) {
        return getUsername().equals(username)
                && getPassword().equals(password);
    }

    @Override
    public String getHakAkses() {
        return "Kasir";
    }
}