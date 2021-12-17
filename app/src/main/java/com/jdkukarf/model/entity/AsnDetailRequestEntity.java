package com.jdkukarf.model.entity;

import java.util.ArrayList;

/**
 * Created by Jimmy on 2019/1/16.
 */

public class AsnDetailRequestEntity extends BaseEntity {

    public String asnNo ;//入库单号
    public String traceId ;//跟踪号
    public String locCode ;//库位
    public String uom ;//包装单位
    public double qtyAsnEa ;//预收货数EA
    public double qtyRcvEa ;//收货数量EA
    public double rcvWeight ; //预收重量
    public double skuWeight ; //商品重量
    public SkuResponseEntity skuResponse ;//商品信息
    public ArrayList<SerialDetailEntity> serialDetail ;//序列号List
    public String workNo ; //新增工单号
    public String lotAtt01; //批次属性1(生产日期)
    public String lotAtt02; //批次属性2(失效日期)
    public String lotAtt03; //批次属性3(入库日期)
    public String lotAtt04; //批次属性4
    public String lotAtt05; //批次属性5
    public String lotAtt06; //批次属性6
    public String lotAtt07; //批次属性7
    public String lotAtt08; //批次属性8
    public String lotAtt09; //批次属性9
    public String lotAtt10; //批次属性10
    public String lotAtt11; //批次属性11
    public String lotAtt12; //批次属性12

    public String getAsnNo() {
        return asnNo;
    }

    public void setAsnNo(String asnNo) {
        this.asnNo = asnNo;
    }

    public String getTraceId() {
        return traceId;
    }

    public void setTraceId(String traceId) {
        this.traceId = traceId;
    }

    public String getLocCode() {
        return locCode;
    }

    public void setLocCode(String locCode) {
        this.locCode = locCode;
    }

    public String getUom() {
        return uom;
    }

    public void setUom(String uom) {
        this.uom = uom;
    }

    public double getQtyAsnEa() {
        return qtyAsnEa;
    }

    public void setQtyAsnEa(double qtyAsnEa) {
        this.qtyAsnEa = qtyAsnEa;
    }

    public double getQtyRcvEa() {
        return qtyRcvEa;
    }

    public void setQtyRcvEa(double qtyRcvEa) {
        this.qtyRcvEa = qtyRcvEa;
    }

    public double getRcvWeight() {
        return rcvWeight;
    }

    public void setRcvWeight(double rcvWeight) {
        this.rcvWeight = rcvWeight;
    }

    public double getSkuWeight() {
        return skuWeight;
    }

    public void setSkuWeight(double skuWeight) {
        this.skuWeight = skuWeight;
    }

    public SkuResponseEntity getSkuResponse() {
        return skuResponse;
    }

    public void setSkuResponse(SkuResponseEntity skuResponse) {
        this.skuResponse = skuResponse;
    }

    public ArrayList<SerialDetailEntity> getSerialDetail() {
        return serialDetail;
    }

    public void setSerialDetail(ArrayList<SerialDetailEntity> serialDetail) {
        this.serialDetail = serialDetail;
    }

    public String getWorkNo() {
        return workNo;
    }

    public void setWorkNo(String workNo) {
        this.workNo = workNo;
    }

    public String getLotAtt01() {
        return lotAtt01;
    }

    public void setLotAtt01(String lotAtt01) {
        this.lotAtt01 = lotAtt01;
    }

    public String getLotAtt02() {
        return lotAtt02;
    }

    public void setLotAtt02(String lotAtt02) {
        this.lotAtt02 = lotAtt02;
    }

    public String getLotAtt03() {
        return lotAtt03;
    }

    public void setLotAtt03(String lotAtt03) {
        this.lotAtt03 = lotAtt03;
    }

    public String getLotAtt04() {
        return lotAtt04;
    }

    public void setLotAtt04(String lotAtt04) {
        this.lotAtt04 = lotAtt04;
    }

    public String getLotAtt05() {
        return lotAtt05;
    }

    public void setLotAtt05(String lotAtt05) {
        this.lotAtt05 = lotAtt05;
    }

    public String getLotAtt06() {
        return lotAtt06;
    }

    public void setLotAtt06(String lotAtt06) {
        this.lotAtt06 = lotAtt06;
    }

    public String getLotAtt07() {
        return lotAtt07;
    }

    public void setLotAtt07(String lotAtt07) {
        this.lotAtt07 = lotAtt07;
    }

    public String getLotAtt08() {
        return lotAtt08;
    }

    public void setLotAtt08(String lotAtt08) {
        this.lotAtt08 = lotAtt08;
    }

    public String getLotAtt09() {
        return lotAtt09;
    }

    public void setLotAtt09(String lotAtt09) {
        this.lotAtt09 = lotAtt09;
    }

    public String getLotAtt10() {
        return lotAtt10;
    }

    public void setLotAtt10(String lotAtt10) {
        this.lotAtt10 = lotAtt10;
    }

    public String getLotAtt11() {
        return lotAtt11;
    }

    public void setLotAtt11(String lotAtt11) {
        this.lotAtt11 = lotAtt11;
    }

    public String getLotAtt12() {
        return lotAtt12;
    }

    public void setLotAtt12(String lotAtt12) {
        this.lotAtt12 = lotAtt12;
    }
}
