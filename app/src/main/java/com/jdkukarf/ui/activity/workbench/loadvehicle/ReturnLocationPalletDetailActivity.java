package com.jdkukarf.ui.activity.workbench.loadvehicle;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.TextView;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.global.Constants;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.GetInvBySerialNoResponseEntity;
import com.jdkukarf.model.entity.SerialDetailRequest;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.ReturnLocationPalletDetailPresenter;
import com.jdkukarf.view.IReturnLocationPalletDetailView;
import com.jdkukarf.widget.CleanEditText;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import androidx.appcompat.widget.AppCompatTextView;
import butterknife.BindView;
import butterknife.OnClick;

/**
 * 回库组托详情页面
 */
public class ReturnLocationPalletDetailActivity extends BaseActivity implements IReturnLocationPalletDetailView {

    @BindView(R.id.receiveAddress)
    AppCompatTextView receiveAddress;//收货地址
    @BindView(R.id.finishCounts)
    AppCompatTextView finishCounts;//已完成件数
    @BindView(R.id.pallet)
    AppCompatTextView pallet;//已扫托盘数
    @BindView(R.id.palletCode)
    CleanEditText palletCode;//托盘码
    @BindView(R.id.serialNumber)
    CleanEditText serialNumber;//序列号
    @BindView(R.id.norms)
    CleanEditText norms;//规格
    @BindView(R.id.numberShort)
    CleanEditText numberShort;//数量
    @BindView(R.id.confirm)
    Button confirm;//确认按钮
    @BindView(R.id.close)
    Button close;//关闭按钮

    private ReturnLocationPalletDetailPresenter returnLocationPalletDetailPresenter;
    private Map<String, String> seriallMap = new HashMap<>();//key:扫描的序列号，value:扫描的序列号

    private GetInvBySerialNoResponseEntity getInvBySerialNoResponseEntity;//扫描内容

    public static final String TAG = "回库组托详情";
    public long time;
    public long startTime;

    @Override
    public boolean isPlaySoundPool() {
        return true;
    }

    @Override
    protected int initContentView() {
        return R.layout.activity_return_location_pallet_detail;
    }

    @Override
    public void initView() {
        serialNumber.setEnabled(true);
        serialNumber.clearFocus();
        serialNumber.requestFocus();
        setToolBarTitle(getResources().getString(R.string.return_location_pallet));
        norms.setEnabled(false);
        numberShort.setEnabled(false);
        confirm.setEnabled(false);
        norms.setText("");
        numberShort.setText("");
    }

    @Override
    protected void initData() {
        returnLocationPalletDetailPresenter = new ReturnLocationPalletDetailPresenter(this);

        JSONObject jsonObject = JSON.parseObject(Constants.BIGDATA);
        if (jsonObject == null) {
            showMsg(R.string.GetDataException);
            finish();
            return;
        }
        if (!TextUtils.isEmpty(jsonObject.getString("address"))) {
            receiveAddress.setText(jsonObject.getString("address"));
        }

        if (!TextUtils.isEmpty(jsonObject.getString("scanQty"))) {
            finishCounts.setText(jsonObject.getString("scanQty"));
        }

        if (!TextUtils.isEmpty(jsonObject.getString("qtypkPl"))) {
            pallet.setText(jsonObject.getString("qtypkPl"));
        }
        Constants.BIGDATA = "";
    }

