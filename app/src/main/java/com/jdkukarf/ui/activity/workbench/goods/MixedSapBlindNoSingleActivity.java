package com.jdkukarf.ui.activity.workbench.goods;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.TextView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.jakewharton.rxbinding2.view.RxView;
import com.jakewharton.rxbinding2.widget.RxTextView;
import com.jdkukarf.R;
import com.jdkukarf.global.Constants;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.AsnHeardResponseEntity;
import com.jdkukarf.model.entity.ItemEntity;
import com.jdkukarf.model.entity.OwnerDetailResponseEntity;
import com.jdkukarf.model.entity.QueryAllotSoEntity;
import com.jdkukarf.model.entity.RfCostCenterEntity;
import com.jdkukarf.model.entity.RfSeleteDetailEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.MixedSapBlindNoSinglePresenter;
import com.jdkukarf.view.IMixedSapBlindNoSingleView;
import com.jdkukarf.widget.CleanEditText;
import com.jdkukarf.widget.ListSelectDialog;

import org.apache.http.message.BasicNameValuePair;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.functions.Consumer;

/**
 * Author: Jimmy Zhou
 * Date:   2019/01/11
 * Description:混合盲收--无单收货
 */
public class MixedSapBlindNoSingleActivity extends BaseActivity implements IMixedSapBlindNoSingleView {

    @BindView(R.id.tv_warehouseType)
    TextView tv_warehouseType;
    @BindView(R.id.tv_shipper)
    TextView tv_shipper;
    @BindView(R.id.ed_shipper)
    CleanEditText ed_shipper;
    @BindView(R.id.ed_handlingDepartment)
    CleanEditText ed_handlingDepartment;
    @BindView(R.id.ed_documentType)
    CleanEditText ed_documentType;
    @BindView(R.id.ed_project)
    CleanEditText ed_project;
    @BindView(R.id.ed_warehouseReceiptNo)
    CleanEditText ed_warehouseReceiptNo;
    @BindView(R.id.ed_inOrganization)
    TextView ed_inOrganization;
    @BindView(R.id.ed_outOrganization)
    TextView ed_outOrganization;
    @BindView(R.id.ed_outStorageLocation)
    TextView ed_outStorageLocation;
    @BindView(R.id.btn_confirm)
    Button btn_confirm;

    @BindView(R.id.tv_warehouseSubType)
    TextView tv_warehouseSubType;
    @BindView(R.id.ed_mix_bind_cost_center)
    CleanEditText ed_mix_bind_cost_center;
    @BindView(R.id.mix_blind_move_type)
    TextView mix_blind_move_type;
    @BindView(R.id.btn_mix_blind_cost_center)
    Button btn_mix_blind_cost_center;

    private int resultCode = 0;
    private String selectTitle = "";
    private ArrayList<ItemEntity> warehouseConfigsList = new ArrayList<>();
    private String asnType;
    private RfSeleteDetailEntity handlingDepartment;
    private RfSeleteDetailEntity documentType;
    private RfSeleteDetailEntity project;
    private OwnerDetailResponseEntity shipper;
    private MixedSapBlindNoSinglePresenter mixedSapBlindNoSinglePresenter;

    private String moveType;

    private ArrayList<ItemEntity> moveTYpeConfigsList = new ArrayList<>();
    private ArrayList<ItemEntity> costCenterConfigsList = new ArrayList<>();

    private Map<String, List<ItemEntity>> subOrderTypeMap = new HashMap<String, List<ItemEntity>>();
    private ArrayList<ItemEntity> subOrderList = null;
    private String orderSubType;
    private RfCostCenterEntity costCenterEntity;

