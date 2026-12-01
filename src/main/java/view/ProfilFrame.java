
package view;

import dao.UserDAO;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Image;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.UUID;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import model.User;
import util.PasswordUtil;
import util.UserSession;

public class ProfilFrame extends JFrame {

    // DAO dan data pengguna
    private final UserDAO dao = new UserDAO();
    private User currentUser;

    // Informasi akun
    private final JTextField txtUsername = new JTextField();
    private final JTextField txtRole = new JTextField();
    private final JTextField txtStatus = new JTextField();

    // Form profil
    private final JTextField txtNamaLengkap = new JTextField();
    private final JTextField txtEmail = new JTextField();
    private final JTextField txtNoHp = new JTextField();

    // Foto profil
    private final JLabel lblFoto = new JLabel(
            "Belum ada foto",
            SwingConstants.CENTER
    );

    private File selectedPhoto;
    private String currentPhotoPath;

    // Form password
    private final JPasswordField txtPasswordLama =
            new JPasswordField();

    private final JPasswordField txtPasswordBaru =
            new JPasswordField();

    private final JPasswordField txtKonfirmasiPassword =
            new JPasswordField();

    public ProfilFrame() {
        super("Profil Saya - SIKURSUS Desktop");

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        ViewUtil.setupFrame(this, 950, 780);

        currentUser = UserSession.getCurrentUser();

        if (currentUser == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Sesi pengguna tidak ditemukan. Silakan login kembali."
            );
            dispose();
            return;
        }

