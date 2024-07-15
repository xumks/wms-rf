package com.jdkukarf.ui.activity.workbench.goods;

import android.annotation.SuppressLint;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.Intent;
import android.graphics.Bitmap;
import android.provider.Settings;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import com.alibaba.fastjson.JSON;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.jakewharton.rxbinding2.view.RxView;
import com.jdkukarf.R;
import com.jdkukarf.global.Constants;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.ItemEntity;
import com.jdkukarf.model.entity.OwnerDetailResponseEntity;
import com.jdkukarf.model.entity.SkuInfoEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.QrCodePrintPresenter;
import com.jdkukarf.view.IQrCodePrintView;
import com.jdkukarf.widget.CleanEditText;
import com.jdkukarf.widget.ListSelectDialog;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import butterknife.BindView;
import butterknife.OnClick;
import cn.bertsir.zbar.utils.QRUtils;
import cn.pedant.SweetAlert.SweetAlertDialog;
import io.reactivex.functions.Consumer;
import zp_print_bigdataSDK.zpPrinter;

/**
 * Author: Jimmy Zhou
 * Date:   2019/07/31
 * Description:二维码补打
 */
public class QrCodePrintActivity extends BaseActivity implements IQrCodePrintView {

    @BindView(R.id.ed_goods)
    CleanEditText ed_goods;
    @BindView(R.id.btn_commodityCode)
    Button btn_commodityCode;
    @BindView(R.id.ed_goodsNumber)
    CleanEditText ed_goodsNumber;
    @BindView(R.id.ed_supplier)
    CleanEditText ed_supplier;
    @BindView(R.id.btn_supplier)
    Button btn_supplier;
    @BindView(R.id.ed_printNumber)
    CleanEditText ed_printNumber;
    @BindView(R.id.btn_confirm)
    Button btn_confirm;

    private int resultCode = 0;
    private String selectTitle = "";
    private QrCodePrintPresenter qrCodePrintPresenter;
    private OwnerDetailResponseEntity supplier;
    private SkuInfoEntity skuInfo;
    public BluetoothAdapter myBluetoothAdapter;
    public String selectedBDAddress;
    private List<ItemEntity> bluetoothEntity = new ArrayList<>();
    private String qrCodeContent;
    private boolean isInitBluetooth = true;
    private boolean isFinish = true;
    private List<String> serialNums;
    private int serialNumsSize = 0;