    @Override
    protected int initContentView() {
        return R.layout.activity_mixed_sap_blind_no_single;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getString(R.string.SapEnterOrderInfo));
    }

    @Override
    protected void initData() {
        mixedSapBlindNoSinglePresenter = new MixedSapBlindNoSinglePresenter(this);
        warehouseConfigsList.add(new ItemEntity(getString(R.string.Transfer), "AI"));
        warehouseConfigsList.add(new ItemEntity(getString(R.string.MiscellaneousReceipt), "OI"));

//        ArrayList<ItemEntity> aoList = new ArrayList<>();
//        aoList.add(new ItemEntity("调拨入库","AI_IN_SAP"));
//        aoList.add(new ItemEntity("返工退回","AI_OUT_SAP"));
//        subOrderTypeMap.put("AI", aoList);

//        ArrayList<ItemEntity> ooList = new ArrayList<>();
//        ooList.add(new ItemEntity("验货退回","OI_YHTH_SAP"));
//        ooList.add(new ItemEntity("展厅退回","OI_ZTTH_SAP"));
//        ooList.add(new ItemEntity("展会退回","OI_ZHTH_SAP"));
//        ooList.add(new ItemEntity("熏蒸退回","OI_XZTH_SAP"));
//        ooList.add(new ItemEntity("拍照退回","OI_PZTH_SAP"));
//        ooList.add(new ItemEntity("借用退回","OI_JYTH_SAP"));
//        ooList.add(new ItemEntity("封样退回","OI_FYTH_SAP"));
//        ooList.add(new ItemEntity("解封入库","OI_JFRK_SAP"));
//        subOrderTypeMap.put("OI",ooList);


//        moveTYpeConfigsList.add(new ItemEntity("呆滞原因处理","0001"));
//        moveTYpeConfigsList.add(new ItemEntity("质量问题处理","0002"));
//        moveTYpeConfigsList.add(new ItemEntity("使用不当处理","0003"));
//        moveTYpeConfigsList.add(new ItemEntity("其他原因处理","0004"));


        mixedSapBlindNoSinglePresenter.getSysDicInfo("SAP_MOVE_REASON");

        mixedSapBlindNoSinglePresenter.getSysDicInfo("SYS_WM_ASN_TYPE");

//        mixedSapBlindNoSinglePresenter.getSysDicInfo("SAP_STORAGE_LOCATION");
    }

    @SuppressLint("CheckResult")
    @Override
    protected void setListener() {
        //RF扫描调用事件
        ed_warehouseReceiptNo.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    mixedSapBlindNoSinglePresenter.getWMSRF_RC_QueryAllotSo();
                }
                return false;
            }
        });
        RxTextView.textChanges(ed_shipper)
                .subscribe(new Consumer<CharSequence>() {
                    @Override
                    public void accept(CharSequence charSequence) throws Exception {
                        if (TextUtils.isEmpty(ed_shipper.getText().toString().trim())) {
                            tv_shipper.setText("");
                        }
                    }
                });
        RxView.clicks(tv_warehouseType)
                .throttleFirst(300, TimeUnit.MILLISECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        showListSelectDialog(warehouseConfigsList);
                    }
                });

        RxView.clicks(tv_warehouseSubType)
                .throttleFirst(300, TimeUnit.MILLISECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        showListSubOrderSelectDialog(subOrderTypeMap.get(asnType));
                    }
                });

        RxView.clicks(mix_blind_move_type)
                .throttleFirst(300, TimeUnit.MILLISECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        showListMoveTypeSelectDialog(moveTYpeConfigsList);
                    }
                });

        RxView.clicks(btn_confirm)
                .throttleFirst(1, TimeUnit.SECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        mixedSapBlindNoSinglePresenter.getSaveAsnHeader();
                    }
                });
    }

    @OnClick({R.id.btn_shipper, R.id.btn_handlingDepartment, R.id.btn_documentType, R.id.btn_project, R.id.btn_mix_blind_cost_center})
    void onClick(View v) {
        if (v.getId() == R.id.btn_shipper) {//货主选择
            Utils.start_ActivityForResult(this, NoSingleBlindSelectActivity.class, Constants.SHIPPER_CODE,
                    new BasicNameValuePair("title", getString(R.string.SelectShipper)));
            return;
        } else if (v.getId() == R.id.btn_handlingDepartment) {//经手部门选择
            resultCode = Constants.HANDLINGDEPARTMENT_CODE;
            selectTitle = getString(R.string.SelectDepartment);
        } else if (v.getId() == R.id.btn_documentType) {//单据类型选择
            if (TextUtils.isEmpty(asnType)) {
                showMsg(R.string.SelectReceiptTypeFirst);
                return;
            }
            resultCode = Constants.DOCUMENTTYPE_CODE;
            selectTitle = getString(R.string.SelectDocumentType);
        } else if (v.getId() == R.id.btn_project) {//项目选择
            resultCode = Constants.PROJECT_CODE;
            selectTitle = getString(R.string.SelectProject);
        }else if(v.getId() == R.id.btn_mix_blind_cost_center){
            resultCode = Constants.COST_CENTER_CODE;
            selectTitle = getString(R.string.PleaseSelectCostCenter);
        }
        Utils.start_ActivityForResult(this, NoSingleBlindSelectActivity.class, resultCode,
                new BasicNameValuePair("asnType", asnType),
                new BasicNameValuePair("title", selectTitle));
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (data != null) {
            switch (requestCode) {
                case Constants.SHIPPER_CODE:
                    shipper = (OwnerDetailResponseEntity) data.getSerializableExtra("ownerDetail");
                    tv_shipper.setText(shipper.getEbcuNameCn());
                    ed_shipper.setText(shipper.getPmCode());
                    break;
                case Constants.HANDLINGDEPARTMENT_CODE:
                    handlingDepartment = (RfSeleteDetailEntity) data.getSerializableExtra("rfSeleteDetail");
                    ed_handlingDepartment.setText(handlingDepartment.getCode() + "/" + handlingDepartment.getName());
                    break;
                case Constants.DOCUMENTTYPE_CODE:
                    documentType = (RfSeleteDetailEntity) data.getSerializableExtra("rfSeleteDetail");
                    ed_documentType.setText(documentType.getCode() + "/" + documentType.getName());
                    break;
                case Constants.PROJECT_CODE:
                    project = (RfSeleteDetailEntity) data.getSerializableExtra("rfSeleteDetail");
                    ed_project.setText(project.getCode() + "/" + project.getName());
                    break;
                case Constants.COST_CENTER_CODE:
                    costCenterEntity = (RfCostCenterEntity) data.getSerializableExtra("rfCostCenterEntity");
                    ed_mix_bind_cost_center.setText(costCenterEntity.getCostCenterCode());
                    break;
            }
        }
    }

    public void showListSelectDialog(final List<ItemEntity> itemEntityList) {
        final ListSelectDialog dialog = new ListSelectDialog(this, getString(R.string.receiptType), itemEntityList);
        dialog.setCanceledOnTouchOutside(false);
        dialog.setItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                tv_warehouseType.setText(itemEntityList.get(position).getTitle());
                asnType = itemEntityList.get(position).getCode();
                disableCostCenter(asnType);
                dialog.dismiss();
            }
        });
        dialog.show();
    }

    public void disableCostCenter(String asnType) {
        if ("OI".equals(asnType)) {
            ed_mix_bind_cost_center.setEnabled(false);
        } else {
            ed_mix_bind_cost_center.setEnabled(true);
        }
    }

    public void showListSubOrderSelectDialog(final List<ItemEntity> itemEntityList) {
        if(TextUtils.isEmpty(asnType)){
            showMsg(R.string.PleaseSelectOrderType);
            return;
        }

        final ListSelectDialog dialog = new ListSelectDialog(this, getString(R.string.SuborderType), itemEntityList);
        dialog.setCanceledOnTouchOutside(false);
        dialog.setItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                if(TextUtils.isEmpty(asnType)){
                    showMsg(R.string.PleaseSelectOrderType);
                    return;
                }
                tv_warehouseSubType.setText(itemEntityList.get(position).getTitle());
                orderSubType = itemEntityList.get(position).getCode();
                dialog.dismiss();
            }
        });
        dialog.show();
    }

    public void showListMoveTypeSelectDialog(final List<ItemEntity> itemEntityList) {
        final ListSelectDialog dialog = new ListSelectDialog(this, getString(R.string.MovementType), itemEntityList);
        dialog.setCanceledOnTouchOutside(false);
        dialog.setItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                mix_blind_move_type.setText(itemEntityList.get(position).getTitle());
                moveType = itemEntityList.get(position).getCode();
                dialog.dismiss();
            }
        });
        dialog.show();
    }

    @Override
    public String getAsnType() {
        return asnType;
    }

    @Override
    public String getOwnerCode() {
        return ed_shipper.getText().toString().trim();
    }

    @Override
    public String getDef7() {
        return ed_project.getText().toString().trim();
    }

    @Override
    public String getDef8() {
        return ed_documentType.getText().toString().trim();
    }

    @Override
    public String getDepartment() {
        return ed_handlingDepartment.getText().toString().trim();
    }

    @Override
    public String getSoNo() {
        return ed_warehouseReceiptNo.getText().toString().trim();
    }

    @Override
    public String getInOrganization() {
        return ed_inOrganization.getText().toString().trim();
    }

    @Override
    public String getOutOrganization() {
        return ed_outOrganization.getText().toString().trim();
    }

    @Override
    public String getU9WhCode() {
        return ed_outStorageLocation.getText().toString().trim();
    }

    @Override
    public RfSeleteDetailEntity getDocumentType() {
        return documentType;
    }

    @Override
    public void setWarehouseReceiptNoView(QueryAllotSoEntity queryAllotSoEntity) {
        ed_inOrganization.setText(queryAllotSoEntity.getToOwnerCode());
        ed_outOrganization.setText(queryAllotSoEntity.getU9TowhCode());
        ed_outStorageLocation.setText(queryAllotSoEntity.getU9WhCode());
    }

    @Override
    public void setAsnHeardView(AsnHeardResponseEntity asnHeardResponseEntity) {
        Utils.start_Activity(this, MixedBlindScanQrCodeActivity.class,
                "item", asnHeardResponseEntity,
                new BasicNameValuePair("type","sap"));
    }

    @Override
    public String getCostCenter() {

        return ed_mix_bind_cost_center.getText().toString().trim();
    }

    @Override
    public String getMoveType() {
        return moveType;
    }

    @Override
    public String getOrderSubType() {
        return orderSubType;
    }


    @Override
    public String initSelectData(String cfgKey, ArrayList<ItemEntity> itemEntityList) {

        switch (cfgKey){
            case "SAP_MOVE_REASON" :
                this.moveTYpeConfigsList = itemEntityList;
                break;
            case "SYS_WM_ASN_TYPE" :
                subOrderTypeMap.put("AI", mixedSapBlindNoSinglePresenter.filterItemEntityList(itemEntityList, "AI_"));
                subOrderTypeMap.put("OI",mixedSapBlindNoSinglePresenter.filterItemEntityList(itemEntityList, "OI_"));
                break;
//            case "SAP_STORAGE_LOCATION":
//                moveOutWhList = itemEntityList;
//                moveInWhList = itemEntityList;

        }


        return null;
    }
}
