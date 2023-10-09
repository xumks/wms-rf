package com.jdkukarf.ui.activity.workbench.delivery;

import android.annotation.SuppressLint;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.MenuItem;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.jakewharton.rxbinding2.view.RxView;
import com.jdkukarf.R;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.RfScanBlindShipsEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.DeliverBlindDetailPresenter;
import com.jdkukarf.ui.adapter.Adapter_ReceiveGood_Add;
import com.jdkukarf.view.IDeliverBlindDetailView;
import com.jdkukarf.widget.CleanEditText;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import butterknife.BindView;
import cn.pedant.SweetAlert.SweetAlertDialog;
import io.reactivex.functions.Consumer;

/**
 * Author: Jimmy Zhou
 * Date:   2019/03/29
 * Description:盲发
 */
public class DeliverBlindDetailActivity extends BaseActivity implements IDeliverBlindDetailView {

    @BindView(R.id.ed_serialNunber)
    CleanEditText ed_serialNunber;
    @BindView(R.id.btn_serial)
    Button btn_serial;
    @BindView(R.id.cb_serialRemove)
    CheckBox cb_serialRemove;
    @BindView(R.id.recyclerview)
    RecyclerView mRecyclerView;
    @BindView(R.id.tv_serialNumber)
    TextView tv_serialNumber;
    @BindView(R.id.btn_confirm)
    Button btn_confirm;

    private DeliverBlindDetailPresenter deliverBlindDetail;
    private Adapter_ReceiveGood_Add adapter;
    private String LogisticNo = ""; //物流单号
    private Map<String, Integer> serialMap = new HashMap<>();

    private String serialNo;//扫描得到到值

    @Override
    public boolean isPlaySoundPool() {
        return true;
    }

    @Override
    protected int initContentView() {
        return R.layout.activity_deliver_blind_detail;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getString(R.string.BlindShipDetail));
        adapter = new Adapter_ReceiveGood_Add(this);
        mRecyclerView.setAdapter(adapter);
        GridLayoutManager layoutManager = new GridLayoutManager(this, 1);
//        layoutManager.setOrientation(LinearLayoutManager.HORIZONTAL);//设置左右划
        mRecyclerView.setLayoutManager(layoutManager);
    }

    @Override
    protected void initData() {
        deliverBlindDetail = new DeliverBlindDetailPresenter(this);
    }

    @SuppressLint("CheckResult")
    @Override
    protected void setListener() {
        ed_serialNunber.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if ((i == EditorInfo.IME_ACTION_UNSPECIFIED && (keyEvent != null && keyEvent.getKeyCode() == KeyEvent.KEYCODE_ENTER && keyEvent.getAction() == KeyEvent.ACTION_UP))
                        || i == EditorInfo.IME_ACTION_DONE) {
                    serialNo = textView.getText().toString().trim();
                    ed_serialNunber.setText("");
                    setAdapterData();
                }
                return true;
            }
        });
        RxView.clicks(btn_serial)
                .throttleFirst(1, TimeUnit.SECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        serialNo = ed_serialNunber.getText().toString().trim();
                        setAdapterData();
                    }
                });
        adapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter adapter, View view, int position) {
                try {
                    deliverBlindDetail.RfScanCancelBlindShips(((RfScanBlindShipsEntity) adapter.getData().get(position)).getSerialNo(),((RfScanBlindShipsEntity) adapter.getData().get(position)).getOwnerCode());
//                    adapter.remove(position);
//                    tv_serialNumber.setText("" + adapter.getData().size());
                } catch (Exception e) {
                    showMsg(R.string.DataDeletionException);
                }
            }
        });
        RxView.clicks(btn_confirm)
                .throttleFirst(1, TimeUnit.SECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        new SweetAlertDialog(DeliverBlindDetailActivity.this, SweetAlertDialog.WARNING_TYPE)
                                .setTitleText(getString(R.string.ConfirmDelivery))
                                .setCancelText(getString(R.string.Cancel))
                                .setConfirmText(getString(R.string.confirm))
                                .showCancelButton(true)
                                .setConfirmClickListener(new SweetAlertDialog.OnSweetClickListener() {
                                    @Override
                                    public void onClick(final SweetAlertDialog sDialog) {
                                        deliverBlindDetail.getRfBlindShips();
                                        sDialog.dismiss();
                                    }
                                })
                                .show();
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
        if (TextUtils.isEmpty(getSerialNunber())) {
            showMsg(R.string.PleaseScanOrEnterSerialNumber);
            playErrorSoundPool();
            return;
        }
        if (cb_serialRemove.isChecked()) {
            if (serialMap.get(Utils.getSerialNum(getSerialNunber()))!=null) {
                deliverBlindDetail.RfScanCancelBlindShips(Utils.getSerialNum(getSerialNunber()),"");
            }else{
                showMsg(R.string.SerialNumberNotAddedToList);
                playErrorSoundPool();
                return;
            }
//            removeAdapterData();
        } else {
            if (serialMap.get(Utils.getSerialNum(getSerialNunber())) != null) {
                showMsg(R.string.SerialNumberExistsInList);
                playErrorSoundPool();
                return;
            }
            deliverBlindDetail.getRfScanBlindShips();
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            showDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            showDialog();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    private void showDialog() {
        new SweetAlertDialog(this, SweetAlertDialog.WARNING_TYPE)
                .setTitleText(getString(R.string.ConfirmExitBlindShip))
                .setCancelText(getString(R.string.cancel))
                .setConfirmText(getString(R.string.confirm))
                .showCancelButton(true)
                .setConfirmClickListener(new SweetAlertDialog.OnSweetClickListener() {
                    @Override
                    public void onClick(final SweetAlertDialog sDialog) {
                        finish();
                    }
                })
                .show();
    }

    @Override
    public String getLogisticNo() {
        return LogisticNo;
    }

    @Override
    public String getHearderRequest() {
        return getIntent().getStringExtra("hearderRequest");
    }

    @Override
    public String getSerialNunber() {
        return serialNo;
    }

    @Override
    public List<Object> getAdapterData() {
        return adapter.getData();
    }

    @Override
    public void addAdapterData(RfScanBlindShipsEntity rfScanBlindShipsEntity) {
        serialMap.put(rfScanBlindShipsEntity.getSerialNo(), adapter.getData().size());

        this.LogisticNo = rfScanBlindShipsEntity.getLogisticNo();
        rfScanBlindShipsEntity.setSkuCode(Utils.getProductCode(getSerialNunber()));
        rfScanBlindShipsEntity.setModelNo(Utils.getModelNo(getSerialNunber()));
        rfScanBlindShipsEntity.setLotNum(Utils.getLotNum(getSerialNunber()));
        adapter.addData(rfScanBlindShipsEntity);
        tv_serialNumber.setText("" + adapter.getData().size());
        playSuccessfulSoundPool();

    }

    @Override
    public void removeAdapterData(String serialNo) {
        for (int i = 0; i < adapter.getData().size(); i++) {
            if (adapter.getData().get(i) instanceof RfScanBlindShipsEntity) {
                if (serialNo.equals(((RfScanBlindShipsEntity) adapter.getData().get(i)).getSerialNo())) {
                    adapter.remove(i);
                    ed_serialNunber.setText("");
                    tv_serialNumber.setText("" + adapter.getData().size());

                    serialMap.remove(serialNo);
                    return;
                }
            }
        }
        showMsg(R.string.SerialNumberNotAddedToList);
        playErrorSoundPool();
    }

}
