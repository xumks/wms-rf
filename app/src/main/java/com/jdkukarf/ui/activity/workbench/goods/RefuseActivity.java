package com.jdkukarf.ui.activity.workbench.goods;

import android.annotation.SuppressLint;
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
import com.jdkukarf.model.entity.AdvAsndetailsEntity;
import com.jdkukarf.model.entity.ItemEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.RefusePresenter;
import com.jdkukarf.ui.adapter.Adapter_ReceiveGood_Add;
import com.jdkukarf.view.IRefuseView;
import com.jdkukarf.widget.CleanEditText;
import com.jdkukarf.widget.ListSelectDialog;

import java.util.List;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import butterknife.BindView;
import butterknife.OnClick;

/**
 * Author: Jimmy Zhou
 * Date:   2019/07/26
 * Description:箱号拒收
 */
public class RefuseActivity extends BaseActivity implements IRefuseView {

    @BindView(R.id.tv_receiptNo)
    TextView tv_receiptNo;
    @BindView(R.id.serialNumber)
    CleanEditText serialNumber;
    @BindView(R.id.btn_serial)
    Button btn_serial;
    @BindView(R.id.ed_case)
    TextView ed_case;
    @BindView(R.id.ed_number)
    TextView ed_number;
    @BindView(R.id.recycleView)
    RecyclerView mRecyclerView;
    @BindView(R.id.tv_reason)
    TextView tv_reason;
    @BindView(R.id.btn_refuse)
    Button btn_refuse;
    private Adapter_ReceiveGood_Add adapter;
    private RefusePresenter refusePresenter;

    private String body;
    private List<AdvAsndetailsEntity> advAsndetails;
    private double number = 0;
    private List<ItemEntity> itemEntityList;

    @Override
    public boolean isPlaySoundPool() {
        return true;
    }

    @Override
    protected int initContentView() {
        return R.layout.activity_refuse;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getString(R.string.WholeBoxRejected));

        adapter = new Adapter_ReceiveGood_Add(this);
        mRecyclerView.setAdapter(adapter);
        mRecyclerView.setLayoutManager(new GridLayoutManager(this, 1));
    }

    @Override
    protected void initData() {
        refusePresenter = new RefusePresenter(this);
        refusePresenter.getWMSRF_RC_QuerySelectBox();
        body = getIntent().getStringExtra("body");
        try {
            tv_receiptNo.setText(getIntent().getStringExtra("deliveryNote"));
            advAsndetails = JSON.parseArray(JSON.parseObject(body).getString("advAsndetailsResponses"), AdvAsndetailsEntity.class);

            setCaseAndNumber(0);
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
                        showMsg(R.string.PleaseScanOrEnterBoxNumber);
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
                AdvAsndetailsEntity item = (AdvAsndetailsEntity) adapter.getItem(position);
                adapter.remove(position);
                setCaseAndNumber(-Utils.getGoodsQuantity(item.getQcCode()));
            }
        });
    }

    @OnClick({R.id.btn_serial, R.id.btn_refuse, R.id.tv_reason})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.btn_serial://箱号确认
                setAdapterData();
                break;
            case R.id.btn_refuse://拒收
                refusePresenter.getRfRemovePreReceive();
                break;
            case R.id.tv_reason:
                showListSelectDialog();
                break;
        }
    }

    public void showListSelectDialog() {
        final ListSelectDialog dialog = new ListSelectDialog(this, getString(R.string.RejectionReason), itemEntityList);
        dialog.setCanceledOnTouchOutside(false);
        dialog.setItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                tv_reason.setText(itemEntityList.get(position).getName());
                dialog.dismiss();
            }
        });
        dialog.show();
    }

    public void setAdapterData() {
        requestFocus();
        if (TextUtils.isEmpty(getSerialNumber())) {
            showMsg(R.string.scanOrEnterBoxNumberFirst);
            playErrorSoundPool();
            return;
        }
        if (TextUtils.isEmpty(Utils.getSerialNum(getSerialNumber()))) {
            showMsg(R.string.incorrectBoxNumberEntered);
            playErrorSoundPool();
            return;
        }
        for (Object item : adapter.getData()) {
            if (item instanceof AdvAsndetailsEntity) {
                if (getSerialNumber().equals(((AdvAsndetailsEntity) item).getQcCode())) {
                    showMsg(R.string.BoxNumberAlreadyExistsInList);
                    playErrorSoundPool();
                    return;
                }
            }
        }
        for (AdvAsndetailsEntity item : advAsndetails) {
            if (getSerialNumber().equals(item.getQcCode())) {
                adapter.addData(item);
                setCaseAndNumber(Utils.getGoodsQuantity(item.getQcCode()));
                return;
            }
        }
        //您扫描的箱号不存在
        adapter.addData(new AdvAsndetailsEntity(getSerialNumber(), Utils.getProductCode(getSerialNumber()),
                Utils.getGoodsQuantity(getSerialNumber()), Utils.getGoodsQuantity(getSerialNumber()), true, ""));
        setCaseAndNumber(Utils.getGoodsQuantity(getSerialNumber()));
    }

    @SuppressLint("SetTextI18n")
    private void setCaseAndNumber(double scanNumber) {
        ed_case.setText("" + adapter.getData().size());
        number += scanNumber;
        ed_number.setText("" + number);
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
    public String getSerialNumber() {
        return serialNumber.getText().toString().trim();
    }

    @Override
    public String getAsnNo() {
        return JSON.parseObject(body).getString("asnNo");
    }

    @Override
    public String getRemark() {
        return tv_reason.getText().toString().trim();
    }

    @Override
    public List<Object> getAdapterData() {
        return adapter.getData();
    }

    @Override
    public void setItemData(List<ItemEntity> rfSeleteDetail_response) {
        itemEntityList = rfSeleteDetail_response;
        if (itemEntityList == null || itemEntityList.size() == 0) {
            showMsg(R.string.FailedToGetRejectionReason);
            finish();
        }
    }

    @Override
    public void refuseSuccessfully() {
        Utils.start_Activity(this, ReceivableInAdvanceActivity.class,
                Utils.getBasicNameValuePair("title", getString(R.string.AdvancePayment)));
        showMsg(R.string.WholeBoxRejectedSuccessfully);
    }

}
