public class JadwalIrigasi {
    private String namaPetani;
    private String desa;
    private String tanaman;
    private Irigasi irigasi;
    private String waktu;
    private String status;

    // tambahan untuk laporan
    private String tanggal;     // format: 2026-01-10
    private int durasiMenit;    // contoh: 60

    public JadwalIrigasi(String namaPetani, String desa, String tanaman, Irigasi irigasi,
                         String waktu, String status) {
        this.namaPetani = namaPetani;
        this.desa = desa;
        this.tanaman = tanaman;
        this.irigasi = irigasi;
        this.waktu = waktu;
        this.status = status;

        // default supaya laporan tetap jalan walau belum input tanggal
        this.tanggal = "2026-01-10";
        this.durasiMenit = 60;
    }

    // constructor lengkap (opsional dipakai untuk laporan)
    public JadwalIrigasi(String namaPetani, String desa, String tanaman, Irigasi irigasi,
                         String waktu, String status, String tanggal, int durasiMenit) {
        this.namaPetani = namaPetani;
        this.desa = desa;
        this.tanaman = tanaman;
        this.irigasi = irigasi;
        this.waktu = waktu;
        this.status = status;
        this.tanggal = tanggal;
        this.durasiMenit = durasiMenit;
    }

    public String getNamaPetani() { return namaPetani; }
    public String getDesa() { return desa; }
    public String getTanaman() { return tanaman; }
    public Irigasi getIrigasi() { return irigasi; }
    public String getWaktu() { return waktu; }
    public String getStatus() { return status; }
    public String getTanggal() { return tanggal; }
    public int getDurasiMenit() { return durasiMenit; }

    public void setTanaman(String tanaman) { this.tanaman = tanaman; }
    public void setIrigasi(Irigasi irigasi) { this.irigasi = irigasi; }
    public void setWaktu(String waktu) { this.waktu = waktu; }
    public void setStatus(String status) { this.status = status; }
    public void setTanggal(String tanggal) { this.tanggal = tanggal; }
    public void setDurasiMenit(int durasiMenit) { this.durasiMenit = durasiMenit; }

    // helper biar tampilannya cantik "1 Jam" / "30 Menit"
    public String getDurasiTeks() {
        if (durasiMenit >= 60) {
            int jam = durasiMenit / 60;
            return jam + " Jam";
        }
        return durasiMenit + " Menit";
    }
}
