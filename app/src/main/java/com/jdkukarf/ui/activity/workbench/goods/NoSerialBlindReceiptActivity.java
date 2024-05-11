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
    @BindView(R.id.receiveQty)
    CleanEditText receiveQty;     //收货数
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
    // 仓库级配置是否校验收货数量 N不校验,Y校验
    private String checkReceiveQty;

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
        // 收货数默认不可编辑
        disableReceiveQty();
    }
    /*
     * 收货数不可编辑
     */
    private void disableReceiveQty() {
        // 收货数默认不可编辑
        receiveQty.setEnabled(false);
        // 设置背景色
        receiveQty.setBackground(getResources().getDrawable(R.drawable.gray_button_background));
        // 清空输入框
        receiveQty.setText("");
        // 确认收货按钮启用
        comfireReceive.setEnabled(true);
        // 清空序列号
        serialNumber.setText("");
        // 光标移动到扫描序列号框
        requestFocus();
    }
    /*
     * 收货数可编辑
     */
    private void enableReceiveQty() {
        // 收货数可编辑
        receiveQty.setEnabled(true);
        // 设置背景色
        receiveQty.setBackground(null);
        // 确认收货按钮启用
        comfireReceive.setEnabled(false);
        receiveQty.clearFocus();
        // 光标移动到收货数输入框
        receiveQty.requestFocus();
    }

    @Override
    protected void setListener() {
        serialNumber.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if ((i == EditorInfo.IME_ACTION_UNSPECIFIED && (keyEvent != null && keyEvent.getKeyCode() == KeyEvent.KEYCODE_ENTER && keyEvent.getAction() == KeyEvent.ACTION_UP))
                        || i == EditorInfo.IME_ACTION_DONE) {
                    serialNo = textView.getText().toString().trim();
                    // 收货数每次扫描条码都置空
                    receiveQty.setText("");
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
//        requestFocus();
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
        // 如果仓库级配置是否校验收货数量为空,查询接口获取配置
        if (checkReceiveQty == null) {
            // 查询仓库级收货数确认校验控制参考,并走后面的扫描逻辑
            noSerialBlindReceiptPresent.getCheckReceiveQtyParameter();
        } else {
           // 收货数确认
            if (checkReceiveQty.equals("Y")) {
                // 校验收货数
                String receiveQty = getReceiveQty();
                if (TextUtils.isEmpty(receiveQty)) {
                    // 如果条码中存在数量,则将数量带入到收货数量中
                    if (Utils.getGoodsQuantity(getSerialNumber()) > 0) {
                        setReceiveQty(Utils.getGoodsQuantity(getSerialNumber()).intValue() + "");
                    }
                    // 收货数可编辑
                    enableReceiveQty();
                } else {
                    Double qty = Double.valueOf(receiveQty);

                    if (qtyMap.get(Utils.getWorkCode(getSerialNumber())) != null) {
                        qty = qty + qtyMap.get(Utils.getWorkCode(getSerialNumber()));
                    }

                    noSerialBlindReceiptPresent.getRfQuerySkuByOwnerSku(qty);
                }
            } else {
                Double qty = Utils.getGoodsQuantity(getSerialNumber());//计算汇总
                // 如果条码中没有获取到商品数量,则默认为1
                if (qty == 0) {
                    qty = 1D;
                }

                if (qtyMap.get(Utils.getWorkCode(getSerialNumber())) != null) {
                    qty = qty + qtyMap.get(Utils.getWorkCode(getSerialNumber()));
                }

                noSerialBlindReceiptPresent.getRfQuerySkuByOwnerSku(qty);
            }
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
    // 获取收货数
    public String getReceiveQty() {
        return receiveQty.getText().toString().trim();
    }
    // 设置收货数
    public void setReceiveQty(String qty) {
        receiveQty.setText(qty);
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
        // 仓库下开启了收货数校验,数量不从序列号里面截取
        if ("Y".equals(checkReceiveQty)) {
            queryOwnerSkuDetailsEntity.setQty(Double.valueOf(getReceiveQty()));
        } else {
            Double qty = Utils.getGoodsQuantity(getSerialNumber());
            // 如果条码中获取不到商品数量,则默认为1
            if (qty == 0) {
                qty = 1D;
            }
            queryOwnerSkuDetailsEntity.setQty(qty);//数量

        }
        queryOwnerSkuDetailsEntity.setTransitionNum(Utils.getTransitionNum(getSerialNumber()));//流水号

        adapter.addData(queryOwnerSkuDetailsEntity);
        sumCounts += queryOwnerSkuDetailsEntity.getQty();
        numberCounts.setText("" + sumCounts);

        transitionNumMap.put(queryOwnerSkuDetailsEntity.getWorkNo() + queryOwnerSkuDetailsEntity.getTransitionNum(), queryOwnerSkuDetailsEntity.getWorkNo());

        if (qtyMap.get(queryOwnerSkuDetailsEntity.getWorkNo()) == null) {
            qtyMap.put(queryOwnerSkuDetailsEntity.getWorkNo(), queryOwnerSkuDetailsEntity.getQty());
        } else {
            qtyMap.put(queryOwnerSkuDetailsEntity.getWorkNo(), qtyMap.get(queryOwnerSkuDetailsEntity.getWorkNo()) + queryOwnerSkuDetailsEntity.getQty());
        }
        // 收货数不可编辑
        disableReceiveQty();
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

    @Override
    public void checkReceiveQtyAndAddAdapterData(String checkReceiveQtyParameter) {
        if (TextUtils.isEmpty(checkReceiveQtyParameter)) {
            checkReceiveQty = "N";
        } else {
            checkReceiveQty = checkReceiveQtyParameter;
        }
        setAdapterData();
    }
}
