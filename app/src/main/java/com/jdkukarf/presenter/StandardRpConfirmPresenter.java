package com.jdkukarf.presenter;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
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
                        iStandardRPConfirmView.showMsg("补货成功");
                        iStandardRPConfirmView.playSuccessfulSoundPool();
                        iStandardRPConfirmView.toLastPage();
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
