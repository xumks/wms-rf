package com.jdkukarf.ui.activity.workbench.goods;

import android.annotation.SuppressLint;
import android.content.DialogInterface;
import android.content.Intent;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.TextView;

import com.alibaba.fastjson.JSON;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.jakewharton.rxbinding2.widget.RxTextView;
import com.jdkukarf.R;
import com.jdkukarf.global.Constants;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.OwnerDetailResponseEntity;
import com.jdkukarf.model.entity.QueryProductDevelopmentSkuDetailsEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.DevelopmentPartPresenter;
import com.jdkukarf.ui.adapter.Adapter_ReceiveGood_Add;
import com.jdkukarf.view.IDevelopmentPartView;
import com.jdkukarf.widget.CleanEditText;

import org.apache.http.message.BasicNameValuePair;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import butterknife.BindView;
import butterknife.OnClick;
import cn.pedant.SweetAlert.SweetAlertDialog;
import io.reactivex.functions.Consumer;

public class DevelopmentPartActivity extends BaseActivity implements IDevelopmentPartView {

    @BindView(R.id.tv_shipper)
    TextView tv_shipper;
    @BindView(R.id.tv_blindCostCenterName)
    TextView tv_blindCostCenterName;
    @BindView(R.id.tv_blindCostCenterCode)
    TextView tv_blindCostCenterCode;
    @BindView(R.id.ed_shipper)
    CleanEditText ed_shipper;
    @BindView(R.id.btn_shipper)
    Button btn_shipper;
    @BindView(R.id.goods)
    CleanEditText goods;     //商品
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
    private DevelopmentPartPresenter developmentPartPresenter;
    private Double sumCounts = 0.0;
    private String serialNo;//扫描得到到值
    private Map<String, Double> numMap = new HashMap<>();//key:料号+番号、value：qty

