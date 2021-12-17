package com.jdkukarf.view;


import com.jdkukarf.model.entity.AllocationEntity;

import java.util.List;

public interface IWaveNoAllocationView extends IBaseNetView{
    String getLoadingNo();

    void setDatas(List<AllocationEntity> datas);

    void setWaveNo(String waveNo);

    void setWaveStatus(String waveStatus);

    String getWaveNo();

    void cleanDatas();
}