        build();
        loadProfile();
    }

    // =========================================
    // MEMBANGUN TAMPILAN
    // =========================================

    private void build() {

        JPanel root = ViewUtil.root("Profil Saya");

        JPanel body = ViewUtil.body();

        JPanel content = new JPanel();
        content.setLayout(
                new BoxLayout(content, BoxLayout.Y_AXIS)
        );
        content.setBackground(ViewUtil.BG);

        // =====================================
        // BAGIAN INFORMASI PROFIL
        // =====================================

        JPanel profileContent = new JPanel();
        profileContent.setLayout(
                new BoxLayout(profileContent, BoxLayout.Y_AXIS)
        );
        profileContent.setBackground(ViewUtil.CARD);

        // Foto dan tombol pilih foto
        JPanel photoPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 15, 8)
        );
        photoPanel.setBackground(ViewUtil.CARD);

        lblFoto.setPreferredSize(new Dimension(120, 120));
        lblFoto.setBorder(
                BorderFactory.createLineBorder(ViewUtil.BORDER)
        );

        JButton btnPilihFoto =
                ViewUtil.updateButton("Pilih Foto");

        btnPilihFoto.addActionListener(e -> choosePhoto());

        photoPanel.add(lblFoto);
        photoPanel.add(btnPilihFoto);

        // Form profil
        JPanel profileForm = ViewUtil.formPanel();

        txtUsername.setEditable(false);
        txtRole.setEditable(false);
        txtStatus.setEditable(false);

        ViewUtil.addFormRow(
                profileForm, 0, "Username", txtUsername
        );

        ViewUtil.addFormRow(
                profileForm, 1, "Role", txtRole
        );

        ViewUtil.addFormRow(
                profileForm, 2, "Status Akun", txtStatus
        );

        ViewUtil.addFormRow(
                profileForm, 3, "Nama Lengkap", txtNamaLengkap
        );

        ViewUtil.addFormRow(
                profileForm, 4, "Email", txtEmail
        );

        ViewUtil.addFormRow(
                profileForm, 5, "Nomor HP", txtNoHp
        );

        JButton btnSimpanProfil =
                ViewUtil.successButton("Simpan Perubahan");

        JButton btnResetProfil =
                ViewUtil.neutralButton("Reset");

        JPanel profileActions = ViewUtil.actionPanel(
                btnSimpanProfil,
                btnResetProfil
        );

        profileContent.add(photoPanel);
        profileContent.add(profileForm);
        profileContent.add(profileActions);

        // =====================================
        // BAGIAN GANTI PASSWORD
        // =====================================

        JPanel passwordForm = ViewUtil.formPanel();

        ViewUtil.addFormRow(
                passwordForm, 0,
                "Password Lama", txtPasswordLama
        );

        ViewUtil.addFormRow(
                passwordForm, 1,
                "Password Baru", txtPasswordBaru
        );

        ViewUtil.addFormRow(
                passwordForm, 2,
                "Konfirmasi Password Baru",
                txtKonfirmasiPassword
        );

        JButton btnGantiPassword =
                ViewUtil.successButton("Ganti Password");

        JButton btnResetPassword =
                ViewUtil.neutralButton("Reset");

        JPanel passwordActions = ViewUtil.actionPanel(
                btnGantiPassword,
                btnResetPassword
        );

        JPanel passwordContent = new JPanel(
                new BorderLayout()
        );
        passwordContent.setBackground(ViewUtil.CARD);
        passwordContent.add(
                passwordForm,
                BorderLayout.CENTER
        );
        passwordContent.add(
                passwordActions,
                BorderLayout.SOUTH
        );

        // Catatan password
        JLabel note = ViewUtil.note(
                "Password baru minimal 6 karakter."
        );

        JPanel notePanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT)
        );
        notePanel.setBackground(ViewUtil.CARD);
        notePanel.add(note);

        JPanel passwordBox = new JPanel(
                new BorderLayout()
        );
        passwordBox.setBackground(ViewUtil.CARD);
        passwordBox.add(
                passwordContent,
                BorderLayout.CENTER
        );
        passwordBox.add(
                notePanel,
                BorderLayout.SOUTH
        );

        // =====================================
        // MENYATUKAN BAGIAN HALAMAN
        // =====================================

        content.add(
                ViewUtil.section(
                        "Informasi Profil",
                        profileContent
                )
        );

        content.add(Box.createVerticalStrut(15));

        content.add(
                ViewUtil.section(
                        "Ganti Password",
                        passwordBox
                )
        );

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        body.add(scroll, BorderLayout.CENTER);

        root.add(body, BorderLayout.CENTER);

        setContentPane(root);

        // =====================================
        // EVENT TOMBOL
        // =====================================

        btnPilihFoto.addActionListener(e -> choosePhoto());

        btnSimpanProfil.addActionListener(e -> saveProfile());

        btnResetProfil.addActionListener(e -> loadProfile());

        btnGantiPassword.addActionListener(
                e -> changePassword()
        );

        btnResetPassword.addActionListener(
                e -> clearPasswordForm()
        );
    }

    // =========================================
    // MEMUAT DATA PROFIL DARI DATABASE
    // =========================================

    private void loadProfile() {

        try {

            User user = dao.findById(
                    currentUser.getIdUser()
            );

            if (user == null) {
                JOptionPane.showMessageDialog(
                        this,
                        "Data pengguna tidak ditemukan."
                );
                return;
            }

            currentUser = user;
            UserSession.setCurrentUser(user);

            txtUsername.setText(user.getUsername());
            txtRole.setText(user.getRole());

            txtStatus.setText(
                    user.isAktif() ? "Aktif" : "Tidak Aktif"
            );

            txtNamaLengkap.setText(
                    user.getNamaLengkap() == null
                    ? ""
                    : user.getNamaLengkap()
            );

            txtEmail.setText(
                    user.getEmail() == null
                    ? ""
                    : user.getEmail()
            );

            txtNoHp.setText(
                    user.getNoHp() == null
                    ? ""
                    : user.getNoHp()
            );

            currentPhotoPath = user.getFotoProfil();
            selectedPhoto = null;

            showPhoto(currentPhotoPath);

        } catch (SQLException ex) {

            ViewUtil.sqlError(
                    this,
                    "Memuat profil",
                    ex
            );
        }
    }

    // =========================================
    // MEMILIH FOTO PROFIL
    // =========================================

    private void choosePhoto() {

        JFileChooser chooser = new JFileChooser();

        chooser.setDialogTitle("Pilih Foto Profil");

        chooser.setFileFilter(
                new FileNameExtensionFilter(
                        "File Gambar (JPG, JPEG, PNG, GIF)",
                        "jpg", "jpeg", "png", "gif"
                )
        );

        int result = chooser.showOpenDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {

            selectedPhoto = chooser.getSelectedFile();

            showPhoto(selectedPhoto.getAbsolutePath());
        }
    }

    // =========================================
    // MENAMPILKAN FOTO PROFIL
    // =========================================

    private void showPhoto(String path) {

        lblFoto.setIcon(null);
        lblFoto.setText("Belum ada foto");

        if (path == null || path.trim().isEmpty()) {
            return;
        }

        File file = new File(path);

        if (!file.exists()) {
            return;
        }

        ImageIcon original = new ImageIcon(path);

        Image scaled = original.getImage().getScaledInstance(
                120,
                120,
                Image.SCALE_SMOOTH
        );

        lblFoto.setText("");
        lblFoto.setIcon(new ImageIcon(scaled));
    }

    // =========================================
    // MENYIMPAN FOTO KE FOLDER PENGGUNA
    // =========================================

    private String copySelectedPhoto() throws IOException {

        if (selectedPhoto == null) {
            return currentPhotoPath;
        }

        String fileName = selectedPhoto.getName();

        int dot = fileName.lastIndexOf(".");

        if (dot < 0) {
            throw new IllegalArgumentException(
                    "Format file foto tidak valid."
            );
        }

        String extension = fileName.substring(dot + 1)
                .toLowerCase();

        Path directory = Paths.get(
                System.getProperty("user.home"),
                ".sikursus",
                "profiles"
        );

        Files.createDirectories(directory);

        String newName =
                currentUser.getIdUser()
                + "_"
                + UUID.randomUUID()
                + "."
                + extension;

        Path destination = directory.resolve(newName);

        Files.copy(
                selectedPhoto.toPath(),
                destination,
                StandardCopyOption.REPLACE_EXISTING
        );

        return destination.toAbsolutePath().toString();
    }

    // =========================================
    // MENYIMPAN PERUBAHAN PROFIL
    // =========================================

    private void saveProfile() {

        String nama = txtNamaLengkap.getText().trim();
        String email = txtEmail.getText().trim();
        String noHp = txtNoHp.getText().trim();

        try {

            if (nama.isEmpty()) {
                throw new IllegalArgumentException(
                        "Nama lengkap wajib diisi."
                );
            }

            String foto = copySelectedPhoto();

            dao.updateProfile(
                    currentUser.getIdUser(),
                    nama,
                    email,
                    noHp,
                    foto
            );

            User updatedUser = dao.findById(
                    currentUser.getIdUser()
            );

            if (updatedUser == null) {
                throw new IllegalStateException(
                        "Data profil tidak ditemukan setelah disimpan."
                );
            }

            currentUser = updatedUser;

            UserSession.setCurrentUser(updatedUser);

            currentPhotoPath = updatedUser.getFotoProfil();
            selectedPhoto = null;

            showPhoto(currentPhotoPath);

            JOptionPane.showMessageDialog(
                    this,
                    "Profil berhasil diperbarui.",
                    "Berhasil",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (IllegalArgumentException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Validasi",
                    JOptionPane.WARNING_MESSAGE
            );

        } catch (IOException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Gagal menyimpan foto profil.\n" + ex.getMessage(),
                    "Kesalahan Foto",
                    JOptionPane.ERROR_MESSAGE
            );

        } catch (SQLException ex) {

            ViewUtil.sqlError(
                    this,
                    "Menyimpan profil",
                    ex
            );

        } catch (IllegalStateException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Kesalahan",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // =========================================
    // MENGGANTI PASSWORD
    // =========================================

    private void changePassword() {

        char[] passwordLama =
                txtPasswordLama.getPassword();

        char[] passwordBaru =
                txtPasswordBaru.getPassword();

        char[] konfirmasi =
                txtKonfirmasiPassword.getPassword();

        try {

            if (passwordLama.length == 0) {
                throw new IllegalArgumentException(
                        "Password lama wajib diisi."
                );
            }

            if (passwordBaru.length == 0) {
                throw new IllegalArgumentException(
                        "Password baru wajib diisi."
                );
            }

            if (passwordBaru.length < 6) {
                throw new IllegalArgumentException(
                        "Password baru minimal 6 karakter."
                );
            }

            if (!Arrays.equals(passwordBaru, konfirmasi)) {
                throw new IllegalArgumentException(
                        "Konfirmasi password baru tidak cocok."
                );
            }

            boolean berhasil = dao.changePassword(
                    currentUser.getIdUser(),
                    passwordLama,
                    passwordBaru
            );

            if (!berhasil) {
                JOptionPane.showMessageDialog(
                        this,
                        "Password lama salah atau password baru "
                        + "sama dengan password lama.",
                        "Gagal Mengganti Password",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            clearPasswordForm();

            JOptionPane.showMessageDialog(
                    this,
                    "Password berhasil diganti.\n"
                    + "Silakan logout dan login kembali "
                    + "menggunakan password baru.",
                    "Berhasil",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (IllegalArgumentException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Validasi Password",
                    JOptionPane.WARNING_MESSAGE
            );

        } catch (SQLException ex) {

            ViewUtil.sqlError(
                    this,
                    "Mengganti password",
                    ex
            );

        } finally {

            Arrays.fill(passwordLama, '\0');
            Arrays.fill(passwordBaru, '\0');
            Arrays.fill(konfirmasi, '\0');

            txtPasswordLama.setText("");
            txtPasswordBaru.setText("");
            txtKonfirmasiPassword.setText("");
        }
    }

    // =========================================
    // RESET FORM PASSWORD
    // =========================================

    private void clearPasswordForm() {

        txtPasswordLama.setText("");
        txtPasswordBaru.setText("");
        txtKonfirmasiPassword.setText("");
    }
}
