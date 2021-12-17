package com.jdkukarf.presenter;

import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.view.IBoxLabelPrintView;

/**
 * <pre>
 *     author : jesse
 *     e-mail :
 *     time   : 2019/10/09
 *     desc   :
 *     version: 1.0
 * </pre>
 */
public class BoxLabelPrintPresenter extends BasePresenter {
    private IBoxLabelPrintView iBoxLabelPrintView;

    public BoxLabelPrintPresenter(IBoxLabelPrintView iBoxLabelPrintView) {
        this.iBoxLabelPrintView = iBoxLabelPrintView;
    }

    public void requestCartonNO() {
        String qcCode = iBoxLabelPrintView.getSerialNum();
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("qcCode", qcCode);//商品二维码
        HttpRequest.postString(ApiServer.RfGetPrintInfoByCode, jsonObject)
                .subscribe(new BaseObserver<String>(iBoxLabelPrintView) {
                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iBoxLabelPrintView.setData(body);
                    }
                });

    }
}
