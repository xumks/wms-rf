package com.jdkukarf.ui.activity.workbench.picking;

import android.annotation.SuppressLint;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Typeface;
import android.provider.Settings;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.jakewharton.rxbinding2.view.RxView;
import com.jdkukarf.R;
import com.jdkukarf.global.Constants;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.ItemEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.BoxLabelPrintPresenter;
import com.jdkukarf.view.IBoxLabelPrintView;
import com.jdkukarf.widget.CleanEditText;
import com.jdkukarf.widget.ListSelectDialog;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import butterknife.BindView;
import cn.bertsir.zbar.utils.QRUtils;
import cn.pedant.SweetAlert.SweetAlertDialog;
import io.reactivex.functions.Consumer;
import zp_print_bigdataSDK.zpPrinter;

/**
 * author : jesse
 * e-mail :
 * time   : 2019/10/09
 * desc   : 箱标签补打
 * version: 1.0
 */
public class BoxLabelPrintActivity extends BaseActivity implements IBoxLabelPrintView {

    @BindView(R.id.serialNumber)
    CleanEditText serialNumber;
    @BindView(R.id.tv_cartonNo)
    TextView tvCartonNo;
    @BindView(R.id.btn_confirm)
    Button btnConfirm;

    BoxLabelPrintPresenter presenter;
    public BluetoothAdapter myBluetoothAdapter;
    public String selectedBDAddress;
    private List<ItemEntity> bluetoothEntity = new ArrayList<>();
    private boolean isInitBluetooth = true;
    private String consigneeCode = "";
    private String logisticNo = "";
    private Thread thread = new Thread(new Runnable() {
        @Override
        public void run() {
            bluetoothPrint(selectedBDAddress);
        }
    });

