package com.jdkukarf.ui.activity.workbench.goods;

import android.app.Dialog;
import android.content.DialogInterface;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.alibaba.fastjson.JSONObject;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.jdkukarf.R;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.SerialDetailEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.ReceiveGoodAddSapPresenter;
import com.jdkukarf.ui.adapter.Adapter_ReceiveGood_Add;
import com.jdkukarf.view.IReceiveGoodAddSapView;
import com.jdkukarf.widget.CleanEditText;

import org.apache.poi.ss.formula.functions.T;

import java.util.ArrayList;
import java.util.List;

import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import butterknife.BindView;
import butterknife.OnClick;

import static com.jdkukarf.ui.activity.workbench.goods.ReceiveGoodSapActivity.CODE_100;
import static com.jdkukarf.ui.activity.workbench.goods.ReceiveGoodSapActivity.CODE_200;
import static com.jdkukarf.ui.activity.workbench.goods.ReceiveGoodSapActivity.CODE_300;
import static com.jdkukarf.ui.activity.workbench.goods.ReceiveGoodSapActivity.RECEIVE_ENTITY;

/**
 * 序列号加入页面
 * Created by 89005386 on 2019/1/2.
 */
public class ReceiveGoodAddSapActivity extends BaseActivity implements IReceiveGoodAddSapView {

    @BindView(R.id.receiptNo)
    CleanEditText receiptNo;                  //入库单号
    @BindView(R.id.pallet)
    CleanEditText pallet;                  //识别托盘
    @BindView(R.id.trackNo)
    CleanEditText trackNo;                 //跟踪号
    @BindView(R.id.serialNumber)
    CleanEditText serialNumber;             //序列号
    @BindView(R.id.recycleView)
    RecyclerView mRecyclerView;              //序列号列表
    @BindView(R.id.addCount)
    TextView addCount;                       //新增件数
    @BindView(R.id.save)
    Button save;                             //确认(底部的按钮)
    @BindView(R.id.palletLayout)
    LinearLayout palletLayout;               //识别托盘列布局
    @BindView(R.id.trackNoLayout)
    LinearLayout trackNoLayout;              //跟踪号列布局
    @BindView(R.id.palletText)
    TextView palletText;                     //识别托盘提示文字
    @BindView(R.id.trackNoText)
    TextView trackNoText;                    //跟踪号提示文字
    @BindView(R.id.countText)
    TextView countText;                      //新增件数提示文字
    @BindView(R.id.comfire_receive)
    Button confirmReceive;                   //确认收货
    @BindView(R.id.cb_serialRemove)
    CheckBox cb_serialRemove;                //删除勾选框
    @BindView(R.id.llyt_already_receive)
    LinearLayout llytAlreadyReceive;         //已收
    @BindView(R.id.tv_already_receive)
    TextView tvAlreadyReceive;               //已收
    @BindView(R.id.llyt_not_receive)
    LinearLayout llytNotReceive;             //未收
    @BindView(R.id.tv_not_receive)
    TextView tvNotReceive;                   //未收

    private BaseQuickAdapter adapter;
    private LinearLayoutManager layoutManager;
    private ReceiveGoodAddSapPresenter receiveGoodAddSapPresenter;
    private String title;
    private String scanPallet;

    Dialog dialog;

    @Override
    public boolean isPlaySoundPool() {
        return true;
    }

    @Override
    protected int initContentView() {
        return R.layout.activity_receive_good_add_sap;
    }

    @Override
    protected void initView() {
        receiveGoodAddSapPresenter = new ReceiveGoodAddSapPresenter(this);
        title = receiveGoodAddSapPresenter.setToolBarTitle(this, "type");
        setToolBarTitle(title);
        adapter = new Adapter_ReceiveGood_Add(this);
        layoutManager = new LinearLayoutManager(this);
        layoutManager.setOrientation(RecyclerView.VERTICAL);
        mRecyclerView.setItemAnimator(new DefaultItemAnimator());
        mRecyclerView.setLayoutManager(layoutManager);
        mRecyclerView.setAdapter(adapter);

        Utils utils = new Utils();
        utils.setDialogListener(this);
    }

    @Override
    protected void initData() {
        receiveGoodAddSapPresenter.getScannedAndUnRcvQty();
    }

    @Override
    protected void onResume() {
        super.onResume();
        receiveGoodAddSapPresenter.getScannedAndUnRcvQty();
    }

