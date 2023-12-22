package com.jdkukarf.model.entity;

/*
 * 待分配明细
 */

public class UnAllocationDetailRequest extends BaseEntity {

    private String logisticNo;
    private String skuCode;
    private String qtySoEa;

    private String qtyAllocEa;

    private String unAllocQty;
    // 番号
    private String lotAtt05;

    private String def3;

    private String def4;

    private String def5;

    public String getLogisticNo() {
        return logisticNo;
    }

    public void setLogisticNo(String logisticNo) {
        this.logisticNo = logisticNo;
    }

    public String getSkuCode() {
        return skuCode;
    }

    public void setSkuCode(String skuCode) {
        this.skuCode = skuCode;
    }

    public String getQtySoEa() {
        return qtySoEa;
    }

    public void setQtySoEa(String qtySoEa) {
        this.qtySoEa = qtySoEa;
    }

    public String getQtyAllocEa() {
        return qtyAllocEa;
    }

    public void setQtyAllocEa(String qtyAllocEa) {
        this.qtyAllocEa = qtyAllocEa;
    }

    public String getUnAllocQty() {
        return unAllocQty;
    }

    public void setUnAllocQty(String unAllocQty) {
        this.unAllocQty = unAllocQty;
    }

    public String getLotAtt05() {
        return lotAtt05;
    }

    public void setLotAtt05(String lotAtt05) {
        this.lotAtt05 = lotAtt05;
    }

    public String getDef3() {
        return def3;
    }

    public void setDef3(String def3) {
        this.def3 = def3;
    }

    public String getDef4() {
        return def4;
    }

    public void setDef4(String def4) {
        this.def4 = def4;
    }

    public String getDef5() {
        return def5;
    }

    public void setDef5(String def5) {
        this.def5 = def5;
    }
}
