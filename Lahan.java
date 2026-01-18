public class Lahan {
    private String namaPetani;
    private String jenisTanaman;
    private double luasLahan;
    private String kebutuhanAir;

    public Lahan(String namaPetani, String jenisTanaman, double luasLahan, String kebutuhanAir) {
        this.namaPetani = namaPetani;
        this.jenisTanaman = jenisTanaman;
        this.luasLahan = luasLahan;
        this.kebutuhanAir = kebutuhanAir;
    }

    public String getNamaPetani() {
        return namaPetani;
    }

    public void setNamaPetani(String namaPetani) {
        this.namaPetani = namaPetani;
    }

    public String getJenisTanaman() {
        return jenisTanaman;
    }

    public void setJenisTanaman(String jenisTanaman) {
        this.jenisTanaman = jenisTanaman;
    }

    public double getLuasLahan() {
        return luasLahan;
    }

    public void setLuasLahan(double luasLahan) {
        this.luasLahan = luasLahan;
    }

    public String getKebutuhanAir() {
        return kebutuhanAir;
    }

    public void setKebutuhanAir(String kebutuhanAir) {
        this.kebutuhanAir = kebutuhanAir;
    }
}
