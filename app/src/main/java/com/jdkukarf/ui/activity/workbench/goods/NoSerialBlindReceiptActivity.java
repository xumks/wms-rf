package com.jdkukarf.ui.activity.workbench.goods;

import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.TextView;

import com.alibaba.fastjson.JSON;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.jdkukarf.R;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.QueryOwnerSkuDetailsEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.NoSerialBlindReceiptPresent;
import com.jdkukarf.ui.adapter.Adapter_ReceiveGood_Add;
import com.jdkukarf.view.INoSerialBlindReceiptView;
import com.jdkukarf.widget.CleanEditText;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import butterknife.BindView;
import butterknife.OnClick;

/**
 * Author: Jimmy Zhou
 * Date:   2019/05/15
 * Description:非序列号盲收详情
 */
public class NoSerialBlindReceiptActivity extends BaseActivity implements INoSerialBlindReceiptView {

    @BindView(R.id.serialNumber)
    CleanEditText serialNumber;     //序列号
    @BindView(R.id.recycleView)
    RecyclerView mRecyclerView;
    @BindView(R.id.grounding)
    CleanEditText grounding;        //上架库位
    @BindView(R.id.location)
    TextView location;              //推荐库位
    @BindView(R.id.add)
    Button add;                     //序列号添加按钮
    @BindView(R.id.comfireReceive)
    Button comfireReceive;          //确认收货
    @BindView(R.id.comfireGrounding)
    Button comfireGrounding;        //确认上架
    @BindView(R.id.numberCounts)
    TextView numberCounts;           //件数

    private Adapter_ReceiveGood_Add adapter;
    private LinearLayoutManager layoutManager;
    private NoSerialBlindReceiptPresent noSerialBlindReceiptPresent;
    private Double sumCounts = 0.0;
    private String serialNo;//扫描得到到值
    private Map<String, Double> qtyMap = new HashMap<>();//key:工单号、value：qty
    private Map<String, String> transitionNumMap = new HashMap<>();//key:工单号+流水单号、value：工单号

    @Override
    public boolean isPlaySoundPool() {
        return true;
    }

    @Override
    protected int initContentView() {
        return R.layout.activity_no_serial_blind_receipt_detail;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getString(R.string.NonSerialBlindReceipt));
        comfireGrounding.setEnabled(false);
        adapter = new Adapter_ReceiveGood_Add(this);
        layoutManager = new LinearLayoutManager(this);
        layoutManager.setOrientation(RecyclerView.VERTICAL);
        mRecyclerView.setItemAnimator(new DefaultItemAnimator());
        mRecyclerView.setLayoutManager(layoutManager);
        mRecyclerView.setAdapter(adapter);