    @Override
    protected void setListener() {
        //RF扫描调用事件
        //托盘码
        palletCode.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if ((i == EditorInfo.IME_ACTION_UNSPECIFIED && (keyEvent != null && keyEvent.getKeyCode() == KeyEvent.KEYCODE_ENTER && keyEvent.getAction() == KeyEvent.ACTION_UP))
                        || i == EditorInfo.IME_ACTION_DONE) {
                    if (TextUtils.isEmpty(palletCode.getText().toString().trim())) {
                        showMsg(R.string.ScanPalletCodeFirst);
                        return true;
                    } else {
                        returnLocationPalletDetailPresenter.checkTrayCode();
                    }
                }
                return true;
            }
        });
        //序列号
        serialNumber.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if ((i == EditorInfo.IME_ACTION_UNSPECIFIED && (keyEvent != null && keyEvent.getKeyCode() == KeyEvent.KEYCODE_ENTER && keyEvent.getAction() == KeyEvent.ACTION_UP))
                        || i == EditorInfo.IME_ACTION_DONE) {
                    if (TextUtils.isEmpty(palletCode.getText().toString().trim())) {
                        showMsg(R.string.ScanPalletCodeFirst);
                        return true;
                    }
                    time = new Date().getTime();
                    startTime = new Date().getTime();
                    serialNumber.setEnabled(false);
                    returnLocationPalletDetailPresenter.getInvBySerialNo();
                }
                return true;
            }
        });
    }

    @OnClick({R.id.close, R.id.confirm})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.confirm://确认
                returnLocationPalletDetailPresenter.saveWmInvStockBySerialNo();
                break;
            case R.id.close://关闭
                Bundle bundle = new Bundle();
                bundle.putString(Constants.BROADCAST_CODE, "clean");
                Intent i = new Intent(Constants.BROADCAST_ACTION);
                i.putExtras(bundle);
                sendBroadcast(i);
                Utils.start_Activity(this, ReturnLocationPalletActivity.class);
                break;
        }
    }

    @SuppressLint("SetTextI18n")
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (data != null) {
            if (requestCode == Constants.INVENTORY_CODE) {
                SerialDetailRequest serialDetail = (SerialDetailRequest) data.getSerializableExtra("serialDetail");
                if ("Y".equals(serialDetail.getIsSerial())) {
                    serialNumber.setText("(01)" + serialDetail.getSkuCode() + ";(04)" + serialDetail.getSerialNo());
                    returnLocationPalletDetailPresenter.getInvBySerialNo();
                }
            }
        }
    }

    @SuppressLint("SetTextI18n")
    @Override
    public void setViewData(GetInvBySerialNoResponseEntity getInvBySerialNoResponseEntity) {
        playSuccessfulSoundPool();
        finishCounts.setText(getInvBySerialNoResponseEntity.getScanQty()+"");
        pallet.setText(getInvBySerialNoResponseEntity.getQtypkPl()+"");
        norms.setText(getInvBySerialNoResponseEntity.getDef5());
        if (TextUtils.equals(getInvBySerialNoResponseEntity.getIsSerial(),"Y")) {
            numberShort.setText("1");
            numberShort.setEnabled(false);
            confirm.setEnabled(false);
            //序列号商品放开序列号输入框，并添加序列号到列表中
            String currentSerialNumber = getSerialNumber();
            seriallMap.put(currentSerialNumber, currentSerialNumber);
            serialNumber.setEnabled(true);
        } else {
            numberShort.setText(getInvBySerialNoResponseEntity.getQty()+"");
            numberShort.setEnabled(true);
            confirm.setEnabled(true);
        }
    }

    @Override
    public String getSerialNumber() {
        return serialNumber.getText().toString().trim();
    }

    @Override
    public String getNumberShort() {
        return numberShort.getText().toString().trim();
    }

    @Override
    public String getSoNo() {
        return getIntent().getStringExtra("outBill");
    }

    @Override
    public String getLogisticNo() {
        return getIntent().getStringExtra("logisticNo");
    }

    @Override
    public void setPalletCode(String pallet) {
        if (null != this.pallet) {
            this.pallet.setText(pallet);
        }
    }


    @Override
    public void scanSerialDetail(GetInvBySerialNoResponseEntity getInvBySerialNoResponseEntity) {
        //搜索序列号商品
        serialNumber.clearFocus();
        serialNumber.requestFocus();
        String currentSerialNumber = getSerialNumber();

        if (seriallMap.get(currentSerialNumber) != null) {
            showMsg(R.string.SerialNumberScanned);
            playErrorSoundPool();
            return;
        }

        this.getInvBySerialNoResponseEntity = getInvBySerialNoResponseEntity;

        setViewData(getInvBySerialNoResponseEntity);
    }

    @Override
    public long getTime() {
        long currentTime = new Date().getTime();
        long lastTime = currentTime - startTime;
//        time = new Date().getTime();
        return lastTime;
    }

    @Override
    public void setTime(long time) {
        this.time = time;
    }

    @Override
    public String getTrayCode() {
        return null == palletCode ? "" : palletCode.getText().toString().trim();
    }

    @Override
    public GetInvBySerialNoResponseEntity getSerialDetail() {
        return getInvBySerialNoResponseEntity;
    }

    @Override
    public void focus(boolean isTrayCode) {
        if (isTrayCode){
            palletCode.postDelayed(new Runnable() {
                @Override
                public void run() {
                    palletCode.clearFocus();
                    palletCode.requestFocus();
                }
            }, 100);
        }else{
            serialNumber.postDelayed(new Runnable() {
                @Override
                public void run() {
                    serialNumber.clearFocus();
                    serialNumber.requestFocus();
                }
            }, 100);
        }
    }

    @Override
    public void setNumbers(String scanQty, String qtypkPl) {
        if (!TextUtils.isEmpty(scanQty)) {
            finishCounts.setText(scanQty);
        }

        if (!TextUtils.isEmpty(qtypkPl)) {
            pallet.setText(qtypkPl);
        }
    }

}
