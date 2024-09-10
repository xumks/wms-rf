package com.jdkukarf.presenter;

import android.text.TextUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.entity.GetToBeCanceledTaskWorkEntity;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.model.util.okgohttp.ResponseBaseBean;
import com.jdkukarf.view.IExceptionTaskCancelDetailView;

import java.util.ArrayList;
import java.util.List;

public class ExceptionTaskCancelDetailPresenter extends BasePresenter {
    private IExceptionTaskCancelDetailView iExceptionTaskCancelDetailView;

    public ExceptionTaskCancelDetailPresenter(IExceptionTaskCancelDetailView iExceptionTaskCancelDetailView) {
        this.iExceptionTaskCancelDetailView = iExceptionTaskCancelDetailView;
    }

    public void getToBeCanceledTaskWork(boolean isPartOperate) {
        if (TextUtils.isEmpty(iExceptionTaskCancelDetailView.getPalletCode()) && TextUtils.isEmpty(iExceptionTaskCancelDetailView.getPrepareGoodsLocation())) {
            iExceptionTaskCancelDetailView.showMsg(R.string.ScanOrInputTrayCode);
            return;
        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("taskTdrNo", iExceptionTaskCancelDetailView.getPalletCode());
        jsonObject.put("taskFrom", iExceptionTaskCancelDetailView.getPrepareGoodsLocation());
        HttpRequest.postString(ApiServer.getToBeCanceledTaskWork, jsonObject)
                .subscribe(new BaseObserver<String>(iExceptionTaskCancelDetailView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        List<GetToBeCanceledTaskWorkEntity.DetailListBean> getToBeCanceledTaskWorkEntityList = JSON.parseArray(
                                JSON.parseObject(body).getString("detailList"), GetToBeCanceledTaskWorkEntity.DetailListBean.class);
                        if (null == getToBeCanceledTaskWorkEntityList || getToBeCanceledTaskWorkEntityList.size() == 0) {
                            iExceptionTaskCancelDetailView.close();
                        } else {
                            iExceptionTaskCancelDetailView.refresh(getToBeCanceledTaskWorkEntityList);
                        }

                        if (isPartOperate) {
                            iExceptionTaskCancelDetailView.showMsg(R.string.OperationSuccessful);
                        }
                    }

                    @Override
                    public void onError(Throwable e) {
                        if (isPartOperate) {
                            iExceptionTaskCancelDetailView.close();
                            iExceptionTaskCancelDetailView.showMsg(R.string.OperationSuccessful);
                        } else {
                            super.onError(e);
                        }
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        if (isPartOperate) {
                            iExceptionTaskCancelDetailView.close();
                            iExceptionTaskCancelDetailView.showMsg(R.string.OperationSuccessful);
                        } else {
                            super.onCodeError(t);
                        }
                    }
                });
    }

    public void cancelTaskWork() {
        if (null == iExceptionTaskCancelDetailView.getList() || iExceptionTaskCancelDetailView.getList().size() == 0) {
            iExceptionTaskCancelDetailView.showMsg(R.string.SelectTask);
            return;
        }
        List list = new ArrayList();
        for (GetToBeCanceledTaskWorkEntity.DetailListBean item : iExceptionTaskCancelDetailView.getList()) {
            list.add(item.getTaskWorkNo());
        }
        HttpRequest.postString(ApiServer.cancelTaskWork, list.toArray())
                .subscribe(new BaseObserver<String>(iExceptionTaskCancelDetailView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        getToBeCanceledTaskWork(true);
                    }
                });
    }

}
