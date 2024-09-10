package com.jdkukarf.ui.activity.workbench.picking;

import android.annotation.SuppressLint;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Typeface;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.alibaba.fastjson.JSON;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.jakewharton.rxbinding2.view.RxView;
import com.jdkukarf.R;
import com.jdkukarf.global.Constants;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.AdvAsndetailsEntity;
import com.jdkukarf.model.entity.ItemEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.PackagingPresent;
import com.jdkukarf.ui.activity.workbench.goods.CaseJoinAndPackagingActivity;
import com.jdkukarf.ui.adapter.Adapter_ReceiveGood_Add;
import com.jdkukarf.view.IPackagingView;
import com.jdkukarf.widget.CleanEditText;
import com.jdkukarf.widget.ListSelectDialog;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import butterknife.BindView;
import butterknife.OnClick;
import cn.bertsir.zbar.utils.QRUtils;
import cn.pedant.SweetAlert.SweetAlertDialog;
import io.reactivex.functions.Consumer;
import zp_print_bigdataSDK.zpPrinter;

/**
 * Author: Jimmy Zhou
 * Date:   2019/07/30
 * Description:打包详情与取消打包
 */
public class PackagingActivity extends BaseActivity implements IPackagingView {

    @BindView(R.id.tv_loadingNo)
    TextView tv_loadingNo;
    @BindView(R.id.ll_loadingNo)
    LinearLayout ll_loadingNo;
    @BindView(R.id.ll_cartonNo)
    LinearLayout ll_cartonNo;
    @BindView(R.id.tv_cartonNo)
    TextView tv_cartonNo;
    @BindView(R.id.serialNumber)
    CleanEditText serialNumber;
    @BindView(R.id.btn_serial)
    Button btn_serial;
    @BindView(R.id.recycleView)
    RecyclerView mRecyclerView;
    @BindView(R.id.btn_cancel)
    Button btn_cancel;
    @BindView(R.id.btn_shut)
    Button btn_shut;
    @BindView(R.id.btn_view)
    Button btn_view;
    @BindView(R.id.ll_packaging)
    LinearLayout ll_packaging;

    private Adapter_ReceiveGood_Add adapter;
    private LinearLayoutManager layoutManager;
    private PackagingPresent packagingPresent;
    private List<AdvAsndetailsEntity> advAsndetails;
    private String soNo;
    public BluetoothAdapter myBluetoothAdapter;
    public String selectedBDAddress;
    private List<ItemEntity> bluetoothEntity = new ArrayList<>();
    private boolean isInitBluetooth = true;
    private String consigneeCode;
    private Thread thread = new Thread(new Runnable() {
        @Override
        public void run() {
            bluetoothPrint(selectedBDAddress);
        }
    });

    @Override
    public boolean isPlaySoundPool() {
        return true;
    }

    @Override
    protected int initContentView() {
        return R.layout.activity_packaging;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getToolBarTitle());

        adapter = new Adapter_ReceiveGood_Add(this);
        layoutManager = new LinearLayoutManager(this);
        layoutManager.setOrientation(RecyclerView.VERTICAL);
        mRecyclerView.setItemAnimator(new DefaultItemAnimator());
        mRecyclerView.setLayoutManager(layoutManager);
        mRecyclerView.setAdapter(adapter);

