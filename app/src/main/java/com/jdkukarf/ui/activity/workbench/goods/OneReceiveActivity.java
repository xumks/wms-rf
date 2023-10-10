package com.jdkukarf.ui.activity.workbench.goods;

import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.MenuItem;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.TextView;

import com.alibaba.fastjson.JSON;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.jdkukarf.R;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.AdvAsndetailsEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.OneReceivePresent;
import com.jdkukarf.ui.adapter.Adapter_ReceiveGood_Add;
import com.jdkukarf.view.IOneReceiveView;
import com.jdkukarf.widget.CleanEditText;

import java.util.ArrayList;
import java.util.List;

import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import butterknife.BindView;
import butterknife.OnClick;

/**
 * Author: Jimmy Zhou
 * Date:   2019/07/26
 * Description:一步收货详情
 */
public class OneReceiveActivity extends BaseActivity implements IOneReceiveView {

    @BindView(R.id.tv_receiptNo)
    TextView tv_receiptNo;
    @BindView(R.id.serialNumber)
    CleanEditText serialNumber;
    @BindView(R.id.btn_serial)
    Button btn_serial;
    @BindView(R.id.recycleView)
    RecyclerView mRecyclerView;
    @BindView(R.id.ed_numberCounts)
    CleanEditText ed_numberCounts;
    @BindView(R.id.tv_location)
    TextView tv_location;
    @BindView(R.id.ed_grounding)
    CleanEditText ed_grounding;
    @BindView(R.id.btn_confirmNumber)
    Button btn_confirmNumber;
    @BindView(R.id.btn_comfireGrounding)
    Button btn_comfireGrounding;
    @BindView(R.id.btn_query)
    Button btn_query;

    private Adapter_ReceiveGood_Add adapter;
    private LinearLayoutManager layoutManager;
    private OneReceivePresent oneReceivePresent;
    private String body;
    private List<AdvAsndetailsEntity> advAsndetails;
    private AdvAsndetailsEntity advAsn;
    private boolean isFirst = true;
    private List<String> serialList = new ArrayList<>();
    private String parentSkuCode;//父件商品编码

    @Override
    public boolean isPlaySoundPool() {
        return true;
    }

    @Override
    protected int initContentView() {
        return R.layout.activity_one_receive;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getString(R.string.OneStepReceipt));
        btn_comfireGrounding.setEnabled(false);
        adapter = new Adapter_ReceiveGood_Add(this);
        layoutManager = new LinearLayoutManager(this);
        layoutManager.setOrientation(RecyclerView.VERTICAL);
        mRecyclerView.setItemAnimator(new DefaultItemAnimator());
        mRecyclerView.setLayoutManager(layoutManager);
        mRecyclerView.setAdapter(adapter);
    }

    @Override
    protected void initData() {
        oneReceivePresent = new OneReceivePresent(this);
        body = getIntent().getStringExtra("body");
        try {
            tv_receiptNo.setText(getIntent().getStringExtra("deliveryNote"));
            advAsndetails = JSON.parseArray(JSON.parseObject(body).getString("advAsndetailsResponses"), AdvAsndetailsEntity.class);
        } catch (Exception e) {
            showMsg(R.string.FailedToRetrieveData);
            finish();
        }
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
                    setAdapterData();
                }
                return false;
            }
        });
        adapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter adapter, View view, int position) {
                //删除已扫描的序列号
                AdvAsndetailsEntity entity = (AdvAsndetailsEntity) adapter.getItem(position);
                for (AdvAsndetailsEntity item : advAsndetails) {
                    if (entity.getSkuCode().equals(item.getSkuCode())) {
                        item.setScanQty(0);
                    }
                }
                if (!TextUtils.isEmpty(entity.getParentSkuCode())) {
                    parentSkuCode = "";
                }
                for (String s : entity.getSerial()) {
                    serialList.remove(s);
                }
                adapter.remove(position);
                if (adapter.getData().size() == 0) {
                    btn_comfireGrounding.setEnabled(false);
                    isFirst = true;
                }
            }
        });
    }

    @OnClick({R.id.btn_serial, R.id.btn_confirmNumber, R.id.btn_comfireGrounding, R.id.btn_query})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.btn_serial://序列号加入
                setAdapterData();
                break;
            case R.id.btn_confirmNumber://数量确认
                if (advAsn == null) {
                    showMsg(R.string.PleaseScanOrEnterSerialNumber);
                } else if (getNumberCounts() == 0) {
                    showMsg(R.string.PleaseEnterScannedQuantity);
                } else if (getNumberCounts() <= (advAsn.getQty() - advAsn.getScanQty())) {
                    serialList.add(getSerialNumber());
                    if (addAdapterDataScanQty()) {
                        advAsn.setScanQty(getNumberCounts());
                        //新建一个列表存储商品扫描的序列号
                        advAsn.setSerial(new ArrayList<String>());
                        advAsn.getSerial().add(getSerialNumber());
                        adapter.getData().add(0, advAsn);
                        adapter.notifyDataSetChanged();
                    }
                    advAsn = null;
                    serialNumber.setText("");
                    setSerialEnabled(true);
                    setNumberCounts("");
                    requestFocus();
                } else {
                    showMsg(R.string.ScannedQuantityGreaterThanUnreceivedQuantity);
                    setSerialEnabled(true);
                }
                break;
            case R.id.btn_comfireGrounding://上架确认
                oneReceivePresent.getRfConfirmPreReceive();
                break;
            case R.id.btn_query://查看
