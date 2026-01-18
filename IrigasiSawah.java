public class IrigasiSawah extends Irigasi {

    public IrigasiSawah() {
        this.jenisIrigasi = "Irigasi Sawah";
    }

    @Override
    public int hitungDurasi(int luasLahan) {
        return luasLahan * 40;
    }
}
