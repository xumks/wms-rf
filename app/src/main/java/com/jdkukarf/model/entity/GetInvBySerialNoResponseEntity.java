package com.jdkukarf.model.entity;

public class GetInvBySerialNoResponseEntity extends BaseEntity {

    /**
     * def5 : 1无(组)
     * qty : 1
     * qtyKpi : 0
     * scanQty : 0
     */

    private String def5;//规格
    private int qty;//数量
    private int qtypkPl;//托数
    private int scanQty;//已扫码件数
    private String serialNo;//序列号
    private String isSerial;//是否是序列号

    public String getDef5() {
        return def5;
    }

    public void setDef5(String def5) {
        this.def5 = def5;
    }

    public int getQty() {
        return qty;
    }

    public void setQty(int qty) {
        this.qty = qty;
    }

    public int getQtypkPl() {
        return qtypkPl;
    }

    public void setQtypkPl(int qtypkPl) {
        this.qtypkPl = qtypkPl;
    }

    public int getScanQty() {
        return scanQty;
    }

    public void setScanQty(int scanQty) {
        this.scanQty = scanQty;
    }

    public String getSerialNo() {
        return serialNo;
    }

    public void setSerialNo(String serialNo) {
        this.serialNo = serialNo;
    }

    public String getIsSerial() {
        return isSerial;
    }

    public void setIsSerial(String isSerial) {
        this.isSerial = isSerial;
    }
}