    @Override
    protected int initContentView() {
        return R.layout.activity_qr_code_print;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getString(R.string.QRCodeReprint));
    }

    @Override
    protected void initData() {
        qrCodePrintPresenter = new QrCodePrintPresenter(this);
        initBluetoothDevice();
        isInitBluetooth = false;
    }

    @SuppressLint("CheckResult")
    @Override
    protected void setListener() {
        //商品
        ed_goods.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    Utils.start_ActivityForResult(QrCodePrintActivity.this, NoSingleBlindSelectActivity.class,
                            Constants.TRANSFERSTANDARDSKU,
                            Utils.getBasicNameValuePair("title", getString(R.string.SelectProduct)),
                            Utils.getBasicNameValuePair("skuCode", Utils.getProductCode(getGoods())));
                }
                return false;
            }
        });
        RxView.clicks(btn_confirm)
                .throttleFirst(1, TimeUnit.SECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        if (TextUtils.isEmpty(getGoods())) {
                            showMsg(R.string.ScanOrInputProduct);
                            return;
                        }
                        if (skuInfo == null) {
                            showMsg(getString(R.string.PleaseSelectProduct));
                            return;
                        }
                        try {
                            if (TextUtils.isEmpty(getGoodsNumber()) || Integer.parseInt(getGoodsNumber()) == 0) {
                                showMsg(R.string.PleaseEnterQuantity);
                                return;
                            }
                        } catch (Exception e) {
                            showMsg(R.string.InvalidQuantity);
                            return;
                        }
                        try {
                            if (TextUtils.isEmpty(getPrintNumber()) || Integer.parseInt(getPrintNumber()) == 0) {
                                showMsg(R.string.EnterPrintQuantity);
                                return;
                            }
                        } catch (Exception e) {
                            showMsg(R.string.InvalidPrintQuantity);
                            return;
                        }
                        qrCodePrintPresenter.getRfGetBillNoByQty();
                    }
                });
    }

    @OnClick({R.id.btn_commodityCode, R.id.btn_supplier})
    void onClick(View v) {
        if (v.getId() == R.id.btn_commodityCode) {//商品编码选择
            resultCode = Constants.TRANSFERSTANDARDSKU;
            selectTitle = getString(R.string.SelectProduct);
        } else if (v.getId() == R.id.btn_supplier) {//供应商选择
            resultCode = Constants.SUPPLIER_CODE;
            selectTitle = getString(R.string.SelectSupplier);
        }
        Utils.start_ActivityForResult(this, NoSingleBlindSelectActivity.class, resultCode,
                Utils.getBasicNameValuePair("title", selectTitle),
                Utils.getBasicNameValuePair("skuCode", Utils.getProductCode(getGoods())));
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == Constants.BLUETOOTH_CODE && resultCode == RESULT_OK) {
            initBluetoothDevice();
            return;
        }
        if (data != null) {
            switch (requestCode) {
                case Constants.TRANSFERSTANDARDSKU:
                    skuInfo = (SkuInfoEntity) data.getSerializableExtra("skuItem");
                    ed_goods.setText(skuInfo.getSkuCode());
                    break;
                case Constants.SUPPLIER_CODE:
                    supplier = (OwnerDetailResponseEntity) data.getSerializableExtra("ownerDetail");
                    ed_supplier.setText(supplier.getEbcuNameCn());
                    break;
            }
        }
    }

    private void showSelectDialog() {
        if (bluetoothEntity.size() != 0) {
            final ListSelectDialog dialog = new ListSelectDialog(this, getString(R.string.hint_select), bluetoothEntity);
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

    private void initBluetoothDevice() {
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
                    .setTitleText(getString(R.string.IsEmptyEnterPrinterPairingSettings))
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

    private void print() {
        serialNumsSize = 0;
        ed_goods.post(new Runnable() {
            @Override
            public void run() {
                isFinish = false;
                btn_confirm.setEnabled(false);
                bluetoothPrint(selectedBDAddress);
                serialNumsSize++;
                if (serialNumsSize < serialNums.size() && !isFinish) {
                    ed_goods.postDelayed(this, 1000);
                } else {
                    isFinish = true;
                    btn_confirm.setEnabled(true);
                }
            }
        });
    }

    @SuppressLint("SetTextI18n")
    public void bluetoothPrint(String BDAddress) {
        zpPrinter zpSDK = new zpPrinter(this);
//        zpBigImg BigP = new zpBigImg(this);
        if (!zpSDK.connect(BDAddress)) {
            showMsg(R.string.FailedToConnect);
            selectedBDAddress = null;
            isFinish = true;
            btn_confirm.setEnabled(true);
            return;
        }

        //初始化需要打印的页面
        View bluetoothPrintView = LayoutInflater.from(this).inflate(R.layout.item_bluetooth_print, null);
        ImageView img_qrCode = bluetoothPrintView.findViewById(R.id.img_qrCode);//二维码图片
        TextView tv_containerNumber = bluetoothPrintView.findViewById(R.id.tv_containerNumber);//装箱
        TextView tv_def4 = bluetoothPrintView.findViewById(R.id.tv_def4);//型号
        TextView tv_def5 = bluetoothPrintView.findViewById(R.id.tv_def5);//规格
        TextView tv_skuName = bluetoothPrintView.findViewById(R.id.tv_skuName);//品名
        TextView tv_qrCode = bluetoothPrintView.findViewById(R.id.tv_qrCode);//打印的序列号

        if(skuInfo.getSkuName() != null){
            StringBuffer skuName = new StringBuffer(skuInfo.getSkuName());
            for (int i = 0; i < skuName.length(); i++) {
                if (i % 16 == 0) {
                    skuName.insert(i, "\n");
                }
            }
        }else {
            showMsg(R.string.EmptyProductName);
            return;
        }

        if (supplier != null) {
            qrCodeContent = "(01)" + skuInfo.getSkuCode() + ";(03)" + getGoodsNumber() +
                    ";\n(07)" + supplier.getEbcuNameEn() + ";(05)" + serialNums.get(serialNumsSize);
        } else {
            qrCodeContent = "(01)" + skuInfo.getSkuCode() + ";(03)" + getGoodsNumber() +
                    ";\n(07)KUKA-88888;(05)" + serialNums.get(serialNumsSize);
        }

        tv_containerNumber.setText(getString(R.string.Model)+ skuInfo.getDef4() + getString(R.string.BoxNumber2) + getGoodsNumber());
        tv_def4.setText(getString(R.string.Specification) + skuInfo.getDef5());
        tv_def5.setText(getString(R.string.Brand) + skuInfo.getSkuName());
        tv_skuName.setText(getString(R.string.Color) + skuInfo.getColor());
        tv_qrCode.setText(qrCodeContent);
        img_qrCode.setImageBitmap(QRUtils.getInstance().createQRCode(qrCodeContent.replace("\n", "")));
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

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            if (isFinish) {
                finish();
            } else {
                showMsg(R.string.PrintingPleaseWait);
            }
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            if (isFinish) {
                finish();
            } else {
                showMsg(R.string.PrintingPleaseWait);
            }
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    public String getGoods() {
        return ed_goods.getText().toString().trim();
    }

    public String getGoodsNumber() {
        return ed_goodsNumber.getText().toString().trim();
    }

    public String getPrintNumber() {
        return ed_printNumber.getText().toString().trim();
    }

    @Override
    public void setData(String body) {
        serialNums = JSON.parseArray(JSON.parseObject(body).getString("serialNums"), String.class);
        try {
            if (serialNums == null || serialNums.size() != Integer.parseInt(getPrintNumber())) {
                showMsg(R.string.FailedToRetrieveSerialNumber);
            } else {
                btn_confirm.setEnabled(false);
                initBluetoothDevice();
            }
        } catch (Exception e) {
            showMsg(R.string.FailedToRetrievePrintQuantity);
        }
    }
}
