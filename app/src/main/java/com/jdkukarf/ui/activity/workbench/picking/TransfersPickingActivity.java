package com.jdkukarf.ui.activity.workbench.picking;

import android.annotation.SuppressLint;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.TextView;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.jakewharton.rxbinding2.view.RxView;
import com.jdkukarf.R;
import com.jdkukarf.global.Constants;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.ItemEntity;
import com.jdkukarf.model.entity.SerialDetailRequest;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.TransferPickingPresenter;
import com.jdkukarf.view.ITransfersPickingActivityView;
import com.jdkukarf.widget.CleanEditText;
import com.jdkukarf.widget.ListSelectDialog;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.functions.Consumer;

/**
 * Author: Liuyunlong
 * Date:   2022/07/14
 * Description:调拨拣货
 */
public class TransfersPickingActivity extends BaseActivity implements ITransfersPickingActivityView {
    @BindView(R.id.tv_trwh)
    TextView tv_trwh;    // 调入仓库
    @BindView(R.id.tv_trbase)
    TextView tv_trbase;   // 调入基地
    @BindView(R.id.btn_querySerial)
    Button btn_querySerial;    //查看序列号按钮
    @BindView(R.id.btn_confirm)
    Button btn_confirm;    //确认按钮
    @BindView(R.id.serialNumber)
    CleanEditText serialNumber;    //序列号
    @BindView(R.id.location)
    CleanEditText location;   //库位
    @BindView(R.id.specifications)
    CleanEditText specifications;  //规格
    @BindView(R.id.articleNumber)
    CleanEditText articleNumber;  //货号
    @BindView(R.id.pickingNumber)
    CleanEditText pickingNumber;    //拣货数量
    @BindView(R.id.pickedNum)
    TextView pickedNum;   // 已拣货数量

    private TransferPickingPresenter transferPickingPresenter;
    private String moveInBaseCode = ""; //调入基地Code
    private String moveInWhCode = ""; //调入仓库Code
    private String orgId = ""; //基地id
    private String whId = "";//仓库id
    public static List<SerialDetailRequest> serialDetailInitList = new ArrayList<>();//当次扫描返回的数据集合 用于点查询展示
    private List<ItemEntity> moveInWhList = new ArrayList<ItemEntity>();
    private List<ItemEntity> moveInbaseList = new ArrayList<ItemEntity>();
    private Map<String, String> seriallMap = new HashMap<>();//key:扫描的序列号，value:扫描的序列号
    private Map<String, Map<Integer, String>> serialMap = new HashMap<>();//key:【skuCode;serialNo】，value:（key:在serialDetailList的pos;,value:能拣货的pickNum）
    private int  num = 0;//已拣货数量;
    @Override
    protected int initContentView() {
        return R.layout.activity_transfer_picking;
    }

    @Override
    public void initView() {
        setToolBarTitle(getString(R.string.AllocationPickingConfirmation));
        location.setEnabled(false);
        specifications.setEnabled(false);
        articleNumber.setEnabled(false);
        pickingNumber.setEnabled(false);
        btn_confirm.setEnabled(false);
        location.setText("");
        specifications.setText("");
        articleNumber.setText("");
        pickingNumber.setText("");
    }


    @Override
    protected void initData() {
        transferPickingPresenter = new TransferPickingPresenter(this);
        // 获取调入基地下拉框数据
        transferPickingPresenter.getBaseSelectBox();
        ;
        transferPickingPresenter.getWhSelectBox();
        registerBoradcastReceiver();
        Constants.BIGDATA = "";
    }