    @Override
    protected int initContentView() {
        return R.layout.activity_box_label_print;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getToolBarTitle());
    }

    @Override
    protected void initData() {
        isInitBluetooth = false;
        presenter = new BoxLabelPrintPresenter(this);
        if (TextUtils.isEmpty(tvCartonNo.getText())) {
            btnConfirm.setEnabled(false);
        }
    }

    @SuppressLint("CheckResult")
    @Override
    protected void setListener() {
        serialNumber.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    if (TextUtils.isEmpty(getSerialNum())) {
                        showMsg(R.string.PleaseScanOrEnterSerialNumber);
                        return false;
                    }
                    presenter.requestCartonNO();

                }
                return false;
            }
        });

        RxView.clicks(btnConfirm)
                .throttleFirst(1, TimeUnit.SECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        btnConfirm.setEnabled(false);
                        initBluetoothDevice();
                    }
                });

        tvCartonNo.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                if (!TextUtils.isEmpty(s)) {
                    btnConfirm.setEnabled(true);
                }
            }
        });
    }

    public String getToolBarTitle() {
        return getIntent().getStringExtra("title");
    }

    @Override
    public String getSerialNum() {
        return serialNumber.getText().toString().trim();
    }

    public String getTraceId() {
        return tvCartonNo.getText().toString().trim();
    }

    @Override
    public void setData(String body) {
        btnConfirm.setEnabled(true);
        JSONObject object = JSON.parseObject(body);
        String traceId = object.getString("traceId");
        consigneeCode = object.getString("consigneeCode");
        logisticNo = object.getString("logisticNo");
        tvCartonNo.setText(traceId);
    }

    public void initBluetoothDevice() {
        bluetoothEntity.clear();
        if ((BluetoothAdapter.getDefaultAdapter()) == null) {
            showMsg(R.string.BluetoothPrinterNotFound);
            return;
        } else {
            myBluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
        }

        if (!myBluetoothAdapter.isEnabled()) {
            Intent enableBtIntent = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
            startActivityForResult(enableBtIntent, Constants.BLUETOOTH_CODE);
            return;
        }

        Set<BluetoothDevice> pairedDevices = myBluetoothAdapter.getBondedDevices();
        if (pairedDevices.size() <= 0) {
            new SweetAlertDialog(this, SweetAlertDialog.WARNING_TYPE)
                    .setTitleText(getString(R.string.EmptyListGoToSettings))
                    .setCancelText(getString(R.string.cancel))
                    .setConfirmText(getString(R.string.confirm))
                    .showCancelButton(true)
                    .setConfirmClickListener(new SweetAlertDialog.OnSweetClickListener() {
                        @Override
                        public void onClick(final SweetAlertDialog sDialog) {
                            Intent enableBtIntent = new Intent(Settings.ACTION_BLUETOOTH_SETTINGS);
                            startActivity(enableBtIntent);
                            sDialog.dismiss();
                        }
                    })
                    .show();
            return;
        } else {
            for (BluetoothDevice device : pairedDevices) {
                bluetoothEntity.add(new ItemEntity(device.getName(), device.getAddress()));
            }
        }

        if (bluetoothEntity.size() == 1) {
            selectedBDAddress = bluetoothEntity.get(0).getCode();
        }

        if (!isInitBluetooth) {
            if (selectedBDAddress != null) {
                print();
            } else {
                showSelectDialog();
            }
        }
    }

    private void showSelectDialog() {
        if (bluetoothEntity.size() != 0) {
            final ListSelectDialog dialog = new ListSelectDialog(this, getString(R.string.selectPlease), bluetoothEntity);
            dialog.setCanceledOnTouchOutside(false);
            dialog.setItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
                @Override
                public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                    dialog.dismiss();
                    selectedBDAddress = bluetoothEntity.get(position).getCode();
                    print();
                }
            });
            dialog.show();
        } else {
            initBluetoothDevice();
        }
    }

    private void print() {
        if (TextUtils.isEmpty(consigneeCode)) {
            new SweetAlertDialog(this, SweetAlertDialog.WARNING_TYPE)
                    .setTitleText(getString(R.string.CustomerNameIsEmptyWouldYouLikeToContinuePrinting))
                    .setCancelText(getString(R.string.cancel))
                    .setConfirmText(getString(R.string.confirm))
                    .showCancelButton(true)
                    .setConfirmClickListener(new SweetAlertDialog.OnSweetClickListener() {
                        @Override
                        public void onClick(final SweetAlertDialog sDialog) {
                            thread.start();
                            sDialog.dismiss();
                        }
                    })
                    .show();
        } else {
            thread.start();
        }
    }

    @SuppressLint("SetTextI18n")
    public void bluetoothPrint(String BDAddress) {
        zpPrinter zpSDK = new zpPrinter(this);
        if (!zpSDK.connect(BDAddress)) {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    showMsg(R.string.FailedToConnect);
                }
            });
            selectedBDAddress = null;
            return;
        }

        //初始化需要打印的页面
        View bluetoothPrintView = LayoutInflater.from(this).inflate(R.layout.item_bluetooth_print, null);
        ImageView img_qrCode = bluetoothPrintView.findViewById(R.id.img_qrCode);//二维码图片
        TextView tv_customerName = bluetoothPrintView.findViewById(R.id.tv_containerNumber);//客户名称
        tv_customerName.setTextSize(TypedValue.COMPLEX_UNIT_SP, 28);
        tv_customerName.setTypeface(Typeface.defaultFromStyle(Typeface.BOLD));
        TextView tv_loading = bluetoothPrintView.findViewById(R.id.tv_def4);//装载号
        tv_loading.setTextSize(TypedValue.COMPLEX_UNIT_SP, 28);
        tv_loading.setTypeface(Typeface.defaultFromStyle(Typeface.BOLD));
        bluetoothPrintView.findViewById(R.id.tv_def5).setVisibility(View.GONE);//规格
        bluetoothPrintView.findViewById(R.id.tv_skuName).setVisibility(View.GONE);//品名
        TextView tv_qrCode = bluetoothPrintView.findViewById(R.id.tv_qrCode);//打印的序列号
        tv_qrCode.setTextSize(TypedValue.COMPLEX_UNIT_SP, 28);
        tv_qrCode.setTypeface(Typeface.defaultFromStyle(Typeface.BOLD));

        tv_customerName.setText(consigneeCode);
        tv_loading.setText(getString(R.string.transferLoadNo) + logisticNo.trim());
        tv_qrCode.setText(getString(R.string.BoxNumber) + getTraceId());
        img_qrCode.setImageBitmap(QRUtils.getInstance().createQRCode(getTraceId()));
        //将view转成Bitmap进行打印
        Bitmap bmp = Utils.view2BitmapRotate90(bluetoothPrintView);

        //前2个参数直接为0，就是从原点开始打印，最好不要改动。后面的参数是图片的尺寸。
//        BigP.drawGraphic(0, 0, 450, 830, bmp);
        //0是打完就停 ，1是打印后停止在标签，2-3是左右黑标
        zpSDK.Draw_Page_Bitmap_(bmp, 1);//打印标签，打印大数据图片，宽度不要超过576
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        zpSDK.disconnect();
        bmp.recycle();
    }
}
