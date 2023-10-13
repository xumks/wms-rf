package com.jdkukarf.ui.activity.workbench.goods;

import android.content.DialogInterface;
import android.content.Intent;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.jdkukarf.R;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.SerialDetailEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.ReceiveGoodAddPresenter;
import com.jdkukarf.ui.activity.login.LoginActivity;
import com.jdkukarf.ui.adapter.Adapter_ReceiveGood_Add;
import com.jdkukarf.view.IReceiveGoodAddView;
import com.jdkukarf.widget.CleanEditText;

import java.util.ArrayList;
import java.util.List;

import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import butterknife.BindView;
import butterknife.OnClick;

import static com.jdkukarf.ui.activity.workbench.goods.ReceiveGoodActivity.CODE_100;
import static com.jdkukarf.ui.activity.workbench.goods.ReceiveGoodSapActivity.CODE_300;

/**
 * 序列号加入页面
 * Created by 89005386 on 2019/1/2.
 */
public class ReceiveGoodAddActivity extends BaseActivity implements IReceiveGoodAddView {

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
    CheckBox cb_serialRemove;                        //删除勾选框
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
    private ReceiveGoodAddPresenter receiveGoodAddPresenter;
    private String title;
    private String logisticNo;
    private String scanPallet;

    @Override
    public boolean isPlaySoundPool() {
        return true;
    }

    @Override
    protected int initContentView() {
        return R.layout.activity_receive_good_add;
    }

    @Override
    protected void initView() {
        receiveGoodAddPresenter = new ReceiveGoodAddPresenter(this);
        title = receiveGoodAddPresenter.setToolBarTitle(this, "type");
        logisticNo = null == getIntent() ? "" : getIntent().getStringExtra("logisticNo");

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
        if (!TextUtils.isEmpty(logisticNo)) {
            receiveGoodAddPresenter.getScannedAndUnRcvQty(logisticNo);
        }
    }

    @Override
    protected void setListener() {
        pallet.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    receiveGoodAddPresenter.setScanValue();
                }
                return false;
            }
        });
        serialNumber.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    if (TextUtils.isEmpty(getSerialNumber())) {
                        showMsg(R.string.PleaseScanOrEnterSerialNumber);
                        return false;
                    }
                    if (TextUtils.isEmpty(getTrackNo()) && CODE_100 == Integer.parseInt(getIntent().getStringExtra("type"))) {
                        showMsg(R.string.IdentifyPalletFirst);
                        serialNumber.setText("");
                        return false;
                    }
                    if (TextUtils.equals("Y", scanPallet) && TextUtils.isEmpty(getTrackNo()) && CODE_300 == Integer.parseInt(getIntent().getStringExtra("type"))) {
                        showMsg(R.string.ScanPalletCodeFirst);
                        serialNumber.setText("");
                        return false;
                    }
                    receiveGoodAddPresenter.setScanValue();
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

    @OnClick({R.id.add, R.id.save, R.id.comfire_receive})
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
                if (TextUtils.equals("Y", scanPallet) && TextUtils.isEmpty(getTrackNo()) && CODE_300 == Integer.parseInt(getIntent().getStringExtra("type"))) {
                    showMsg(R.string.PleaseScanTrackingNumber);
                    serialNumber.setText("");
                    return;
                }
                receiveGoodAddPresenter.setScanValue();
                break;
            case R.id.save://序列号确认提交
                receiveGoodAddPresenter.submit();
                break;
            case R.id.comfire_receive://收货确认提交
                receiveGoodAddPresenter.receiveSubmit();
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
            receiveGoodAddPresenter.getWMSRF_RC_QuerySerialByAsnNoAndSerialNo();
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
    public void setScanPallet(String scanPallet) {
        this.scanPallet = scanPallet;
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
    public void setTrackNoFocusable(boolean b) {
        trackNo.setFocusable(b);
    }

    @Override
    public boolean getPalletFocused() {
        return pallet.isFocused();
    }

    @Override
    public void getTrackNoFocused() {
        trackNoLayout.postDelayed(new Runnable() {
            @Override
            public void run() {
                trackNoLayout.clearFocus();
                trackNoLayout.requestFocus();
            }
        }, 200);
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
    public void setCheckBoxVisibility(int v) {
        cb_serialRemove.setVisibility(v);
    }

    @Override
    public void clearAdapter() {
        adapter.setNewData(new ArrayList());
        addCount.setText("0");
        if (!TextUtils.isEmpty(logisticNo)) {
            receiveGoodAddPresenter.getScannedAndUnRcvQty(logisticNo);
        }
    }

    @Override
    public void showAddConfirmDialog() {
        Utils utils = new Utils();
        utils.setDialogListener(this);
        utils.showAlertDialog(this, getString(R.string.Prompt), getString(R.string.DifferentItemsInTrayContinue), getString(R.string.Is), getString(R.string.No), R.id.save);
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
        receiveGoodAddPresenter.addOrCollectionComfire();
    }


}
