package com.jdkukarf.presenter;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.entity.SaveMovementRequest;
import com.jdkukarf.model.entity.SkuDetailResponseEntity;
import com.jdkukarf.model.entity.SkuDetailsEntity;
import com.jdkukarf.model.entity.TransferDetailEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.view.ITransferStandardBatchView;
import com.jdkukarf.view.ITransferStandardView;

import java.util.ArrayList;
import java.util.List;

public class TransferStandardBatchPresenter extends BasePresenter {

    private ITransferStandardBatchView iTransferStandardBatchView;

    public TransferStandardBatchPresenter(ITransferStandardBatchView iTransferStandardBatchView) {
        this.iTransferStandardBatchView = iTransferStandardBatchView;
    }

    public void getRfScanSkuMovement() {
        iTransferStandardBatchView.requestFocus();
        if (iTransferStandardBatchView.getFmLoc().isEmpty()) {
            iTransferStandardBatchView.showMsg(R.string.EnterSourceLocation);
            return;
        }
        if ("STAGE".equals(iTransferStandardBatchView.getFmLoc().toUpperCase())) {
            iTransferStandardBatchView.showMsg(R.string.SourceLocationCannotBeStage);
            return;
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("locCode", iTransferStandardBatchView.getFmLoc());
        jsonObject.put("skuCode", Utils.getProductCode(iTransferStandardBatchView.getSkuName()));
        HttpRequest.postString(ApiServer.RfScanSkuMovement, jsonObject)
                .subscribe(new BaseObserver<String>(iTransferStandardBatchView) {
                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iTransferStandardBatchView.setSkuDetailResponse(JSON.parseObject(body).getString("skuDetailResponse"));
                    }

                });
    }

    public void getRfQuerySkuMovement() {
        if (iTransferStandardBatchView.getFmLoc().isEmpty()) {
            iTransferStandardBatchView.showMsg(R.string.EnterSourceLocation);
            return;
        }
        if ("STAGE".equals(iTransferStandardBatchView.getFmLoc().toUpperCase())) {
            iTransferStandardBatchView.showMsg(R.string.SourceLocationCannotBeStage);
            return;
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("locCode", iTransferStandardBatchView.getFmLoc());
        HttpRequest.postString(ApiServer.RfQuerySkuMovement, jsonObject)
                .subscribe(new BaseObserver<String>(iTransferStandardBatchView) {
                    @Override
                    protected void onSucceesBaseBean(String body) {
                        List<SkuDetailsEntity> skuDetails = JSON.parseArray(
                                JSON.parseObject(body).getString("skuDetails"), SkuDetailsEntity.class);
                        if (skuDetails.size() > 0) {
                            iTransferStandardBatchView.goToSkuActivity(JSON.parseObject(body).getString("skuDetails"));
                        } else {
                            iTransferStandardBatchView.showMsg(R.string.ProductQueryDataEmpty);
                        }
                    }

                });
    }

    public void getRfSaveMovement() {

        if (iTransferStandardBatchView.getToLoc().isEmpty()) {
            iTransferStandardBatchView.showMsg(R.string.EnterTargetLocation);
            return;
        }
        if (iTransferStandardBatchView.getAdapterData().size() == 0) {
            iTransferStandardBatchView.showMsg(R.string.SelectProductToMove);
            return;
        }

        for (Object item : iTransferStandardBatchView.getAdapterData()) {
            if(item instanceof SkuDetailResponseEntity){
                ((SkuDetailResponseEntity) item).setToLoc(iTransferStandardBatchView.getToLoc());
            }
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("skuDetailResponse", iTransferStandardBatchView.getAdapterData());
        jsonObject.put("MoreOwnerResponse", iTransferStandardBatchView.getMoreOwnerResponse());
        HttpRequest.postString(ApiServer.RfSaveMovement, jsonObject)
                .subscribe(new BaseObserver<String>(iTransferStandardBatchView) {
                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iTransferStandardBatchView.cleanData();
                        iTransferStandardBatchView.showMsg(R.string.MoveStockSuccess);
                    }

                });
    }

}
