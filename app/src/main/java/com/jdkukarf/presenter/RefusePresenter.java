package com.jdkukarf.presenter;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.entity.AdvAsndetailsEntity;
import com.jdkukarf.model.entity.ItemEntity;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.view.IRefuseView;

/**
 * Created by Jimmy on 2019/7/25.
 */

public class RefusePresenter extends BasePresenter {

    private IRefuseView iRefuseView;

    public RefusePresenter(IRefuseView iRefuseView) {
        this.iRefuseView = iRefuseView;
    }

    public void getWMSRF_RC_QuerySelectBox() {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("type", "SYS_WM_PRA_ASN_REMARK");

        HttpRequest.postString(ApiServer.WMSRF_RC_QuerySelectBox, jsonObject)
                .subscribe(new BaseObserver<String>(iRefuseView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iRefuseView.setItemData(JSON.parseArray(
                                JSON.parseObject(body).getString("rfSeleteDetail_Response"), ItemEntity.class));
                    }
                });
    }

    public void getRfRemovePreReceive() {

        if(iRefuseView.getMsg(R.string.PleaseSelectRejectionReason).equals(iRefuseView.getRemark())){
            iRefuseView.showMsg(R.string.PleaseSelectRejectionReason);
            return;
        }

        if (iRefuseView.getAdapterData().size() == 0) {
            iRefuseView.showMsg(R.string.PleaseScanOrEnterBoxNumber);
            return;
        }

        JSONArray advAsndetailsResponses = new JSONArray();
        JSONArray noExistAsnDatas = new JSONArray();
        for (Object item : iRefuseView.getAdapterData()) {
            if (item instanceof AdvAsndetailsEntity){
                if(((AdvAsndetailsEntity) item).isNew()){
                    noExistAsnDatas.add(item);
                }else {
                    advAsndetailsResponses.add(item);
                }
            }
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("asnNo", iRefuseView.getAsnNo());//入库单号
        jsonObject.put("remark", iRefuseView.getRemark());//拒收原因
        jsonObject.put("advAsndetailsResponses", advAsndetailsResponses);//商品明细
        jsonObject.put("noExistAsnDatas", noExistAsnDatas);//箱号不在里面的商品明细

        HttpRequest.postString(ApiServer.RfRemovePreReceive, jsonObject)
                .subscribe(new BaseObserver<String>(iRefuseView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iRefuseView.refuseSuccessfully();
                    }

                });

    }
}
