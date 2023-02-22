package com.jdkukarf.model.response;

import java.io.Serializable;
import java.util.List;

/**
 * Created by jonny on 2022-09-20
 */
public class QueryTaskResponse implements Serializable {
    private List<TaskDetailResponseBean> taskDetailResponse;

    private Long totalNumber;

    private Long completeNumber;

    private int currentPage;

    public List<TaskDetailResponseBean> getTaskDetailResponse() {
        return taskDetailResponse;
    }

    public void setTaskDetailResponse(List<TaskDetailResponseBean> taskDetailResponse) {
        this.taskDetailResponse = taskDetailResponse;
    }

    public static class TaskDetailResponseBean implements Serializable {
        private String toId;
        private String formatCode;
        private String ownerCode;
        private String rpPlanNo;
        private String rpId;
        private String cdpaFormat;
        private String orgId;
        private String skuName;
        private String uom;
        private String lineNo;
        private String toLoc;
        private String ownerName;
        private String packCode;
        private String rpLineNo;
        private String zoneName;
        private String lotNum;
        private String fmLoc;
        private String rpNo;
        private Long jobId;
        private String fmId;
        private Double qtyRpEa;
        private Double qtyRpUom;
        private String pkSeq;
        private String projectId;
        private String skuCode;
        private String zoneCode;
        private String status;
        private String isSerial;
        /**
         * packageCode : EA
         * containerValue : 1
         * packageName : 件
         */

        private List<PackageConfigsBean> packageConfigs;

        public String getToId() {
            return toId;
        }

        public void setToId(String toId) {
            this.toId = toId;
        }

        public String getFormatCode() {
            return formatCode;
        }

        public void setFormatCode(String formatCode) {
            this.formatCode = formatCode;
        }

        public String getOwnerCode() {
            return ownerCode;
        }

        public void setOwnerCode(String ownerCode) {
            this.ownerCode = ownerCode;
        }

        public String getRpPlanNo() {
            return rpPlanNo;
        }

        public void setRpPlanNo(String rpPlanNo) {
            this.rpPlanNo = rpPlanNo;
        }

        public String getRpId() {
            return rpId;
        }

        public void setRpId(String rpId) {
            this.rpId = rpId;
        }

        public String getCdpaFormat() {
            return cdpaFormat;
        }

        public void setCdpaFormat(String cdpaFormat) {
            this.cdpaFormat = cdpaFormat;
        }

        public String getOrgId() {
            return orgId;
        }

        public void setOrgId(String orgId) {
            this.orgId = orgId;
        }

        public String getSkuName() {
            return skuName;
        }

        public void setSkuName(String skuName) {
            this.skuName = skuName;
        }

        public String getUom() {
            return uom;
        }

        public void setUom(String uom) {
            this.uom = uom;
        }

        public String getLineNo() {
            return lineNo;
        }

        public void setLineNo(String lineNo) {
            this.lineNo = lineNo;
        }

        public String getToLoc() {
            return toLoc;
        }

        public void setToLoc(String toLoc) {
            this.toLoc = toLoc;
        }

        public String getOwnerName() {
            return ownerName;
        }

        public void setOwnerName(String ownerName) {
            this.ownerName = ownerName;
        }

        public String getPackCode() {
            return packCode;
        }

        public void setPackCode(String packCode) {
            this.packCode = packCode;
        }

        public String getRpLineNo() {
            return rpLineNo;
        }

        public void setRpLineNo(String rpLineNo) {
            this.rpLineNo = rpLineNo;
        }

        public String getZoneName() {
            return zoneName;
        }

        public void setZoneName(String zoneName) {
            this.zoneName = zoneName;
        }

        public String getLotNum() {
            return lotNum;
        }

        public void setLotNum(String lotNum) {
            this.lotNum = lotNum;
        }

        public String getFmLoc() {
            return fmLoc;
        }

        public void setFmLoc(String fmLoc) {
            this.fmLoc = fmLoc;
        }

        public String getRpNo() {
            return rpNo;
        }

        public void setRpNo(String rpNo) {
            this.rpNo = rpNo;
        }

        public Long getJobId() {
            return jobId;
        }

        public void setJobId(Long jobId) {
            this.jobId = jobId;
        }

        public String getFmId() {
            return fmId;
        }

        public void setFmId(String fmId) {
            this.fmId = fmId;
        }

        public Double getQtyRpEa() {
            return qtyRpEa;
        }

        public void setQtyRpEa(Double qtyRpEa) {
            this.qtyRpEa = qtyRpEa;
        }

        public Double getQtyRpUom() {
            return qtyRpUom;
        }

        public void setQtyRpUom(Double qtyRpUom) {
            this.qtyRpUom = qtyRpUom;
        }

        public String getPkSeq() {
            return pkSeq;
        }

        public void setPkSeq(String pkSeq) {
            this.pkSeq = pkSeq;
        }

        public String getProjectId() {
            return projectId;
        }

        public void setProjectId(String projectId) {
            this.projectId = projectId;
        }

        public String getSkuCode() {
            return skuCode;
        }

        public void setSkuCode(String skuCode) {
            this.skuCode = skuCode;
        }

        public String getZoneCode() {
            return zoneCode;
        }

        public void setZoneCode(String zoneCode) {
            this.zoneCode = zoneCode;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public List<PackageConfigsBean> getPackageConfigs() {
            return packageConfigs;
        }

        public void setPackageConfigs(List<PackageConfigsBean> packageConfigs) {
            this.packageConfigs = packageConfigs;
        }

        public String getIsSerial() {
            return isSerial;
        }

        public void setIsSerial(String isSerial) {
            this.isSerial = isSerial;
        }
    }

    public Long getTotalNumber() {
        return totalNumber;
    }

    public void setTotalNumber(Long totalNumber) {
        this.totalNumber = totalNumber;
    }

    public Long getCompleteNumber() {
        return completeNumber;
    }

    public void setCompleteNumber(Long completeNumber) {
        this.completeNumber = completeNumber;
    }

    public int getCurrentPage() {
        return currentPage;
    }

    public void setCurrentPage(int currentPage) {
        this.currentPage = currentPage;
    }
}
