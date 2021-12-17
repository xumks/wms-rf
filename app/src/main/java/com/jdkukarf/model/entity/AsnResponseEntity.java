package com.jdkukarf.model.entity;

import java.util.ArrayList;

/**
 * Created by Jimmy on 2019/1/9.
 */

public class AsnResponseEntity extends BaseEntity {

    public int jobId ;//主键
    public String projectId ;//项目代号
    public String asnNo ;//入库单号
    public String lineNo ;//收货明细行号
    public String asnLineNo ;//入库单行号
    public String logisticNo ;//物流单号
    public String logisticLineNo ;//物流单行号
    public String poNo ;//采购单号
    public String poLineNo ;//采购单行号
    public String status ;//状态
    public String ownerCode ;//货主编码
    public String ownerName ;//货主名称
    public String skuCode ;//商品编码
    public String skuName ;//商品名称
    public String isSerial ;//是否序列号管理
    public String rcvTime ;//收货时间
    public String packCode ;//包装编码
    public String cdpaFormat ;//包装规格
    public String uom ;//包装单位
    public double qtyPlanEa ;//计划数EA
    public String planId ;//码盘计划跟踪号
    public double qtyRcvEa ;//收货数量EA
    public String toLoc ;//收货库位编码
    public String toId ;//收货跟踪号
    public String paRule ;//上架规则
    public String paId ;//上架任务ID
    public double price ;//价格
    public String lotAtt01 ;//批次属性1(生产日期)
    public String lotAtt02 ;//批次属性2(失效日期)
    public String lotAtt03 ;//批次属性3(入库日期)
    public String lotAtt04 ;//批次属性4
    public String lotAtt05 ;//批次属性5
    public String lotAtt06 ;//批次属性6
    public String lotAtt07 ;//批次属性7
    public String lotAtt08 ;//批次属性8
    public String lotAtt09 ;//批次属性9
    public String lotAtt10 ;//批次属性10
    public String lotAtt11 ;//批次属性11
    public String lotAtt12 ;//批次属性12
    public int recVer ;//版本号
    public String orgId ;//分公司
    public String isPalletize ;//是否码盘
    public ArrayList<ProductionLotConfigEntity> lotConfigs ;//批次属性配置
    public ArrayList<ProductionPackageConfigEntity> packageConfigs ;//包装规格
    public int cdprTI ;
    public int cdprHI ;
    public double planWeight ;//预收重量
    public String formatCode ;//商品形态
    public double skuWeight ;//商品重量

    public double currentQtyRcvEa;//当前收货数
    //序列号List
    public ArrayList<SerialDetailEntity> serialDetail;

    public int getJobId() {
        return jobId;
    }

    public double getCurrentQtyRcvEa() {
        return currentQtyRcvEa;
    }

    public void setCurrentQtyRcvEa(double currentQtyRcvEa) {
        this.currentQtyRcvEa = currentQtyRcvEa;
    }

    public void setJobId(int jobId) {
        this.jobId = jobId;
    }

    public String getProjectId() {
        return projectId;
    }

    public void setProjectId(String projectId) {
        this.projectId = projectId;
    }

    public String getAsnNo() {
        return asnNo;
    }

    public void setAsnNo(String asnNo) {
        this.asnNo = asnNo;
    }

    public String getLineNo() {
        return lineNo;
    }

    public void setLineNo(String lineNo) {
        this.lineNo = lineNo;
    }

    public String getAsnLineNo() {
        return asnLineNo;
    }

    public void setAsnLineNo(String asnLineNo) {
        this.asnLineNo = asnLineNo;
    }

    public String getLogisticNo() {
        return logisticNo;
    }

    public void setLogisticNo(String logisticNo) {
        this.logisticNo = logisticNo;
    }

    public String getLogisticLineNo() {
        return logisticLineNo;
    }

    public void setLogisticLineNo(String logisticLineNo) {
        this.logisticLineNo = logisticLineNo;
    }

    public String getPoNo() {
        return poNo;
    }

    public void setPoNo(String poNo) {
        this.poNo = poNo;
    }

    public String getPoLineNo() {
        return poLineNo;
    }

