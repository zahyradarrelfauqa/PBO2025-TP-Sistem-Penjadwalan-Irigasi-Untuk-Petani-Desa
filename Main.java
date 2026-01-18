import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.io.FileWriter;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;

public class Main extends JFrame {

    private final Color biruHeader = new Color(0, 70, 160);
    private final Color biruSidebar = new Color(23, 58, 120);
    private final Color orangeUAD = new Color(255, 140, 0);
    private final Color bg = new Color(245, 248, 255);

    private final Color borderSoft = new Color(220, 225, 235);
    private final Color textDark = new Color(35, 40, 55);
    private final Color textSoft = new Color(110, 120, 140);

    private final Font FONT_HEADER_BIG = new Font("Segoe UI", Font.BOLD, 34);
    private final Font FONT_HEADER_SUB = new Font("Segoe UI", Font.PLAIN, 14);
    private final Font FONT_WELCOME = new Font("Segoe UI", Font.BOLD, 22);

    private final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 30);
    private final Font FONT_H2 = new Font("Segoe UI", Font.BOLD, 18);
    private final Font FONT_NORMAL = new Font("Segoe UI", Font.PLAIN, 15);
    private final Font FONT_BTN = new Font("Segoe UI", Font.BOLD, 14);
    private final Font FONT_TABLE = new Font("Segoe UI", Font.PLAIN, 15);
    private final Font FONT_TABLE_HEADER = new Font("Segoe UI", Font.BOLD, 15);

    private JPanel contentPanel;
    private JButton btnDashboard, btnPetani, btnLahan, btnJadwal, btnLaporan;

    private DefaultTableModel modelPetani;
    private DefaultTableModel modelLahan;
    private DefaultTableModel modelJadwal;
    private DefaultTableModel modelLaporan;

    private ArrayList<Petani> listPetani = new ArrayList<>();
    private final ArrayList<Lahan> listLahan = new ArrayList<>();
    private final ArrayList<JadwalIrigasi> listJadwal = new ArrayList<>();

    private int simulasiJam = 6;
    private int simulasiMenit = 15;

    private boolean realtime = false;
    private Timer timerRealtime;

    private JLabel lblSimulasiJamGlobal;
    private JLabel lblStatusAktifGlobal;
    private JLabel lblDetailGlobal;
    private JLabel lblNamaGlobal;
    private JLabel lblWaktuGlobal;
    private JLabel lblNextGlobal;

    public Main() {
        setTitle("SIPADI - Sistem Penjadwalan Irigasi");
        setSize(1250, 720);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        seedData();

        add(headerPanel(), BorderLayout.NORTH);
        add(sidebarPanel(), BorderLayout.WEST);

        contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(bg);
        contentPanel.setBorder(new EmptyBorder(18, 18, 18, 18));
        add(contentPanel, BorderLayout.CENTER);

        timerRealtime = new Timer(1000, e -> {
            if (!realtime) return;
            majuMenit(1);
        });

        setActiveMenu(btnDashboard);
        gantiHalaman(panelDashboard());
    }

    private void seedData() {
        listPetani.clear();
        listPetani.add(new Petani("Pak Budi", "Desa Makmur"));
        listPetani.add(new Petani("Pak Agus", "Desa Sejahtera"));
        listPetani.add(new Petani("Sri", "Desa Subur"));
        listPetani.add(new Petani("Pak Anto", "Desa Jaya"));

        listLahan.clear();
        listLahan.add(new Lahan("Pak Budi", "Padi", 2, "Menengah"));
        listLahan.add(new Lahan("Pak Agus", "Jagung", 1, "Tinggi"));
        listLahan.add(new Lahan("Sri", "Cabai", 1, "Menengah"));
        listLahan.add(new Lahan("Pak Anto", "Bawang", 2, "Rendah"));

        listJadwal.clear();
        listJadwal.add(new JadwalIrigasi("Pak Budi", "Desa Makmur", "Padi",
                new IrigasiSawah(), "06:00 - 07:00", "Dijadwalkan", "2026-01-10", 60));

        listJadwal.add(new JadwalIrigasi("Sri", "Desa Subur", "Cabai",
                new IrigasiSawah(), "07:10 - 07:40", "Menunggu", "2026-01-10", 30));

        listJadwal.add(new JadwalIrigasi("Pak Agus", "Desa Sejahtera", "Jagung",
                new IrigasiTetes(), "15:00 - 16:00", "Dijadwalkan", "2026-01-10", 60));
    }

    private int toMenit(String jamHHMM) {
        String[] p = jamHHMM.trim().split(":");
        return Integer.parseInt(p[0]) * 60 + Integer.parseInt(p[1]);
    }

    private int getMenitSekarangSimulasi() {
        return simulasiJam * 60 + simulasiMenit;
    }

    private int getMulaiMenit(JadwalIrigasi j) {
        String w = j.getWaktu();
        if (!w.contains("-")) return -1;
        String mulai = w.split("-")[0].trim();
        return toMenit(mulai);
    }

    private int getSelesaiMenit(JadwalIrigasi j) {
        String w = j.getWaktu();
        if (!w.contains("-")) return -1;
        String selesai = w.split("-")[1].trim();
        return toMenit(selesai);
    }

    private void majuMenit(int delta) {
        int now = getMenitSekarangSimulasi() + delta;
        if (now < 0) now = 0;
        if (now > 23 * 60 + 59) now = 23 * 60 + 59;

        simulasiJam = now / 60;
        simulasiMenit = now % 60;

        updateStatusOtomatis();
        refreshDashboard();
        refreshTabelJadwalJikaAda();
        refreshTabelLaporanJikaAda();
    }

    private JadwalIrigasi getIrigasiBerlangsung() {
        int now = getMenitSekarangSimulasi();
        for (JadwalIrigasi j : listJadwal) {
            if (!j.getWaktu().contains("-")) continue;
            int mulai = getMulaiMenit(j);
            int selesai = getSelesaiMenit(j);
            if (mulai == -1 || selesai == -1) continue;
            if (now >= mulai && now <= selesai) return j;
        }
        return null;
    }

    private ArrayList<JadwalIrigasi> getRecentActivity() {
        ArrayList<JadwalIrigasi> temp = new ArrayList<>(listJadwal);
        temp.sort(Comparator.comparingInt(this::getMulaiMenit));
        if (temp.size() <= 3) return temp;
        return new ArrayList<>(temp.subList(temp.size() - 3, temp.size()));
    }

    private void updateStatusOtomatis() {
        int now = getMenitSekarangSimulasi();

        for (JadwalIrigasi j : listJadwal) {
            int mulai = getMulaiMenit(j);
            int selesai = getSelesaiMenit(j);

            if (mulai == -1 || selesai == -1) continue;

            if (now < mulai) {
                j.setStatus("Menunggu");
            } else if (now >= mulai && now <= selesai) {
                j.setStatus("Sedang Berlangsung");
            } else {
                j.setStatus("Selesai");
            }
        }
    }

    private void refreshDashboard() {
        if (lblSimulasiJamGlobal == null) return;

        JadwalIrigasi aktif = getIrigasiBerlangsung();
        lblSimulasiJamGlobal.setText("Waktu: " + String.format("%02d:%02d", simulasiJam, simulasiMenit));

        if (aktif != null) {
            lblStatusAktifGlobal.setText("Sedang Berlangsung");
            lblStatusAktifGlobal.setForeground(new Color(46, 160, 120));
            lblDetailGlobal.setText("Petani: " + aktif.getNamaPetani()+" | " + aktif.getTanaman() + " | " + aktif.getIrigasi().getJenisIrigasi());
        } else {
            lblStatusAktifGlobal.setText("Tidak ada irigasi berjalan");
            lblStatusAktifGlobal.setForeground(textSoft);

            lblDetailGlobal.setText("Petani: -");
            lblNamaGlobal.setText("Tanaman: - | Irigasi: -");
        }

        if (lblWaktuGlobal != null) lblWaktuGlobal.setText("");
        if (lblNextGlobal != null) lblNextGlobal.setText("");
    }

    private void refreshTabelJadwalJikaAda() {
        if (modelJadwal == null) return;
        modelJadwal.setRowCount(0);

        for (JadwalIrigasi j : listJadwal) {
            modelJadwal.addRow(new Object[]{
                    j.getNamaPetani(),
                    j.getTanaman(),
                    j.getIrigasi().getJenisIrigasi(),
                    j.getWaktu(),
                    j.getStatus()
            });
        }
    }

    private void refreshTabelLaporanJikaAda() {
        if (modelLaporan == null) return;
        modelLaporan.setRowCount(0);

        for (JadwalIrigasi j : listJadwal) {
            modelLaporan.addRow(new Object[]{
                    j.getNamaPetani(),
                    j.getTanaman(),
                    j.getIrigasi().getJenisIrigasi(),
                    j.getWaktu(),
                    j.getDurasiTeks(),
                    j.getStatus()
            });
        }
    }

    private ImageIcon loadImage(String nama, int w, int h) {
        try {
            ImageIcon icon = new ImageIcon(getClass().getResource("/" + nama));
            Image img = icon.getImage().getScaledInstance(w, h, Image.SCALE_SMOOTH);
            return new ImageIcon(img);
        } catch (Exception e) {
            return null;
        }
    }

    private JPanel headerPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(biruHeader);
        header.setPreferredSize(new Dimension(1200, 100));
        header.setBorder(new EmptyBorder(12, 22, 12, 22));

        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        kiri.setOpaque(false);

        JLabel logoSipadi = new JLabel();
        ImageIcon sipadi = loadImage("logo.png", 70, 80);
        if (sipadi != null) logoSipadi.setIcon(sipadi);
        else {
            logoSipadi.setText("LOGO");
            logoSipadi.setForeground(Color.WHITE);
            logoSipadi.setFont(new Font("Segoe UI", Font.BOLD, 18));
        }

        JPanel teks = new JPanel();
        teks.setOpaque(false);
        teks.setLayout(new BoxLayout(teks, BoxLayout.Y_AXIS));

        JLabel judul = new JLabel("SIPADI");
        judul.setForeground(orangeUAD);
        judul.setFont(FONT_HEADER_BIG);

        JLabel sub = new JLabel("Sistem Penjadwalan Irigasi untuk Petani");
        sub.setForeground(Color.WHITE);
        sub.setFont(FONT_HEADER_SUB);

        teks.add(judul);
        teks.add(Box.createVerticalStrut(2));
        teks.add(sub);

        kiri.add(logoSipadi);
        kiri.add(teks);

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        kanan.setOpaque(false);

        JLabel salam = new JLabel("Selamat Datang, Zahyra!");
        salam.setForeground(Color.WHITE);
        salam.setFont(FONT_WELCOME);

        JLabel logoUAD = new JLabel();
        ImageIcon uad = loadImage("UAD.png", 48, 48);
        if (uad != null) logoUAD.setIcon(uad);
        else {
            logoUAD.setText("UAD");
            logoUAD.setForeground(Color.WHITE);
            logoUAD.setFont(new Font("Segoe UI", Font.BOLD, 18));
        }

        kanan.add(salam);
        kanan.add(logoUAD);

        header.add(kiri, BorderLayout.WEST);
        header.add(kanan, BorderLayout.EAST);
        return header;
    }

    private JPanel sidebarPanel() {
        JPanel sidebar = new JPanel();
        sidebar.setBackground(biruSidebar);
        sidebar.setPreferredSize(new Dimension(240, 0));
        sidebar.setLayout(new GridLayout(7, 1, 0, 10));
        sidebar.setBorder(new EmptyBorder(22, 14, 22, 14));

        btnDashboard = menuButton("Dashboard");
        btnPetani = menuButton("Data Petani");
        btnLahan = menuButton("Data Lahan");
        btnJadwal = menuButton("Jadwal Irigasi");
        btnLaporan = menuButton("Laporan Irigasi");

        btnDashboard.addActionListener(e -> {
            setActiveMenu(btnDashboard);
            gantiHalaman(panelDashboard());
        });

        btnPetani.addActionListener(e -> {
            setActiveMenu(btnPetani);
            gantiHalaman(panelDataPetani());
        });

        btnLahan.addActionListener(e -> {
            setActiveMenu(btnLahan);
            gantiHalaman(panelDataLahan());
        });

        btnJadwal.addActionListener(e -> {
            setActiveMenu(btnJadwal);
            gantiHalaman(panelJadwalIrigasi());
        });

        btnLaporan.addActionListener(e -> {
            setActiveMenu(btnLaporan);
            gantiHalaman(panelLaporanIrigasi());
        });

        sidebar.add(btnDashboard);
        sidebar.add(btnPetani);
        sidebar.add(btnLahan);
        sidebar.add(btnJadwal);
        sidebar.add(btnLaporan);

        return sidebar;
    }

    private JButton menuButton(String text) {
        JButton btn = new JButton(text);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btn.setForeground(Color.WHITE);
        btn.setBackground(biruSidebar);
        btn.setBorder(new EmptyBorder(14, 18, 14, 18));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        return btn;
    }

    private void setActiveMenu(JButton activeBtn) {
        JButton[] semua = {btnDashboard, btnPetani, btnLahan, btnJadwal, btnLaporan};
        for (JButton b : semua) {
            if (b != null) b.setBackground(biruSidebar);
        }
        if (activeBtn != null) activeBtn.setBackground(orangeUAD);
    }

    private void gantiHalaman(JPanel panelBaru) {
        contentPanel.removeAll();
        contentPanel.add(panelBaru, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private JPanel whiteCard(int padding) {
        JPanel p = new JPanel();
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderSoft),
                new EmptyBorder(padding, padding, padding, padding)
        ));
        return p;
    }

    private JButton orangeButton(String text) {
        JButton btn = new JButton(text);
        btn.setFocusPainted(false);
        btn.setBackground(orangeUAD);
        btn.setForeground(Color.WHITE);
        btn.setFont(FONT_BTN);
        btn.setBorder(new EmptyBorder(10, 18, 10, 18));
        return btn;
    }

    private JPanel statCard(String title, String value, Color c) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(c);
        card.setBorder(new EmptyBorder(14, 16, 14, 16));

        JLabel t = new JLabel(title);
        t.setForeground(Color.WHITE);
        t.setFont(new Font("Segoe UI", Font.BOLD, 14));

        JLabel v = new JLabel(value);
        v.setForeground(Color.WHITE);
        v.setFont(new Font("Segoe UI", Font.BOLD, 28));

        card.add(t, BorderLayout.NORTH);
        card.add(v, BorderLayout.CENTER);
        return card;
    }

    // ==================== DASHBOARD ====================
    private JPanel panelDashboard() {
        updateStatusOtomatis();

        JPanel root = new JPanel(new BorderLayout(15, 15));
        root.setBackground(bg);

        JLabel title = new JLabel("Dashboard");
        title.setFont(FONT_TITLE);
        title.setForeground(textDark);

        JPanel stats = new JPanel(new GridLayout(1, 4, 12, 12));
        stats.setOpaque(false);

        stats.add(statCard("Jumlah Petani", String.valueOf(listPetani.size()), new Color(70, 130, 250)));
        stats.add(statCard("Jumlah Lahan", String.valueOf(listLahan.size()), new Color(255, 170, 70)));
        stats.add(statCard("Total Jadwal", String.valueOf(listJadwal.size()), new Color(70, 180, 130)));
        stats.add(statCard("Cuaca Hari Ini", "Cerah", new Color(255, 190, 50)));

        JPanel tengah = new JPanel(new BorderLayout(15, 15));
        tengah.setOpaque(false);

        JPanel kiri = new JPanel(new BorderLayout(15, 15));
        kiri.setOpaque(false);

        JPanel jadwalCard = whiteCard(14);
        jadwalCard.setLayout(new BorderLayout(10, 10));

        jadwalCard.setPreferredSize(new Dimension(0, 320));

        JLabel jadwalTitle = new JLabel("Jadwal Irigasi Hari Ini");
        jadwalTitle.setFont(FONT_H2);
        jadwalTitle.setForeground(textDark);
        jadwalCard.add(jadwalTitle, BorderLayout.NORTH);

        JPanel jadwalIsi = new JPanel(new GridLayout(1, 2, 15, 15));
        jadwalIsi.setOpaque(false);

        JLabel imgSawah = new JLabel();
        imgSawah.setHorizontalAlignment(SwingConstants.CENTER);

        ImageIcon sawah = loadImage("sawah.jpg", 350, 250);

        if (sawah != null) imgSawah.setIcon(sawah);
        else {
            imgSawah.setText("(sawah.jpg tidak ditemukan)");
            imgSawah.setForeground(Color.RED);
            imgSawah.setFont(FONT_NORMAL);
        }

        JPanel imgBox = new JPanel(new BorderLayout());
        imgBox.setBackground(Color.WHITE);
        imgBox.setBorder(BorderFactory.createLineBorder(borderSoft));
        imgBox.setPreferredSize(new Dimension(350, 220));
        imgBox.add(imgSawah, BorderLayout.CENTER);

        DefaultTableModel model = new DefaultTableModel(new Object[]{"Petani", "Tanaman", "Jenis Irigasi", "Waktu"}, 0);
        for (JadwalIrigasi j : listJadwal) {
            model.addRow(new Object[]{j.getNamaPetani(), j.getTanaman(), j.getIrigasi().getJenisIrigasi(), j.getWaktu()});
        }

        JTable tabel = new JTable(model);
        styleTable(tabel);
        tabel.setRowHeight(38);

        JScrollPane sp = new JScrollPane(tabel);
        sp.setBorder(BorderFactory.createLineBorder(borderSoft));
        sp.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        sp.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        sp.setPreferredSize(new Dimension(540, 220));

        jadwalIsi.add(imgBox);
        jadwalIsi.add(sp);
        jadwalCard.add(jadwalIsi, BorderLayout.CENTER);

        JPanel bawahKiri = new JPanel(new GridLayout(1, 2, 15, 15));
        bawahKiri.setOpaque(false);

        JPanel recentCard = whiteCard(14);
        recentCard.setLayout(new BorderLayout(8, 8));

        JLabel recentTitle = new JLabel("Aktivitas Sebelumnya");
        recentTitle.setFont(FONT_H2);
        recentTitle.setForeground(textDark);

        JTextArea recent = new JTextArea();
        recent.setEditable(false);
        recent.setBackground(Color.WHITE);
        recent.setFont(FONT_NORMAL);
        recent.setForeground(textDark);
        recent.setBorder(null);

        StringBuilder sb = new StringBuilder();
        ArrayList<JadwalIrigasi> recentList = getRecentActivity();
        for (int i = recentList.size() - 1; i >= 0; i--) {
            JadwalIrigasi j = recentList.get(i);
            sb.append("• ").append(j.getNamaPetani())
                    .append(" - ").append(j.getDesa())
                    .append(" (").append(j.getTanaman()).append(")")
                    .append("\n");
        }
        if (sb.toString().trim().isEmpty()) sb.append("Belum ada aktivitas terbaru.");
        recent.setText(sb.toString());

        recentCard.add(recentTitle, BorderLayout.NORTH);
        recentCard.add(recent, BorderLayout.CENTER);

        JPanel nextCard = whiteCard(10);
        nextCard.setLayout(new BorderLayout(5, 5));

        JLabel nextTitle = new JLabel("Irigasi Berlangsung");
        nextTitle.setFont(FONT_H2);
        nextTitle.setForeground(textDark);

        JPanel nextBody = new JPanel();
        nextBody.setOpaque(false);
        nextBody.setLayout(new BoxLayout(nextBody, BoxLayout.Y_AXIS));

        lblSimulasiJamGlobal = new JLabel();
        lblSimulasiJamGlobal.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblSimulasiJamGlobal.setForeground(textSoft);

        lblStatusAktifGlobal = new JLabel();
        lblStatusAktifGlobal.setFont(new Font("Segoe UI", Font.BOLD, 10));

        lblDetailGlobal = new JLabel();
        lblDetailGlobal.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblDetailGlobal.setForeground(textDark);

        lblNamaGlobal = new JLabel();
        lblNamaGlobal.setFont(FONT_NORMAL);
        lblNamaGlobal.setForeground(textSoft);

        lblWaktuGlobal = new JLabel();
        lblNextGlobal = new JLabel();

        refreshDashboard();

        // FIX: HILANGKAN SPACE / JARAK
        nextBody.add(lblSimulasiJamGlobal);
        nextBody.add(lblStatusAktifGlobal);
        nextBody.add(lblDetailGlobal);
        nextBody.add(lblNamaGlobal);

        nextCard.add(nextTitle, BorderLayout.NORTH);
        nextCard.add(nextBody, BorderLayout.CENTER);

        bawahKiri.add(recentCard);
        bawahKiri.add(nextCard);

        kiri.add(jadwalCard, BorderLayout.NORTH);
        kiri.add(bawahKiri, BorderLayout.CENTER);

        JPanel cuacaCard = whiteCard(14);
        cuacaCard.setPreferredSize(new Dimension(330, 0));
        cuacaCard.setLayout(new BoxLayout(cuacaCard, BoxLayout.Y_AXIS));

        JLabel cuacaTitle = new JLabel("Kondisi Cuaca");
        cuacaTitle.setFont(FONT_H2);
        cuacaTitle.setForeground(textDark);

        JLabel cuacaInfo = new JLabel("Cerah 32°C");
        cuacaInfo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        cuacaInfo.setForeground(orangeUAD);

        JLabel hum = new JLabel("Kelembapan: 60%");
        hum.setFont(FONT_NORMAL);
        hum.setForeground(textDark);

        JLabel angin = new JLabel("Kecepatan Angin: 8 km/jam");
        angin.setFont(FONT_NORMAL);
        angin.setForeground(textDark);

        cuacaCard.add(cuacaTitle);
        cuacaCard.add(Box.createVerticalStrut(16));
        cuacaCard.add(cuacaInfo);
        cuacaCard.add(Box.createVerticalStrut(16));
        cuacaCard.add(hum);
        cuacaCard.add(Box.createVerticalStrut(10));
        cuacaCard.add(angin);

        tengah.add(kiri, BorderLayout.CENTER);
        tengah.add(cuacaCard, BorderLayout.EAST);

        JPanel wrap = new JPanel(new BorderLayout(15, 15));
        wrap.setOpaque(false);
        wrap.add(stats, BorderLayout.NORTH);
        wrap.add(tengah, BorderLayout.CENTER);

        root.add(title, BorderLayout.NORTH);
        root.add(wrap, BorderLayout.CENTER);
        return root;
    }

    // ==================== PETANI ====================
    private JPanel panelDataPetani() {
        JPanel root = new JPanel(new BorderLayout(14, 14));
        root.setBackground(bg);
        root.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);

        JLabel title = new JLabel("Data Petani");
        title.setFont(FONT_TITLE);
        title.setForeground(textDark);

        JButton btnTambah = orangeButton("Tambah Petani");
        topBar.add(title, BorderLayout.WEST);
        topBar.add(btnTambah, BorderLayout.EAST);

        JPanel card = whiteCard(16);
        card.setLayout(new BorderLayout(12, 12));

        JTextField cari = new JTextField("Cari Petani");
        cari.setFont(FONT_NORMAL);
        cari.setForeground(textSoft);
        cari.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderSoft),
                new EmptyBorder(10, 12, 10, 12)
        ));

        cari.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent evt) {
                if (cari.getText().equals("Cari Petani")) {
                    cari.setText("");
                    cari.setForeground(textDark);
                }
            }

            public void focusLost(FocusEvent evt) {
                if (cari.getText().trim().isEmpty()) {
                    cari.setText("Cari Petani");
                    cari.setForeground(textSoft);
                }
            }
        });

        modelPetani = new DefaultTableModel(new Object[]{"Nama Petani", "Desa", "Jumlah Lahan"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        JTable tabel = new JTable(modelPetani);
        styleTable(tabel);

        JScrollPane sp = new JScrollPane(tabel);
        sp.setBorder(BorderFactory.createLineBorder(borderSoft));

        JPanel bottomActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        bottomActions.setOpaque(false);

        JButton btnEdit = new JButton("Edit");
        btnEdit.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnEdit.setBackground(new Color(235, 235, 235));
        btnEdit.setForeground(textDark);
        btnEdit.setBorder(new EmptyBorder(10, 18, 10, 18));
        btnEdit.setFocusPainted(false);

        JButton btnHapus = orangeButton("Hapus");

        bottomActions.add(btnEdit);
        bottomActions.add(btnHapus);

        card.add(cari, BorderLayout.NORTH);
        card.add(sp, BorderLayout.CENTER);
        card.add(bottomActions, BorderLayout.SOUTH);

        refreshPetaniDashboard("");

        cari.addCaretListener(e -> {
            String key = cari.getText().trim();
            if (key.equalsIgnoreCase("Cari Petani")) key = "";
            refreshPetaniDashboard(key);
        });

        btnTambah.addActionListener(e -> {
            JTextField nama = new JTextField();
            JTextField desa = new JTextField();

            Object[] msg = {"Nama Petani:", nama, "Desa:", desa};
            int opt = JOptionPane.showConfirmDialog(this, msg, "Tambah Petani", JOptionPane.OK_CANCEL_OPTION);

            if (opt == JOptionPane.OK_OPTION) {
                if (nama.getText().trim().isEmpty() || desa.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Nama dan desa tidak boleh kosong!");
                    return;
                }

                listPetani.add(new Petani(nama.getText().trim(), desa.getText().trim()));
                refreshPetaniDashboard("");
            }
        });

        btnHapus.addActionListener(e -> {
            int row = tabel.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Pilih data petani dulu!");
                return;
            }

            String nama = modelPetani.getValueAt(row, 0).toString();
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Hapus petani " + nama + " ?",
                    "Konfirmasi", JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                listPetani.removeIf(p -> p.getNama().equals(nama));
                refreshPetaniDashboard("");
            }
        });

        btnEdit.addActionListener(e -> {
            int row = tabel.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Pilih data petani dulu!");
                return;
            }

            String namaLama = modelPetani.getValueAt(row, 0).toString();
            String desaLama = modelPetani.getValueAt(row, 1).toString();

            JTextField nama = new JTextField(namaLama);
            JTextField desa = new JTextField(desaLama);

            Object[] msg = {"Nama Petani:", nama, "Desa:", desa};
            int opt = JOptionPane.showConfirmDialog(this, msg, "Edit Petani", JOptionPane.OK_CANCEL_OPTION);

            if (opt == JOptionPane.OK_OPTION) {
                if (nama.getText().trim().isEmpty() || desa.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Tidak boleh kosong!");
                    return;
                }

                for (Petani p : listPetani) {
                    if (p.getNama().equals(namaLama)) {
                        p.setNama(nama.getText().trim());
                        p.setDesa(desa.getText().trim());
                        break;
                    }
                }

                refreshPetaniDashboard("");
            }
        });

        root.add(topBar, BorderLayout.NORTH);
        root.add(card, BorderLayout.CENTER);
        return root;
    }

    private void refreshPetaniDashboard(String keyword) {
        if (modelPetani == null) return;
        modelPetani.setRowCount(0);

        for (Petani p : listPetani) {
            if (!keyword.isEmpty() && !p.getNama().toLowerCase().contains(keyword.toLowerCase())) continue;

            int jumlahLahan = 0;
            for (Lahan l : listLahan) {
                if (l.getNamaPetani().equals(p.getNama())) jumlahLahan++;
            }

            modelPetani.addRow(new Object[]{p.getNama(), p.getDesa(), jumlahLahan});
        }
    }

    private JPanel panelDataLahan() {
        JPanel root = new JPanel(new BorderLayout(14, 14));
        root.setBackground(bg);
        root.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);

        JLabel title = new JLabel("Data Lahan");
        title.setFont(FONT_TITLE);
        title.setForeground(textDark);

        JButton btnTambah = orangeButton("Tambah Lahan");
        topBar.add(title, BorderLayout.WEST);
        topBar.add(btnTambah, BorderLayout.EAST);

        JPanel card = whiteCard(16);
        card.setLayout(new BorderLayout(12, 12));

        JTextField cari = new JTextField("Cari Lahan");
        cari.setFont(FONT_NORMAL);
        cari.setForeground(textSoft);
        cari.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderSoft),
                new EmptyBorder(10, 12, 10, 12)
        ));

        cari.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent evt) {
                if (cari.getText().equals("Cari Lahan")) {
                    cari.setText("");
                    cari.setForeground(textDark);
                }
            }

            public void focusLost(FocusEvent evt) {
                if (cari.getText().trim().isEmpty()) {
                    cari.setText("Cari Lahan");
                    cari.setForeground(textSoft);
                }
            }
        });

        modelLahan = new DefaultTableModel(new Object[]{"Petani", "Jenis Tanaman", "Luas Lahan (ha)", "Kebutuhan Air"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        JTable tabel = new JTable(modelLahan);
        styleTable(tabel);
        tabel.getColumnModel().getColumn(3).setCellRenderer(new BadgeRenderer());

        JScrollPane sp = new JScrollPane(tabel);
        sp.setBorder(BorderFactory.createLineBorder(borderSoft));

        JPanel bottomActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        bottomActions.setOpaque(false);

        JButton btnEdit = new JButton("Edit");
        btnEdit.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnEdit.setBackground(new Color(235, 235, 235));
        btnEdit.setForeground(textDark);
        btnEdit.setBorder(new EmptyBorder(10, 18, 10, 18));
        btnEdit.setFocusPainted(false);

        JButton btnHapus = orangeButton("Hapus");

        bottomActions.add(btnEdit);
        bottomActions.add(btnHapus);

        card.add(cari, BorderLayout.NORTH);
        card.add(sp, BorderLayout.CENTER);
        card.add(bottomActions, BorderLayout.SOUTH);

        JPanel grafikCard = whiteCard(16);
        grafikCard.setLayout(new BorderLayout(10, 10));

        JLabel grafikTitle = new JLabel("Grafik Kebutuhan Air");
        grafikTitle.setFont(FONT_H2);
        grafikTitle.setForeground(textDark);

        JPanel grafikPanel = new JPanel();
        grafikPanel.setOpaque(false);
        grafikPanel.setLayout(new BoxLayout(grafikPanel, BoxLayout.Y_AXIS));

        grafikCard.add(grafikTitle, BorderLayout.NORTH);
        grafikCard.add(grafikPanel, BorderLayout.CENTER);

        Runnable refreshSemua = () -> {
            modelLahan.setRowCount(0);

            String key = cari.getText().trim().toLowerCase();
            if (key.equals("cari lahan")) key = "";

            for (Lahan l : listLahan) {
                String gabung = (l.getNamaPetani() + " " + l.getJenisTanaman() + " " + l.getKebutuhanAir()).toLowerCase();
                if (!key.isEmpty() && !gabung.contains(key)) continue;

                modelLahan.addRow(new Object[]{l.getNamaPetani(), l.getJenisTanaman(), l.getLuasLahan(), l.getKebutuhanAir()});
            }

            grafikPanel.removeAll();
            grafikPanel.add(grafikRow("Padi", 55));
            grafikPanel.add(Box.createVerticalStrut(10));
            grafikPanel.add(grafikRow("Jagung", 70));
            grafikPanel.add(Box.createVerticalStrut(10));
            grafikPanel.add(grafikRow("Cabai", 60));
            grafikPanel.add(Box.createVerticalStrut(10));
            grafikPanel.add(grafikRow("Bawang", 40));

            grafikPanel.revalidate();
            grafikPanel.repaint();
        };

        refreshSemua.run();
        cari.addCaretListener(e -> refreshSemua.run());

        btnTambah.addActionListener(e -> {
            if (listPetani.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Data petani kosong! Tambahkan petani dulu.");
                return;
            }

            JComboBox<String> cmbPetani = new JComboBox<>();
            for (Petani p : listPetani) cmbPetani.addItem(p.getNama());

            JTextField tfTanaman = new JTextField();
            JTextField tfLuas = new JTextField();
            JComboBox<String> cmbAir = new JComboBox<>(new String[]{"Rendah", "Menengah", "Tinggi"});

            Object[] msg = {"Petani:", cmbPetani, "Jenis Tanaman:", tfTanaman, "Luas Lahan (ha):", tfLuas, "Kebutuhan Air:", cmbAir};

            int opt = JOptionPane.showConfirmDialog(this, msg, "Tambah Lahan", JOptionPane.OK_CANCEL_OPTION);
            if (opt == JOptionPane.OK_OPTION) {
                String petani = (String) cmbPetani.getSelectedItem();
                String tanaman = tfTanaman.getText().trim();
                String luasStr = tfLuas.getText().trim();
                String air = (String) cmbAir.getSelectedItem();

                if (tanaman.isEmpty() || luasStr.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Tanaman dan luas tidak boleh kosong!");
                    return;
                }

                double luas;
                try {
                    luas = Double.parseDouble(luasStr);
                    if (luas <= 0) throw new NumberFormatException();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Luas harus angka (contoh: 1.5)!");
                    return;
                }

                listLahan.add(new Lahan(petani, tanaman, luas, air));
                refreshSemua.run();
            }
        });

        btnHapus.addActionListener(e -> {
            int row = tabel.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Pilih data lahan dulu!");
                return;
            }

            String petani = modelLahan.getValueAt(row, 0).toString();
            String tanaman = modelLahan.getValueAt(row, 1).toString();

            int confirm = JOptionPane.showConfirmDialog(this,
                    "Hapus lahan milik " + petani + " (" + tanaman + ") ?",
                    "Konfirmasi", JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                listLahan.removeIf(l -> l.getNamaPetani().equals(petani) && l.getJenisTanaman().equals(tanaman));
                refreshSemua.run();
            }
        });

        btnEdit.addActionListener(e -> {
            int row = tabel.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Pilih data lahan dulu!");
                return;
            }

            String petaniLama = modelLahan.getValueAt(row, 0).toString();
            String tanamanLama = modelLahan.getValueAt(row, 1).toString();
            String luasLama = modelLahan.getValueAt(row, 2).toString();
            String airLama = modelLahan.getValueAt(row, 3).toString();

            JComboBox<String> cmbPetani = new JComboBox<>();
            for (Petani p : listPetani) cmbPetani.addItem(p.getNama());
            cmbPetani.setSelectedItem(petaniLama);

            JTextField tfTanaman = new JTextField(tanamanLama);
            JTextField tfLuas = new JTextField(luasLama);
            JComboBox<String> cmbAir = new JComboBox<>(new String[]{"Rendah", "Menengah", "Tinggi"});
            cmbAir.setSelectedItem(airLama);

            Object[] msg = {"Petani:", cmbPetani, "Jenis Tanaman:", tfTanaman, "Luas Lahan (ha):", tfLuas, "Kebutuhan Air:", cmbAir};

            int opt = JOptionPane.showConfirmDialog(this, msg, "Edit Lahan", JOptionPane.OK_CANCEL_OPTION);
            if (opt == JOptionPane.OK_OPTION) {
                String petaniBaru = (String) cmbPetani.getSelectedItem();
                String tanamanBaru = tfTanaman.getText().trim();
                String luasStr = tfLuas.getText().trim();
                String airBaru = (String) cmbAir.getSelectedItem();

                if (tanamanBaru.isEmpty() || luasStr.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Tanaman dan luas tidak boleh kosong!");
                    return;
                }

                double luasBaru;
                try {
                    luasBaru = Double.parseDouble(luasStr);
                    if (luasBaru <= 0) throw new NumberFormatException();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Luas harus angka (contoh: 1.5)!");
                    return;
                }

                for (Lahan l : listLahan) {
                    if (l.getNamaPetani().equals(petaniLama) && l.getJenisTanaman().equals(tanamanLama)) {
                        l.setNamaPetani(petaniBaru);
                        l.setJenisTanaman(tanamanBaru);
                        l.setLuasLahan(luasBaru);
                        l.setKebutuhanAir(airBaru);
                        break;
                    }
                }
                refreshSemua.run();
            }
        });

        root.add(topBar, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(14, 14));
        center.setOpaque(false);
        center.add(card, BorderLayout.CENTER);
        center.add(grafikCard, BorderLayout.SOUTH);

        root.add(center, BorderLayout.CENTER);
        return root;
    }

    private class BadgeRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {

            JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

            String text = value == null ? "" : value.toString();
            label.setText(text);
            label.setHorizontalAlignment(SwingConstants.CENTER);
            label.setFont(new Font("Segoe UI", Font.BOLD, 13));
            label.setForeground(Color.WHITE);
            label.setOpaque(true);

            if (text.equalsIgnoreCase("Rendah")) label.setBackground(new Color(46, 160, 120));
            else if (text.equalsIgnoreCase("Menengah")) label.setBackground(orangeUAD);
            else if (text.equalsIgnoreCase("Tinggi")) label.setBackground(new Color(230, 90, 60));
            else label.setBackground(new Color(150, 150, 150));

            return label;
        }
    }

    private JPanel grafikRow(String nama, int persen) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);

        JLabel lblNama = new JLabel(nama);
        lblNama.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblNama.setPreferredSize(new Dimension(80, 20));
        lblNama.setForeground(textDark);

        JProgressBar bar = new JProgressBar(0, 100);
        bar.setValue(persen);
        bar.setStringPainted(true);
        bar.setString(persen + "%");
        bar.setPreferredSize(new Dimension(500, 20));
        bar.setBorder(BorderFactory.createLineBorder(new Color(210, 215, 230)));
        bar.setBackground(new Color(245, 245, 245));

        row.add(lblNama, BorderLayout.WEST);
        row.add(bar, BorderLayout.CENTER);
        return row;
    }

    private JPanel panelJadwalIrigasi() {
        updateStatusOtomatis();

        JPanel root = new JPanel(new BorderLayout(14, 14));
        root.setBackground(bg);
        root.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);

        JLabel title = new JLabel("Jadwal Irigasi");
        title.setFont(FONT_TITLE);
        title.setForeground(textDark);

        JPanel kananTop = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        kananTop.setOpaque(false);

        JLabel tanggal = new JLabel(LocalDate.now().toString());
        tanggal.setFont(FONT_NORMAL);
        tanggal.setForeground(textSoft);

        JButton btnTambah = orangeButton("Tambah Jadwal");
        kananTop.add(tanggal);
        kananTop.add(btnTambah);

        topBar.add(title, BorderLayout.WEST);
        topBar.add(kananTop, BorderLayout.EAST);

        JPanel card = whiteCard(16);
        card.setLayout(new BorderLayout(12, 12));

        JTextField cari = new JTextField("Cari Jadwal Irigasi");
        cari.setFont(FONT_NORMAL);
        cari.setForeground(textSoft);
        cari.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderSoft),
                new EmptyBorder(10, 12, 10, 12)
        ));

        cari.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent evt) {
                if (cari.getText().equals("Cari Jadwal Irigasi")) {
                    cari.setText("");
                    cari.setForeground(textDark);
                }
            }

            public void focusLost(FocusEvent evt) {
                if (cari.getText().trim().isEmpty()) {
                    cari.setText("Cari Jadwal Irigasi");
                    cari.setForeground(textSoft);
                }
            }
        });

        modelJadwal = new DefaultTableModel(new Object[]{"Petani", "Tanaman", "Jenis Irigasi", "Waktu", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        JTable tabel = new JTable(modelJadwal);
        styleTable(tabel);
        tabel.getColumnModel().getColumn(4).setCellRenderer(new StatusBadgeRenderer());

        JScrollPane sp = new JScrollPane(tabel);
        sp.setBorder(BorderFactory.createLineBorder(borderSoft));

        card.add(cari, BorderLayout.NORTH);
        card.add(sp, BorderLayout.CENTER);

        Runnable refresh = () -> {
            updateStatusOtomatis();
            modelJadwal.setRowCount(0);

            String key = cari.getText().trim().toLowerCase();
            if (key.equals("cari jadwal irigasi")) key = "";

            for (JadwalIrigasi j : listJadwal) {
                String gabung = (j.getNamaPetani() + " " + j.getTanaman() + " " +
                        j.getIrigasi().getJenisIrigasi() + " " + j.getStatus()).toLowerCase();

                if (!key.isEmpty() && !gabung.contains(key)) continue;

                modelJadwal.addRow(new Object[]{
                        j.getNamaPetani(),
                        j.getTanaman(),
                        j.getIrigasi().getJenisIrigasi(),
                        j.getWaktu(),
                        j.getStatus()
                });
            }
        };

        refresh.run();
        cari.addCaretListener(e -> refresh.run());

        btnTambah.addActionListener(e -> {
            if (listPetani.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Data petani kosong! Tambahkan petani dulu.");
                return;
            }

            JComboBox<String> cmbPetani = new JComboBox<>();
            for (Petani p : listPetani) cmbPetani.addItem(p.getNama());

            JTextField tfTanaman = new JTextField();
            JComboBox<String> cmbIrigasi = new JComboBox<>(new String[]{"Irigasi Sawah", "Irigasi Tetes"});
            JTextField tfWaktu = new JTextField("06:00 - 07:00");

            Object[] msg = {"Petani:", cmbPetani, "Tanaman:", tfTanaman, "Jenis Irigasi:", cmbIrigasi, "Waktu (HH:MM - HH:MM):", tfWaktu};
            int opt = JOptionPane.showConfirmDialog(this, msg, "Tambah Jadwal", JOptionPane.OK_CANCEL_OPTION);

            if (opt == JOptionPane.OK_OPTION) {
                String petani = (String) cmbPetani.getSelectedItem();
                String desa = cariDesa(petani);
                String tanaman = tfTanaman.getText().trim();
                String waktu = tfWaktu.getText().trim();

                if (tanaman.isEmpty() || waktu.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Tanaman dan waktu tidak boleh kosong!");
                    return;
                }
                if (!waktu.contains("-")) {
                    JOptionPane.showMessageDialog(this, "Format waktu salah! contoh: 06:00 - 07:00");
                    return;
                }

                Irigasi ir = cmbIrigasi.getSelectedItem().equals("Irigasi Sawah")
                        ? new IrigasiSawah()
                        : new IrigasiTetes();

                listJadwal.add(new JadwalIrigasi(petani, desa, tanaman, ir, waktu, "Menunggu", LocalDate.now().toString(), 60));
                refresh.run();
                refreshDashboard();
            }
        });

        root.add(topBar, BorderLayout.NORTH);
        root.add(card, BorderLayout.CENTER);
        return root;
    }

    private class StatusBadgeRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {

            JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

            String text = value == null ? "" : value.toString();
            label.setText(text);
            label.setHorizontalAlignment(SwingConstants.CENTER);
            label.setFont(new Font("Segoe UI", Font.BOLD, 13));
            label.setForeground(Color.WHITE);
            label.setOpaque(true);

            if (text.equalsIgnoreCase("Sedang Berlangsung")) {
                label.setBackground(new Color(46, 160, 120));
            } else if (text.equalsIgnoreCase("Menunggu")) {
                label.setBackground(new Color(120, 130, 150));
            } else if (text.equalsIgnoreCase("Selesai")) {
                label.setBackground(new Color(90, 100, 120));
            } else if (text.equalsIgnoreCase("Dijadwalkan")) {
                label.setBackground(orangeUAD);
            } else {
                label.setBackground(new Color(150, 150, 150));
            }
            return label;
        }
    }

    private JPanel panelLaporanIrigasi() {
        updateStatusOtomatis();

        JPanel root = new JPanel(new BorderLayout(14, 14));
        root.setBackground(bg);
        root.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);

        JLabel title = new JLabel("Laporan Irigasi");
        title.setFont(FONT_TITLE);
        title.setForeground(textDark);

        JButton btnExport = orangeButton("Export TXT");

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        kanan.setOpaque(false);
        kanan.add(btnExport);

        topBar.add(title, BorderLayout.WEST);
        topBar.add(kanan, BorderLayout.EAST);

        JPanel card = whiteCard(16);
        card.setLayout(new BorderLayout(12, 12));

        JPanel filterBar = new JPanel(new GridLayout(1, 2, 10, 0));
        filterBar.setOpaque(false);

        JComboBox<String> cmbPetani = new JComboBox<>();
        cmbPetani.addItem("Semua Petani");
        for (Petani p : listPetani) cmbPetani.addItem(p.getNama());

        JComboBox<String> cmbJenis = new JComboBox<>(new String[]{
                "Semua Jenis Irigasi", "Irigasi Sawah", "Irigasi Tetes"
        });

        filterBar.add(cmbPetani);
        filterBar.add(cmbJenis);

        modelLaporan = new DefaultTableModel(
                new Object[]{"Petani", "Tanaman", "Jenis Irigasi", "Waktu", "Durasi", "Status"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        JTable tabel = new JTable(modelLaporan);
        styleTable(tabel);
        tabel.getColumnModel().getColumn(5).setCellRenderer(new StatusBadgeRenderer());

        JScrollPane sp = new JScrollPane(tabel);
        sp.setBorder(BorderFactory.createLineBorder(borderSoft));

        card.add(filterBar, BorderLayout.NORTH);
        card.add(sp, BorderLayout.CENTER);

        JPanel statCard = whiteCard(16);
        statCard.setLayout(new BorderLayout(10, 10));

        JLabel judulStat = new JLabel("Statistik Irigasi");
        judulStat.setFont(FONT_H2);
        judulStat.setForeground(textDark);

        JPanel statGrid = new JPanel(new GridLayout(1, 3, 12, 0));
        statGrid.setOpaque(false);

        JLabel lblSawah = new JLabel("0");
        JLabel lblTetes = new JLabel("0");
        JLabel lblDurasi = new JLabel("0 Jam");

        JPanel boxSawah = miniStatBox("Total Irigasi Sawah", lblSawah);
        JPanel boxTetes = miniStatBox("Total Irigasi Tetes", lblTetes);
        JPanel boxDurasi = miniStatBox("Total Durasi Irigasi", lblDurasi);

        statGrid.add(boxSawah);
        statGrid.add(boxTetes);
        statGrid.add(boxDurasi);

        statCard.add(judulStat, BorderLayout.NORTH);
        statCard.add(statGrid, BorderLayout.CENTER);

        Runnable applyFilter = () -> {
            updateStatusOtomatis();
            modelLaporan.setRowCount(0);

            String petaniSelected = cmbPetani.getSelectedItem().toString();
            String jenisSelected = cmbJenis.getSelectedItem().toString();

            int totalSawah = 0;
            int totalTetes = 0;
            int totalDurasiMenit = 0;

            for (JadwalIrigasi j : listJadwal) {
                if (!petaniSelected.equals("Semua Petani") && !j.getNamaPetani().equals(petaniSelected)) continue;
                if (!jenisSelected.equals("Semua Jenis Irigasi") && !j.getIrigasi().getJenisIrigasi().equals(jenisSelected))
                    continue;

                modelLaporan.addRow(new Object[]{
                        j.getNamaPetani(),
                        j.getTanaman(),
                        j.getIrigasi().getJenisIrigasi(),
                        j.getWaktu(),
                        j.getDurasiTeks(),
                        j.getStatus()
                });

                if (j.getIrigasi().getJenisIrigasi().equals("Irigasi Sawah")) totalSawah++;
                if (j.getIrigasi().getJenisIrigasi().equals("Irigasi Tetes")) totalTetes++;
                totalDurasiMenit += j.getDurasiMenit();
            }

            lblSawah.setText(String.valueOf(totalSawah));
            lblTetes.setText(String.valueOf(totalTetes));

            int jam = totalDurasiMenit / 60;
            int menit = totalDurasiMenit % 60;
            if (jam > 0 && menit > 0) lblDurasi.setText(jam + " Jam " + menit + " Menit");
            else if (jam > 0) lblDurasi.setText(jam + " Jam");
            else lblDurasi.setText(menit + " Menit");
        };

        applyFilter.run();
        cmbPetani.addActionListener(e -> applyFilter.run());
        cmbJenis.addActionListener(e -> applyFilter.run());

        btnExport.addActionListener(e -> {
            applyFilter.run();
            try {
                FileWriter fw = new FileWriter("laporan_irigasi.txt");
                fw.write("=== LAPORAN IRIGASI SIPADI ===\n");
                fw.write("Tanggal Export: " + LocalDate.now() + "\n\n");

                for (int i = 0; i < modelLaporan.getRowCount(); i++) {
                    fw.write((i + 1) + ". "
                            + modelLaporan.getValueAt(i, 0) + " | "
                            + modelLaporan.getValueAt(i, 1) + " | "
                            + modelLaporan.getValueAt(i, 2) + " | "
                            + modelLaporan.getValueAt(i, 3) + " | "
                            + modelLaporan.getValueAt(i, 4) + " | "
                            + modelLaporan.getValueAt(i, 5) + "\n");
                }
                fw.close();
                JOptionPane.showMessageDialog(this, "Berhasil export: laporan_irigasi.txt");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal export: " + ex.getMessage());
            }
        });

        JPanel center = new JPanel(new BorderLayout(14, 14));
        center.setOpaque(false);
        center.add(card, BorderLayout.CENTER);
        center.add(statCard, BorderLayout.SOUTH);

        root.add(topBar, BorderLayout.NORTH);
        root.add(center, BorderLayout.CENTER);
        return root;
    }

    private void styleTable(JTable tabel) {
        tabel.setRowHeight(38);
        tabel.setFont(FONT_TABLE);
        tabel.getTableHeader().setFont(FONT_TABLE_HEADER);
        tabel.getTableHeader().setBackground(new Color(245, 247, 252));
        tabel.getTableHeader().setForeground(textDark);
        tabel.setGridColor(new Color(230, 235, 245));
        tabel.setShowVerticalLines(false);
        tabel.setSelectionBackground(new Color(220, 232, 255));
        tabel.setSelectionForeground(textDark);
    }

    private JPanel miniStatBox(String title, JLabel valueLabel) {
        JPanel box = new JPanel();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setBackground(new Color(248, 251, 255));
        box.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 235, 245)),
                new EmptyBorder(12, 12, 12, 12)
        ));

        JLabel t = new JLabel(title);
        t.setFont(new Font("Segoe UI", Font.BOLD, 14));
        t.setForeground(textSoft);

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        valueLabel.setForeground(textDark);

        box.add(t);
        box.add(Box.createVerticalStrut(8));
        box.add(valueLabel);

        return box;
    }

    private String cariDesa(String namaPetani) {
        for (Petani p : listPetani) {
            if (p.getNama().equalsIgnoreCase(namaPetani)) return p.getDesa();
        }
        return "-";
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }
}
