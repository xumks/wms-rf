package com.jdkukarf.presenter;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.entity.SerialDetailEntity;
import com.jdkukarf.model.entity.SerialDetailNewEntity;
import com.jdkukarf.model.util.ResultUtils;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.model.util.okgohttp.ResponseBaseBean;
import com.jdkukarf.view.ICompleteMoveView;

/**
 * 装车完工
 */
public class CompleteMovePresenter extends BasePresenter {

    private ICompleteMoveView iCompleteMoveView;

    public CompleteMovePresenter(ICompleteMoveView iCompleteMoveView) {
        this.iCompleteMoveView = iCompleteMoveView;
    }

    // 调入仓库 下拉框
    public void getSelectBox() {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("type", "SYS_WM_LOAD_PORT");

        HttpRequest.postString(ApiServer.WMSRF_RC_QuerySelectBox, jsonObject)
                .subscribe(new BaseObserver<String>(iCompleteMoveView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {

                    }
                });
    }

    // 点击下一步方法
    public void getWMSRF_PK_GetPick() {

    }

    // 检查序列号,扫描数量不能超过序列号档案的完工数
    public void checkSerialNo() {
        JSONObject jsonObject = new JSONObject();
        String serialNumber = iCompleteMoveView.getSerialNumber();
        String moveNo = iCompleteMoveView.getMoveNo();
        jsonObject.put("qrCode", serialNumber);
        jsonObject.put("moveNo", moveNo);

        HttpRequest.postString(ApiServer.ciMoveCheckSerial, jsonObject)
                .subscribe(new BaseObserver<String>(iCompleteMoveView) {
                    @Override
                    protected void onSucceesBaseBean(String body) {
                        String resultData = ResultUtils.getResultData(body);
                        SerialDetailNewEntity serialDetailEntity = JSON.parseObject(resultData, SerialDetailNewEntity.class);
                        iCompleteMoveView.addAdapterData(serialDetailEntity);
                        iCompleteMoveView.setMoveNo(serialDetailEntity.getMoveNo());
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iCompleteMoveView.playErrorSoundPool();
                    }

                    @Override
                    public void onError(Throwable e) {
                        super.onError(e);
                        iCompleteMoveView.playErrorSoundPool();
                    }
                });
    }

    // 通过主键删除移动序列号表数据
    public void removeMoveSerialByPk(Long jobId,int position) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("jobId",jobId);

        HttpRequest.postString(ApiServer.removeMoveSerialByPk, jsonObject)
                .subscribe(new BaseObserver<String>(iCompleteMoveView) {
                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iCompleteMoveView.showMsg("序列号移除成功");
                        iCompleteMoveView.removeAdaptData(position);
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iCompleteMoveView.playErrorSoundPool();
                    }

                    @Override
                    public void onError(Throwable e) {
                        super.onError(e);
                        iCompleteMoveView.playErrorSoundPool();
                    }
                });
    }
}