//                if (adapter.getData().size() == 0) {
//                    showMsg("没有可查看的商品！");
//                    playErrorSoundPool();
//                    return;
//                }
                Utils.start_Activity(this, CaseJoinAndPackagingActivity.class,
                        Utils.getBasicNameValuePair("title", getString(R.string.ViewOneStepReceipt)),
                        Utils.getBasicNameValuePair("item", JSON.toJSONString(advAsndetails)));
                break;
        }
    }

    private boolean addAdapterDataScanQty() {
        for (int i = 0; i < adapter.getData().size(); i++) {
            AdvAsndetailsEntity entity = (AdvAsndetailsEntity) adapter.getData().get(i);
            if (Utils.getProductCode(getSerialNumber()).equals(entity.getSkuCode())) {
                entity.setScanQty(entity.getScanQty() + getNumberCounts());
                entity.getSerial().add(getSerialNumber());
                adapter.notifyItemChanged(i);
                return false;
            }
        }
        return true;
    }

    private void setAdapterData() {
        requestFocus();
        advAsn = null;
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
        for (String s : serialList) {
            if (s.equals(getSerialNumber())) {
                serialNumber.setText("");
                showMsg(R.string.SerialNumberScanned);
                playErrorSoundPool();
                return;
            }
        }
        for (AdvAsndetailsEntity item : advAsndetails) {
            if (Utils.getProductCode(getSerialNumber()).equals(item.getSkuCode())) {
                //对比之前保存的父件编码，需要相同父件编码才能扫描通过
                if (!TextUtils.isEmpty(parentSkuCode) && !parentSkuCode.equals(item.getParentSkuCode())) {
                    showMsg(R.string.ScannedSerialNumberForParentItemOnly + parentSkuCode + R.string._SerialNumber);
                    playErrorSoundPool();
                    return;
                }
                setNumberCounts("" + Utils.getGoodsQuantity(getSerialNumber()));
                requestFocusNumber();
                advAsn = item;
                //如果商品有父件，则保存父件编码，之后扫描的商品只能是相同父件编码才能扫描进去
                if (!TextUtils.isEmpty(item.getParentSkuCode())) {
                    parentSkuCode = item.getParentSkuCode();
                }
                setSerialEnabled(false);
                //扫码之后去请求推荐库位
                if (isFirst) {
                    btn_comfireGrounding.setEnabled(true);
                    oneReceivePresent.getRfPreReceiveGetLoc();
                }
                return;
            }
        }
        showMsg(R.string.ProductNotExists);
        playErrorSoundPool();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            if (btn_comfireGrounding.isEnabled()) {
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
            if (btn_comfireGrounding.isEnabled()) {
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

    public void requestFocusNumber() {
        ed_numberCounts.postDelayed(new Runnable() {
            @Override
            public void run() {
                ed_numberCounts.clearFocus();
                ed_numberCounts.requestFocus();
            }
        }, 100);
    }

    public void setSerialEnabled(boolean b) {
        serialNumber.setEnabled(b);
        btn_serial.setEnabled(b);
    }

    public void setNumberCounts(String num) {
        ed_numberCounts.setText(num.replace(".0", ""));
    }

    @Override
    public String getSerialNumber() {
        return serialNumber.getText().toString().trim();
    }

    @Override
    public String getToLoc() {
        return ed_grounding.getText().toString().trim();
    }

    @Override
    public String getAsnNo() {
        return JSON.parseObject(body).getString("asnNo");
    }

    @Override
    public String getOwnerCode() {
        return JSON.parseObject(body).getString("ownerCode");
    }

    @Override
    public List<Object> getAdapterData() {
        return adapter.getData();
    }

    @Override
    public void setLocCode(String locCode) {
        isFirst = false;
        tv_location.setText(locCode);
    }

    @Override
    public void cleanView() {
        serialNumber.setText("");
        adapter.getData().clear();
        adapter.notifyDataSetChanged();
        ed_numberCounts.setText("");
        tv_location.setText("");
        ed_grounding.setText("");
        isFirst = true;
        parentSkuCode = "";
        btn_comfireGrounding.setEnabled(false);

        showMsg(R.string.PutawayConfirmationSuccessful);
    }

    public double getNumberCounts() {
        try {
            return Double.parseDouble(ed_numberCounts.getText().toString().trim());
        } catch (Exception e) {
            return 0;
        }
    }
}