    @Override
    protected int initContentView() {
        return R.layout.activity_development_part;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getString(R.string.ReceiveRnDItems));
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
        developmentPartPresenter = new DevelopmentPartPresenter(this);
    }

    @SuppressLint("CheckResult")
    @Override
    protected void setListener() {
        goods.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if ((i == EditorInfo.IME_ACTION_UNSPECIFIED && (keyEvent != null && keyEvent.getKeyCode() == KeyEvent.KEYCODE_ENTER && keyEvent.getAction() == KeyEvent.ACTION_UP))
                        || i == EditorInfo.IME_ACTION_DONE) {
                    serialNo = textView.getText().toString().trim();
                    setAdapterData();
                }
                return true;
            }
        });

        adapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter adapter, View view, int position) {
                adapter.remove(position);
                sumCounts -= Utils.getGoodsQuantity(getGoods());
                numberCounts.setText("" + sumCounts);
            }
        });

        RxTextView.textChanges(ed_shipper)
                .subscribe(new Consumer<CharSequence>() {
                    @Override
                    public void accept(CharSequence charSequence) throws Exception {
                        if (TextUtils.isEmpty(ed_shipper.getText().toString().trim())) {
                            tv_shipper.setText("");
                            tv_blindCostCenterName.setText("");
                            tv_blindCostCenterCode.setText("");
                        }
                    }
                });
    }

    @OnClick({R.id.btn_shipper, R.id.add, R.id.comfireReceive, R.id.comfireGrounding})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.btn_shipper://货主选择
                Utils.start_ActivityForResult(this, NoSingleBlindSelectActivity.class, Constants.SHIPPER_CODE,
                        new BasicNameValuePair("title", getString(R.string.SelectShipper)));
                break;
            case R.id.add://商品确认
                serialNo = goods.getText().toString().trim();
                setAdapterData();
                break;
            case R.id.comfireReceive://确认
                developmentPartPresenter.getRfProductDevelopmentAsn();
                break;
            case R.id.comfireGrounding://上架确认
                developmentPartPresenter.getRfExecPaTaskByTraceID();
                break;
        }
    }

    private void setAdapterData() {
        requestFocus();
        if (TextUtils.isEmpty(getGoods())) {
            showMsg(R.string.ScanOrEnterProductQRCode);
            playErrorSoundPool();
            return;
        }
        if (TextUtils.isEmpty(Utils.getProductCode(getGoods()))) {
            showMsg(R.string.NoPartNumberInSerialNumber);
            playErrorSoundPool();
            return;
        }
        if (Utils.getGoodsQuantity(getGoods()) == 0) {
            showMsg(R.string.QuantityCannotBeZeroInSerialNumber);
            playErrorSoundPool();
            return;
        }
        Double qty = Utils.getGoodsQuantity(getGoods());//计算汇总

        Double num = numMap.get(Utils.getProductCode(getGoods()) + Utils.getModelNo(getGoods()));//获取扫描前汇总数量
        if (num != null) {
            showDialog(num, qty);
        } else {
            developmentPartPresenter.getRfProductDevelopmentSku(qty);
        }
    }

    @Override
    public String getGoods() {
        return serialNo;
    }

    @Override
    public void addAdapterData(String queryOwnerSkuDetails) {
        QueryProductDevelopmentSkuDetailsEntity queryProductDevelopmentSkuDetailsEntity =
                JSON.parseObject(queryOwnerSkuDetails, QueryProductDevelopmentSkuDetailsEntity.class);
        queryProductDevelopmentSkuDetailsEntity.setWorkNo(Utils.getWorkCode(getGoods()));//工单号
        queryProductDevelopmentSkuDetailsEntity.setLotAtt05(Utils.getModelNo(getGoods()));//番号
        queryProductDevelopmentSkuDetailsEntity.setLotAtt06(Utils.getLotNum(getGoods()));//批次号
        queryProductDevelopmentSkuDetailsEntity.setQty(Utils.getGoodsQuantity(getGoods()));//数量
        queryProductDevelopmentSkuDetailsEntity.setTransitionNum(Utils.getTransitionNum(getGoods()));//流水号
        queryProductDevelopmentSkuDetailsEntity.setCostCenterCode(getCostCenterCode());//成本中心编码
        queryProductDevelopmentSkuDetailsEntity.setCostCenterName(getCostCenterName());//成本中心名称

        adapter.addData(queryProductDevelopmentSkuDetailsEntity);
        sumCounts += Utils.getGoodsQuantity(getGoods());
        numberCounts.setText("" + sumCounts);

        if (numMap.get(queryProductDevelopmentSkuDetailsEntity.getSkuCode() + queryProductDevelopmentSkuDetailsEntity.getLotAtt05()) == null) {
            numMap.put(queryProductDevelopmentSkuDetailsEntity.getSkuCode() + queryProductDevelopmentSkuDetailsEntity.getLotAtt05(), queryProductDevelopmentSkuDetailsEntity.getQty());
        } else {
            numMap.put(queryProductDevelopmentSkuDetailsEntity.getSkuCode() + queryProductDevelopmentSkuDetailsEntity.getLotAtt05(), numMap.get(queryProductDevelopmentSkuDetailsEntity.getSkuCode() + queryProductDevelopmentSkuDetailsEntity.getLotAtt05()) + queryProductDevelopmentSkuDetailsEntity.getQty());
        }

        btn_shipper.setEnabled(false);
        ed_shipper.setEnabled(false);
        requestFocus();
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
    public void setViewEnabled(boolean b) {
        goods.setText("");
        ed_shipper.setText("");
        comfireGrounding.setEnabled(!b);
        comfireReceive.setEnabled(b);
        goods.setEnabled(b);
        mRecyclerView.setEnabled(b);
        add.setEnabled(b);
        adapter.setRemove(b);
        adapter.notifyDataSetChanged();
        btn_shipper.setEnabled(b);
        ed_shipper.setEnabled(b);
    }

    @Override
    public String getGrounding() {
        return grounding.getText().toString().trim();
    }

    @Override
    public void cleanData() {
        grounding.setText("");
        location.setText("");
        adapter.setNewData(new ArrayList());
        numberCounts.setText("0");
        setViewEnabled(true);
    }

    public String getCostCenterCode() {
        return tv_blindCostCenterCode.getText().toString().trim();
    }

    public String getCostCenterName() {
        return tv_blindCostCenterName.getText().toString().trim();
    }

    @Override
    public String getOwnerCode() {
        return ed_shipper.getText().toString().trim();
    }

    @Override
    public void requestFocus() {
        goods.postDelayed(new Runnable() {
            @Override
            public void run() {
                goods.clearFocus();
                goods.requestFocus();
            }
        }, 100);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (data != null) {
            switch (requestCode) {
                case Constants.SHIPPER_CODE:
                    OwnerDetailResponseEntity shipper = (OwnerDetailResponseEntity) data.getSerializableExtra("ownerDetail");
                    tv_shipper.setText(shipper.getEbcuNameCn());
                    ed_shipper.setText(shipper.getPmCode());
                    tv_blindCostCenterName.setText(shipper.getCostCenterName());
                    tv_blindCostCenterCode.setText(shipper.getCostCenterCode());
                    requestFocus();
                    break;
            }
        }
    }

    /**
     * @param qty 已经扫描
     * @param num 此次扫描
     */
    private void showDialog(Double qty, Double num) {
        SweetAlertDialog dialog = new SweetAlertDialog(this, SweetAlertDialog.NORMAL_TYPE)
                .setTitleText(getString(R.string.Reminder) + getString(R.string.PartNumber) + Utils.getProductCode(getGoods()) + getString(R.string.SerialNumber) + Utils.getModelNo(getGoods()) + getString(R.string.Scanned2) + qty + R.string.Piece)
                .setCancelText(getString(R.string.cancel))
                .setConfirmText(getString(R.string.strUpgradeDialogContinueBtn))
                .showCancelButton(true)
                .setConfirmClickListener(new SweetAlertDialog.OnSweetClickListener() {
                    @Override
                    public void onClick(final SweetAlertDialog sDialog) {
                        developmentPartPresenter.getRfProductDevelopmentSku(qty + num);
                        sDialog.dismiss();
                    }
                });
        dialog.setOnKeyListener(new DialogInterface.OnKeyListener() {
            @Override
            public boolean onKey(DialogInterface dialog, int keyCode, KeyEvent event) {
                return false;
            }
        });
        dialog.show();
    }
}
