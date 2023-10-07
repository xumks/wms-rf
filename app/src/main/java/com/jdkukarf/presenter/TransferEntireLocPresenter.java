package com.jdkukarf.presenter;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.entity.SaveMovementRequest;
import com.jdkukarf.model.entity.TransferDetailEntity;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.view.ITransferEntireLocView;

import java.util.ArrayList;
import java.util.List;

public class TransferEntireLocPresenter extends BasePresenter {

    private ITransferEntireLocView iTransferEntireLocView;

    public TransferEntireLocPresenter(ITransferEntireLocView iTransferEntireLocView) {
        this.iTransferEntireLocView = iTransferEntireLocView;
    }

    public void queryMovement(final boolean isToDetail) {

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("locationCode", iTransferEntireLocView.getFmLoc());
        HttpRequest.postString(ApiServer.queryMovement, jsonObject)
                .subscribe(new BaseObserver<String>(iTransferEntireLocView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        List<TransferDetailEntity> detailEntityList = JSON.parseArray(
                                JSON.parseObject(body).getString("skuDetailResponse"), TransferDetailEntity.class);
                        iTransferEntireLocView.setDetailEntityList(detailEntityList);
                        if (isToDetail) {
                            iTransferEntireLocView.goToLocDetail(detailEntityList);
                        }
                    }

                });
    }

    public void saveMovement(List<TransferDetailEntity> detailEntityList) {
        List<SaveMovementRequest> saveMovementList = getSaveMovementRequest(detailEntityList);
        HttpRequest.postString(ApiServer.saveMovement, saveMovementList)
                .subscribe(new BaseObserver<String>(iTransferEntireLocView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iTransferEntireLocView.cleanData();
                        iTransferEntireLocView.showMsg(R.string.MoveStockSuccess);
                    }

                });
    }

    public List<SaveMovementRequest> getSaveMovementRequest(List<TransferDetailEntity> detailEntityList) {

        List<SaveMovementRequest> saveMovementList = new ArrayList<>();
        for (int i = 0; i < detailEntityList.size(); i++) {
            TransferDetailEntity entity = detailEntityList.get(i);

            SaveMovementRequest saveMovement = new SaveMovementRequest();
            saveMovement.setFmLoc(iTransferEntireLocView.getFmLoc());
            saveMovement.setOwnerCode(entity.getOwnerCode());
            saveMovement.setEbcuNameCn(entity.getOwnerName());
            saveMovement.setSkuCode(entity.getSkuCode());
            saveMovement.setSkuName(entity.getSkuName());
            saveMovement.setLotNum(entity.getLotNum());
            saveMovement.setFmTraceId(entity.getTraceId());
            saveMovement.setToQty(entity.getQtyAvailable());
            saveMovement.setToQtyUom(entity.getQtyUom());
            saveMovement.setToUom(entity.getPrintUom());
            saveMovement.setPackCode(entity.getPackCode());
            saveMovement.setMvWeight(entity.getWeight());
            saveMovement.setFmQty(entity.qty);

            if (!iTransferEntireLocView.getToLoc().isEmpty()) {
                saveMovement.setToLoc(iTransferEntireLocView.getToLoc());
            }
            saveMovement.setToTraceId("*");

            saveMovementList.add(saveMovement);
        }

        return saveMovementList;
    }

}