    @Override
    protected void setListener() {
        serialNumber.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    if (TextUtils.isEmpty(getSerialNumber())) {
                        showMsg(R.string.PleaseScanOrEnterSerialNumber);
                        return false;
                    }

                    // 序列号一定要(01)开头
//                    if (!TextUtils.isEmpty(getSerialNumber())) {
//                        String serialNum = getSerialNumber();
//                        if (!"(01)".equals(serialNum.substring(0,4))) {
//                            showMsg("请扫描或输入序列号二维码！");
//                            return false;
//                        }
//                    }

                    // 如果二维码包含03，则03必须是数字类型
                    if (!TextUtils.isEmpty(getSerialNumber())) {
                        String serialNum = getSerialNumber();
                        if (serialNum.contains("(03)")) {
                            // 校验03是否数字类型
                            boolean goodsQuantityIsNumber = Utils.chkGoodsQuantityIsNumber(serialNum);
                            if(!goodsQuantityIsNumber) {
                                showMsg(R.string.InvalidQRCodeFormat);
                                serialNumber.setText("");
                                return false;
                            }
                        }
                    }

                    if (TextUtils.isEmpty(getTrackNo()) && CODE_100 == Integer.parseInt(getIntent().getStringExtra("type"))) {
                        showMsg(R.string.IdentifyPalletFirst);
                        serialNumber.setText("");
                        return false;

                    }
                    receiveGoodAddSapPresenter.setScanValue(CODE_300);
                }
                return false;
            }
        });
        adapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter adapter, View view, int position) {
                adapter.remove(position);
                addCount.setText("" + adapter.getData().size());
            }
        });
    }

    @OnClick({R.id.add, R.id.save, R.id.comfire_receive, R.id.addSerial, R.id.remove,})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.add://序列号加入
                if (TextUtils.isEmpty(getSerialNumber())) {
                    showMsg(R.string.PleaseScanOrEnterSerialNumber);
                    return;
                }
                if (TextUtils.isEmpty(getTrackNo()) && CODE_100 == Integer.parseInt(getIntent().getStringExtra("type"))) {
                    showMsg(R.string.IdentifyPalletFirst);
                    serialNumber.setText("");
                    return;

                }
                // 如果二维码包含03，则03必须是数字类型
                if (!TextUtils.isEmpty(getSerialNumber())) {
                    String serialNum = getSerialNumber();
                    if (serialNum.contains("(03)")) {
                        // 校验03是否数字类型
                        boolean goodsQuantityIsNumber = Utils.chkGoodsQuantityIsNumber(serialNum);
                        if(!goodsQuantityIsNumber) {
                            showMsg(R.string.InvalidQRCodeFormat);
                            serialNumber.setText("");
                            return;
                        }
                    }
                }

                receiveGoodAddSapPresenter.setScanValue(CODE_300);
                break;
            case R.id.save://序列号确认提交
                receiveGoodAddSapPresenter.submit(CODE_300);
                break;
            case R.id.comfire_receive://收货确认提交
                receiveGoodAddSapPresenter.receiveSubmit(CODE_300);
                break;
            case R.id.addSerial://序列号加入
                receiveGoodAddSapPresenter.queryWarehouseBill(CODE_100);
                break;
            case R.id.remove://序列号剔除
                receiveGoodAddSapPresenter.queryWarehouseBill(CODE_200);
                break;
        }
    }

    public void setAdapterData() {
        requestFocus();
        if (TextUtils.isEmpty(getSerialNumber())) {
            showMsg(R.string.PleaseScanOrEnterSerialNumber);
            playErrorSoundPool();
            return;
        }
        if (TextUtils.isEmpty(Utils.getSerialNum(getSerialNumber()))) {
            showMsg(R.string.InvalidSerialNumber);
            playErrorSoundPool();
            return;
        }

        if (TextUtils.equals("Y", scanPallet) && TextUtils.isEmpty(getTrackNo())) {
            showMsg(R.string.PleaseScanTrackingNumber);
            serialNumber.setText("");
            return;
        }

        if (cb_serialRemove.isChecked()) {
            for (int i = 0; i < adapter.getData().size(); i++) {
                if (adapter.getData().get(i) instanceof SerialDetailEntity) {
                    if (Utils.getSerialNum(getSerialNumber()).equals(((SerialDetailEntity) adapter.getData().get(i)).getSerialNo())) {
                        adapter.remove(i);
                        serialNumber.setText("");
                        addCount.setText("" + adapter.getData().size());
                        return;
                    }
                }
            }
            showMsg(R.string.SerialNumberNotAddedToList);
            playErrorSoundPool();
        } else {
            for (Object item : adapter.getData()) {
                if (item instanceof SerialDetailEntity) {
                    if (Utils.getSerialNum(getSerialNumber()).equals(((SerialDetailEntity) item).getSerialNo())) {
                        showMsg(R.string.SerialNumberExistsInList);
                        playErrorSoundPool();
                        return;
                    }
                }
            }
            receiveGoodAddSapPresenter.getWMSRF_RC_QuerySerialByAsnNoAndSerialNo(CODE_300);
        }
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
    public String getReceiptNo() {
        return receiptNo.getText().toString().trim();
    }

    @Override
    public String getPallet() {
        return pallet.getText().toString().trim();
    }

    @Override
    public String getTrackNo() {
        return trackNo.getText().toString().trim();
    }

    @Override
    public String getSerialNumber() {
        return serialNumber.getText().toString().trim();
    }

    @Override
    public List<Object> getAdapterData() {
        return adapter.getData();
    }

    @Override
    public void setPalletLayoutVisibility(int v) {
        palletLayout.setVisibility(v);
    }

    @Override
    public void setTrackNoLayoutVisibility(int v) {
        trackNoLayout.setVisibility(v);
    }

    @Override
    public void setTrackNo(String traceId) {
        trackNo.setText(traceId);
    }

    @Override
    public void setCountText(int s) {
        countText.setText(s);
    }

    @Override
    public void setPalletText(int s) {
        palletText.setText(s);
    }

    @Override
    public void setPalletFocusable(boolean b) {
        pallet.setFocusable(b);
    }

    @Override
    public void setReceiptNoFocusable(boolean b) {
        receiptNo.setFocusable(b);
    }

    @Override
    public void setTrackNoFocusable(boolean b) {
        trackNo.setFocusable(b);
    }

    @Override
    public boolean getPalletFocused() {
        return pallet.isFocused();
    }

    @Override
    public boolean getSerialNumberFocused() {
        return serialNumber.isFocused();
    }

    //设置适配器数据
    @Override
    public void setAdapter(SerialDetailEntity entity) {
        adapter.addData(entity);
        addCount.setText("" + adapter.getData().size());
        serialNumber.setText("");       //清空上次录入的数据
    }

    @Override
    public void setPallet(String s) {
        pallet.setText(s);
    }

    @Override
    public void setScanPallet(String scanPallet) {
        this.scanPallet = scanPallet;
    }

    @Override
    public void getTrackNoFocused() {
        trackNo.postDelayed(new Runnable() {
            @Override
            public void run() {
                trackNo.clearFocus();
                trackNo.requestFocus();
            }
        }, 200);
    }

    @Override
    public void setReceiptNo(String receiptNo) {
        this.receiptNo.setText(receiptNo);
    }

    @Override
    public void setCheckBoxVisibility(int v) {
        cb_serialRemove.setVisibility(v);
    }

    @Override
    public void clearAdapter() {
        adapter.setNewData(new ArrayList());
        addCount.setText("0");
        receiveGoodAddSapPresenter.getScannedAndUnRcvQty();
    }

    @Override
    public void startActivity(int code) {
        Utils.start_Activity(this, ReceiveGoodAddActivity.class,
                Utils.getBasicNameValuePair("type", code),
                Utils.getBasicNameValuePair("logisticNo", getReceiptNo()),
                Utils.getBasicNameValuePair(RECEIVE_ENTITY, JSONObject.toJSONString(receiveGoodAddSapPresenter.getTempEntity())));
    }

    @Override
    public void showAddConfirmDialog() {
        Utils utils = new Utils();
        utils.setDialogListener(this);
        utils.showAlertDialog(ReceiveGoodAddSapActivity.this, getString(R.string.Prompt), "当前托盘中存在不同的商品是否继续操作?", "是", "否", R.id.save);
    }

    @Override
    public void showScannedAndUnRcvQty(String scanedQty, String unRcvQty) {
        if (TextUtils.isEmpty(scanedQty) && TextUtils.isEmpty(unRcvQty)) {
            llytAlreadyReceive.setVisibility(View.GONE);
            llytNotReceive.setVisibility(View.GONE);
        } else {
            llytAlreadyReceive.setVisibility(View.VISIBLE);
            llytNotReceive.setVisibility(View.VISIBLE);
            tvAlreadyReceive.setText(scanedQty);
            tvNotReceive.setText(unRcvQty);
        }
    }

    @Override
    public void comfire(int id, DialogInterface dialog) {
        receiveGoodAddSapPresenter.addOrCollectionComfire(CODE_300);
    }


}
