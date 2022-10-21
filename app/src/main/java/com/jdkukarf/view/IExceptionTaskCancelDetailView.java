package com.jdkukarf.view;

import com.jdkukarf.model.entity.GetToBeCanceledTaskWorkEntity;

import java.util.List;

public interface IExceptionTaskCancelDetailView extends IBaseNetView {
    String getPalletCode();

    String getPrepareGoodsLocation();

    List<GetToBeCanceledTaskWorkEntity.DetailListBean> getList();

    void refresh(List<GetToBeCanceledTaskWorkEntity.DetailListBean> data);

    void close();
}
