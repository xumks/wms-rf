package com.jdkukarf.presenter;

import android.text.TextUtils;
import android.view.View;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.global.Constants;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.entity.AsnHeardResponseEntity;
import com.jdkukarf.model.entity.GetQcQualityControlTreeParentIdEntity;
import com.jdkukarf.model.entity.LocCodeModelResponseEntity;
import com.jdkukarf.model.entity.OwnerDetailResponseEntity;
import com.jdkukarf.model.entity.RfAsnDetailEntity;
import com.jdkukarf.model.entity.RfCostCenterEntity;
import com.jdkukarf.model.entity.RfSeleteDetailEntity;
import com.jdkukarf.model.entity.RfU9IdEntity;
import com.jdkukarf.model.entity.RfU9WhCodeEntity;
import com.jdkukarf.model.entity.SkuInfoEntity;
import com.jdkukarf.model.entity.SkuResponseEntity;
import com.jdkukarf.model.entity.TraceIdsEntity;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.model.util.okgohttp.NormalObserver;
import com.jdkukarf.model.util.okgohttp.ResponseBaseBean;
import com.jdkukarf.view.INoSingleBlindSelectView;

import java.util.List;

/**
 * Created by Jimmy on 2019/1/10.
 */

public class NoSingleBlindSelectPresenter extends BasePresenter {

    private INoSingleBlindSelectView iNoSingleBlindSelectView;

    public NoSingleBlindSelectPresenter(INoSingleBlindSelectView iNoSingleBlindSelectView) {
        this.iNoSingleBlindSelectView = iNoSingleBlindSelectView;
    }

    @Override
    public void loadData() {
        super.loadData();
        iNoSingleBlindSelectView.initAndClick(null);
    }

