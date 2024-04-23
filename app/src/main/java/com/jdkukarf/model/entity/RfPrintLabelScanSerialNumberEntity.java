package com.jdkukarf.model.entity;

public class RfPrintLabelScanSerialNumberEntity extends BaseEntity{
    private String logisticNo;
    private String SoNo;
    //地址
    private String consigneeAddress;
    //总数
    private String totalNumber;
    //商品编码
    private String skuCode;
    //解析完成的序列号
    private String realSerialNumber;
    //客户名称
    private String customerName;
    //货号
    private String itemNo;
    //型号
    private String model;
    //子类规格
    private String specifications;
    //出单日期
    private String outDate;
    //车牌号
    private String licensePlateNumber;
    //番号
    private String modelNo;
    //父类规格
    private String fatherSpecifications;

    private String printTemplate;
    // 客户类别名称
    private String categoryName;
    // 物流公司名称
    private String carrierName;

    public String getLogisticNo() {
        return logisticNo;
    }

    public void setLogisticNo(String logisticNo) {
        this.logisticNo = logisticNo;
    }

    public String getSoNo() {
        return SoNo;
    }

    public void setSoNo(String soNo) {
        SoNo = soNo;
    }

    public String getConsigneeAddress() {
        return consigneeAddress;
    }

    public void setConsigneeAddress(String consigneeAddress) {
        this.consigneeAddress = consigneeAddress;
    }

    public String getTotalNumber() {
        return totalNumber;
    }

    public void setTotalNumber(String totalNumber) {
        this.totalNumber = totalNumber;
    }

    public String getSkuCode() {
        return skuCode;
    }

    public void setSkuCode(String skuCode) {
        this.skuCode = skuCode;
    }

    public String getRealSerialNumber() {
        return realSerialNumber;
    }

    public void setRealSerialNumber(String realSerialNumber) {
        this.realSerialNumber = realSerialNumber;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getItemNo() {
        return itemNo;
    }

    public void setItemNo(String itemNo) {
        this.itemNo = itemNo;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getSpecifications() {
        return specifications;
    }

    public void setSpecifications(String specifications) {
        this.specifications = specifications;
    }

    public String getOutDate() {
        return outDate;
    }

    public void setOutDate(String outDate) {
        this.outDate = outDate;
    }

    public String getLicensePlateNumber() {
        return licensePlateNumber;
    }

    public void setLicensePlateNumber(String licensePlateNumber) {
        this.licensePlateNumber = licensePlateNumber;
    }

    public String getModelNo() {
        return modelNo;
    }

    public void setModelNo(String modelNo) {
        this.modelNo = modelNo;
    }

    public String getFatherSpecifications() {
        return fatherSpecifications;
    }

    public void setFatherSpecifications(String fatherSpecifications) {
        this.fatherSpecifications = fatherSpecifications;
    }

    public String getPrintTemplate() {
        return printTemplate;
    }

    public void setPrintTemplate(String printTemplate) {
        this.printTemplate = printTemplate;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getCarrierName() {
        return carrierName;
    }

    public void setCarrierName(String carrierName) {
        this.carrierName = carrierName;
    }
}
