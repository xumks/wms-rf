package com.jdkukarf.model.entity;

import java.util.List;

public class QueryDetailStockEntity extends BaseEntity {
    private int returnCode;
    private String returnMessage;
    private String trayCode;
    private String logisticNo;
    private String loadPort;
    private String locCode;
    private Double qtyAll;
    private List<InvLotLocStockDetailBean> invLotLocStockDetail;

    public int getReturnCode() {
        return returnCode;
    }

    public void setReturnCode(int returnCode) {
        this.returnCode = returnCode;
    }

    public String getReturnMessage() {
        return returnMessage;
    }

    public void setReturnMessage(String returnMessage) {
        this.returnMessage = returnMessage;
    }

    public String getTrayCode() {
        return trayCode;
    }

    public void setTrayCode(String trayCode) {
        this.trayCode = trayCode;
    }

    public String getLogisticNo() {
        return logisticNo;
    }

    public void setLogisticNo(String logisticNo) {
        this.logisticNo = logisticNo;
    }

    public String getLoadPort() {
        return loadPort;
    }

    public void setLoadPort(String loadPort) {
        this.loadPort = loadPort;
    }

    public String getLocCode() {
        return locCode;
    }

    public void setLocCode(String locCode) {
        this.locCode = locCode;
    }

    public Double getQtyAll() {
        return qtyAll;
    }

    public void setQtyAll(Double qtyAll) {
        this.qtyAll = qtyAll;
    }

    public List<InvLotLocStockDetailBean> getInvLotLocStockDetail() {
        return invLotLocStockDetail;
    }

    public void setInvLotLocStockDetail(List<InvLotLocStockDetailBean> invLotLocStockDetail) {
        this.invLotLocStockDetail = invLotLocStockDetail;
    }

    public static class InvLotLocStockDetailBean {
        /**
         * skuCode : 91.TX2027.01
         * skuName : 90.KL.1005~1.5无~T2M5652/F3F5652
         * serialNo : JDN2108310002173/1
         * qty : 1
         */

        private String skuCode;
        private String skuName;
        private String serialNo;
        private Double qty;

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

        public String getSerialNo() {
            return serialNo;
        }

        public void setSerialNo(String serialNo) {
            this.serialNo = serialNo;
        }

        public Double getQty() {
            return qty;
        }

        public void setQty(Double qty) {
            this.qty = qty;
        }
    }
}
