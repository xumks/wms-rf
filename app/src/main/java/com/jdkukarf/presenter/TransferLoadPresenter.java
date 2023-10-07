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
import com.jdkukarf.model.entity.TransferLoadEntity;
import com.jdkukarf.model.util.ResultUtils;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.model.util.okgohttp.NormalObserver;
import com.jdkukarf.model.util.okgohttp.ResponseBaseBean;
import com.jdkukarf.view.ITransferLoadView;
import com.lzy.okgo.model.HttpParams;

import java.util.ArrayList;

/**
 * Description: 调拨装车
 *
 * @author yuxueqing
 * @date 2022-02-16 16:25
 */
public class TransferLoadPresenter extends BasePresenter {

    private ITransferLoadView iTransferLoadView;

    public TransferLoadPresenter(ITransferLoadView iTransferLoadView) {
        this.iTransferLoadView = iTransferLoadView;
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
        String carNo = iTransferLoadView.getCarNo();//车牌号

        jsonObject.put("carNo", carNo);

        HttpRequest.postString(ApiServer.transferLoadNextStep, jsonObject)
                .subscribe(new BaseObserver<String>(iTransferLoadView) {
                    @Override
                    protected void onSucceesBaseBean(String body) {
                        String resultData = ResultUtils.getResultData(body);
                        TransferLoadEntity transferLoadEntity = JSON.parseObject(resultData, TransferLoadEntity.class);
                        if (transferLoadEntity == null || TextUtils.isEmpty(transferLoadEntity.getLdNo())) {
                            iTransferLoadView.showMsg(R.string.FailedToGenerateLoadingNumber);
                            return;
                        }
                        iTransferLoadView.setLdNo(transferLoadEntity.getLdNo());
                        iTransferLoadView.openConfirmActivity();//进入到装车确认页面
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iTransferLoadView.playErrorSoundPool();
                    }

                    @Override
                    public void onError(Throwable e) {
                        super.onError(e);
                        iTransferLoadView.playErrorSoundPool();
                    }
                });
    }
}
