package com.jdkukarf.presenter;

import android.text.TextUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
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
        String zoneCodeOne = iStandardRPView.getZoneCodeOne();
        String zoneCodeTwo = iStandardRPView.getZoneCodeTwo();

        if (TextUtils.isEmpty(rpNo)
                && TextUtils.isEmpty(rpTaskId)
                && TextUtils.isEmpty(rpPlanNo)
                && TextUtils.isEmpty(skuCode)
                && TextUtils.isEmpty(targetLoc)
                && TextUtils.isEmpty(zoneCodeOne)
                && TextUtils.isEmpty(zoneCodeTwo)
        ) {
            iStandardRPView.showMsg(R.string.EnterSearchCondition);
            return;
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("rpNo", rpNo);
        jsonObject.put("rpId", rpTaskId);
        jsonObject.put("rpPlanNo", rpPlanNo);
        jsonObject.put("skuCode", skuCode);
        jsonObject.put("targetLoc", targetLoc);
        jsonObject.put("zoneCodeOne", zoneCodeOne);
        jsonObject.put("zoneCodeTwo", zoneCodeTwo);

        iStandardRPView.openConfirmActivity(JSON.toJSONString(jsonObject));//进入到装车确认页面
    }
}
