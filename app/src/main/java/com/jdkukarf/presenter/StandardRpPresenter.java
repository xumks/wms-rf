package com.jdkukarf.presenter;

import android.text.TextUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.entity.CodeMaster;
import com.jdkukarf.model.entity.ItemEntity;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.model.util.okgohttp.ResponseBaseBean;
import com.jdkukarf.view.IStandardRPView;

import java.util.ArrayList;

/**
 *
 */
public class StandardRpPresenter extends BasePresenter {

    private IStandardRPView iStandardRPView;

    public StandardRpPresenter(IStandardRPView iStandardRPView) {
        this.iStandardRPView = iStandardRPView;
    }

    //下一步
    public void nextStep() {
        String rpNo = iStandardRPView.getRpNo();
        String rpTaskId = iStandardRPView.getRpTaskId();
        String rpPlanNo = iStandardRPView.getRpPlanNo();
        String skuCode = iStandardRPView.getSkuCode();
        String targetLoc = iStandardRPView.getTargetLoc();

        if(TextUtils.isEmpty(rpNo) && TextUtils.isEmpty(rpTaskId) && TextUtils.isEmpty(rpPlanNo) && TextUtils.isEmpty(skuCode) && TextUtils.isEmpty(targetLoc)){
            iStandardRPView.showMsg("请输入查询条件！");
            return;
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("rpNo", rpNo);
        jsonObject.put("rpId", rpTaskId);
        jsonObject.put("rpPlanNo", rpPlanNo);
        jsonObject.put("skuCode", skuCode);
        jsonObject.put("targetLoc", targetLoc);

        iStandardRPView.openConfirmActivity(JSON.toJSONString(jsonObject));//进入到装车确认页面

//        HttpRequest.postString(ApiServer.WMSRF_RP_QueryTask, jsonObject)
//                .subscribe(new BaseObserver<String>(iStandardRPView) {
//                    @Override
//                    protected void onSucceesBaseBean(String body) {
//
//                        iStandardRPView.openConfirmActivity(body);//进入到装车确认页面
//                    }
//
//                    @Override
//                    protected void onCodeError(ResponseBaseBean t) {
//                        super.onCodeError(t);
//                        iStandardRPView.playErrorSoundPool();
//                    }
//
//                    @Override
//                    public void onError(Throwable e) {
//                        super.onError(e);
//                        iStandardRPView.playErrorSoundPool();
//                    }
//                });
    }
}
