package com.jdkukarf.model.entity;

import java.util.List;

/**
 * Created by Jimmy on 2019/8/13.
 */

public class AdvAsndetailsEntity extends BaseEntity {

    private String toId;
    private String qcCode;//箱号
    private String skuCode;//商品
    private double qty;//订单数量(拣货数量)
    private double scanQty;//扫描数量(打包数量)
    private boolean isNew = false;
    private double addQty;//添加的订单数量
    private List<String> serial;
    private String parentSkuCode;//父件商品编码
    public String formCode;//大小件

    public AdvAsndetailsEntity() {}

    public AdvAsndetailsEntity(String qcCode, String skuCode, double qty, double scanQty, String formCode) {
        this.qcCode = qcCode;
        this.skuCode = skuCode;
        this.qty = qty;
        this.scanQty = scanQty;
        this.formCode = formCode;
    }

    public AdvAsndetailsEntity(String qcCode, String skuCode, double qty, double scanQty, boolean isNew, String formCode) {
        this(qcCode, skuCode, qty, scanQty, formCode);
        this.isNew = isNew;
    }

    public AdvAsndetailsEntity(String qcCode, String skuCode, double qty, double scanQty, String toId, boolean isNew, String formCode) {
        this(qcCode, skuCode, qty, scanQty, formCode);
        this.toId = toId;
        this.isNew = isNew;
    }

    public String getSkuCode() {
        return skuCode;
    }

    public void setSkuCode(String skuCode) {
        this.skuCode = skuCode;
    }

    public double getQty() {
        return qty;
    }

    public void setQty(double qty) {
        this.qty = qty;
    }

    public double getScanQty() {
        return scanQty;
    }

    public void setScanQty(double scanQty) {
        this.scanQty = scanQty;
    }

    public String getQcCode() {
        return qcCode;
    }

    public void setQcCode(String qcCode) {
        this.qcCode = qcCode;
    }

    public boolean isNew() {
        return isNew;
    }

    public void setNew(boolean aNew) {
        isNew = aNew;
    }

    public double getAddQty() {
        return addQty;
    }

    public void setAddQty(double addQty) {
        this.addQty = addQty;
    }

    public List<String> getSerial() {
        return serial;
    }

    public void setSerial(List<String> serial) {
        this.serial = serial;
    }

    public String getToId() {
        return toId;
    }

    public void setToId(String toId) {
        this.toId = toId;
    }

    public String getParentSkuCode() {
        return parentSkuCode;
    }

    public void setParentSkuCode(String parentSkuCode) {
        this.parentSkuCode = parentSkuCode;
    }

    public String getFormCode() {
        return formCode;
    }

    public void setFormCode(String formCode) {
        this.formCode = formCode;
    }
}
