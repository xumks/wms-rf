package com.jdkukarf.ui.activity.workbench.goods;

import android.graphics.Bitmap;
import android.text.Html;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.alibaba.fastjson.JSONObject;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.jakewharton.rxbinding2.view.RxView;
import com.jdkukarf.R;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.RfPrintLabelScanSerialNumberEntity;
import com.jdkukarf.model.entity.SerialDetailEntity;
import com.jdkukarf.model.util.BluetoothPrintUtil;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.PrintLocPresent;
import com.jdkukarf.presenter.SerialLocPrintPresent;
import com.jdkukarf.presenter.SerialSapCompleteinReceiptDetailPresent;
import com.jdkukarf.ui.activity.workbench.picking.LoadingNoPrintDetailActivity;
import com.jdkukarf.ui.adapter.Adapter_CompleteIn_Add;
import com.jdkukarf.ui.adapter.Adapter_ReceiveGood_Add;
import com.jdkukarf.view.IPrintLocView;
import com.jdkukarf.widget.CleanEditText;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import butterknife.BindView;
import butterknife.OnClick;
import cn.bertsir.zbar.utils.QRUtils;
import io.reactivex.functions.Consumer;

/**
 * Created by yuxueqing on 2022-05-23
 * 库位补打
 */
public class PrintLocActivity extends BaseActivity implements IPrintLocView {

    @BindView(R.id.serialNumber)
    CleanEditText serialNumber;     //序列号
    @BindView(R.id.recycleView)
    RecyclerView mRecyclerView;
    @BindView(R.id.add)
    Button add;               //序列号添加按钮
//    @BindView(R.id.printLoc)
//    Button printLoc;        //库位打印
    @BindView(R.id.numberCounts)
    TextView numberCounts;          //件数

    private Adapter_CompleteIn_Add adapter;
    private LinearLayoutManager layoutManager;
    private SerialLocPrintPresent serialLocPrintPresent;
    private BluetoothPrintUtil bluetoothPrintUtil;

    @Override
    public boolean isPlaySoundPool() {
        return true;
    }

    @Override
    protected int initContentView() {
        return R.layout.activity_print_loc;
    }

    @Override
    protected void initView() {
        adapter = new Adapter_CompleteIn_Add(this);
        layoutManager = new LinearLayoutManager(this);
        layoutManager.setOrientation(RecyclerView.VERTICAL);
        mRecyclerView.setItemAnimator(new DefaultItemAnimator());
        mRecyclerView.setLayoutManager(layoutManager);
        mRecyclerView.setAdapter(adapter);
        // 装载号框获取焦点
        getWindow().getDecorView().post(new Runnable() {
            public void run() {
                serialNumber.clearFocus();
                serialNumber.requestFocus();
            }
        });
    }

    @Override
    protected void initData() {
        serialLocPrintPresent = new SerialLocPrintPresent(this);
        bluetoothPrintUtil = new BluetoothPrintUtil();
        bluetoothPrintUtil.setInitBluetooth(false);

        setToolBarTitle(getString(R.string.LocationReprint));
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

    @OnClick({R.id.add})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.add: {//序列号加入
                setAdapterData();
                break;
            }
        }
    }

    @Override
    public void print(JSONObject resultJsonObject) {
        //初始化需要打印的页面
        View bluetoothPrintView = LayoutInflater.from(this).inflate(R.layout.item_bluetooth_print_loc, null);

        TextView tv_sku_code = bluetoothPrintView.findViewById(R.id.tv_sku_code);//商品编码
        TextView tv_serial_no = bluetoothPrintView.findViewById(R.id.tv_serial_no);//序列号
        TextView tv_loc_code = bluetoothPrintView.findViewById(R.id.tv_loc_code);//库位
        TextView tv_zone = bluetoothPrintView.findViewById(R.id.tv_zone);//库区
        TextView tv_serialno_lastfour = bluetoothPrintView.findViewById(R.id.tv_serialno_lastfour);//序列号后四位

        SerialDetailEntity entity = new SerialDetailEntity();
        entity.setSerialNo(Utils.getSerialNum(getSerialNumber()));//序列号
        entity.setLocCode(resultJsonObject.getString("locCode"));
        entity.setZone(resultJsonObject.getString("zone"));
        entity.setSkuCode(resultJsonObject.getString("skuCode"));

        tv_sku_code.setText(entity.getSkuCode());
        tv_serial_no.setText(entity.getSerialNo());
        tv_loc_code.setText(entity.getLocCode());
        tv_zone.setText(entity.getZone());
        tv_serialno_lastfour.setText(entity.getSerialNo().substring(entity.getSerialNo().length()-6));

        //将view转成Bitmap进行打印
        Bitmap bmp = Utils.view2Bitmap(bluetoothPrintView);
        bluetoothPrintUtil.initBluetoothDevice(this, bmp);
        bluetoothPrintUtil.setOnPrintSuccess(new BluetoothPrintUtil.ICallBack() {
            @Override
            public void onPrintSuccess() {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        addAdapterData(resultJsonObject);
                        requestFocus();
                    }
                });
            }
        });
    }


    private void setAdapterData() {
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
        for (Object item : adapter.getData()) {
            if (item instanceof SerialDetailEntity) {
                if (Utils.getSerialNum(getSerialNumber()).equals(((SerialDetailEntity) item).getSerialNo())) {
                    showMsg(R.string.SerialNumberExistsInList);
                    playErrorSoundPool();
                    return;
                }
            }
        }
        serialLocPrintPresent.getWMSRF_RC_QueryOwnerCodeByWorkNoOrSerialNo();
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
    public String getSerialNumber() {
        return serialNumber.getText().toString().trim();
    }

    @Override
    public List<Object> getAdapterData() {
        return adapter.getData();
    }

    @Override
    public void cleanData() {
        adapter.setNewData(new ArrayList());
        numberCounts.setText("0");
        setViewEnabled(true);
    }

    @Override
    public void setViewEnabled(boolean b) {
        serialNumber.setText("");
        serialNumber.setEnabled(b);
        mRecyclerView.setEnabled(b);
        add.setEnabled(b);
        adapter.setRemove(b);
        adapter.notifyDataSetChanged();
    }

    public void addAdapterData(JSONObject resultJsonObject) {
        SerialDetailEntity entity = new SerialDetailEntity();
        entity.setOwnerCode(resultJsonObject.getString("ownerCode"));
        entity.setOwnerName(resultJsonObject.getString("ownerName"));
        entity.setSerialNo(Utils.getSerialNum(getSerialNumber()));//序列号
        entity.setWorkNo(Utils.getWorkCode(getSerialNumber()));//工单号
        entity.setModelNo(Utils.getModelNo(getSerialNumber()));//番号
        entity.setLotNum(Utils.getLotNum(getSerialNumber()));//批次号
        entity.setLocCode(resultJsonObject.getString("locCode"));
        entity.setZone(resultJsonObject.getString("zone"));
        entity.setSkuCode(resultJsonObject.getString("skuCode"));
        adapter.addData(entity);
        numberCounts.setText("" + adapter.getData().size());
    }
}
