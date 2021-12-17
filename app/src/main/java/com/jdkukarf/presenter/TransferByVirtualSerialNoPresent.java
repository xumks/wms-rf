package com.jdkukarf.presenter;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.entity.TransferProductEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.model.util.okgohttp.ResponseBaseBean;
import com.jdkukarf.view.ITransferByVirtualSerialNoView;

import java.util.List;

public class TransferByVirtualSerialNoPresent extends BasePresenter {

    private ITransferByVirtualSerialNoView iTransferByVirtualSerialNoView;


    public TransferByVirtualSerialNoPresent(ITransferByVirtualSerialNoView iTransferByVirtualSerialNoView) {
        this.iTransferByVirtualSerialNoView = iTransferByVirtualSerialNoView;
    }

    public void getRfSaveMovementSerialByVt() {
        HttpRequest.postString(ApiServer.RfSaveMovementSerialByVt, iTransferByVirtualSerialNoView.getProductList())
                .subscribe(new BaseObserver<String>(iTransferByVirtualSerialNoView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iTransferByVirtualSerialNoView.cleanData();
                        iTransferByVirtualSerialNoView.showMsg("移库成功！");
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iTransferByVirtualSerialNoView.playErrorSoundPool();
                    }
                });
    }

    public void getRfQueryMovementSerialByVt() {
        if (Utils.getSerialNum(iTransferByVirtualSerialNoView.getSerialNo()).isEmpty()) {
            iTransferByVirtualSerialNoView.showMsg("您扫描的序列号有误！");
            iTransferByVirtualSerialNoView.playErrorSoundPool();
            return;
        }

        String serialNum = Utils.getSerialNum(iTransferByVirtualSerialNoView.getSerialNo());
        for (TransferProductEntity item : iTransferByVirtualSerialNoView.getProductList()) {
            if (serialNum.equals(item.getSerialNo())) {
                iTransferByVirtualSerialNoView.showMsg("该序列号已存在列表！");
                iTransferByVirtualSerialNoView.cleanView();
                iTransferByVirtualSerialNoView.playErrorSoundPool();
                return;
            }
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("serialNo", Utils.getSerialNum(iTransferByVirtualSerialNoView.getSerialNo()));
        jsonObject.put("skuCode", Utils.getProductCode(iTransferByVirtualSerialNoView.getSerialNo()));
        jsonObject.put("lotAtt05", Utils.getModelNo(iTransferByVirtualSerialNoView.getSerialNo()));
        HttpRequest.postString(ApiServer.RfQueryMovementSerialByVt, jsonObject)
                .subscribe(new BaseObserver<String>(iTransferByVirtualSerialNoView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        List<TransferProductEntity> productList = JSON.parseArray(
                                JSON.parseObject(body).getString("skuInvSerialDetailResponse"), TransferProductEntity.class);
                        if (productList.size() > 0) {
                            iTransferByVirtualSerialNoView.addProduct(productList.get(0));
                        } else {
                            iTransferByVirtualSerialNoView.showMsg("序列号相关数据为空");
                            iTransferByVirtualSerialNoView.playErrorSoundPool();
                        }
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iTransferByVirtualSerialNoView.playErrorSoundPool();
                    }
                });
    }

}
