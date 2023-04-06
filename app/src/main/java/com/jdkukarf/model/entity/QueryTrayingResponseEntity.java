package com.jdkukarf.model.entity;

import java.io.Serializable;
import java.util.List;

public class QueryTrayingResponseEntity extends BaseEntity {

    /**
     * invLotLocStockDetail : [{"qty":1,"serialNo":"HB2106240002989/1","skuCode":"04.01.0433","skuName":"CP875~B875床品四件套220x240cm"},{"qty":1,"serialNo":"HB2106240002989/2","skuCode":"90.8150.3000.C000001","skuName":"90.8150~3双~T2O7058/T2O7058/B2C-1223-TP/F2F7058-X/F2F7058-X"},{"qty":2,"serialNo":"HB2106240002989/3","skuCode":"04.01.0433","skuName":"CP875~B875床品四件套220x240cm"}]
     * loadPort : 测试仓库
     * locCodeStock : 0-1
     * logisticNo : 1016302106300027
     * qtyAll : 4
     * returnCode : 0
     * returnMessage : 操作成功
     * trayCode : test003
     */

    private Double caseQtyAll;
    private String loadPort;
    private String locCodeStock;
    private String logisticNo;
    private Double qtyAll;
    private int returnCode;
    private String returnMessage;
    private String trayCode;
    private Double caseQtyAll;
    private List<InvLotLocStockDetailBean> invLotLocStockDetail;

    public String getLoadPort() {
        return loadPort;
    }

    public void setLoadPort(String loadPort) {
        this.loadPort = loadPort;
    }

    public String getLocCodeStock() {
        return locCodeStock;
    }

    public void setLocCodeStock(String locCodeStock) {
        this.locCodeStock = locCodeStock;
    }

    public String getLogisticNo() {
        return logisticNo;
    }

    public void setLogisticNo(String logisticNo) {
        this.logisticNo = logisticNo;
    }

    public Double getQtyAll() {
        return qtyAll;
    }

    public void setQtyAll(Double qtyAll) {
        this.qtyAll = qtyAll;
    }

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

    public Double getCaseQtyAll() {
        return caseQtyAll;
    }

    public void setCaseQtyAll(Double caseQtyAll) {
        this.caseQtyAll = caseQtyAll;
    }

    public List<InvLotLocStockDetailBean> getInvLotLocStockDetail() {
        return invLotLocStockDetail;
    }

    public void setInvLotLocStockDetail(List<InvLotLocStockDetailBean> invLotLocStockDetail) {
        this.invLotLocStockDetail = invLotLocStockDetail;
    }

    public Double getCaseQtyAll() {
        return caseQtyAll;
    }

    public void setCaseQtyAll(Double caseQtyAll) {
        this.caseQtyAll = caseQtyAll;
    }

    public static class InvLotLocStockDetailBean implements Serializable {
        /**
         * qty : 1
         * serialNo : HB2106240002989/1
         * skuCode : 04.01.0433
         * skuName : CP875~B875床品四件套220x240cm
         */

        private Double qty;
        private String serialNo;
        private String skuCode;
        private String skuName;
        private Double caseQty;

        public Double getQty() {
            return qty;
        }

        public void setQty(Double qty) {
            this.qty = qty;
        }

        public String getSerialNo() {
            return serialNo;
        }

        public void setSerialNo(String serialNo) {
            this.serialNo = serialNo;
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

        public Double getCaseQty() {
            return caseQty;
        }

        public void setCaseQty(Double caseQty) {
            this.caseQty = caseQty;
        }
    }
}
