public class IrigasiTetes extends Irigasi {

    public IrigasiTetes() {
        this.jenisIrigasi = "Irigasi Tetes";
    }

    @Override
    public int hitungDurasi(int luasLahan) {
        return luasLahan * 20;
    }
}
