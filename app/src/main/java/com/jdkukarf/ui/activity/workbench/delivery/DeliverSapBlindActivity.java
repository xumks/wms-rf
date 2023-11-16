package com.jdkukarf.ui.activity.workbench.delivery;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.jakewharton.rxbinding2.view.RxView;
import com.jdkukarf.R;
import com.jdkukarf.global.Constants;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.EsCompany;
import com.jdkukarf.model.entity.ItemEntity;
import com.jdkukarf.model.entity.RfCostCenterEntity;
import com.jdkukarf.model.entity.RfSeleteDetailEntity;
import com.jdkukarf.model.entity.RfU9WhCodeEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.DeliverSapBlindPresenter;
import com.jdkukarf.ui.activity.workbench.goods.NoSingleBlindSelectActivity;
import com.jdkukarf.view.IDeliverSapBlindView;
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
 * Date:   2019/03/28
 * Description:盲发
 */
public class DeliverSapBlindActivity extends BaseActivity implements IDeliverSapBlindView {

    @BindView(R.id.tv_orderType)
    TextView tv_orderType;
    @BindView(R.id.ed_transferredWarehouse)
    CleanEditText ed_transferredWarehouse;
    @BindView(R.id.ed_carNo)
    CleanEditText ed_carNo;
    @BindView(R.id.ed_handlingDepartment)
    CleanEditText ed_handlingDepartment;
    @BindView(R.id.ed_documentType)
    CleanEditText ed_documentType;
    @BindView(R.id.ed_project)
    CleanEditText ed_project;
    @BindView(R.id.btn_confirm)
    Button btn_confirm;
    @BindView(R.id.blind_move_type)
    TextView blind_move_type;
    @BindView(R.id.tv_orderSubType)
    TextView tv_orderSubType;
    @BindView(R.id.ed_bind_cost_center)
    CleanEditText ed_bind_cost_center;
    @BindView(R.id.blind_move_out_wh)
    TextView move_out_wh;
    @BindView(R.id.blind_move_in_wh)
    TextView move_in_wh;
    // 调入基地
    @BindView(R.id.tv_trbase)
    TextView tv_trbase;

    private String moveOutWhCode;
    private String moveInWhCode;

    private int resultCode = 0;
    private String selectTitle = "";
    private ArrayList<ItemEntity> orderConfigsList = new ArrayList<>();
    private String orderType;
    private RfSeleteDetailEntity handlingDepartment;
    private RfSeleteDetailEntity documentType;
    private RfSeleteDetailEntity project;
    private RfU9WhCodeEntity rfU9WhCode;
    private DeliverSapBlindPresenter deliverSapBlindPresenter;
    private String moveType;

    private ArrayList<ItemEntity> moveTYpeConfigsList = new ArrayList<>();
    private ArrayList<ItemEntity> costCenterConfigsList = new ArrayList<>();

    private Map<String, List<ItemEntity>> subOrderTypeMap = new HashMap<String, List<ItemEntity>>();
    private ArrayList<ItemEntity> subOrderList = null;
    private String orderSubType;
    //    private String costCenterCode;
    private RfCostCenterEntity costCenterEntity;

    private List<ItemEntity> moveInWhList = new ArrayList<ItemEntity>();
    private List<ItemEntity> moveOutWhList = new ArrayList<ItemEntity>();
    private final String[] showWareHouses = {"163", "203", "221", "261", "201", "202", "241", "242", "282", "522", "523", "502", "662", "382", "1042", "1043", "1102"};

    // 基地下拉框数据
    private List<ItemEntity> baseList = new ArrayList<ItemEntity>();
    // 选中的调入基地
    private String baseCode = "";

    @Override
    public boolean isPlaySoundPool() {
        return true;
    }

