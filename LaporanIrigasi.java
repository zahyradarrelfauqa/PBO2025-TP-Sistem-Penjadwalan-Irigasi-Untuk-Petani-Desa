public class LaporanIrigasi {
    private String tanggal;
    private String info;

    public LaporanIrigasi(String tanggal, String info) {
        this.tanggal = tanggal;
        this.info = info;
    }

    public String getTanggal() {
        return tanggal;
    }

    public String getInfo() {
        return info;
    }
}
