package com.jdkukarf.model.entity;

import java.util.List;

public class StockLabelPrintEntity extends BaseEntity {
    private int returnCode;
    private String returnMessage;
    private List<DetailListBean> detailList;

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

    public List<DetailListBean> getDetailList() {
        return detailList;
    }

    public void setDetailList(List<DetailListBean> detailList) {
        this.detailList = detailList;
    }

    public static class DetailListBean {
        private String trayCode;
        private String logisticNo;
        private String consigneeName;
        private Double qtyAll;
        private Double loQtyAll;
        private Double loTrayQtyAll;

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

        public String getConsigneeName() {
            return consigneeName;
        }

        public void setConsigneeName(String consigneeName) {
            this.consigneeName = consigneeName;
        }

        public Double getQtyAll() {
            return qtyAll;
        }

        public void setQtyAll(Double qtyAll) {
            this.qtyAll = qtyAll;
        }

        public Double getLoQtyAll() {
            return loQtyAll;
        }

        public void setLoQtyAll(Double loQtyAll) {
            this.loQtyAll = loQtyAll;
        }

        public Double getLoTrayQtyAll() {
            return loTrayQtyAll;
        }

        public void setLoTrayQtyAll(Double loTrayQtyAll) {
            this.loTrayQtyAll = loTrayQtyAll;
        }
    }
}
