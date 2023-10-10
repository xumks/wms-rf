package com.jdkukarf.presenter;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.entity.SaveMovementRequest;
import com.jdkukarf.model.entity.TransferDetailEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.view.ITransferStandardView;

import java.util.ArrayList;
import java.util.List;

public class TransferStandardPresenter extends BasePresenter {

    private ITransferStandardView iTransferStandardView;

    public TransferStandardPresenter(ITransferStandardView iTransferStandardView) {
        this.iTransferStandardView = iTransferStandardView;
    }

    /**
     *
     * @param locationCode
     * @param frmClick true 来自点击选择按钮
     */
    public void getProductList(String locationCode,boolean frmClick) {
        String skuCode = Utils.getProductCode(iTransferStandardView.getSkuName());
        String modelNo = Utils.getModelNo(iTransferStandardView.getSkuName());

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("skuCode", skuCode);
        jsonObject.put("modelNo", modelNo);
        jsonObject.put("locationCode", locationCode);
        jsonObject.put("traceId", "*");
        HttpRequest.postString(ApiServer.queryMovement, jsonObject)
                .subscribe(new BaseObserver<String>(iTransferStandardView) {
                    @Override
                    protected void onSucceesBaseBean(String body) {
                        List<TransferDetailEntity> productList = JSON.parseArray(
                                JSON.parseObject(body).getString("skuDetailResponse"), TransferDetailEntity.class);
                        if (productList.size() > 0) {
                            // 如果只有一个商品信息则直接选中
                            if (productList.size() == 1 && !frmClick) {
                                iTransferStandardView.fillData(productList.get(0));
                                return;
                            }
                            iTransferStandardView.goToSkuActivity(productList);
                        } else {
                            iTransferStandardView.showMsg(R.string.ProductQueryDataEmpty);
                        }
                    }
                });
    }

    public void saveMovement(TransferDetailEntity returnDetailEntity) {

        if(iTransferStandardView.getOwnerCode().isEmpty()){
            return ;
        }

        SaveMovementRequest saveMovementRequest = getSaveMovementRequest(returnDetailEntity);
        List<SaveMovementRequest> list = new ArrayList<>();
        list.add(saveMovementRequest);
        HttpRequest.postString(ApiServer.saveMovement, list)
                .subscribe(new BaseObserver<String>(iTransferStandardView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iTransferStandardView.cleanData();
                        iTransferStandardView.requestFocus();
                        iTransferStandardView.showMsg(R.string.MoveStockSuccess);
                    }

                });
    }

    public SaveMovementRequest getSaveMovementRequest(TransferDetailEntity entity) {
        SaveMovementRequest saveMovement = new SaveMovementRequest();
        saveMovement.setFmLoc(iTransferStandardView.getFmLoc());
        saveMovement.setOwnerCode(iTransferStandardView.getOwnerCode());
        saveMovement.setEbcuNameCn(iTransferStandardView.getEbcuNameCn());
        saveMovement.setSkuCode(entity.getSkuCode());
        saveMovement.setSkuName(iTransferStandardView.getSkuName());
        saveMovement.setLotNum(entity.getLotNum());
        saveMovement.setFmTraceId("*");
        saveMovement.setToQty(Double.parseDouble(iTransferStandardView.getToQtyUom()));
        saveMovement.setToQtyUom(Double.parseDouble(iTransferStandardView.getToQtyUom()));
        saveMovement.setToUom(entity.getPrintUom());
        saveMovement.setPackCode(entity.getPackCode());
        saveMovement.setMvWeight(entity.getWeight());
        saveMovement.setFmQty(entity.qty);
        saveMovement.setToTraceId("*");
        if (!iTransferStandardView.getToLoc().isEmpty()) {
            saveMovement.setToLoc(iTransferStandardView.getToLoc());
        }
        return saveMovement;
    }
}