        serialNumber.postDelayed(new Runnable() {
            @Override
            public void run() {
                serialNumber.clearFocus();
                serialNumber.requestFocus();
            }
        }, 200);
    }

    @Override
    protected void initData() {
        noSerialBlindReceiptPresent = new NoSerialBlindReceiptPresent(this);
    }

    @Override
    protected void setListener() {
        serialNumber.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if ((i == EditorInfo.IME_ACTION_UNSPECIFIED && (keyEvent != null && keyEvent.getKeyCode() == KeyEvent.KEYCODE_ENTER && keyEvent.getAction() == KeyEvent.ACTION_UP))
                        || i == EditorInfo.IME_ACTION_DONE) {
                    serialNo = textView.getText().toString().trim();
                    serialNumber.setText("");
                    setAdapterData();
                }
                return true;
            }
        });
        adapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter adapter, View view, int position) {
                adapter.remove(position);
                sumCounts -= Utils.getGoodsQuantity(getSerialNumber());
                numberCounts.setText("" + sumCounts);
            }
        });
    }

    @OnClick({R.id.add, R.id.comfireReceive, R.id.comfireGrounding})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.add://序列号加入
                serialNo = serialNumber.getText().toString().trim();
                setAdapterData();
                break;
            case R.id.comfireReceive://确认
                noSerialBlindReceiptPresent.getRfSkuReceiveAsn();
                break;
            case R.id.comfireGrounding://上架确认
                noSerialBlindReceiptPresent.getRfExecPaTaskByTraceID();
                break;
        }
    }

    private void setAdapterData() {
        requestFocus();
        if (TextUtils.isEmpty(getSerialNumber())) {
            showMsg(R.string.PleaseScanOrEnterSerialNumber);
            playErrorSoundPool();
            return;
        }
        if (TextUtils.isEmpty(Utils.getWorkCode(getSerialNumber()))) {
            showMsg(R.string.NoWorkOrderInSerial);
            playErrorSoundPool();
            return;
        }
        if (Utils.getGoodsQuantity(getSerialNumber()) == 0) {
            showMsg(R.string.QuantityCannotBeZeroInSerialNumber);
            playErrorSoundPool();
            return;
        }
        Double qty = Utils.getGoodsQuantity(getSerialNumber());//计算汇总

        //工单号、流水单号一样的情况
        if (transitionNumMap.get(Utils.getWorkCode(getSerialNumber()) + Utils.getTransitionNum(getSerialNumber())) != null) {
            showMsg(R.string.SerialNumberExistsInList);
            return;
        }

        if (qtyMap.get(Utils.getWorkCode(getSerialNumber())) != null) {
            qty = qty + qtyMap.get(Utils.getWorkCode(getSerialNumber()));
        }

        noSerialBlindReceiptPresent.getRfQuerySkuByOwnerSku(qty);
    }

    @Override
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
    public String getSerialNumber() {
//        return Utils.getNewInput(getApplication(), serialNo);
        return serialNo;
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
    public void addAdapterData(String queryOwnerSkuDetails) {
        QueryOwnerSkuDetailsEntity queryOwnerSkuDetailsEntity =
                JSON.parseObject(queryOwnerSkuDetails, QueryOwnerSkuDetailsEntity.class);
        if (TextUtils.isEmpty(queryOwnerSkuDetailsEntity.getWorkNo())) {
            queryOwnerSkuDetailsEntity.setWorkNo(Utils.getWorkCode(getSerialNumber()));//工单号
        }

        //工单号、流水单号一样的情况
        if (transitionNumMap.get(queryOwnerSkuDetailsEntity.getWorkNo() + Utils.getTransitionNum(getSerialNumber())) != null) {
            showMsg(R.string.SerialNumberExistsInList);
            return;
        }

        queryOwnerSkuDetailsEntity.setLotAtt05(Utils.getModelNo(getSerialNumber()));//番号
        queryOwnerSkuDetailsEntity.setLotAtt06(Utils.getLotNum(getSerialNumber()));//批次号
        queryOwnerSkuDetailsEntity.setQty(Utils.getGoodsQuantity(getSerialNumber()));//数量
        queryOwnerSkuDetailsEntity.setTransitionNum(Utils.getTransitionNum(getSerialNumber()));//流水号

        adapter.addData(queryOwnerSkuDetailsEntity);
        sumCounts += Utils.getGoodsQuantity(getSerialNumber());
        numberCounts.setText("" + sumCounts);

        transitionNumMap.put(queryOwnerSkuDetailsEntity.getWorkNo() + queryOwnerSkuDetailsEntity.getTransitionNum(), queryOwnerSkuDetailsEntity.getWorkNo());

        if (qtyMap.get(queryOwnerSkuDetailsEntity.getWorkNo()) == null) {
            qtyMap.put(queryOwnerSkuDetailsEntity.getWorkNo(), queryOwnerSkuDetailsEntity.getQty());
        } else {
            qtyMap.put(queryOwnerSkuDetailsEntity.getWorkNo(), qtyMap.get(queryOwnerSkuDetailsEntity.getWorkNo()) + queryOwnerSkuDetailsEntity.getQty());
        }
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

    @Override
    public void resetQtyMap(){
        qtyMap = new HashMap<>();
    }
}
