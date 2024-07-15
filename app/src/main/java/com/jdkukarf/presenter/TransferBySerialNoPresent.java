package com.jdkukarf.presenter;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.entity.TransferProductEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.model.util.okgohttp.ResponseBaseBean;
import com.jdkukarf.view.ITransferBySerialNoView;

import java.util.List;

public class TransferBySerialNoPresent extends BasePresenter {

    private ITransferBySerialNoView iTransferBySerialNoView;

    public TransferBySerialNoPresent(ITransferBySerialNoView iTransferBySerialNoView) {
        this.iTransferBySerialNoView = iTransferBySerialNoView;
    }

    public void confirmMove() {

        List<TransferProductEntity> productList = iTransferBySerialNoView.getProductList();
        for (int i = 0; i < productList.size(); i++) {
            TransferProductEntity entity = productList.get(i);
            entity.setToLoc(iTransferBySerialNoView.getToLoc());
            entity.setToTraceId(iTransferBySerialNoView.getToTraceId().isEmpty() ? "*" : iTransferBySerialNoView.getToTraceId());
        }
        HttpRequest.postString(ApiServer.saveMovementSerial, productList)
                .subscribe(new BaseObserver<String>(iTransferBySerialNoView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iTransferBySerialNoView.cleanData();
                        iTransferBySerialNoView.showMsg(R.string.MoveStockSuccess);
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iTransferBySerialNoView.playErrorSoundPool();
                    }
                });
    }

    public void queryProductList() {
        if (Utils.getSerialNum(iTransferBySerialNoView.getSerialNo()).isEmpty()) {
            iTransferBySerialNoView.showMsg(R.string.ScannedSerialNumberError);
            iTransferBySerialNoView.playErrorSoundPool();
            return;
        }

        String serialNum = Utils.getSerialNum(iTransferBySerialNoView.getSerialNo());
        for (TransferProductEntity item : iTransferBySerialNoView.getProductList()) {
            if (serialNum.equals(item.getSerialNo())) {
                iTransferBySerialNoView.showMsg(R.string.SerialNumberExistsInList);
                iTransferBySerialNoView.cleanView();
                iTransferBySerialNoView.playErrorSoundPool();
                return;
            }
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("serialNo", Utils.getSerialNum(iTransferBySerialNoView.getSerialNo()));
        HttpRequest.postString(ApiServer.queryMovementSerial, jsonObject)
                .subscribe(new BaseObserver<String>(iTransferBySerialNoView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        List<TransferProductEntity> productList = JSON.parseArray(
                                JSON.parseObject(body).getString("skuInvSerialDetailResponse"), TransferProductEntity.class);
                        if (productList.size() > 0) {
                            iTransferBySerialNoView.addProduct(productList.get(0));
                        } else {
                            iTransferBySerialNoView.showMsg(R.string.SerialNumberDataEmpty);
                            iTransferBySerialNoView.playErrorSoundPool();
                        }
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iTransferBySerialNoView.playErrorSoundPool();
                    }
                });
    }

}
