package com.jdkukarf.presenter;

import android.text.TextUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.jdkukarf.R;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.entity.CodeMaster;
import com.jdkukarf.model.entity.CompleteLoadingEntity;
import com.jdkukarf.model.entity.ItemEntity;
import com.jdkukarf.model.entity.SerialDetailNewEntity;
import com.jdkukarf.model.util.ResultUtils;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.model.util.okgohttp.NormalObserver;
import com.jdkukarf.model.util.okgohttp.ResponseBaseBean;
import com.jdkukarf.view.ICompleteLoadView;
import com.lzy.okgo.model.HttpParams;

import java.util.ArrayList;

/**
 * 装车完工
 */
public class CompleteLoadingPresenter extends BasePresenter {

    private ICompleteLoadView iCompleteLoadView;

    public CompleteLoadingPresenter(ICompleteLoadView iCompleteLoadView) {
        this.iCompleteLoadView = iCompleteLoadView;
    }

    // 调入仓库 下拉框
    public void getSelectBox() {
        HttpParams params = new HttpParams();
        params.put("cfgKey", "SAP_WM_WH_DIC");

        HttpRequest.getString(ApiServer.SYS_CODE_MATER_URL, params)
                .subscribe(new NormalObserver<String>(iCompleteLoadView) {

                    @Override
                    protected void onSuccees(String body) {
                        if (TextUtils.isEmpty(body)) {
                            iCompleteLoadView.showMsg(R.string.FailedToRetrieveWarehouseData);
                            return;
                        }
                        ArrayList<CodeMaster> codeMasterList = JSON.parseObject(body, new TypeReference<ArrayList<CodeMaster>>() {
                        });

                        // 下拉框赋值
                        iCompleteLoadView.initSelectData(tranJsonToItemEntityList(codeMasterList));
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iCompleteLoadView.playErrorSoundPool();
                    }
                });
    }

    // 点击下一步方法
    public void getWMSRF_PK_GetPick() {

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

    //下一步，保存完工装车头信息
    public void nextStep() {
        JSONObject jsonObject = new JSONObject();
        String carNo = iCompleteLoadView.getCarNo();//车牌号
        String moveInWhCode = iCompleteLoadView.getMoveInWhCode();//调入仓库编码

        jsonObject.put("carNo", carNo);
        jsonObject.put("moveInWhCode", moveInWhCode);

        HttpRequest.postString(ApiServer.completeLoadNextStep, jsonObject)
                .subscribe(new BaseObserver<String>(iCompleteLoadView) {
                    @Override
                    protected void onSucceesBaseBean(String body) {
                        String resultData = ResultUtils.getResultData(body);
                        CompleteLoadingEntity completeLoadingEntity = JSON.parseObject(resultData, CompleteLoadingEntity.class);
                        if (completeLoadingEntity == null || TextUtils.isEmpty(completeLoadingEntity.getLoadNo())) {
                            iCompleteLoadView.showMsg(R.string.FailedToGenerateLoadingNumber);
                            return;
                        }
                        iCompleteLoadView.setLoadNo(completeLoadingEntity.getLoadNo());
                        iCompleteLoadView.openConfirmActivity();//进入到装车确认页面
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iCompleteLoadView.playErrorSoundPool();
                    }

                    @Override
                    public void onError(Throwable e) {
                        super.onError(e);
                        iCompleteLoadView.playErrorSoundPool();
                    }
                });
    }
}