    private BroadcastReceiver mBroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if (action.equals(Constants.BROADCAST_ACTION)) {
                Bundle extras = intent.getExtras();
                if (extras != null) {
                    String message = extras.getString(Constants.BROADCAST_CODE);
                    if (message.contains("clean")) {
//                        cleanData();
                    }
                }
            }
        }

    };

    public void registerBoradcastReceiver() {
        IntentFilter myIntentFilter = new IntentFilter();
        myIntentFilter.addAction(Constants.BROADCAST_ACTION);
        //注册广播
        registerReceiver(mBroadcastReceiver, myIntentFilter);
    }

    @Override
    protected void setListener() {
        RxView.clicks(tv_trbase)
                .throttleFirst(300, TimeUnit.MILLISECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        showListSelectbaseDialog(moveInbaseList);
                        btn_confirm.setEnabled(false);
                    }
                });
        RxView.clicks(tv_trwh)
                .throttleFirst(300, TimeUnit.MILLISECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        showListSelectWhDialog(moveInWhList);
                        btn_confirm.setEnabled(false);
                    }
                });
        //RF扫描调用事件
        //商品编码
        serialNumber.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if ((i == EditorInfo.IME_ACTION_UNSPECIFIED && (keyEvent != null && keyEvent.getKeyCode() == KeyEvent.KEYCODE_ENTER && keyEvent.getAction() == KeyEvent.ACTION_UP))
                        || i == EditorInfo.IME_ACTION_DONE) {
//                    serialNumber.setEnabled(false);
                    transferPickingPresenter.getWMSRF_PK_RFTransferPk("Y",orgId,whId,"1");
                }
                return true;
            }
        });
    }

    @Override
    public void cleanView() {

    }

    @Override
    public void cleanData() {

    }

    @Override
    public String getMoveInWhCode() {
        return this.moveInWhCode;
    }

    @SuppressLint("CheckResult")
    // 选择调入基地
    public void showListSelectbaseDialog(final List<ItemEntity> itemEntityList) {
        final ListSelectDialog dialog = new ListSelectDialog(this, getString(R.string.SelectHomeBase), itemEntityList);
        dialog.setCanceledOnTouchOutside(false);
        dialog.setItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                if (TextUtils.isEmpty(itemEntityList.get(position).getId())) {
                    showMsg(R.string.ErrorRetrievingBaseListData);
                } else {
                    tv_trbase.setText(itemEntityList.get(position).getTitle());
                    orgId = itemEntityList.get(position).getId();
                    tv_trwh.setText("");
                    tv_trwh.setHint(R.string.PleaseSelectTheReceivingWarehouse);
                    moveInWhCode = "";
                    whId = "";
                }
                dialog.dismiss();
            }
        });
        dialog.show();
    }

    @SuppressLint("CheckResult")
    // 选择调入仓库
    public void showListSelectWhDialog(final List<ItemEntity> itemEntityList) {
        if (orgId == "") {
            showMsg(R.string.PleaseSelectBase4);
            playErrorSoundPool();
            return;
        }
        ArrayList<ItemEntity> showList = new ArrayList<>();
        // 获取当前仓库
        String defaultWareHouseId = Utils.getDefaultWareHouseId(TransfersPickingActivity.this);
        String[] orgIdAndWareHouseId = defaultWareHouseId.split("_");
        if (orgIdAndWareHouseId != null && orgIdAndWareHouseId.length > 0) {
            String userOrgId = orgId;
            for (ItemEntity itemEntity : itemEntityList) {
                String code = itemEntity.getCode();
                String[] codes = code.split("_");
                if (code != null && codes.length > 0) {
                    String inOrg = codes[0];
                    if (userOrgId.equals(inOrg)) {
                        itemEntity.setId(codes[1]);
                        showList.add(itemEntity);
                    }
                }
            }
        }
        final ListSelectDialog dialog = new ListSelectDialog(this, getString(R.string.SelectInboundWarehouse), showList);
        dialog.setCanceledOnTouchOutside(false);
        dialog.setItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                if (showList.get(position).getCode().lastIndexOf("_") == -1) {
                    showMsg(R.string.SAPInventoryLocationConfigurationError);
                } else {
                    tv_trwh.setText(showList.get(position).getTitle());
                    moveInWhCode = showList.get(position).getCode();
                    whId = showList.get(position).getId();
                }
                dialog.dismiss();
            }
        });
        dialog.show();
    }

    @Override
    public void initWhSelectData(ArrayList<ItemEntity> itemEntityList) {
        moveInWhList = itemEntityList;
    }

    @Override
    public void initBaseSelectData(ArrayList<ItemEntity> itemEntityList) {
        moveInbaseList = itemEntityList;
    }

    @OnClick({R.id.btn_querySerial, R.id.btn_confirm})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.btn_querySerial:
                Utils.start_ActivityForResult(this, TransfersPickingSelectActivity.class, Constants.INVENTORY_CODE);
                break;
            case R.id.btn_confirm:
                transferPickingPresenter.getWMSRF_PK_RFTransferPk("N",orgId,whId,pickingNumber.getText().toString().trim());
                break;
        }
    }

    @Override
    public void scanSerialNext(String body) {
        JSONObject jsonObject = JSON.parseObject(body);
        Boolean isConfirm = jsonObject.getBoolean("confirm");
        String serialDetail = jsonObject.getString("serialDetail");
        int returnCode = jsonObject.getInteger("returnCode");
        List<SerialDetailRequest> detailArray = JSON.parseArray(serialDetail, SerialDetailRequest.class);
        if (returnCode!=0){
            showMsg(R.string.RequestFailed);
            playErrorSoundPool();
            return;
        }
        if (detailArray.size()<1){
            showMsg(R.string.FailedToRetrieveData);
            playErrorSoundPool();
            return;
        }
        if (isConfirm){
            if(TextUtils.isEmpty(pickingNumber.getText())){
                pickingNumber.setText("1");
            }
            pickingNumber.setEnabled(false);
            btn_confirm.setEnabled(false);
            location.setText(detailArray.get(0).getLocCode());
            specifications.setText(detailArray.get(0).getDef5());
            articleNumber.setText(detailArray.get(0).getDef4());
            for (SerialDetailRequest request :detailArray){
                num += Integer.parseInt(request.getQtyUnpkEa());
            }
            //把当次扫描的结果 添加到集合里
            serialDetailInitList.addAll(detailArray);
            pickedNum.setText(num+"");//更新已扫描数量
            serialNumber.clearFocus();
            serialNumber.requestFocus();
            showMsg(R.string.PickSucceeded);
        }else{
            pickingNumber.setText(Utils.getGoodsQuantity(getSerialNumber()).intValue() + "");
            pickingNumber.setEnabled(true);
            btn_confirm.setEnabled(true);
            location.setText(detailArray.get(0).getLocCode());
            specifications.setText(detailArray.get(0).getDef5());
            articleNumber.setText(detailArray.get(0).getDef4());
        }
    }

    @Override
    public void requestFocus() {
        serialNumber.setEnabled(true);
        serialNumber.postDelayed(new Runnable() {
            @Override
            public void run() {
                serialNumber.clearFocus();
                serialNumber.requestFocus();
            }
        }, 200);
    }

    @Override
    public String getSerialNumber() {
        return serialNumber.getText().toString().trim();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mBroadcastReceiver != null) {
            unregisterReceiver(mBroadcastReceiver);
        }
        serialDetailInitList.clear();
    }

    @Override
    public void setDefaultBase() {
        // 获取当前仓库
        String defaultWareHouseId = Utils.getDefaultWareHouseId(TransfersPickingActivity.this);
        String[] orgIdAndWareHouseId = defaultWareHouseId.split("_");
        if (orgIdAndWareHouseId != null && orgIdAndWareHouseId.length > 0) {
            String userOrgId = orgIdAndWareHouseId[0];

            for (ItemEntity item : moveInbaseList) {
                if (userOrgId.equals(item.getId())) {
                    tv_trbase.setText(item.getTitle());
                    orgId = item.getId();
                }
            }
        }
    }

    @Override
    public boolean isPlaySoundPool() {
        this.requestFocus();
        return true;
    }
}
