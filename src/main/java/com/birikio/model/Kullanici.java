package com.birikio.model;

/**
 * Uygulama kullanıcısı.
 * Şifre ASLA düz metin olarak tutulmaz; sadece "tuz" (salt) ve şifrenin hash'i saklanır.
 */
public class Kullanici {

    private final String kullaniciAdi;
    private final String salt;
    private final String sifreHash;
    private double aylikButce;
    private boolean otomatikButce;   // true: bütçe, hesaba gelen paradan otomatik hesaplanır

    /** Bütçesini elle belirlemiş kullanıcı. */
    public Kullanici(String kullaniciAdi, String salt, String sifreHash, double aylikButce) {
        this.kullaniciAdi = kullaniciAdi;
        this.salt = salt;
        this.sifreHash = sifreHash;
        setAylikButce(aylikButce);
        this.otomatikButce = false;
    }

    /** Otomatik bütçeli kullanıcı (constructor overloading): bütçe, veriler yüklenince hesaplanır. */
    public Kullanici(String kullaniciAdi, String salt, String sifreHash) {
        this.kullaniciAdi = kullaniciAdi;
        this.salt = salt;
        this.sifreHash = sifreHash;
        this.aylikButce = 0;
        this.otomatikButce = true;
    }

    public String getKullaniciAdi() {
        return kullaniciAdi;
    }

    public String getSalt() {
        return salt;
    }

    public String getSifreHash() {
        return sifreHash;
    }

    public double getAylikButce() {
        return aylikButce;
    }

    public boolean isOtomatikButce() {
        return otomatikButce;
    }

    public void setOtomatikButce(boolean otomatikButce) {
        this.otomatikButce = otomatikButce;
    }

    /** Setter içinde kontrol: Geçersiz bütçe nesneye hiç giremez. */
    public void setAylikButce(double aylikButce) {
        if (aylikButce <= 0) {
            throw new IllegalArgumentException("Aylık bütçe 0'dan büyük olmalıdır.");
        }
        this.aylikButce = aylikButce;
    }
}
