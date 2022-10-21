package com.jdkukarf.view.interfaces;

import com.jdkukarf.model.entity.GetToBeCanceledTaskWorkEntity;
import com.jdkukarf.view.IBaseNetView;

import java.util.List;

public interface IExceptionTaskCancelDetailView extends IBaseNetView {
    String getPalletCode();

    String getPrepareGoodsLocation();

    List<GetToBeCanceledTaskWorkEntity.DetailListBean> getList();

    void refresh(List<GetToBeCanceledTaskWorkEntity.DetailListBean> data);

    void close();
}
