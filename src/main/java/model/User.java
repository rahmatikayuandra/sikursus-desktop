package model;

public class User {

    private final int idUser;
    private final String username;
    private final String namaLengkap;
    private final String email;
    private final String noHp;
    private final String fotoProfil;
    private final String role;
    private final boolean aktif;

    // Constructor lama dipertahankan
    // agar fitur lama tidak mengalami error.
    public User(int idUser, String username, String role, boolean aktif) {
        this(
            idUser,
            username,
            null,
            null,
            null,
            null,
            role,
            aktif
        );
    }

    // Constructor lengkap untuk data profil.
    public User(
        int idUser,
        String username,
        String namaLengkap,
        String email,
        String noHp,
        String fotoProfil,
        String role,
        boolean aktif
    ) {
        this.idUser = idUser;
        this.username = username;
        this.namaLengkap = namaLengkap;
        this.email = email;
        this.noHp = noHp;
        this.fotoProfil = fotoProfil;
        this.role = role;
        this.aktif = aktif;
    }

    public int getIdUser() {
        return idUser;
    }

    public String getUsername() {
        return username;
    }

    public String getNamaLengkap() {
        return namaLengkap;
    }

    public String getEmail() {
        return email;
    }

    public String getNoHp() {
        return noHp;
    }

    public String getFotoProfil() {
        return fotoProfil;
    }

    public String getRole() {
        return role;
    }

    public boolean isAktif() {
        return aktif;
    }

    public boolean isAdmin() {
        return "ADMIN".equalsIgnoreCase(role);
    }
}
