package com.example.quanlybaitapsinhvien;

public class CauHoiTracNghiem {
    private final int id;
    private final int thuTu;
    private final String noiDung;
    private final String[] luaChon;
    private final int dapAnDung;

    public CauHoiTracNghiem(int id, int thuTu, String noiDung, String luaChonA, String luaChonB,
                            String luaChonC, String luaChonD, int dapAnDung) {
        this.id = id;
        this.thuTu = thuTu;
        this.noiDung = noiDung;
        this.luaChon = new String[]{luaChonA, luaChonB, luaChonC, luaChonD};
        this.dapAnDung = dapAnDung;
    }

    public int layId() { return id; }
    public int layThuTu() { return thuTu; }
    public String layNoiDung() { return noiDung; }
    public String[] layLuaChon() { return luaChon; }
    public int layDapAnDung() { return dapAnDung; }
}
