package laundry.model;

import laundry.interfaces.Login;

public class Admin extends Pengguna implements Login {

    public Admin(String nama, String username, String password) {
        super(nama, username, password);
    }

    @Override
    public boolean masuk(String username, String password) {
        return getUsername().equals(username)
                && getPassword().equals(password);
    }

    @Override
    public String getHakAkses() {
        return "Administrator";
    }
}