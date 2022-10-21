package com.jdkukarf.model.entity;

import java.util.List;

public class GetToBeExceHandleTaskWorkEntity extends BaseEntity {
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
        private String taskWorkNo;
        private String taskBusinessNo;
        private String taskWorkTypeNo;
        private String taskFrom;
        private String taskTo;
        private String taskTdrNo;
        private String checkPassName;
        private String tsjTaskWorkStatusName;

        public String getTaskWorkNo() {
            return taskWorkNo;
        }

        public void setTaskWorkNo(String taskWorkNo) {
            this.taskWorkNo = taskWorkNo;
        }

        public String getTaskBusinessNo() {
            return taskBusinessNo;
        }

        public void setTaskBusinessNo(String taskBusinessNo) {
            this.taskBusinessNo = taskBusinessNo;
        }

        public String getTaskWorkTypeNo() {
            return taskWorkTypeNo;
        }

        public void setTaskWorkTypeNo(String taskWorkTypeNo) {
            this.taskWorkTypeNo = taskWorkTypeNo;
        }

        public String getTaskFrom() {
            return taskFrom;
        }

        public void setTaskFrom(String taskFrom) {
            this.taskFrom = taskFrom;
        }

        public String getTaskTo() {
            return taskTo;
        }

        public void setTaskTo(String taskTo) {
            this.taskTo = taskTo;
        }

        public String getTaskTdrNo() {
            return taskTdrNo;
        }

        public void setTaskTdrNo(String taskTdrNo) {
            this.taskTdrNo = taskTdrNo;
        }

        public String getCheckPassName() {
            return checkPassName;
        }

        public void setCheckPassName(String checkPassName) {
            this.checkPassName = checkPassName;
        }

        public String getTsjTaskWorkStatusName() {
            return tsjTaskWorkStatusName;
        }

        public void setTsjTaskWorkStatusName(String tsjTaskWorkStatusName) {
            this.tsjTaskWorkStatusName = tsjTaskWorkStatusName;
        }
    }
}