    public void setPoLineNo(String poLineNo) {
        this.poLineNo = poLineNo;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getOwnerCode() {
        return ownerCode;
    }

    public void setOwnerCode(String ownerCode) {
        this.ownerCode = ownerCode;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    public String getSkuCode() {
        return skuCode;
    }

    public void setSkuCode(String skuCode) {
        this.skuCode = skuCode;
    }

    public String getSkuName() {
        return skuName;
    }

    public void setSkuName(String skuName) {
        this.skuName = skuName;
    }

    public String getIsSerial() {
        return isSerial;
    }

    public void setIsSerial(String isSerial) {
        this.isSerial = isSerial;
    }

    public String getRcvTime() {
        return rcvTime;
    }

    public void setRcvTime(String rcvTime) {
        this.rcvTime = rcvTime;
    }

    public String getPackCode() {
        return packCode;
    }

    public void setPackCode(String packCode) {
        this.packCode = packCode;
    }

    public String getCdpaFormat() {
        return cdpaFormat;
    }

    public void setCdpaFormat(String cdpaFormat) {
        this.cdpaFormat = cdpaFormat;
    }

    public String getUom() {
        return uom;
    }

    public void setUom(String uom) {
        this.uom = uom;
    }

    public double getQtyPlanEa() {
        return qtyPlanEa;
    }

    public void setQtyPlanEa(double qtyPlanEa) {
        this.qtyPlanEa = qtyPlanEa;
    }

    public String getPlanId() {
        return planId;
    }

    public void setPlanId(String planId) {
        this.planId = planId;
    }

    public double getQtyRcvEa() {
        return qtyRcvEa;
    }

    public void setQtyRcvEa(double qtyRcvEa) {
        this.qtyRcvEa = qtyRcvEa;
    }

    public String getToLoc() {
        return toLoc;
    }

    public void setToLoc(String toLoc) {
        this.toLoc = toLoc;
    }

    public String getToId() {
        return toId;
    }

    public void setToId(String toId) {
        this.toId = toId;
    }

    public String getPaRule() {
        return paRule;
    }

    public void setPaRule(String paRule) {
        this.paRule = paRule;
    }

    public String getPaId() {
        return paId;
    }

    public void setPaId(String paId) {
        this.paId = paId;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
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

    public int getRecVer() {
        return recVer;
    }

    public void setRecVer(int recVer) {
        this.recVer = recVer;
    }

    public String getOrgId() {
        return orgId;
    }

    public void setOrgId(String orgId) {
        this.orgId = orgId;
    }

    public String getIsPalletize() {
        return isPalletize;
    }

    public void setIsPalletize(String isPalletize) {
        this.isPalletize = isPalletize;
    }

    public ArrayList<ProductionLotConfigEntity> getLotConfigs() {
        return lotConfigs;
    }

    public void setLotConfigs(ArrayList<ProductionLotConfigEntity> lotConfigs) {
        this.lotConfigs = lotConfigs;
    }

    public ArrayList<ProductionPackageConfigEntity> getPackageConfigs() {
        return packageConfigs;
    }

    public void setPackageConfigs(ArrayList<ProductionPackageConfigEntity> packageConfigs) {
        this.packageConfigs = packageConfigs;
    }

    public int getCdprTI() {
        return cdprTI;
    }

    public void setCdprTI(int cdprTI) {
        this.cdprTI = cdprTI;
    }

    public int getCdprHI() {
        return cdprHI;
    }

    public void setCdprHI(int cdprHI) {
        this.cdprHI = cdprHI;
    }

    public double getPlanWeight() {
        return planWeight;
    }

    public void setPlanWeight(double planWeight) {
        this.planWeight = planWeight;
    }

    public String getFormatCode() {
        return formatCode;
    }

    public void setFormatCode(String formatCode) {
        this.formatCode = formatCode;
    }

    public double getSkuWeight() {
        return skuWeight;
    }

    public void setSkuWeight(double skuWeight) {
        this.skuWeight = skuWeight;
    }

    public ArrayList<SerialDetailEntity> getSerialDetail() {
        return serialDetail;
    }

    public void setSerialDetail(ArrayList<SerialDetailEntity> serialDetail) {
        this.serialDetail = serialDetail;
    }
}
