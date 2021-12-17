package com.jdkukarf.view;

import com.jdkukarf.model.entity.TaskContSerialDetailEntity;

import java.util.List;

public interface IInventBySerialNoSecondView extends IBaseNetView {

    String getSerialNo();

    void setBtn_profitEnabled(boolean b);

    List<TaskContSerialDetailEntity> getInventoryDetailList();

    String getCountNo();

    String getLocCode();

    void setSerialDetailList(List<TaskContSerialDetailEntity> taskDetailList);

    void setCountQty(String countQty);

    void finish();

    void addToInventoryList(TaskContSerialDetailEntity taskContSerialDetailEntity);
}
