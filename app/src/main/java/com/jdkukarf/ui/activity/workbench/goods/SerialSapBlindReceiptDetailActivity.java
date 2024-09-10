package com.jdkukarf.ui.activity.workbench.goods;

import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.MenuItem;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.TextView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.jdkukarf.R;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.ItemEntity;
import com.jdkukarf.model.entity.SerialDetailEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.SerialSapBlindReceiptDetailPresent;
import com.jdkukarf.ui.adapter.Adapter_ReceiveGood_Add;
import com.jdkukarf.view.ISerialSapBlindReceiptDetailView;
import com.jdkukarf.widget.CleanEditText;

import java.util.ArrayList;
import java.util.List;

import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import butterknife.BindView;
import butterknife.OnClick;

/**
 * Created by 89005386 on 2019/1/7.
 * 序列号盲收详情
 */
public class SerialSapBlindReceiptDetailActivity extends BaseActivity implements ISerialSapBlindReceiptDetailView {

    @BindView(R.id.serialNumber)
    CleanEditText serialNumber;     //序列号
    @BindView(R.id.recycleView)
    RecyclerView mRecyclerView;
    @BindView(R.id.grounding)
    CleanEditText grounding;        //上架库位
    @BindView(R.id.location)
    TextView location;              //推荐库位
    @BindView(R.id.add)
    Button add;               //序列号添加按钮
    @BindView(R.id.comfireReceive)
    Button comfireReceive;          //确认收货
    @BindView(R.id.comfireGrounding)
    Button comfireGrounding;        //确认上架
    @BindView(R.id.numberCounts)
    TextView numberCounts;          //件数
    @BindView(R.id.tv_shelf_area)
    TextView tv_shelf_area;         //上架区域
    @BindView(R.id.serial_sap_order_no)
    CleanEditText serialSapOrderNo;     //  订单号
    @BindView(R.id.serial_sap_order_line_no)
    CleanEditText serialSapOrderLineNo;     //  订单行号


    private Adapter_ReceiveGood_Add adapter;
    private LinearLayoutManager layoutManager;
    private SerialSapBlindReceiptDetailPresent serialSapBlindReceiptDetailPresent;
    private ItemEntity floor;

    @Override
    public boolean isPlaySoundPool() {
        return true;
    }

    @Override
    protected int initContentView() {
        return R.layout.activity_serial_sap_blind_receipt_detail;
    }

    @Override
    protected void initView() {
        comfireGrounding.setEnabled(false);
        adapter = new Adapter_ReceiveGood_Add(this);
        layoutManager = new LinearLayoutManager(this);
        layoutManager.setOrientation(RecyclerView.VERTICAL);
        mRecyclerView.setItemAnimator(new DefaultItemAnimator());
        mRecyclerView.setLayoutManager(layoutManager);
        mRecyclerView.setAdapter(adapter);
    }

    @Override
    protected void initData() {
        serialSapBlindReceiptDetailPresent = new SerialSapBlindReceiptDetailPresent(this);
        floor = (ItemEntity) getIntent().getSerializableExtra("floor");
        if (floor != null) {
            tv_shelf_area.setText(floor.getTitle());
        }

        if ("MISAP".equals(getOrderType())) {
            setToolBarTitle(getString(R.string.blindSapCollection));
        } else if ("MIPI".equals(getOrderType())) {
            setToolBarTitle(getString(R.string.OutsourcingCompletionWarehousing));
        } else if ("MIPI_NM_RJ".equals(getOrderType())) {
            setToolBarTitle(getString(R.string.OutsourcingProcurementWarehousing));
        } else {
            setToolBarTitle(getString(R.string.SAPSerialNumberTransfer));
        }

//        setToolBarTitle("MISAP".equals(getOrderType()) ? "SAP完工入库" : "外协完工入库");
    }