    public void getWMSRF_QueryAsnHeader() {

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("asnNo", iNoSingleBlindSelectView.getReceiptNo());
        jsonObject.put("topNum", iNoSingleBlindSelectView.getPageindex());
        jsonObject.put("endNum", Constants.PAGE_SIZE);

        HttpRequest.postString(ApiServer.WMSRF_QueryAsnHeader, jsonObject)
                .subscribe(new BaseObserver<String>(iNoSingleBlindSelectView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        List<AsnHeardResponseEntity> asnHeardResponse = JSON.parseArray(
                                JSON.parseObject(body).getString("asnHeardResponse"), AsnHeardResponseEntity.class);
                        if (asnHeardResponse.size() == 0 && iNoSingleBlindSelectView.getPageindex() == 1) {
                            iNoSingleBlindSelectView.setSRLVisibility(View.GONE);
                            iNoSingleBlindSelectView.setHintVisibility(View.VISIBLE);
                            return;
                        } else if (asnHeardResponse.size() == 0) {
                            iNoSingleBlindSelectView.setAdapterEnableLoadMore(false);
                            iNoSingleBlindSelectView.setSRLEnabled(true);
                            iNoSingleBlindSelectView.showMsg(R.string.DataNotFound);
                            return;
                        } else {
                            iNoSingleBlindSelectView.setSRLVisibility(View.VISIBLE);
                            iNoSingleBlindSelectView.setHintVisibility(View.GONE);
                        }

                        if (iNoSingleBlindSelectView.getPageindex() == 1) {
                            iNoSingleBlindSelectView.addAllAsnHeard(asnHeardResponse);
                            iNoSingleBlindSelectView.setSRLRefreshing(false);
                            iNoSingleBlindSelectView.setAdapterEnableLoadMore(true);
                            iNoSingleBlindSelectView.moveToPosition(0);
                        } else {
                            iNoSingleBlindSelectView.addDataAsnHeard(asnHeardResponse);
                            iNoSingleBlindSelectView.setSRLEnabled(true);
                        }
                        if (asnHeardResponse.size() < Constants.PAGE_SIZE) {
                            iNoSingleBlindSelectView.setOnLoadMoreListener(false);
                        } else {
                            iNoSingleBlindSelectView.setOnLoadMoreListener(true);
                        }
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iNoSingleBlindSelectView.setHintVisibility(View.VISIBLE);
                        iNoSingleBlindSelectView.setSRLVisibility(View.GONE);
                    }
                });

    }

    public void getWMSRF_RC_QuerySupplier() {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("ownerCode", iNoSingleBlindSelectView.getReceiptNo());

        if (iNoSingleBlindSelectView.getMsg(R.string.SelectShipper).equals(iNoSingleBlindSelectView.getActivityTitle())) {
            jsonObject.put("role", "OWNER");
            jsonObject.put("isSubsupplier", "N");
        }

        if (iNoSingleBlindSelectView.getMsg(R.string.SelectSupplier).equals(iNoSingleBlindSelectView.getActivityTitle())) {
            jsonObject.put("isSubsupplier", "Y");
        }
        if (iNoSingleBlindSelectView.getMsg(R.string.SelectCarrier).equals(iNoSingleBlindSelectView.getActivityTitle())) {
            jsonObject.put("role", "CARRIER");
            jsonObject.put("isSubsupplier", "N");
        }




        HttpRequest.postString(ApiServer.WMSRF_RC_QuerySupplier, jsonObject)
                .subscribe(new BaseObserver<String>(iNoSingleBlindSelectView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        List<OwnerDetailResponseEntity> ownerDetailResponse = JSON.parseArray(
                                JSON.parseObject(body).getString("ownerDetailResponse"), OwnerDetailResponseEntity.class);
                        if (ownerDetailResponse.size() == 0 && iNoSingleBlindSelectView.getPageindex() == 1) {
                            iNoSingleBlindSelectView.setSRLVisibility(View.GONE);
                            iNoSingleBlindSelectView.setHintVisibility(View.VISIBLE);
                            return;
                        } else if (ownerDetailResponse.size() == 0) {
                            iNoSingleBlindSelectView.setAdapterEnableLoadMore(false);
                            iNoSingleBlindSelectView.setSRLEnabled(true);
                            iNoSingleBlindSelectView.showMsg(R.string.DataNotFound);
                            return;
                        } else {
                            iNoSingleBlindSelectView.setSRLVisibility(View.VISIBLE);
                            iNoSingleBlindSelectView.setHintVisibility(View.GONE);
                        }

                        if (iNoSingleBlindSelectView.getPageindex() == 1) {
                            iNoSingleBlindSelectView.setOnLoadMoreListener(false);
                            iNoSingleBlindSelectView.addAllOwnerDetail(ownerDetailResponse);
                            iNoSingleBlindSelectView.setSRLRefreshing(false);
                            iNoSingleBlindSelectView.setAdapterEnableLoadMore(true);
                            iNoSingleBlindSelectView.moveToPosition(0);
                        }
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iNoSingleBlindSelectView.setHintVisibility(View.VISIBLE);
                        iNoSingleBlindSelectView.setSRLVisibility(View.GONE);
                    }
                });
    }

    public void getRfGetSkuDetail() {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("ownerCode", iNoSingleBlindSelectView.getOwnerCode());// 货主编码
        jsonObject.put("skuCode", iNoSingleBlindSelectView.getReceiptNo());//商品编码
        jsonObject.put("workNo", iNoSingleBlindSelectView.getWorkNo());//工单号
        jsonObject.put("pageindex", iNoSingleBlindSelectView.getPageindex());// 页数，从1开始
        jsonObject.put("pageSize", Constants.PAGE_SIZE);

        HttpRequest.postString(ApiServer.RfGetSkuDetail, jsonObject)
                .subscribe(new BaseObserver<String>(iNoSingleBlindSelectView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        List<SkuInfoEntity> skuInfo = JSON.parseArray(
                                JSON.parseObject(body).getString("skuInfo"), SkuInfoEntity.class);
                        if (skuInfo.size() == 0 && iNoSingleBlindSelectView.getPageindex() == 1) {
                            iNoSingleBlindSelectView.setSRLVisibility(View.GONE);
                            iNoSingleBlindSelectView.setHintVisibility(View.VISIBLE);
                            return;
                        } else if (skuInfo.size() == 0) {
                            iNoSingleBlindSelectView.setAdapterEnableLoadMore(false);
                            iNoSingleBlindSelectView.setSRLEnabled(true);
                            iNoSingleBlindSelectView.showMsg(R.string.DataNotFound);
                            return;
                        } else {
                            iNoSingleBlindSelectView.setSRLVisibility(View.VISIBLE);
                            iNoSingleBlindSelectView.setHintVisibility(View.GONE);
                        }

                        if (iNoSingleBlindSelectView.getPageindex() == 1) {
                            iNoSingleBlindSelectView.addAllSkuInfo(skuInfo);
                            iNoSingleBlindSelectView.setSRLRefreshing(false);
                            iNoSingleBlindSelectView.setAdapterEnableLoadMore(true);
                            iNoSingleBlindSelectView.moveToPosition(0);
                        } else {
                            iNoSingleBlindSelectView.addDataSkuInfo(skuInfo);
                            iNoSingleBlindSelectView.setSRLEnabled(true);
                        }
                        if (skuInfo.size() < Constants.PAGE_SIZE) {
                            iNoSingleBlindSelectView.setOnLoadMoreListener(false);
                        } else {
                            iNoSingleBlindSelectView.setOnLoadMoreListener(true);
                        }
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iNoSingleBlindSelectView.setHintVisibility(View.VISIBLE);
                        iNoSingleBlindSelectView.setSRLVisibility(View.GONE);
                    }
                });

    }

    public void getWMSRF_RC_QuerySkuByOwner() {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("ownerCode", iNoSingleBlindSelectView.getOwnerCode());// 货主编码
        jsonObject.put("skuCode", iNoSingleBlindSelectView.getReceiptNo());//商品编码
        jsonObject.put("workNo", iNoSingleBlindSelectView.getWorkNo());//工单号
        jsonObject.put("pageindex", iNoSingleBlindSelectView.getPageindex());// 页数，从1开始
        jsonObject.put("pageSize", Constants.PAGE_SIZE);

        HttpRequest.postString(ApiServer.WMSRF_RC_QuerySkuByOwner, jsonObject)
                .subscribe(new BaseObserver<String>(iNoSingleBlindSelectView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        List<SkuResponseEntity> skuResponse = JSON.parseArray(
                                JSON.parseObject(body).getString("skuResponse"), SkuResponseEntity.class);
                        int totalPages = JSON.parseObject(body).getIntValue("totalPages");
                        if (skuResponse.size() == 0 && iNoSingleBlindSelectView.getPageindex() == 1) {
                            iNoSingleBlindSelectView.setSRLVisibility(View.GONE);
                            iNoSingleBlindSelectView.setHintVisibility(View.VISIBLE);
                            return;
                        } else if (iNoSingleBlindSelectView.getPageindex() - 1 == totalPages) {
                            iNoSingleBlindSelectView.setAdapterEnableLoadMore(false);
                            iNoSingleBlindSelectView.setSRLEnabled(true);
                            iNoSingleBlindSelectView.showMsg(R.string.DataNotFound);
                            return;
                        } else {
                            iNoSingleBlindSelectView.setSRLVisibility(View.VISIBLE);
                            iNoSingleBlindSelectView.setHintVisibility(View.GONE);
                        }

                        if (iNoSingleBlindSelectView.getPageindex() == 1) {
                            iNoSingleBlindSelectView.addAllSku(skuResponse);
                            iNoSingleBlindSelectView.setSRLRefreshing(false);
                            iNoSingleBlindSelectView.setAdapterEnableLoadMore(true);
                            iNoSingleBlindSelectView.moveToPosition(0);
                        } else {
                            iNoSingleBlindSelectView.addDataSku(skuResponse);
                            iNoSingleBlindSelectView.setSRLEnabled(true);
                        }
                        if (skuResponse.size() < Constants.PAGE_SIZE) {
                            iNoSingleBlindSelectView.setOnLoadMoreListener(false);
                        } else {
                            iNoSingleBlindSelectView.setOnLoadMoreListener(true);
                        }
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iNoSingleBlindSelectView.setHintVisibility(View.VISIBLE);
                        iNoSingleBlindSelectView.setSRLVisibility(View.GONE);
                    }
                });

    }

    public void getWMSRF_RC_QueryLoc() {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("locCode", iNoSingleBlindSelectView.getReceiptNo());// 库位
        jsonObject.put("locType", iNoSingleBlindSelectView.getLocType());// 库位类型（用于调拨收货的库位选择）

        HttpRequest.postString(ApiServer.WMSRF_RC_QueryLoc, jsonObject)
                .subscribe(new BaseObserver<String>(iNoSingleBlindSelectView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        List<LocCodeModelResponseEntity> locCodeModelResponse = JSON.parseArray(
                                JSON.parseObject(body).getString("locCodeModelResponse"), LocCodeModelResponseEntity.class);
                        if (locCodeModelResponse.size() == 0 && iNoSingleBlindSelectView.getPageindex() == 1) {
                            iNoSingleBlindSelectView.setSRLVisibility(View.GONE);
                            iNoSingleBlindSelectView.setHintVisibility(View.VISIBLE);
                            return;
                        } else if (locCodeModelResponse.size() == 0) {
                            iNoSingleBlindSelectView.setAdapterEnableLoadMore(false);
                            iNoSingleBlindSelectView.setSRLEnabled(true);
                            iNoSingleBlindSelectView.showMsg(R.string.DataNotFound);
                            return;
                        } else {
                            iNoSingleBlindSelectView.setSRLVisibility(View.VISIBLE);
                            iNoSingleBlindSelectView.setHintVisibility(View.GONE);
                        }

                        if (iNoSingleBlindSelectView.getPageindex() == 1) {
                            iNoSingleBlindSelectView.setOnLoadMoreListener(false);
                            iNoSingleBlindSelectView.addAllLocCodeModel(locCodeModelResponse);
                            iNoSingleBlindSelectView.setSRLRefreshing(false);
                            iNoSingleBlindSelectView.setAdapterEnableLoadMore(true);
                            iNoSingleBlindSelectView.moveToPosition(0);
                        }
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iNoSingleBlindSelectView.setHintVisibility(View.VISIBLE);
                        iNoSingleBlindSelectView.setSRLVisibility(View.GONE);
                    }
                });

    }

    public void getWMSRF_RC_QuerySelectBox() {

        JSONObject jsonObject = new JSONObject();
            if(iNoSingleBlindSelectView.getMsg(R.string.SelectDepartment).equals(iNoSingleBlindSelectView.getActivityTitle())){
                jsonObject.put("type", "SYS_WM_ASNDEPARTMENT");
                if (!TextUtils.isEmpty(iNoSingleBlindSelectView.getAsnType())) {
                    jsonObject.put("orderType", iNoSingleBlindSelectView.getAsnType());
                }
                if (!TextUtils.isEmpty(iNoSingleBlindSelectView.getOrderType())) {
                    jsonObject.put("orderType", iNoSingleBlindSelectView.getOrderType());
                }
            }

            if (iNoSingleBlindSelectView.getMsg(R.string.SelectDocumentType).equals(iNoSingleBlindSelectView.getActivityTitle())){
                jsonObject.put("type", "SYS_WM_ASNDEF8");
                if ("AI".equals(iNoSingleBlindSelectView.getAsnType())) {
                    jsonObject.put("asnType", "DR");
                    jsonObject.put("orderType", iNoSingleBlindSelectView.getAsnType());
                } else if ("OI".equals(iNoSingleBlindSelectView.getAsnType())) {
                    jsonObject.put("asnType", "ZS");
                    jsonObject.put("orderType", iNoSingleBlindSelectView.getAsnType());
                } else if ("AO".equals(iNoSingleBlindSelectView.getOrderType())) {
                    jsonObject.put("asnType", "DC");
                    jsonObject.put("orderType", iNoSingleBlindSelectView.getOrderType());
                } else if ("OO".equals(iNoSingleBlindSelectView.getOrderType())){
                    jsonObject.put("asnType", "ZF");
                    jsonObject.put("orderType", iNoSingleBlindSelectView.getOrderType());
                }
            }

            if (iNoSingleBlindSelectView.getMsg(R.string.SelectProject).equals(iNoSingleBlindSelectView.getActivityTitle())){
                jsonObject.put("type", "SYS_WM_ASNDEF7");
            }




        HttpRequest.postString(ApiServer.WMSRF_RC_QuerySelectBox, jsonObject)
                .subscribe(new BaseObserver<String>(iNoSingleBlindSelectView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        List<RfSeleteDetailEntity> rfSeleteDetail = JSON.parseArray(
                                JSON.parseObject(body).getString("rfSeleteDetail_Response"), RfSeleteDetailEntity.class);
                        if (rfSeleteDetail.size() == 0 && iNoSingleBlindSelectView.getPageindex() == 1) {
                            iNoSingleBlindSelectView.setSRLVisibility(View.GONE);
                            iNoSingleBlindSelectView.setHintVisibility(View.VISIBLE);
                            return;
                        } else if (rfSeleteDetail.size() == 0) {
                            iNoSingleBlindSelectView.setAdapterEnableLoadMore(false);
                            iNoSingleBlindSelectView.setSRLEnabled(true);
                            iNoSingleBlindSelectView.showMsg(R.string.DataNotFound);
                            return;
                        } else {
                            iNoSingleBlindSelectView.setSRLVisibility(View.VISIBLE);
                            iNoSingleBlindSelectView.setHintVisibility(View.GONE);
                        }

                        if (iNoSingleBlindSelectView.getPageindex() == 1) {
                            iNoSingleBlindSelectView.setOnLoadMoreListener(false);
                            iNoSingleBlindSelectView.addAllRfSeleteDetail(rfSeleteDetail);
                            iNoSingleBlindSelectView.setSRLRefreshing(false);
                            iNoSingleBlindSelectView.setAdapterEnableLoadMore(true);
                            iNoSingleBlindSelectView.moveToPosition(0);
                        }
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iNoSingleBlindSelectView.setHintVisibility(View.VISIBLE);
                        iNoSingleBlindSelectView.setSRLVisibility(View.GONE);
                    }
                });

    }

    public void getRfSeeDetail() {

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("asnNo", iNoSingleBlindSelectView.getAsnNo());

        HttpRequest.postString(ApiServer.rfSeeDetail, jsonObject)
                .subscribe(new BaseObserver<String>(iNoSingleBlindSelectView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        List<RfAsnDetailEntity> rfAsnDetail = JSON.parseArray(
                                JSON.parseObject(body).getString("rfAsnDetail"), RfAsnDetailEntity.class);
                        if (rfAsnDetail.size() == 0 && iNoSingleBlindSelectView.getPageindex() == 1) {
                            iNoSingleBlindSelectView.setSRLVisibility(View.GONE);
                            iNoSingleBlindSelectView.setHintVisibility(View.VISIBLE);
                            return;
                        } else if (rfAsnDetail.size() == 0) {
                            iNoSingleBlindSelectView.setAdapterEnableLoadMore(false);
                            iNoSingleBlindSelectView.setSRLEnabled(true);
                            iNoSingleBlindSelectView.showMsg(R.string.DataNotFound);
                            return;
                        } else {
                            iNoSingleBlindSelectView.setSRLVisibility(View.VISIBLE);
                            iNoSingleBlindSelectView.setHintVisibility(View.GONE);
                        }

                        if (iNoSingleBlindSelectView.getPageindex() == 1) {
                            iNoSingleBlindSelectView.setOnLoadMoreListener(false);
                            iNoSingleBlindSelectView.addAllRfAsnDetail(rfAsnDetail);
                            iNoSingleBlindSelectView.setSRLRefreshing(false);
                            iNoSingleBlindSelectView.setAdapterEnableLoadMore(true);
                            iNoSingleBlindSelectView.moveToPosition(0);
                        }
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iNoSingleBlindSelectView.setHintVisibility(View.VISIBLE);
                        iNoSingleBlindSelectView.setSRLVisibility(View.GONE);
                    }
                });

    }

    public void getGetTraceIdByAsnNo() {

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("asnNo", iNoSingleBlindSelectView.getAsnNo());//单号
        jsonObject.put("traceId", iNoSingleBlindSelectView.getReceiptNo());// 跟踪号

        HttpRequest.postString(ApiServer.GetTraceIdByAsnNo, jsonObject)
                .subscribe(new BaseObserver<String>(iNoSingleBlindSelectView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        List<TraceIdsEntity> traceIds = JSON.parseArray(
                                JSON.parseObject(body).getString("traceIds"), TraceIdsEntity.class);
                        if (traceIds.size() == 0 && iNoSingleBlindSelectView.getPageindex() == 1) {
                            iNoSingleBlindSelectView.setSRLVisibility(View.GONE);
                            iNoSingleBlindSelectView.setHintVisibility(View.VISIBLE);
                            return;
                        } else if (traceIds.size() == 0) {
                            iNoSingleBlindSelectView.setAdapterEnableLoadMore(false);
                            iNoSingleBlindSelectView.setSRLEnabled(true);
                            iNoSingleBlindSelectView.showMsg(R.string.DataNotFound);
                            return;
                        } else {
                            iNoSingleBlindSelectView.setSRLVisibility(View.VISIBLE);
                            iNoSingleBlindSelectView.setHintVisibility(View.GONE);
                        }

                        if (iNoSingleBlindSelectView.getPageindex() == 1) {
                            iNoSingleBlindSelectView.setOnLoadMoreListener(false);
                            iNoSingleBlindSelectView.addAllTraceIds(traceIds);
                            iNoSingleBlindSelectView.setSRLRefreshing(false);
                            iNoSingleBlindSelectView.setAdapterEnableLoadMore(true);
                            iNoSingleBlindSelectView.moveToPosition(0);
                        }
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iNoSingleBlindSelectView.setHintVisibility(View.VISIBLE);
                        iNoSingleBlindSelectView.setSRLVisibility(View.GONE);
                    }

                });
    }

    public void getRfGetU9Id() {

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("name", iNoSingleBlindSelectView.getReceiptNo());//调入货主名称

        HttpRequest.postString(ApiServer.RfGetU9Id, jsonObject)
                .subscribe(new BaseObserver<String>(iNoSingleBlindSelectView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        List<RfU9IdEntity> rfU9Id = JSON.parseArray(
                                JSON.parseObject(body).getString("entitys"), RfU9IdEntity.class);
                        if (rfU9Id.size() == 0 && iNoSingleBlindSelectView.getPageindex() == 1) {
                            iNoSingleBlindSelectView.setSRLVisibility(View.GONE);
                            iNoSingleBlindSelectView.setHintVisibility(View.VISIBLE);
                            return;
                        } else if (rfU9Id.size() == 0) {
                            iNoSingleBlindSelectView.setAdapterEnableLoadMore(false);
                            iNoSingleBlindSelectView.setSRLEnabled(true);
                            iNoSingleBlindSelectView.showMsg(R.string.DataNotFound);
                            return;
                        } else {
                            iNoSingleBlindSelectView.setSRLVisibility(View.VISIBLE);
                            iNoSingleBlindSelectView.setHintVisibility(View.GONE);
                        }

                        if (iNoSingleBlindSelectView.getPageindex() == 1) {
                            iNoSingleBlindSelectView.setOnLoadMoreListener(false);
                            iNoSingleBlindSelectView.addAllRfU9Id(rfU9Id);
                            iNoSingleBlindSelectView.setSRLRefreshing(false);
                            iNoSingleBlindSelectView.setAdapterEnableLoadMore(true);
                            iNoSingleBlindSelectView.moveToPosition(0);
                        }
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iNoSingleBlindSelectView.setHintVisibility(View.VISIBLE);
                        iNoSingleBlindSelectView.setSRLVisibility(View.GONE);
                    }
                });
    }



    public void getRfGetU9WhCode() {

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("u9WhCode", iNoSingleBlindSelectView.getReceiptNo());//调入仓库

        HttpRequest.postString(ApiServer.RfGetU9WhCode, jsonObject)
                .subscribe(new BaseObserver<String>(iNoSingleBlindSelectView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        List<RfU9WhCodeEntity> rfU9WhCode = JSON.parseArray(
                                JSON.parseObject(body).getString("entitys"), RfU9WhCodeEntity.class);
                        if (rfU9WhCode.size() == 0 && iNoSingleBlindSelectView.getPageindex() == 1) {
                            iNoSingleBlindSelectView.setSRLVisibility(View.GONE);
                            iNoSingleBlindSelectView.setHintVisibility(View.VISIBLE);
                            return;
                        } else if (rfU9WhCode.size() == 0) {
                            iNoSingleBlindSelectView.setAdapterEnableLoadMore(false);
                            iNoSingleBlindSelectView.setSRLEnabled(true);
                            iNoSingleBlindSelectView.showMsg(R.string.DataNotFound);
                            return;
                        } else {
                            iNoSingleBlindSelectView.setSRLVisibility(View.VISIBLE);
                            iNoSingleBlindSelectView.setHintVisibility(View.GONE);
                        }

                        if (iNoSingleBlindSelectView.getPageindex() == 1) {
                            iNoSingleBlindSelectView.setOnLoadMoreListener(false);
                            iNoSingleBlindSelectView.addAllRfU9WhCode(rfU9WhCode);
                            iNoSingleBlindSelectView.setSRLRefreshing(false);
                            iNoSingleBlindSelectView.setAdapterEnableLoadMore(true);
                            iNoSingleBlindSelectView.moveToPosition(0);
                        }
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iNoSingleBlindSelectView.setHintVisibility(View.VISIBLE);
                        iNoSingleBlindSelectView.setSRLVisibility(View.GONE);
                    }
                });
    }

    public void getRfCostCenterData() {

//        JSONObject jsonObject = new JSONObject();
//        jsonObject.put("u9WhCode", iNoSingleBlindSelectView.getReceiptNo());//调入仓库

        HttpRequest.postString(ApiServer.RF_COST_CENTER_CODE)
                .subscribe(new NormalObserver<String>(iNoSingleBlindSelectView) {

                    @Override
                    protected void onSuccees(String body) {
                        List<RfCostCenterEntity> rfCostCenterEntitys = JSON.parseArray(body, RfCostCenterEntity.class);

                        if (rfCostCenterEntitys.size() == 0 && iNoSingleBlindSelectView.getPageindex() == 1) {
                            iNoSingleBlindSelectView.setSRLVisibility(View.GONE);
                            iNoSingleBlindSelectView.setHintVisibility(View.VISIBLE);
                            return;
                        } else if (rfCostCenterEntitys.size() == 0) {
                            iNoSingleBlindSelectView.setAdapterEnableLoadMore(false);
                            iNoSingleBlindSelectView.setSRLEnabled(true);
                            iNoSingleBlindSelectView.showMsg(R.string.DataNotFound);
                            return;
                        } else {
                            iNoSingleBlindSelectView.setSRLVisibility(View.VISIBLE);
                            iNoSingleBlindSelectView.setHintVisibility(View.GONE);
                        }

                        if (iNoSingleBlindSelectView.getPageindex() == 1) {
                            iNoSingleBlindSelectView.setOnLoadMoreListener(false);
                            iNoSingleBlindSelectView.addAllRfCostCenterEntity(rfCostCenterEntitys);
                            iNoSingleBlindSelectView.setSRLRefreshing(false);
                            iNoSingleBlindSelectView.setAdapterEnableLoadMore(true);
                            iNoSingleBlindSelectView.moveToPosition(0);
                        }
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iNoSingleBlindSelectView.setHintVisibility(View.VISIBLE);
                        iNoSingleBlindSelectView.setSRLVisibility(View.GONE);
                    }
                });

    }

    public void getQcQualityControlTreeParentId() {

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("qualityControlTreeId", iNoSingleBlindSelectView.getReceiptNo());//缺陷编码
        jsonObject.put("qualityControlTreeParentId", iNoSingleBlindSelectView.getQualityControlTreeParentId());//质检类型

        HttpRequest.postString(ApiServer.getQcQualityControlTreeParentId,jsonObject)
                .subscribe(new NormalObserver<String>(iNoSingleBlindSelectView) {

                    @Override
                    protected void onSuccees(String body) {
                        List<GetQcQualityControlTreeParentIdEntity> getQcQualityControlTreeParentIdEntitys = JSON.parseArray(body, GetQcQualityControlTreeParentIdEntity.class);

                        if (getQcQualityControlTreeParentIdEntitys.size() == 0 && iNoSingleBlindSelectView.getPageindex() == 1) {
                            iNoSingleBlindSelectView.setSRLVisibility(View.GONE);
                            iNoSingleBlindSelectView.setHintVisibility(View.VISIBLE);
                            return;
                        } else if (getQcQualityControlTreeParentIdEntitys.size() == 0) {
                            iNoSingleBlindSelectView.setAdapterEnableLoadMore(false);
                            iNoSingleBlindSelectView.setSRLEnabled(true);
                            iNoSingleBlindSelectView.showMsg(R.string.DataNotFound);
                            return;
                        } else {
                            iNoSingleBlindSelectView.setSRLVisibility(View.VISIBLE);
                            iNoSingleBlindSelectView.setHintVisibility(View.GONE);
                        }

                        if (iNoSingleBlindSelectView.getPageindex() == 1) {
                            iNoSingleBlindSelectView.setOnLoadMoreListener(false);
                            iNoSingleBlindSelectView.addAllGetQcQualityControlTreeParentIdEntity(getQcQualityControlTreeParentIdEntitys);
                            iNoSingleBlindSelectView.setSRLRefreshing(false);
                            iNoSingleBlindSelectView.setAdapterEnableLoadMore(true);
                            iNoSingleBlindSelectView.moveToPosition(0);
                        }
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iNoSingleBlindSelectView.setHintVisibility(View.VISIBLE);
                        iNoSingleBlindSelectView.setSRLVisibility(View.GONE);
                    }
                });

    }
}
