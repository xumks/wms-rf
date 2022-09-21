package com.jdkukarf.presenter;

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

    private ArrayList<ItemEntity> tranJsonToItemEntityList(ArrayList<CodeMaster> codeMasterList) {
        ArrayList<ItemEntity> itemEntityList = new ArrayList<>();

        if (codeMasterList != null && codeMasterList.size() > 0) {
            for (CodeMaster codeMaster : codeMasterList) {
                itemEntityList.add(new ItemEntity(codeMaster.getName(), codeMaster.getCode()));
            }
        }

        return itemEntityList;
    }

    //下一步
    public void nextStep() {
        JSONObject jsonObject = new JSONObject();

        HttpRequest.postString(ApiServer.WMSRF_RP_QueryTask, jsonObject)
                .subscribe(new BaseObserver<String>(iStandardRPView) {
                    @Override
                    protected void onSucceesBaseBean(String body) {

                        iStandardRPView.openConfirmActivity(body);//进入到装车确认页面
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iStandardRPView.playErrorSoundPool();
                    }

                    @Override
                    public void onError(Throwable e) {
                        super.onError(e);
                        iStandardRPView.playErrorSoundPool();
                    }
                });
    }
}
