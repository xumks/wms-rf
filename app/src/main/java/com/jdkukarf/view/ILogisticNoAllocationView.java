package com.jdkukarf.view;


import com.jdkukarf.model.entity.AllocationEntity;

import java.util.List;

public interface ILogisticNoAllocationView extends IBaseNetView{
    String getLoadingNo();

    void setDatas(List<AllocationEntity> datas);

    void cleanDatas();
}