        if (getString(R.string.packaging).equals(getToolBarTitle())) {
            ll_cartonNo.setVisibility(View.GONE);
            ll_loadingNo.setVisibility(View.VISIBLE);
            ll_packaging.setVisibility(View.VISIBLE);
            adapter.setShowRemove(true);
        } else {
            btn_cancel.setVisibility(View.VISIBLE);
            adapter.setShowRemove(false);
        }
    }

    @Override
    protected void initData() {
        packagingPresent = new PackagingPresent(this);
        try {
            tv_loadingNo.setText(getIntent().getStringExtra("logisticNo"));
            String body = getIntent().getStringExtra("body");
            soNo = JSON.parseObject(body).getString("soNo");
            if (getString(R.string.packaging).equals(getToolBarTitle())) {
                consigneeCode = JSON.parseObject(body).getString("consigneeCode");
                setTraceId(getIntent().getStringExtra("traceId"));
                advAsndetails = JSON.parseArray(JSON.parseObject(body).
                        getString("soPackDetailsResponses"), AdvAsndetailsEntity.class);
                if (advAsndetails != null && advAsndetails.size() != 0) {
                    //拆分、排序，将部分收货的商品拆成两条数据，并且将qcCdoe为空的数据放列表前端
                    splitAndSort();
                }
                initBluetoothDevice();
                isInitBluetooth = false;
                if (TextUtils.isEmpty(consigneeCode)) {
                    showMsg(R.string.CustomerNameForLoadNumberIsEmptyContinuingOperationWillAffectLabelPrintingOfClosingBox);
                }
            }
        } catch (Exception e) {
            showMsg(R.string.FailedToRetrieveData);
            finish();
        }
    }

    @SuppressLint("CheckResult")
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
                    if (getString(R.string.packaging).equals(getToolBarTitle())) {
                        setAdapterData();
                    } else {
                        packagingPresent.getRfPackScanSkuCode();
                    }
                }
                return false;
            }
        });
        RxView.clicks(btn_shut)
                .throttleFirst(1, TimeUnit.SECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        //调用接口之后把关箱按钮置灰
                        packagingPresent.getRfUpdateTraceId();
                    }
                });
        adapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter adapter, View view, int position) {
                AdvAsndetailsEntity entity = searchGood((AdvAsndetailsEntity) adapter.getData().get(position));
                deleteAdapterData(entity, position);
            }
        });
    }

    @OnClick({R.id.btn_serial, R.id.btn_cancel, R.id.btn_view})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.btn_serial://序列号加入
                if (TextUtils.isEmpty(getSerialNumber())) {
                    showMsg(R.string.PleaseScanOrEnterSerialNumber);
                    return;
                }
                if (getString(R.string.packaging).equals(getToolBarTitle())) {
                    setAdapterData();
                } else {
                    packagingPresent.getRfPackScanSkuCode();
                }
                break;
            case R.id.btn_cancel://取消打包
                packagingPresent.getRfPackCancelByTraceId();
                break;
            case R.id.btn_view://查看
                Utils.start_Activity(this, CaseJoinAndPackagingActivity.class,
                        Utils.getBasicNameValuePair("title", getString(R.string.PackageView)),
                        Utils.getBasicNameValuePair("item", JSON.toJSONString(advAsndetails)));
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
        if (TextUtils.isEmpty(Utils.getSerialNum(getSerialNumber()))) {
            showMsg(R.string.InvalidSerialNumber);
            playErrorSoundPool();
            return;
        }
        if (Utils.getGoodsQuantity(getSerialNumber()) < 1) {
            showMsg(R.string.QuantityOfSerialNumbersEnteredIsIncorrect);
            playErrorSoundPool();
            return;
        }
        Double goodsQuantity;
        //倒叙查找，因为拆分的商品放在列表的最末端
        for (int i = advAsndetails.size() - 1; i >= 0; i--) {
            AdvAsndetailsEntity item = advAsndetails.get(i);
            if (getSerialNumber().equals(item.getQcCode())) {
                showMsg(R.string.BoxNumberAlreadyExistsInList);
                playErrorSoundPool();
                return;
            }
            //箱号为空，并且商品编码相同
            if (TextUtils.isEmpty(item.getQcCode()) && Utils.getProductCode(getSerialNumber()).equals(item.getSkuCode())) {
                if (!btn_shut.isEnabled()) {//关箱按钮可点击
                    setBtnEnable(true);
                }
                goodsQuantity = Utils.getGoodsQuantity(getSerialNumber());
                if (goodsQuantity == item.getQty()) {
                    //扫描数量等于订单数量 修改扫描数量
                    item.setQcCode(getSerialNumber());
                    item.setScanQty(goodsQuantity);
                    adapter.getData().add(0, item);
                    adapter.notifyDataSetChanged();
                    return;
                } else if (goodsQuantity < item.getQty()) {
                    //扫描数量小于订单数量 拆分成2个商品，并把新的商品加列表末端
                    item.setQty(item.getQty() - goodsQuantity);
                    //拆分
                    AdvAsndetailsEntity entity = new AdvAsndetailsEntity(getSerialNumber(),
                            item.getSkuCode(), goodsQuantity, goodsQuantity, item.getToId(), true, item.getFormCode());
                    adapter.getData().add(0, entity);
                    adapter.notifyDataSetChanged();

                    advAsndetails.add(advAsndetails.size(), entity);
                    return;
                } else {
                    showMsg(R.string.ScannedQuantityExceedsProductQuantity);
                    playErrorSoundPool();
                    return;
                }
            }
        }
        showMsg(R.string.ScannedBoxNumberDoesNotExist);
        playErrorSoundPool();
    }

    private void deleteAdapterData(AdvAsndetailsEntity entity, int position) {
        if (entity == null) {
            showMsg(R.string.GetProductException);
            return;
        }
        entity.setQcCode("");
        entity.setScanQty(0);

        if (entity.isNew()) {
            setGoodQty(entity);
        }

        adapter.remove(position);
    }

    private AdvAsndetailsEntity searchGood(AdvAsndetailsEntity entity) {
        for (AdvAsndetailsEntity item : advAsndetails) {
            if (entity.getQcCode().equals(item.getQcCode()) && entity.getSkuCode().equals(item.getSkuCode())) {
                return item;
            }
        }
        return null;
    }

    private void setGoodQty(AdvAsndetailsEntity entity) {
        for (AdvAsndetailsEntity item : advAsndetails) {
            if (item.getSkuCode().equals(entity.getSkuCode())) {
                item.setQty(item.getQty() + entity.getQty());
                break;
            }
        }
        advAsndetails.remove(entity);
    }

    private void splitAndSort() {
        int size = advAsndetails.size();
        int move = 0;
        //拆分
        for (int i = 0; i < size; i++) {
            AdvAsndetailsEntity item = advAsndetails.get(i);
            if (!TextUtils.isEmpty(item.getQcCode()) && item.getQty() != item.getScanQty()) {
                advAsndetails.add(advAsndetails.size(), new AdvAsndetailsEntity(item.getQcCode(), item.getSkuCode(),
                        item.getScanQty(), item.getScanQty(), item.getToId(), false, item.getFormCode()));
                item.setQcCode("");
                item.setQty(item.getQty() - item.getScanQty());
                item.setScanQty(0);
            }
        }
        //排序
        for (int i = 0; i < size; i++) {
            if (TextUtils.isEmpty(advAsndetails.get(i).getQcCode())) {
                Collections.swap(advAsndetails, move, i);
                move++;
            }
        }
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

    public String getToolBarTitle() {
        return getIntent().getStringExtra("title");
    }

    @Override
    public String getSerialNumber() {
        return serialNumber.getText().toString().trim();
    }

    @Override
    public String getLogisticNo() {
        return getIntent().getStringExtra("logisticNo");
    }

    @Override
    public String getSoNo() {
        return soNo;
    }

    @Override
    public String getTraceId() {
        return tv_cartonNo.getText().toString().trim();
    }

    @Override
    public List<AdvAsndetailsEntity> getAdvAsndetails() {
        return advAsndetails;
    }

    @Override
    public List<Object> getAdapterData() {
        return adapter.getData();
    }

    @Override
    public void setBtnEnable(boolean b) {
        btn_shut.setEnabled(b);
    }

    @Override
    public void setDataView(String body) {
        serialNumber.setText("");
        adapter.getData().clear();
        tv_cartonNo.setText(JSON.parseObject(body).getString("traceId"));
        adapter.addData(JSON.parseArray(JSON.parseObject(body).
                getString("soPackDetailsResponses"), AdvAsndetailsEntity.class));
    }

    @Override
    public void setTraceId(String traceId) {
        tv_cartonNo.setText(traceId);
        //关箱之后置空数据
        serialNumber.setText("");
        adapter.getData().clear();
        adapter.notifyDataSetChanged();
    }

    @Override
    public void cleanDataView() {
        serialNumber.setText("");
        tv_cartonNo.setText("");
        adapter.getData().clear();
        adapter.notifyDataSetChanged();
    }

    @Override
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
        tv_loading.setText(getString(R.string.transferLoadNo) + tv_loadingNo.getText().toString().trim());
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
