package com.jdkukarf.view;


import com.jdkukarf.model.entity.GetLocBySaleOrderEntity;
import java.util.List;

public interface IInventoryLocSearchBySaleOrderView extends IBaseNetView{
    String getLoadingNo();

    void setDatas(List<GetLocBySaleOrderEntity> datas);

    void cleanDatas();
}
