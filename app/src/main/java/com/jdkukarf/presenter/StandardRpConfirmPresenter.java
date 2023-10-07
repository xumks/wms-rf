package com.jdkukarf.presenter;

import android.text.TextUtils;
import android.util.Log;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.request.SaveTaskRequest;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.model.util.okgohttp.ResponseBaseBean;
import com.jdkukarf.view.IStandardRPConfirmView;

/**
 * created by jonny on 2022-09-27
 */
public class StandardRpConfirmPresenter extends BasePresenter {

    private IStandardRPConfirmView iStandardRPConfirmView;

    public StandardRpConfirmPresenter(IStandardRPConfirmView iStandardRPConfirmView) {
        this.iStandardRPConfirmView = iStandardRPConfirmView;
    }

    public void getRpTasks(String jsonObjectStr, int currentPosition) {
        if (TextUtils.isEmpty(jsonObjectStr)) {
            Log.e("getRpTasks", "未获取到补货任务");
            iStandardRPConfirmView.showMsg(R.string.FailedToRetrieveReplenishmentTask);
            return;
        }

        JSONObject jsonObject = JSON.parseObject(jsonObjectStr);
        jsonObject.put("currentPage",currentPosition);
        jsonObject.put("limitCount",1);

        HttpRequest.postString(ApiServer.WMSRF_RP_QueryTask, jsonObject)
                .subscribe(new BaseObserver<String>(iStandardRPConfirmView) {
                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iStandardRPConfirmView.initAdataperData(body);
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iStandardRPConfirmView.playErrorSoundPool();
                        iStandardRPConfirmView.toLastPage();
                    }

                    @Override
                    public void onError(Throwable e) {
                        super.onError(e);
                        iStandardRPConfirmView.playErrorSoundPool();
                        iStandardRPConfirmView.toLastPage();
                    }
                });
    }

    /**
     * 补货确认
     *
     * @param saveTaskRequest
     */
    public void saveTask(SaveTaskRequest saveTaskRequest) {
        JSONObject jsonObject = JSON.parseObject(JSON.toJSONString(saveTaskRequest));

        HttpRequest.postString(ApiServer.WMSRF_RP_SaveTask, jsonObject)
                .subscribe(new BaseObserver<String>(iStandardRPConfirmView) {
                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iStandardRPConfirmView.showMsg(R.string.ReplenishmentSuccess);
                        iStandardRPConfirmView.playSuccessfulSoundPool();
//
                        // 如果只有一个任务则不初始化页面了
                        if (iStandardRPConfirmView.getAdapterRpInfoAdd().isMax() && iStandardRPConfirmView.getAdapterRpInfoAdd().isMin()) {
                            iStandardRPConfirmView.toLastPage();
                            return;
                        }

                        iStandardRPConfirmView.initPageData(false,-1);
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iStandardRPConfirmView.playErrorSoundPool();
                    }

                    @Override
                    public void onError(Throwable e) {
                        super.onError(e);
                        iStandardRPConfirmView.playErrorSoundPool();
                    }
                });
    }
}