    @Override
    protected void setListener() {
        serialNumber.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    setAdapterData();
                }
                return false;
            }
        });
        adapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter adapter, View view, int position) {
                adapter.remove(position);
                numberCounts.setText("" + adapter.getData().size());
            }
        });
    }

    @OnClick({R.id.add, R.id.comfireReceive, R.id.comfireGrounding})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.add: {//序列号加入
                setAdapterData();
                break;
            }
            case R.id.comfireReceive: {     //确认
                serialSapBlindReceiptDetailPresent.comfire();
                break;
            }
            case R.id.comfireGrounding: {  //上架确认
                serialSapBlindReceiptDetailPresent.putawayConfirm();
                break;
            }
        }
    }

    private void setAdapterData() {
        requestFocus();
        // 获取序列号
        String serialNum = getSerialNumber();
        if (TextUtils.isEmpty(serialNum)) {
            showMsg(R.string.PleaseScanOrEnterSerialNumber);
            playErrorSoundPool();
            return;
        }

        String checkBarcodeResult = Utils.checkBarcode(serialNum);
        if (!TextUtils.isEmpty(checkBarcodeResult)) {
            showMsg(checkBarcodeResult);
            playErrorSoundPool();
            return;
        }

        if (TextUtils.isEmpty(Utils.getSerialNum(serialNum))) {
            showMsg(R.string.InvalidSerialNumber);
            playErrorSoundPool();
            return;
        }
        for (Object item : adapter.getData()) {
            if (item instanceof SerialDetailEntity) {
                if (Utils.getSerialNum(serialNum).equals(((SerialDetailEntity) item).getSerialNo())) {
                    showMsg(R.string.SerialNumberExistsInList);
                    playErrorSoundPool();
                    return;
                }
            }
        }
        serialSapBlindReceiptDetailPresent.getWMSRF_RC_QueryOwnerCodeByWorkNoOrSerialNo(serialNum);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            if (comfireGrounding.isEnabled()) {
                showMsg(R.string.PerformPutawayConfirmationBeforeExit);
            } else {
                finish();
            }
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            if (comfireGrounding.isEnabled()) {
                showMsg(R.string.PerformPutawayConfirmationBeforeExit);
            } else {
                finish();
            }
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    public void requestFocus() {
        serialNumber.postDelayed(new Runnable() {
            @Override
            public void run() {
                serialNumber.clearFocus();
                serialNumber.requestFocus();
            }
        }, 100);
    }

    @Override
    public String getFloor() {
        if (floor == null) {
            return "";
        } else {
            return floor.getCode();
        }
    }

    @Override
    public String getSerialNumber() {
        return serialNumber.getText().toString().trim();
    }

    @Override
    public String getGrounding() {
        return grounding.getText().toString().trim();
    }

    @Override
    public List<Object> getAdapterData() {
        return adapter.getData();
    }

    @Override
    public void setLocation(String locCode) {
        location.setText(locCode);
    }

    @Override
    public void cleanData() {
        grounding.setText("");
        location.setText("");
        adapter.setNewData(new ArrayList());
        numberCounts.setText("0");
        setViewEnabled(true);
    }

    @Override
    public void setViewEnabled(boolean b) {
        serialNumber.setText("");
        comfireGrounding.setEnabled(!b);
        comfireReceive.setEnabled(b);
        serialNumber.setEnabled(b);
        mRecyclerView.setEnabled(b);
        add.setEnabled(b);
        adapter.setRemove(b);
        adapter.notifyDataSetChanged();
    }

    public void addAdapterData(String ownerCode, String ownerName, String serialNum) {
        SerialDetailEntity entity = new SerialDetailEntity();
        entity.setOwnerCode(ownerCode);
        entity.setOwnerName(ownerName);
        entity.setSerialNo(Utils.getSerialNum(serialNum));//序列号
        entity.setWorkNo(Utils.getWorkCode(serialNum));//工单号
        entity.setModelNo(Utils.getModelNo(serialNum));//番号
        entity.setLotNum(Utils.getLotNum(serialNum));//批次号
        adapter.addData(entity);
        numberCounts.setText("" + adapter.getData().size());
    }

    @Override
    public String getOrderType() {
        if (floor == null) {
            return "MISAP";
        } else {
            return floor.getOrderType();
        }
    }
}
