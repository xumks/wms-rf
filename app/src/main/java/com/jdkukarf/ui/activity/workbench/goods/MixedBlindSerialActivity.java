package com.jdkukarf.ui.activity.workbench.goods;

import android.annotation.SuppressLint;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.jakewharton.rxbinding2.view.RxView;
import com.jdkukarf.R;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.AsnHeardResponseEntity;
import com.jdkukarf.model.entity.SerialDetailEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.MixedBlindSerialPresenter;
import com.jdkukarf.ui.adapter.Adapter_ReceiveGood_Add;
import com.jdkukarf.view.IMixedBlindSerialView;
import com.jdkukarf.widget.CleanEditText;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import butterknife.BindView;
import io.reactivex.functions.Consumer;

/**
 * Author: Jimmy Zhou
 * Date:   2019/01/11
 * Description:混合盲收--有单收货--序列号加入（删除）或混合盲收
 */
public class MixedBlindSerialActivity extends BaseActivity implements IMixedBlindSerialView {

    @BindView(R.id.ed_identificationPallet)
    CleanEditText ed_identificationPallet;
    @BindView(R.id.ll_identificationPallet)
    LinearLayout ll_identificationPallet;
    @BindView(R.id.ll_receiptNo)
    LinearLayout ll_receiptNo;
    @BindView(R.id.tv_receiptNo)
    TextView tv_receiptNo;
    @BindView(R.id.ll_palletNo)
    LinearLayout ll_palletNo;
    @BindView(R.id.tv_palletNo)
    TextView tv_palletNo;
    @BindView(R.id.ed_serialNunber)
    CleanEditText ed_serialNunber;
    @BindView(R.id.btn_serial)
    Button btn_serial;
    @BindView(R.id.cb_serialRemove)
    CheckBox cb_serialRemove;
    @BindView(R.id.recyclerview)
    RecyclerView mRecyclerView;
    @BindView(R.id.tv_numberHit)
    TextView tv_numberHit;
    @BindView(R.id.tv_newNumber)
    TextView tv_newNumber;
    @BindView(R.id.btn_complete)
    Button btn_complete;
    @BindView(R.id.btn_confirm)
    Button btn_confirm;

    private AsnHeardResponseEntity asnHeardResponse;
    private MixedBlindSerialPresenter mixedBlindSerialPresenter;
    private Adapter_ReceiveGood_Add adapter;

    private String type;

    @Override
    protected int initContentView() {
        return R.layout.activity_mixed_blind_serial;
    }

    @Override
    protected void initView() {
        if ("serialAdd".equals(getSerialStatus())) {
            setToolBarTitle(getString(R.string.num_add));
            ll_identificationPallet.setVisibility(View.VISIBLE);
        } else if ("serialDelete".equals(getSerialStatus())) {
            setToolBarTitle(getString(R.string.DeleteSerialNumber));
            tv_numberHit.setText(getString(R.string.ExcludeQuantity));
            ll_receiptNo.setVisibility(View.GONE);
            ll_palletNo.setVisibility(View.GONE);
        } else {
            setToolBarTitle(getString(R.string.MixedBlindReceive));
            cb_serialRemove.setVisibility(View.VISIBLE);
            tv_numberHit.setText(getString(R.string.PalletQuantity));
        }
        adapter = new Adapter_ReceiveGood_Add(this);
        mRecyclerView.setAdapter(adapter);
        GridLayoutManager layoutManager = new GridLayoutManager(this, 1);
//        layoutManager.setOrientation(LinearLayoutManager.HORIZONTAL);//设置左右划
        mRecyclerView.setLayoutManager(layoutManager);
    }

    @Override
    protected void initData() {
        mixedBlindSerialPresenter = new MixedBlindSerialPresenter(this);
        asnHeardResponse = (AsnHeardResponseEntity) getIntent().getSerializableExtra("item");
        type = getIntent().getStringExtra("type");
        tv_receiptNo.setText(asnHeardResponse.getAsnNo());
        if ("serialAdd".equals(getSerialStatus())) {

        } else if ("serialDelete".equals(getSerialStatus())) {

        } else {
            tv_palletNo.setText(getTraceId());
        }
    }

