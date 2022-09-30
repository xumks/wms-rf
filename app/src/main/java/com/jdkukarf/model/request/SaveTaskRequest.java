package com.jdkukarf.model.request;

import com.jdkukarf.model.response.QueryTaskResponse;

/**
 * Created by jonny on 2022-09-27
 */

public class SaveTaskRequest extends QueryTaskResponse.TaskDetailResponseBean{
    //包装单位
    private String toUom;
    //包装单位名称
    private String toUomDesc;
    //EA数
    private Double toQtyRpEa;
    //补货数
    private Double toQtyRpUom;
    //任务：RP_TASK，单号：RP_NUM，计划补货单号：RF_PLAN,跟踪号：RP_TRACE
    private String searchType;
//    //补货实体类
//    private QueryTaskResponse.TaskDetailResponseBean taskDetailResponseBean;

    public String getToUom() {
        return toUom;
    }

    public void setToUom(String toUom) {
        this.toUom = toUom;
    }

    public String getToUomDesc() {
        return toUomDesc;
    }

    public void setToUomDesc(String toUomDesc) {
        this.toUomDesc = toUomDesc;
    }

    public Double getToQtyRpEa() {
        return toQtyRpEa;
    }

    public void setToQtyRpEa(Double toQtyRpEa) {
        this.toQtyRpEa = toQtyRpEa;
    }

    public Double getToQtyRpUom() {
        return toQtyRpUom;
    }

    public void setToQtyRpUom(Double toQtyRpUom) {
        this.toQtyRpUom = toQtyRpUom;
    }

    public String getSearchType() {
        return searchType;
    }

    public void setSearchType(String searchType) {
        this.searchType = searchType;
    }
}
