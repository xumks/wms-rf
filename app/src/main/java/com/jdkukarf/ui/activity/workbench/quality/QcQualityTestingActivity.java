package com.jdkukarf.ui.activity.workbench.quality;

import androidx.annotation.Nullable;
import butterknife.BindView;
import io.reactivex.functions.Consumer;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.TextView;

import com.alibaba.fastjson.JSONObject;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.jakewharton.rxbinding2.view.RxView;
import com.jdkukarf.R;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.GetQcQualityControlTreeParentIdEntity;
import com.jdkukarf.model.entity.ItemEntity;
import com.jdkukarf.model.entity.QcScanSerialNumberEntity;
import com.jdkukarf.model.entity.RfQcInspectionConfirmRequestEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.QcQualityTestingPresenter;
import com.jdkukarf.ui.activity.workbench.goods.NoSingleBlindSelectActivity;
import com.jdkukarf.view.IQcQualityTestingView;
import com.jdkukarf.widget.CleanEditText;
import com.jdkukarf.widget.ListSelectDialog;

import org.apache.http.message.BasicNameValuePair;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class QcQualityTestingActivity extends BaseActivity implements IQcQualityTestingView {
    @BindView(R.id.tv_generationWarehouse)
    TextView tv_generationWarehouse;        //发生仓库
    @BindView(R.id.serialNumber)
    CleanEditText serialNumber;             //序列号
    @BindView(R.id.query)
    Button query;                           //查看按钮
    @BindView(R.id.tv_serialNumber)
    TextView tv_serialNumber;               //扫描数量
    @BindView(R.id.tv_qualityTestingType)
    TextView tv_qualityTestingType;         //质检类型
    @BindView(R.id.wrong_code)
    TextView wrong_code;                    //缺陷代码
    @BindView(R.id.select)
    Button select;                          //选择(缺陷代码的按钮)
    @BindView(R.id.tv_qualityTestingRules)
    TextView tv_qualityTestingRules;        //质检细则
    @BindView(R.id.tv_qualityTestingResult)
    TextView tv_qualityTestingResult;       //质检结果
    @BindView(R.id.tv_badParty)
    TextView tv_badParty;                   //不良责任方
    @BindView(R.id.loadingPort)
    CleanEditText loadingPort;              //装车口
    @BindView(R.id.btn_confirm)
    Button btn_confirm;                     //确认(底部的按钮)


    private String qualityTestingType;        //质检类型(code)
    private String qualityTestingTypeId;        //质检类型(id)
    private String qualityTestingRules;       //质检细则
    private String qualityTestingResult;      //质检结果
    private String badParty;                  //不良责任方
    private String generationWarehouse;       //发生仓库
    public static int SHOW_SERIAL = 20000;
    public static int SELECT_WRONG_CODE = 20001;

    private Double totalNumber = 0.0d;

    private List<QcScanSerialNumberEntity> dataList = new ArrayList(); //序列号集合
    private QcQualityTestingPresenter qcQualityTestingPresenter;

    @Override
    protected int initContentView() {
        return R.layout.activity_qc_quality_testing;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getString(R.string.QCInspection));
        tv_serialNumber.setText(totalNumber+"");
    }

    @Override
    protected void initData() {
        qcQualityTestingPresenter = new QcQualityTestingPresenter(this);
    }

    @SuppressLint("CheckResult")
    @Override
    protected void setListener() {
        //发生仓库
        RxView.clicks(tv_generationWarehouse)
                .throttleFirst(300, TimeUnit.MILLISECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        qcQualityTestingPresenter.getWarehouse(QcQualityTestingActivity.this);
                    }
                });

        //扫描序列号
        serialNumber.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    if (TextUtils.isEmpty(getSerialNumber())) {
                        showMsg(R.string.PleaseScanOrEnterSerialNumber);
                        return false;
                    }
                    qcQualityTestingPresenter.rfQcScanSerialNumber();
                    requestFocus();
                }
                return false;
            }
        });

        //查看序列号
        RxView.clicks(query).throttleFirst(1, TimeUnit.SECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        goToProductList();
                    }
                });


        //质检类型
        RxView.clicks(tv_qualityTestingType)
                .throttleFirst(300, TimeUnit.MILLISECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        qcQualityTestingPresenter.getQualityTestingType();
                    }
                });

        //缺陷代码
        wrong_code.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    if (TextUtils.isEmpty(qualityTestingType)) {
                        showMsg(R.string.PleaseSelectInspectionType);
                        return false;
                    }
                    if (TextUtils.isEmpty(wrong_code.getText().toString().trim())) {
                        showMsg(getString(R.string.ScanOrInputDefectCode));
                        return false;
                    }
                    qualityTestingRules = wrong_code.getText().toString().trim();
                    qcQualityTestingPresenter.getQcQualityControlTreeParentId();
                    requestFocus();
                }
                return false;
            }
        });

        //缺陷代码选择按钮
        RxView.clicks(select)
                .throttleFirst(300, TimeUnit.MILLISECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        if (TextUtils.isEmpty(qualityTestingType)) {
                            showMsg(R.string.PleaseSelectInspectionType);
                            return;
                        }
                        gotoSelectWrongCode();
                    }
                });

        //质检结果
        RxView.clicks(tv_qualityTestingResult)
                .throttleFirst(300, TimeUnit.MILLISECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        qcQualityTestingPresenter.getCodeMaster("QC_RESULT");
                    }
                });

        //不良责任方
        RxView.clicks(tv_badParty)
                .throttleFirst(300, TimeUnit.MILLISECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        qcQualityTestingPresenter.getCodeMaster("RESPONSIBLE");
                    }
                });

        RxView.clicks(btn_confirm).throttleFirst(1, TimeUnit.SECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        qcQualityTestingPresenter.rfQcInspectionConfirm();
                    }
                });
    }

    /**
     * @param itemEntityList 数据列表
     * @param typeName       类型名称
     */
    @Override
    public void showListSelectDialog(final List<ItemEntity> itemEntityList, String typeName) {
        final ListSelectDialog dialog = new ListSelectDialog(this, typeName, itemEntityList);
        dialog.setCanceledOnTouchOutside(false);
        dialog.setItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
//                switch (typeName) {
//                    case "质检类型":
                if (getString(R.string.QualityInspectionType).equals(typeName)) {
                    tv_qualityTestingType.setText(itemEntityList.get(position).getTitle());
                    qualityTestingType = itemEntityList.get(position).getCode();
                    qualityTestingTypeId = itemEntityList.get(position).getId();
                    setWrongCodeEnable(true, null);
                }

//                        break;
//                    case "质检结果":
                if (getString(R.string.QualityInspectionResult).equals(typeName)) {
                    tv_qualityTestingResult.setText(itemEntityList.get(position).getTitle());
                    qualityTestingResult = itemEntityList.get(position).getCode();
                }
//                        break;
//                    case "不良责任方":
                if (getString(R.string.DefectiveParty).equals(typeName)) {
                    tv_badParty.setText(itemEntityList.get(position).getTitle());
                    badParty = itemEntityList.get(position).getCode();
                }
//                        break;
//                    case "发生仓库":
                if (getString(R.string.WarehouseIncidentOccurred).equals(typeName)) {
                    tv_generationWarehouse.setText(itemEntityList.get(position).getTitle());
                    generationWarehouse = itemEntityList.get(position).getCode();
                }


//                        break;
                dialog.dismiss();
            }
        });
        dialog.show();
    }

    @Override
    public void gotoSelectWrongCode() {
        Utils.start_ActivityForResult(this, NoSingleBlindSelectActivity.class, SELECT_WRONG_CODE,
                new BasicNameValuePair("title", getString(R.string.QualityInspectionRules)), new BasicNameValuePair("qualityControlTreeParentId", qualityTestingTypeId));
    }

    @Override
    public String getQualityControlTreeId() {
        return qualityTestingRules;
    }

    @Override
    public String getQualityControlTreeParentId() {
        return qualityTestingType;
    }

    @Override
    public String getWareHouse() {
        return generationWarehouse;
    }

    @Override
    public String getSerialNumber() {
        return serialNumber.getText().toString().trim();
    }

    @Override
    public void addSerialNumber(QcScanSerialNumberEntity qcScanSerialNumberEntity) {
        String serialNum = Utils.getSerialNum(getSerialNumber());

        if (serialNum.isEmpty()) {
            showMsg(R.string.ScannedSerialNumberError);
            playErrorSoundPool();
            return;
        }

        for (QcScanSerialNumberEntity item : getSerialList()) {
            if (qcScanSerialNumberEntity.getRealSerialNumber().equals(item.getRealSerialNumber()) && !TextUtils.isEmpty(item.getRealSerialNumber())) {
                showMsg(R.string.SerialNumberExistsInList);
                playErrorSoundPool();
                return;
            }
        }

        dataList.add(qcScanSerialNumberEntity);
        totalNumber = totalNumber + Double.parseDouble(qcScanSerialNumberEntity.getNumber());
        tv_serialNumber.setText(totalNumber + "");
    }

    @Override
    public void requestFocus() {
        serialNumber.postDelayed(new Runnable() {
            @Override
            public void run() {
                serialNumber.clearFocus();
                serialNumber.requestFocus();
            }
        }, 200);
    }

    @Override
    public List<QcScanSerialNumberEntity> getSerialList() {
        return dataList;
    }

    @Override
    public void cleanSerialInput() {
        serialNumber.setText("");
    }

    public void goToProductList() {
        Utils.start_ActivityForResult(this, QcQualityTestingProductListActivity.class, SHOW_SERIAL,
                new BasicNameValuePair("data", JSONObject.toJSONString(dataList)));
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (data != null && requestCode == SHOW_SERIAL) {
            dataList.clear();
            List<QcScanSerialNumberEntity> datas = (List<QcScanSerialNumberEntity>) data.getSerializableExtra("data");
            dataList.addAll(datas);
            totalNumber = getTotalNumber(dataList);
            tv_serialNumber.setText(totalNumber + "");
        } else if (data != null && requestCode == SELECT_WRONG_CODE) {
            GetQcQualityControlTreeParentIdEntity getQcQualityControlTreeParentIdEntity = (GetQcQualityControlTreeParentIdEntity) data.getSerializableExtra("getQcQualityControlTreeParentIdEntity");

            setWrongCodeEnable(false, getQcQualityControlTreeParentIdEntity);
        }
    }

    @Override
    public void setWrongCodeEnable(boolean enable, GetQcQualityControlTreeParentIdEntity getQcQualityControlTreeParentIdEntity) {
        wrong_code.setEnabled(enable);
        select.setEnabled(enable);
        if (enable || getQcQualityControlTreeParentIdEntity == null) {
            qualityTestingRules = "";
            wrong_code.setText("");
            tv_qualityTestingRules.setText("");
        } else {
            qualityTestingRules = getQcQualityControlTreeParentIdEntity.getCoding();
            wrong_code.setText(qualityTestingRules);
            tv_qualityTestingRules.setText(getQcQualityControlTreeParentIdEntity.getQualityControlTreeName());
        }
    }

    @Override
    public RfQcInspectionConfirmRequestEntity getRequest() {
        RfQcInspectionConfirmRequestEntity requestEntity = null;
        if (TextUtils.isEmpty(generationWarehouse)) {
            showMsg(R.string.SelectWhereWarehouse);
        } else if (null == dataList || dataList.size() == 0) {
            showMsg(R.string.ScanSerialNumber);
        } else if (TextUtils.isEmpty(qualityTestingType)) {
            showMsg(R.string.PleaseSelectInspectionType);
        } else if (TextUtils.isEmpty(wrong_code.getText().toString().trim())) {
            showMsg(R.string.SelectDefectCode);
        } else if (TextUtils.isEmpty(qualityTestingResult)) {
            showMsg(R.string.SelectQCResult);
        } else if (TextUtils.isEmpty(badParty)) {
            showMsg(R.string.SelectResponsibility);
        } else {
            requestEntity = new RfQcInspectionConfirmRequestEntity();
            requestEntity.setCargoLoadingDoor(loadingPort.getText().toString().trim());//装车口
            requestEntity.setDefectCode(wrong_code.getText().toString().trim());//缺陷代码
            requestEntity.setDefectDetail(tv_qualityTestingRules.getText().toString().trim());//质检细则
            requestEntity.setHappenWarehouse(generationWarehouse);//发生仓库
            requestEntity.setInspectionResults(qualityTestingResult);//质检结果
            requestEntity.setInspectionType(qualityTestingType);//质检类型
            requestEntity.setRiskOwner(badParty);//不良责任方
            requestEntity.setSerials(dataList);
        }
        return requestEntity;
    }

    @Override
    public void cleanDatas() {
        generationWarehouse = "";       //发生仓库
        tv_generationWarehouse.setText(getString(R.string.selectPlease));
        serialNumber.setText("");       //序列号
        dataList.clear();
        totalNumber = getTotalNumber(dataList);
        tv_serialNumber.setText(totalNumber + "");
        qualityTestingType = "";        //质检类型(code)
        qualityTestingTypeId = "";        //质检类型(id)
        tv_qualityTestingType.setText(getString(R.string.selectPlease));
        setWrongCodeEnable(true, null);//错误代码、质检细则
        qualityTestingResult = "";      //质检结果
        tv_qualityTestingResult.setText(getString(R.string.selectPlease));
        badParty = "";                  //不良责任方
        tv_badParty.setText(getString(R.string.selectPlease));
        loadingPort.setText("");        //装车口
    }

    private Double getTotalNumber(List<QcScanSerialNumberEntity> dataList) {
        Double num = 0.0d;
        if (null != dataList && dataList.size() != 0) {
            for (QcScanSerialNumberEntity entity : dataList) {
                num = num + Double.parseDouble(entity.getNumber());
            }
        }
        return num;
    }
}