    @SuppressLint("CheckResult")
    @Override
    protected void setListener() {
        //序列号
        ed_identificationPallet.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    mixedBlindSerialPresenter.getWMSRF_RC_QuerytraceIdByAsnNoAndSerialNo();
                }
                return false;
            }
        });
        ed_serialNunber.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    setAdapterData();
                }
                return false;
            }
        });
        ed_identificationPallet.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View view, boolean b) {
                if (!b) {
                    mixedBlindSerialPresenter.getWMSRF_RC_QuerytraceIdByAsnNoAndSerialNo();
                }
            }
        });
        RxView.clicks(btn_serial)
                .throttleFirst(1, TimeUnit.SECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        setAdapterData();
                    }
                });
        adapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter adapter, View view, int position) {
                adapter.remove(position);
                tv_newNumber.setText("" + adapter.getData().size());
            }
        });
        RxView.clicks(btn_complete)
                .throttleFirst(1, TimeUnit.SECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        if ("serialAdd".equals(getSerialStatus())) {
                            mixedBlindSerialPresenter.getRfAddSerialByAsnNoAndSerialNo();
                        } else if ("serialDelete".equals(getSerialStatus())) {
                            mixedBlindSerialPresenter.getRfRemoveSerialByAsnNoAndSerialNo();
                        } else {
                            mixedBlindSerialPresenter.getRfCreateSerialByAsnNoAndSerialNo();
                        }

                    }
                });
        RxView.clicks(btn_confirm)
                .throttleFirst(1, TimeUnit.SECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        mixedBlindSerialPresenter.getRfReceiveByAsnNo();
                    }
                });
    }

    private void setAdapterData() {
        ed_serialNunber.postDelayed(new Runnable() {
            @Override
            public void run() {
                ed_serialNunber.clearFocus();
                ed_serialNunber.requestFocus();
            }
        }, 200);
        if (TextUtils.isEmpty(getSerialNo())) {
            showMsg(R.string.PleaseScanOrEnterSerialNumber);
            return;
        }
        if (cb_serialRemove.isChecked()) {
            for (int i = 0; i < adapter.getData().size(); i++) {
                if (adapter.getData().get(i) instanceof SerialDetailEntity) {
                    if (Utils.getSerialNum(ed_serialNunber.getText().toString().trim())
                            .equals(((SerialDetailEntity) adapter.getData().get(i)).getSerialNo())) {
                        adapter.remove(i);
                        ed_serialNunber.setText("");
                        tv_newNumber.setText("" + adapter.getData().size());
                        return;
                    }
                }
            }
            showMsg(R.string.SerialNumberNotAddedToList);
        } else {
            for (Object item : adapter.getData()) {
                if (item instanceof SerialDetailEntity) {
                    if (Utils.getSerialNum(getSerialNo())
                            .equals(((SerialDetailEntity) item).getSerialNo())) {
                        showMsg(R.string.SerialNumberExistsInList);
                        return;
                    }
                }
            }
            mixedBlindSerialPresenter.getWMSRF_RC_QuerySerialByAsnNoAndSerialNo();
        }
    }

    @Override
    public String getAsnNo() {
        return asnHeardResponse.getAsnNo();
    }

    @Override
    public String getOwnerCode() {
        return asnHeardResponse.getOwnerCode();
    }

    @Override
    public String getTraceId() {
        if (TextUtils.isEmpty(tv_palletNo.getText().toString().trim())) {
            return getIntent().getStringExtra("traceId");
        } else {
            return tv_palletNo.getText().toString().trim();
        }
    }

    @Override
    public String getSkuCode() {
        return getIntent().getStringExtra("skuCode");
    }

    @Override
    public String getSerialNo() {
        return ed_serialNunber.getText().toString().trim();
    }

    @Override
    public String getPallet() {
        return ed_identificationPallet.getText().toString().trim();
    }

    @Override
    public String getSerialStatus() {
        return getIntent().getStringExtra("status");
    }

    @Override
    public List<Object> getAdapterData() {
        return adapter.getData();
    }

    @Override
    public void cleanViewSelectTraceId(String traceId) {
        if (!TextUtils.isEmpty(traceId)) {
            tv_palletNo.setText(traceId);
        }
        adapter.setNewData(new ArrayList());
        ed_serialNunber.setText("");
        tv_newNumber.setText("");
    }

    @Override
    public void setTraceId(String traceId) {
        tv_palletNo.setText(traceId);
    }

    @Override
    public void addAdapterData(SerialDetailEntity serialDetail) {
        serialDetail.setOwnerCode(getOwnerCode());
        serialDetail.setModelNo(Utils.getModelNo(getSerialNo()));
        adapter.addData(serialDetail);
        ed_serialNunber.setText("");
        tv_newNumber.setText("" + adapter.getData().size());
    }

    @Override
    public void startMixedBlindHome() {
        Utils.start_Activity(this, MixedBlindHomeActivity.class);
        showMsg(R.string.ReceiveSuccess);
    }

    @Override
    public String getType() {
        return type;
    }
}
