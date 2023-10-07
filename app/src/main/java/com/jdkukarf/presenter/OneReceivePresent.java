package com.jdkukarf.presenter;

import android.text.TextUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.view.IOneReceiveView;

/**
 * Created by Jimmy on 2019/7/26.
 */

public class OneReceivePresent extends BasePresenter {

    private IOneReceiveView iOneReceiveView;

    public OneReceivePresent(IOneReceiveView iOneReceiveView) {
        this.iOneReceiveView = iOneReceiveView;
    }

    public void getRfPreReceiveGetLoc() {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("asnNo", iOneReceiveView.getAsnNo());//入库单号
        jsonObject.put("skuCode", Utils.getProductCode(iOneReceiveView.getSerialNumber()));//商品编码

        HttpRequest.postString(ApiServer.RfPreReceiveGetLoc, jsonObject)
                .subscribe(new BaseObserver<String>(iOneReceiveView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iOneReceiveView.setLocCode(JSON.parseObject(body).getString("locCode"));
                    }

                });
    }

    public void getRfConfirmPreReceive() {

        if (iOneReceiveView.getAdapterData().size() == 0) {
            iOneReceiveView.showMsg(R.string.PleaseScanOrEnterSerialNumber);
            iOneReceiveView.playErrorSoundPool();
            return;
        }

        if (TextUtils.isEmpty(iOneReceiveView.getToLoc())) {
            iOneReceiveView.showMsg(R.string.EnterShelfLocation);
            return;
        }

        JSONArray jsonArray = new JSONArray();
        for (Object item : iOneReceiveView.getAdapterData()) {
            jsonArray.add(item);
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("asnNo", iOneReceiveView.getAsnNo());//入库单号
        jsonObject.put("ownerCode", iOneReceiveView.getOwnerCode());//货主编码
        jsonObject.put("toLoc", iOneReceiveView.getToLoc());//上架库位
        jsonObject.put("advAsndetailsResponses", jsonArray);//商品明细

        HttpRequest.postString(ApiServer.RfConfirmPreReceive, jsonObject)
                .subscribe(new BaseObserver<String>(iOneReceiveView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iOneReceiveView.cleanView();
                        iOneReceiveView.requestFocus();
                    }

                });
    }
}
