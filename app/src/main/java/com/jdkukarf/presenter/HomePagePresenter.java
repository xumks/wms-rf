package com.jdkukarf.presenter;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.view.IHomePageView;

/**
 * Created by sinoservices on 2018-11-12.
 */

public class HomePagePresenter extends BasePresenter{

    private IHomePageView iHomePageView;

    public HomePagePresenter(IHomePageView iHomePageView) {
        this.iHomePageView = iHomePageView;
    }

    public void getWMSRF_UR_SelectWareHouse(String userCode, String wareHouseCode, String defaultAreaCode) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("userCode", userCode); //用户编码
        jsonObject.put("wareHouseCode", wareHouseCode); //仓库编码
        jsonObject.put("areaCode", defaultAreaCode); //区域编码

        HttpRequest.postString(ApiServer.WMSRF_UR_SelectWareHouse, jsonObject)
                .subscribe(new BaseObserver<String>(iHomePageView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        JSONObject object = JSON.parseObject(body);
                        iHomePageView.saveWareHouseName(
                                object.getString("defaultWareHouseName"),
                                object.getString("defaultWareHouseCode"),
                                object.getString("defaultWareHouseId"));
                    }
                });
    }

}