    @Override
    protected int initContentView() {
        return R.layout.activity_deliver_sap_blind;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getString(R.string.SAPMiscellaneousIssue));
    }

    @Override
    protected void initData() {
        deliverSapBlindPresenter = new DeliverSapBlindPresenter(this);
        orderConfigsList.add(new ItemEntity(getString(R.string.AllocationOutbound), "AO"));
        orderConfigsList.add(new ItemEntity(getString(R.string.MiscellaneousIssue), "OO"));

        // 获取当前仓库
//        String defaultWareHouseId = Utils.getDefaultWareHouseId(DeliverSapBlindActivity.this);
//        if (!TextUtils.isEmpty(defaultWareHouseId)) {
//            String wareHouseId = defaultWareHouseId.substring(defaultWareHouseId.indexOf("_") + 1);
//
//            // 只有外贸的仓库才显示杂发选项
//            for (String wareHouse : showWareHouses) {
//                if (wareHouse.equals(wareHouseId)) {
//                    orderConfigsList.add(new ItemEntity(getString(R.string.MiscellaneousIssue), "OO"));
//                    break;
//                }
//            }
//        }

        deliverSapBlindPresenter.getSysDicInfo("SAP_MOVE_REASON");

        deliverSapBlindPresenter.getSysDicInfo("SYS_WM_SO_TYPE");

        deliverSapBlindPresenter.getSysDicInfo("SAP_WM_WH_DIC");

//        moveTYpeConfigsList.add(new ItemEntity("呆滞原因处理","0001"));
//        moveTYpeConfigsList.add(new ItemEntity("质量问题处理","0002"));
//        moveTYpeConfigsList.add(new ItemEntity("使用不当处理","0003"));
//        moveTYpeConfigsList.add(new ItemEntity("其他原因处理","0004"));

//        costCenterConfigsList.add(new ItemEntity("Z000000004","Z000000004"));

//        ArrayList<ItemEntity> aoList = new ArrayList<>();
//        aoList.add(new ItemEntity("调拨返工","AO_RETURN_SAP"));
//        aoList.add(new ItemEntity("库间调出","AO_TRAN_SAP"));
//        subOrderTypeMap.put("AO", aoList);

//        ArrayList<ItemEntity> ooList = new ArrayList<>();
//        ooList.add(new ItemEntity("改制出库","OO_GZCK_SAP"));
//        ooList.add(new ItemEntity("验货领出","OO_YYLC_SAP"));
//        ooList.add(new ItemEntity("展厅领出","OO_ZTLC_SAP"));
//        ooList.add(new ItemEntity("展会领出","OO_ZHLC_SAP"));
//        ooList.add(new ItemEntity("熏蒸领出","OO_XZLC_SAP"));
//        ooList.add(new ItemEntity("拍照领出","OO_PZLC_SAP"));
//        ooList.add(new ItemEntity("借用领出","OO_JYLC_SAP"));
//        ooList.add(new ItemEntity("封样领出","OO_FYLC_SAP"));
//        ooList.add(new ItemEntity("返工","OO_FG_SAP"));
//        ooList.add(new ItemEntity("报废","OO_BF_SAP"));
//        subOrderTypeMap.put("OO",ooList);

//        moveOutWhList.add(new ItemEntity("内贸成品仓","1200"));
//        moveOutWhList.add(new ItemEntity("外贸成品仓","1201"));
//        moveOutWhList.add(new ItemEntity("不良品仓","1600"));
//        moveOutWhList.add(new ItemEntity("成品返工仓","1202"));
//
//        moveInWhList.add(new ItemEntity("内贸成品仓","1200"));
//        moveInWhList.add(new ItemEntity("外贸成品仓","1201"));
//        moveInWhList.add(new ItemEntity("不良品仓","1600"));
//        moveInWhList.add(new ItemEntity("成品返工仓","1202"));

        // 获取调入基地下拉框数据
        deliverSapBlindPresenter.getBaseSelectBox();
    }

    @SuppressLint("CheckResult")
    @Override
    protected void setListener() {
        RxView.clicks(tv_orderType)
                .throttleFirst(300, TimeUnit.MILLISECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        showListSelectDialog(orderConfigsList);
                    }
                });
        RxView.clicks(tv_orderSubType)
                .throttleFirst(300, TimeUnit.MILLISECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {

                        if (TextUtils.isEmpty(orderType)) {
                            showMsg(R.string.PleaseSelectOrderType);
                            return;
                        }

                        showSubOrderListSelectDialog(subOrderTypeMap.get(orderType));
                    }
                });
        RxView.clicks(blind_move_type)
                .throttleFirst(300, TimeUnit.MILLISECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        showMoveTypeListSelectDialog(moveTYpeConfigsList);
                    }
                });

        RxView.clicks(move_out_wh)
                .throttleFirst(300, TimeUnit.MILLISECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        showMoveOutTypeListSelectDialog(moveOutWhList);
                    }
                });

        RxView.clicks(btn_confirm)
                .throttleFirst(1, TimeUnit.SECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        deliverSapBlindPresenter.getRfCreateBlindShips();
                    }
                });

        RxView.clicks(move_in_wh)
                .throttleFirst(300, TimeUnit.MILLISECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
//                        showMoveInTypeListSelectDialog(moveInWhList);
                        showListWhSelectDialog(moveInWhList);
                    }
                });

        RxView.clicks(tv_trbase)
                .throttleFirst(300, TimeUnit.MILLISECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        showListBaseSelectDialog(baseList);
                    }
                });
    }

    @OnClick({R.id.btn_transferredWarehouse, R.id.btn_handlingDepartment, R.id.btn_documentType, R.id.btn_project, R.id.btn_blind_cost_center})
    void onClick(View v) {
        if (v.getId() == R.id.btn_transferredWarehouse) {//调入仓库选择
            resultCode = Constants.TRANSFERRED_WAREHOUSE_CODE;
            selectTitle = getString(R.string.SelectInboundWarehouse);
        } else if (v.getId() == R.id.btn_handlingDepartment) {//经手部门选择
            resultCode = Constants.HANDLINGDEPARTMENT_CODE;
            selectTitle = getString(R.string.SelectDepartment);
        } else if (v.getId() == R.id.btn_documentType) {//单据类型选择
            if (TextUtils.isEmpty(orderType)) {
                showMsg(R.string.PleaseSelectOrderType);
                return;
            }
            resultCode = Constants.DOCUMENTTYPE_CODE;
            selectTitle = getString(R.string.SelectDocumentType);
        } else if (v.getId() == R.id.btn_project) {//项目选择
            resultCode = Constants.PROJECT_CODE;
            selectTitle = getString(R.string.SelectProject);
        } else if (v.getId() == R.id.btn_blind_cost_center) {
            resultCode = Constants.COST_CENTER_CODE;
            selectTitle = getString(R.string.PleaseSelectCostCenter);
        }
        Utils.start_ActivityForResult(this, NoSingleBlindSelectActivity.class, resultCode,
                new BasicNameValuePair("orderType", orderType),
                new BasicNameValuePair("title", selectTitle));
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (data != null) {
            switch (requestCode) {
                case Constants.TRANSFERRED_WAREHOUSE_CODE:
                    rfU9WhCode = (RfU9WhCodeEntity) data.getSerializableExtra("rfU9WhCode");
                    ed_transferredWarehouse.setText(rfU9WhCode.getU9WhCode());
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
                    ed_bind_cost_center.setText(costCenterEntity.getCostCenterCode());

            }
        }
    }

    // 选择调入基地
    public void showListBaseSelectDialog(final List<ItemEntity> itemEntityList) {
        final ListSelectDialog dialog = new ListSelectDialog(this, getString(R.string.SelectHomeBase), itemEntityList);
        dialog.setCanceledOnTouchOutside(false);
        dialog.setItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                if (TextUtils.isEmpty(itemEntityList.get(position).getCode()) || TextUtils.isEmpty(itemEntityList.get(position).getTitle())) {
                    showMsg(R.string.BaseConfigurationError);
                } else {
                    if (!baseCode.equals(itemEntityList.get(position).getCode())) {
                        tv_trbase.setText(itemEntityList.get(position).getTitle());
                        baseCode = itemEntityList.get(position).getCode();

                        moveInWhCode = "";
                        move_in_wh.setText(R.string.PleaseSelectTheReceivingWarehouse);
                    }
                }
                dialog.dismiss();
            }
        });
        dialog.show();
    }

    public void showListSelectDialog(final List<ItemEntity> itemEntityList) {
        final ListSelectDialog dialog = new ListSelectDialog(this, getString(R.string.OrderType), itemEntityList);
        dialog.setCanceledOnTouchOutside(false);
        dialog.setItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                tv_orderType.setText(itemEntityList.get(position).getTitle());
                orderType = itemEntityList.get(position).getCode();
                dialog.dismiss();
            }
        });
        dialog.show();
    }

    public void showMoveTypeListSelectDialog(final List<ItemEntity> itemEntityList) {
        final ListSelectDialog dialog = new ListSelectDialog(this, getString(R.string.MovementType), itemEntityList);
        dialog.setCanceledOnTouchOutside(false);
        dialog.setItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                blind_move_type.setText(itemEntityList.get(position).getTitle());
                moveType = itemEntityList.get(position).getCode();
                dialog.dismiss();
            }
        });
        dialog.show();
    }

    public void showMoveInTypeListSelectDialog(final List<ItemEntity> itemEntityList) {
        final ListSelectDialog dialog = new ListSelectDialog(this, getString(R.string.WarehouseInbound), itemEntityList);
        dialog.setCanceledOnTouchOutside(false);
        dialog.setItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                if (itemEntityList.get(position).getCode().lastIndexOf("_") == -1) {
                    showMsg(R.string.SAPInventoryLocationConfigurationError);
                } else if (TextUtils.equals("AO_TRAN_SAP", orderSubType) && TextUtils.equals(itemEntityList.get(position).getCode().substring(0, itemEntityList.get(position).getCode().lastIndexOf("_")), Utils.getDefaultWareHouseId(DeliverSapBlindActivity.this))) {
                    showMsg(R.string.CannotSetSameWarehouseForInterWarehouseTransfer);
                } else {
                    move_in_wh.setText(itemEntityList.get(position).getTitle());
                    moveInWhCode = itemEntityList.get(position).getCode();
                }
                dialog.dismiss();
            }
        });
        dialog.show();
    }

    public void showMoveOutTypeListSelectDialog(final List<ItemEntity> itemEntityList) {
        final ListSelectDialog dialog = new ListSelectDialog(this, getString(R.string.WarehouseOutbound), itemEntityList);
        dialog.setCanceledOnTouchOutside(false);
        dialog.setItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                move_out_wh.setText(itemEntityList.get(position).getTitle());
                moveOutWhCode = itemEntityList.get(position).getCode();
                dialog.dismiss();
            }
        });
        dialog.show();
    }

    public void showSubOrderListSelectDialog(final List<ItemEntity> itemEntityList) {
        final ListSelectDialog dialog = new ListSelectDialog(this, getString(R.string.SuborderType), itemEntityList);
        dialog.setCanceledOnTouchOutside(false);
        dialog.setItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                if (!TextUtils.isEmpty(moveInWhCode) && moveInWhCode.lastIndexOf("_") == -1) {
                    showMsg(R.string.SAPInventoryLocationConfigurationError);
                } else if (TextUtils.equals("AO_TRAN_SAP", itemEntityList.get(position).getCode()) && !TextUtils.isEmpty(moveInWhCode) && TextUtils.equals(moveInWhCode.substring(0, moveInWhCode.lastIndexOf("_")), Utils.getDefaultWareHouseId(DeliverSapBlindActivity.this))) {
                    showMsg(R.string.CannotSetSameWarehouseForInterWarehouseTransfer);
                } else {
                    tv_orderSubType.setText(itemEntityList.get(position).getTitle());
                    orderSubType = itemEntityList.get(position).getCode();
                }
                dialog.dismiss();
            }
        });
        dialog.show();
    }

    @Override
    public String getSoType() {
        return orderType;
    }

    @Override
    public String getDef1() {
        return ed_transferredWarehouse.getText().toString().trim();
    }

    @Override
    public String getVehicleNo() {
        return ed_carNo.getText().toString().trim();
    }

    @Override
    public String getDefCombobox1() {
        return ed_documentType.getText().toString().trim();
    }

    @Override
    public String getDefCombobox2() {
        return ed_handlingDepartment.getText().toString().trim();
    }

    @Override
    public String getDefCombobox3() {
        return ed_project.getText().toString().trim();
    }

    @Override
    public void startDeliverBlindDetail(String hearderRequest) {
        Utils.start_Activity(DeliverSapBlindActivity.this, DeliverSapBlindDetailActivity.class,
                new BasicNameValuePair("hearderRequest", hearderRequest));
        finish();
    }

    @Override
    public String getSubOrderType() {
        return orderSubType;
    }

    @Override
    public String getMoveType() {
        return moveType;
    }

    @Override
    public String getCostCenter() {
        return costCenterEntity != null ? costCenterEntity.getCostCenterCode() : null;
    }

    @Override
    public String getMoveInWhCode() {
        return this.moveInWhCode;
    }

    @Override
    public String getMoveOutWhCode() {
        return this.moveOutWhCode;
    }

    @Override
    public String initSelectData(String cfgKey, ArrayList<ItemEntity> itemEntityList) {

        switch (cfgKey) {
            case "SAP_MOVE_REASON":
                this.moveTYpeConfigsList = itemEntityList;
                break;
            case "SYS_WM_SO_TYPE":
                subOrderTypeMap.put("AO", deliverSapBlindPresenter.filterItemEntityList(itemEntityList, "AO_"));
                subOrderTypeMap.put("OO", deliverSapBlindPresenter.filterItemEntityList(itemEntityList, "OO_"));
                break;
            case "SAP_WM_WH_DIC":
//                moveOutWhList = itemEntityList;
                moveInWhList = itemEntityList;
                break;

        }


        return null;
    }

    public void setDefaultBase() {
        // 获取当前仓库
        String defaultWareHouseId = Utils.getDefaultWareHouseId(DeliverSapBlindActivity.this);
        String[] orgIdAndWareHouseId = defaultWareHouseId.split("_");
        if (orgIdAndWareHouseId != null && orgIdAndWareHouseId.length > 0) {
            String userOrgId = orgIdAndWareHouseId[0];

            for (ItemEntity item : baseList) {
                if (userOrgId.equals(item.getCode())) {
                    tv_trbase.setText(item.getTitle());
                    baseCode = item.getCode();
                }
            }
        }
    }

    /**
     * 初始化基地下拉框
     *
     * @param esCompanyList
     */
    @Override
    public void initBaseSelectData(ArrayList<EsCompany> esCompanyList) {
        ArrayList<ItemEntity> list = new ArrayList<>();

        for (EsCompany esCompany : esCompanyList) {
            ItemEntity itemEntity = new ItemEntity();
            itemEntity.setCode(esCompany.getOrgId());
            itemEntity.setTitle(esCompany.getEscoCompanyName());
            list.add(itemEntity);
        }

        baseList = list;
    }

    // 选择调入仓库
    public void showListWhSelectDialog(final List<ItemEntity> itemEntityList) {
        if (TextUtils.isEmpty(baseCode) || baseList == null || baseList.size() < 1) {
            return;
        }
        List<ItemEntity> itemEntityListNew = filterByBaseCode(itemEntityList);

        final ListSelectDialog dialog = new ListSelectDialog(this, getString(R.string.SelectInboundWarehouse), itemEntityListNew);
        dialog.setCanceledOnTouchOutside(false);

        dialog.setItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                if (itemEntityListNew.get(position).getCode().lastIndexOf("_") == -1) {
                    showMsg(R.string.SAPInventoryLocationConfigurationError);
                } else {
                    move_in_wh.setText(itemEntityListNew.get(position).getTitle());
                    moveInWhCode = itemEntityListNew.get(position).getCode();
                }
                dialog.dismiss();
            }
        });
        dialog.show();
    }

    private List<ItemEntity> filterByBaseCode(List<ItemEntity> itemEntityList) {
        if (TextUtils.isEmpty(baseCode) || baseList == null || baseList.size() < 1) {
            return new ArrayList<ItemEntity>();
        }

        ArrayList<ItemEntity> list = new ArrayList<>();
        for (ItemEntity item : itemEntityList) {
            // 获取当前仓库
            String defaultWareHouseId = item.getCode();
            String[] orgIdAndWareHouseId = defaultWareHouseId.split("_");
            if (orgIdAndWareHouseId != null && orgIdAndWareHouseId.length > 0) {
                String userOrgId = orgIdAndWareHouseId[0];
                if (userOrgId.equals(baseCode)) {
                    list.add(item);
                }
            }
        }

        return list;
    }
}