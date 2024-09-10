package com.jdkukarf.ui.activity.workbench.stock;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.text.Html;
import android.text.TextUtils;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.global.Constants;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.RfPrintLabelScanSerialNumberEntity;
import com.jdkukarf.model.entity.SerialDetailRequest;
import com.jdkukarf.model.entity.StockLabelPrintEntity;
import com.jdkukarf.model.util.BluetoothPrintUtil;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.PalletPickingConfirmPresenter;
import com.jdkukarf.ui.activity.workbench.delivery.DeliverSapBlindDetailActivity;
import com.jdkukarf.ui.activity.workbench.picking.NumberPickingComfireActivity;
import com.jdkukarf.ui.activity.workbench.picking.NumberPickingSelectActivity;
import com.jdkukarf.view.IPalletPickingConfirmView;
import com.jdkukarf.widget.CleanEditText;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import cn.bertsir.zbar.utils.QRUtils;
import cn.pedant.SweetAlert.SweetAlertDialog;

/**
 * 码盘拣货页面
 */
public class PalletPickingConfirmActivity extends BaseActivity implements IPalletPickingConfirmView {

    @BindView(R.id.receiveAddress)
    TextView receiveAddress;//收货地址
    @BindView(R.id.finishCounts)
    TextView finishCounts;//已完成件数
    @BindView(R.id.counts)
    TextView counts;//总件数
    @BindView(R.id.pallets)
    TextView pallets;//已扫托盘数
    @BindView(R.id.palletCode)
    CleanEditText palletCode;//托盘码
    @BindView(R.id.serialNumber)
    CleanEditText serialNumber;//序列号
    @BindView(R.id.query)
    Button query;//查看按钮
    @BindView(R.id.storehouse)
    CleanEditText storehouse;//库位
    @BindView(R.id.norms)
    CleanEditText norms;//规格
    @BindView(R.id.pickingNumber)
    CleanEditText pickingNumber;//提货数
    @BindView(R.id.confirm)
    Button confirm;//确认按钮
    @BindView(R.id.statement)
    Button statement;//结单按钮
    @BindView(R.id.trayBinding)
    Button trayBinding;//托盘绑定

    private PalletPickingConfirmPresenter palletPickingConfirmPresenter;
    private SerialDetailRequest serialDetail;
    private List<SerialDetailRequest> serialDetailList;//能扫描的商品列表（如果拣货数量<=0会被删除）
    private List<String> seriallList = new ArrayList<>();
    private Map<String, String> seriallMap = new HashMap<>();//key:扫描的序列号，value:扫描的序列号
    private List<SerialDetailRequest> serialDetailInitList;//能扫描的商品列表（接口提供）
    private Map<String, Map<Integer, String>> serialMap = new HashMap<>();//key:【skuCode;serialNo】，value:（key:在serialDetailList的pos;,value:能拣货的pickNum）
    private BluetoothPrintUtil bluetoothPrintUtil;
    private RfPrintLabelScanSerialNumberEntity rfPrintLabelScanSerialNumberEntity;
    private int printNo = 0;

    public static final String TAG = "码盘拣货";
    public long time;
    public long startTime;
    public boolean isFirst = true;

    @Override
    public boolean isPlaySoundPool() {
        return true;
    }

    @Override
    protected int initContentView() {
        return R.layout.activity_pallet_picking_comfire;
    }

    @Override
    public void initView() {
        serialNumber.setEnabled(true);

        focus(isFirst);
        isFirst = false;

        setToolBarTitle(getResources().getString(R.string.pallet_picking_comfire));
        storehouse.setEnabled(false);
        norms.setEnabled(false);
        pickingNumber.setEnabled(false);
        confirm.setEnabled(false);
        storehouse.setText("");
        norms.setText("");
        pickingNumber.setText("");
    }

    @Override
    protected void initData() {
        palletPickingConfirmPresenter = new PalletPickingConfirmPresenter(this);

        JSONObject jsonObject = JSON.parseObject(Constants.BIGDATA);
        if (jsonObject == null) {
            showMsg(R.string.GetDataException);
            finish();
            return;
        }
        if (!TextUtils.isEmpty(jsonObject.getString("address"))) {
            receiveAddress.setText(jsonObject.getString("address"));
        }
        if (!TextUtils.isEmpty(jsonObject.getString("qtySoUnpkEa"))) {
            counts.setText(jsonObject.getString("qtySoUnpkEa"));
        }
        if (!TextUtils.isEmpty(jsonObject.getString("qtypkPl"))) {
            pallets.setText(jsonObject.getString("qtypkPl"));
        }

        if (!TextUtils.isEmpty(jsonObject.getString("traceId"))) {
            palletCode.setText(jsonObject.getString("traceId"));
            // 页面进来,托盘码如果有了,光标移动到扫描序列号文本框
            focus(false);
        } else {
            trayBinding.setVisibility(View.GONE);
        }

        serialDetailList = JSON.parseArray(jsonObject.getString("serialDetail"), SerialDetailRequest.class);
        serialDetailInitList = JSON.parseArray(jsonObject.getString("serialDetail"), SerialDetailRequest.class);
        Constants.BIGDATA = "";

        for (int pos = 0; pos < serialDetailInitList.size(); pos++) {
            SerialDetailRequest serialDetailRequest = serialDetailInitList.get(pos);
            Map<Integer, String> pickNoMap = new HashMap<>();

            String key = serialDetailRequest.getSkuCode() + ";" + serialDetailRequest.getSerialNo() + ";" + serialDetailRequest.getOwnerCode();
            if (serialMap.get(key) != null) {
                pickNoMap = serialMap.get(key);
            }
            pickNoMap.put(pos, serialDetailRequest.getQtyUnpkEa());
            serialMap.put(key, pickNoMap);
        }

        bluetoothPrintUtil = new BluetoothPrintUtil();
        bluetoothPrintUtil.setInitBluetooth(false);
    }

    @Override
    protected void setListener() {
        //RF扫描调用事件
        //托盘码
        palletCode.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if ((i == EditorInfo.IME_ACTION_UNSPECIFIED && (keyEvent != null && keyEvent.getKeyCode() == KeyEvent.KEYCODE_ENTER && keyEvent.getAction() == KeyEvent.ACTION_UP))
                        || i == EditorInfo.IME_ACTION_DONE) {
                    if (TextUtils.isEmpty(palletCode.getText().toString().trim())) {
                        showMsg(R.string.ScanPalletCodeFirst);
                        return true;
                    } else {
                        palletPickingConfirmPresenter.checkTrayCode();
                    }
                }
                return true;
            }
        });
        //商品编码
        serialNumber.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if ((i == EditorInfo.IME_ACTION_UNSPECIFIED && (keyEvent != null && keyEvent.getKeyCode() == KeyEvent.KEYCODE_ENTER && keyEvent.getAction() == KeyEvent.ACTION_UP))
                        || i == EditorInfo.IME_ACTION_DONE) {
                    if (TextUtils.isEmpty(palletCode.getText().toString().trim())) {
                        showMsg(R.string.ScanPalletCodeFirst);
                        return true;
                    }
                    time = new Date().getTime();
                    startTime = new Date().getTime();
                    serialNumber.setEnabled(false);
                    palletPickingConfirmPresenter.getWMSRF_PK_CheckSerialNo();
                }
                return true;
            }
        });
    }

    @OnClick({R.id.query, R.id.statement, R.id.confirm,R.id.trayBinding})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.query://查看（只能看，不能点，所以onActivityResult代码无效）
                if (serialDetailList == null) {
                    showMsg(R.string.SerialNumberListIsEmpty);
                    return;
                }
                Constants.BIGDATA = JSON.toJSONString(serialDetailList);
                Utils.start_ActivityForResult(this, NumberPickingSelectActivity.class, Constants.INVENTORY_CODE);
                break;
            case R.id.confirm://确认
                palletPickingConfirmPresenter.getWMSRF_PK_SavePick_new(true);
                break;
            case R.id.statement://结单
                palletPickingConfirmPresenter.getWMSRF_PK_SavePick_new(false);
                break;
            case R.id.trayBinding://托盘绑定
                new SweetAlertDialog(PalletPickingConfirmActivity.this, SweetAlertDialog.WARNING_TYPE)
                        .setTitleText("是否绑定并生成新的跟踪号？")
                        .setCancelText("取消")
                        .setConfirmText("确定")
                        .showCancelButton(true)
                        .setConfirmClickListener(new SweetAlertDialog.OnSweetClickListener() {
                            @Override
                            public void onClick(final SweetAlertDialog sDialog) {
                                palletPickingConfirmPresenter.trayBinding();
                                palletPickingConfirmPresenter.queryDetailStock(getTrayCode());
                                requestFocus();
                                sDialog.dismiss();
                            }
                        })
                        .show();

                break;
        }
    }

    @SuppressLint("SetTextI18n")
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (data != null) {
            if (requestCode == Constants.INVENTORY_CODE) {
                SerialDetailRequest serialDetail = (SerialDetailRequest) data.getSerializableExtra("serialDetail");
                if ("Y".equals(serialDetail.getIsSerial())) {
                    serialNumber.setText("(01)" + serialDetail.getSkuCode() + ";(04)" + serialDetail.getSerialNo());
                    palletPickingConfirmPresenter.getWMSRF_PK_CheckSerialNo();
                } else {
                    setViewData(serialDetail);
                }
            }
        }
    }

    @SuppressLint("SetTextI18n")
    @Override
    public void setViewData(SerialDetailRequest serialDetail) {
        playSuccessfulSoundPool();
        this.serialDetail = serialDetail;
        storehouse.setText(serialDetail.getLocCode());
        norms.setText(serialDetail.getDef5());
        if ("N".equals(serialDetail.getIsSerial())) {
            pickingNumber.setText(serialDetail.getQtyUnpkEa());
            pickingNumber.setEnabled(true);
            confirm.setEnabled(true);
        } else {
            pickingNumber.setText("1");
            pickingNumber.setEnabled(false);
            confirm.setEnabled(false);
            //序列号商品放开序列号输入框，并添加序列号到列表中
            String currentSerialNumber = getSerialNumber();
            seriallList.add(currentSerialNumber);
            seriallMap.put(currentSerialNumber, currentSerialNumber);
            serialNumber.setEnabled(true);
        }
    }

    @Override
    public String getSerialNumber() {
//        return Utils.getNewInput(getApplicationContext(), serialNumber.getText().toString().trim());
        return serialNumber.getText().toString().trim();
    }

    @Override
    public String getNumberShort() {
        return pickingNumber.getText().toString().trim();

    }

    @Override
    public String getSoNo() {
        return getIntent().getStringExtra("outBill");
    }

    @Override
    public String getLogisticNo() {
        return getIntent().getStringExtra("logisticNo");
    }

    @Override
    public String getWaveNo() {
        return getIntent().getStringExtra("waveNo");
    }

    @Override
    public SerialDetailRequest getSerialDetail() {
        return serialDetail;
    }

    @SuppressLint("SetTextI18n")
    public void setCounts(SerialDetailRequest serialDetail) {
//        setTime(new Date().getTime());
        try {
            int count = Integer.parseInt(counts.getText().toString().trim());//未扫件数
            int finishCount = Integer.parseInt(finishCounts.getText().toString().trim());//已完成件数
            int qtyUnpkEa = Integer.parseInt(serialDetail.getQtyUnpkEa());//商品的qtyUnpkEa
            int picking = Integer.parseInt(getNumberShort());//拣货输入框
            if ("Y".equals(serialDetail.getIsSerial())) {//判断是否为序列号商品
                counts.setText("" + (count - 1));
                finishCounts.setText("" + (finishCount + 1));
                serialDetail.setQtyUnpkEa("" + (qtyUnpkEa - 1));
            } else {
                if (count >= 1) {
                    counts.setText("" + (count - picking));
                }
                finishCounts.setText("" + (finishCount + picking));
                serialDetail.setQtyUnpkEa("" + (qtyUnpkEa - picking));
            }
            if (Integer.parseInt(serialDetail.getQtyUnpkEa()) <= 0) {//判断商品的qtyUnpkEa是否小于等于0
                serialDetailList.remove(serialDetail);//在拣货列表删除商品
            }
            //非序列号商品在扫完之后需要点击确认才能放开序列号输入框，并添加到搜索框
            serialNumber.setEnabled(true);
            //非序列号商品可以重复扫描序列号
//            seriallList.add(getSerialNumber());

            Map<Integer, String> pickNoMap = new HashMap<>();
            if (serialMap.get(serialDetail.getSkuCode() + ";" + serialDetail.getSerialNo() + ";" + serialDetail.getOwnerCode()) != null) {//取相同商品、相同序列号、相同货主的HashMap
                pickNoMap = serialMap.get(serialDetail.getSkuCode() + ";" + serialDetail.getSerialNo() + ";" + serialDetail.getOwnerCode());
            } else if (serialMap.get(serialDetail.getSkuCode() + ";;" + serialDetail.getOwnerCode()) != null) {
                pickNoMap = serialMap.get(serialDetail.getSkuCode() + ";;" + serialDetail.getOwnerCode());
            } else if (serialMap.get(serialDetail.getSkuCode() + ";" + serialDetail.getSerialNo() + ";") != null) {
                pickNoMap = serialMap.get(serialDetail.getSkuCode() + ";" + serialDetail.getSerialNo() + ";");
            } else if (serialMap.get(serialDetail.getSkuCode() + ";;") != null) {
                pickNoMap = serialMap.get(serialDetail.getSkuCode() + ";;");
            }
            for (Integer pos : pickNoMap.keySet()) {
                if (!TextUtils.isEmpty(serialDetail.getAllocId()) && TextUtils.equals(serialDetail.getAllocId(), serialDetailInitList.get(pos).getAllocId())) {
                    if (Integer.parseInt(serialDetail.getQtyUnpkEa()) <= 0) {//如果该未拣货数量小于等于0，从HashMap移除
                        pickNoMap.remove(pos);//在拣货列表删除商品
                    } else {//否则减序列号未拣货数量
                        pickNoMap.put(pos, serialDetail.getQtyUnpkEa());
                    }
                    Log.d(TAG, "整个序列号拣货操作时间：" + (new Date().getTime() - startTime));
                    return;
                }
            }
        } catch (Exception e) {
            Log.d(TAG, "操作拣货成功后(RF逻辑失败)：" + getTime());
            showMsg(R.string.DataException);
        }
    }

    @Override
    public void setPallets(String pallets) {
        if (null != this.pallets) {
            this.pallets.setText(pallets);
        }
    }

    @Override
    public void scanSerialDetail(String skuCode) {
        //搜索序列号商品
        serialNumber.clearFocus();
        serialNumber.requestFocus();
        String currentSerialNumber = getSerialNumber();

        if (seriallMap.get(currentSerialNumber) != null) {
            showMsg(R.string.SerialNumberScanned);
            serialNumber.setEnabled(true);
            playErrorSoundPool();
            return;
        }

        boolean isEqual = TextUtils.equals(currentSerialNumber, Utils.getProductCode(currentSerialNumber));
        skuCode = isEqual ? skuCode : Utils.getProductCode(currentSerialNumber);
        String serialNum = Utils.getSerialNum(currentSerialNumber);

        Map<Integer, String> pickNoMap = new HashMap<>();
        if (serialMap.get(skuCode + ";" + serialNum) != null) {//商品列表有扫描的（商品编码；序列号）
            pickNoMap = serialMap.get(skuCode + ";" + serialNum);
        } else if (serialMap.get(skuCode + ";") != null) {
            pickNoMap = serialMap.get(skuCode + ";");
        }

        for (Integer pos : pickNoMap.keySet()) {
            SerialDetailRequest item = serialDetailInitList.get(pos);

            if ("Y".equals(item.getIsSerial())) {//判断是否是序列号商品
                if (TextUtils.isEmpty(item.getSerialNo())) {//商品中的序列号为空
                    palletPickingConfirmPresenter.getWMSRF_PK_GetInvBySerialNo(item);
                    return;
                } else {
                    if (serialNum.equals(item.getSerialNo())) {
                        palletPickingConfirmPresenter.getWMSRF_PK_UpdateSoSerial(item);
                        return;
                    }
                }
            } else {
                //搜索非序列号商品
                setViewData(item);
                return;
            }
        }

        //商品不存在列表
        showMsg(R.string.ProductDoesNotExistInPickingCollection);
        if (serialDetailList.size() != 0) {
            palletPickingConfirmPresenter.getRfSavePickLog(serialDetailList.get(0).getSoNo(), skuCode);
        } else {
            palletPickingConfirmPresenter.getRfSavePickLog(getSoNo(), skuCode);
        }
        initView();
        playErrorSoundPool();
        Log.d(TAG, "整个序列号拣货操作时间：" + (new Date().getTime() - startTime));
    }

    @Override
    public void scanSerialDetailAll(String body) {
        JSONObject jsonObject = JSON.parseObject(body);
        String skuCode = jsonObject.getString("skuCode");
        String ownerCode = jsonObject.getString("ownerCode");
        String checkModelNo = jsonObject.getString("checkModelNo");

        //搜索序列号商品
        serialNumber.clearFocus();
        serialNumber.requestFocus();
        String currentSerialNumber = getSerialNumber();

        if (seriallMap.get(currentSerialNumber) != null) {
            showMsg(R.string.SerialNumberScanned);
            serialNumber.setEnabled(true);
            playErrorSoundPool();
            return;
        }

        boolean isEqual = TextUtils.equals(currentSerialNumber, Utils.getProductCode(currentSerialNumber));
        skuCode = isEqual ? skuCode : Utils.getProductCode(currentSerialNumber);
        String serialNum = Utils.getSerialNum(currentSerialNumber);

        Map<Integer, String> pickNoMap = new HashMap<>();
        if (serialMap.get(skuCode + ";" + serialNum + ";" + ownerCode) != null) {//商品列表有扫描的（商品编码;序列号;货主）
            pickNoMap = serialMap.get(skuCode + ";" + serialNum + ";" + ownerCode);
        } else if (serialMap.get(skuCode + ";;" + ownerCode) != null) {
            pickNoMap = serialMap.get(skuCode + ";;" + ownerCode);
        } else if (serialMap.get(skuCode + ";" + serialNum + ";") != null) {
            pickNoMap = serialMap.get(skuCode + ";" + serialNum + ";");
        } else if (serialMap.get(skuCode + ";;") != null) {
            pickNoMap = serialMap.get(skuCode + ";;");
        }

        for (Integer pos : pickNoMap.keySet()) {
            SerialDetailRequest item = serialDetailInitList.get(pos);

            if ("Y".equals(item.getIsSerial())) {//判断是否是序列号商品
                if (TextUtils.isEmpty(item.getSerialNo())) {//商品中的序列号为空
                    palletPickingConfirmPresenter.getWMSRF_PK_GetInvBySerialNo(item);
                    return;
                } else {
                    if (serialNum.equals(item.getSerialNo())) {
                        palletPickingConfirmPresenter.getWMSRF_PK_UpdateSoSerial(item);
                        return;
                    }
                }
            } else {
                if (!"Y".equals(checkModelNo)) {
                    //搜索非序列号商品
                    setViewData(item);
                    return;
                } else {
                    if (Utils.getModelNo(getSerialNumber()).equals(item.getLotAtt05())) {
                        setViewData(item);
                        return;
                    }
                }
            }
        }

        //商品不存在列表
        showMsg(R.string.ProductDoesNotExistInPickingCollection);
        if (serialDetailList.size() != 0) {
            palletPickingConfirmPresenter.getRfSavePickLog(serialDetailList.get(0).getSoNo(), skuCode);
        } else {
            palletPickingConfirmPresenter.getRfSavePickLog(getSoNo(), skuCode);
        }
        initView();
        playErrorSoundPool();
        Log.d(TAG, "整个序列号拣货操作时间：" + (new Date().getTime() - startTime));
    }

    @Override
    public void numberPickingSuccessfully() {
        Bundle bundle = new Bundle();
        bundle.putString(Constants.BROADCAST_CODE, "clean");
        Intent i = new Intent(Constants.BROADCAST_ACTION);
        i.putExtras(bundle);
        sendBroadcast(i);
        Utils.start_Activity(this, PalletPickingActivity.class);
        showMsg(R.string.PalletPickingSuccess);
    }

    @Override
    public long getTime() {
        long currentTime = new Date().getTime();
        long lastTime = currentTime - startTime;
//        time = new Date().getTime();
        return lastTime;
    }

    @Override
    public void setTime(long time) {
        this.time = time;
    }

    @Override
    public String getTrayCode() {
        return null == palletCode ? "" : palletCode.getText().toString().trim();
    }

    @Override
    public void setTrayCode(String traceId) {
        palletCode.setText(traceId);
    }

    @Override
    public void focus(boolean isTrayCode) {
        if (isTrayCode) {
            palletCode.postDelayed(new Runnable() {
                @Override
                public void run() {
                    palletCode.clearFocus();
                    palletCode.requestFocus();
                }
            }, 100);
        } else {
            serialNumber.postDelayed(new Runnable() {
                @Override
                public void run() {
                    serialNumber.clearFocus();
                    serialNumber.requestFocus();
                }
            }, 100);
        }
    }

    @Override
    public void requestFocus() {
        serialNumber.setEnabled(true);
        serialNumber.postDelayed(new Runnable() {
            @Override
            public void run() {
                serialNumber.clearFocus();
                serialNumber.requestFocus();
            }
        }, 200);
    }


    @Override
    public void printZZMB() {
        // 初始化需要打印的页面
        View bluetoothPrintView = LayoutInflater.from(this).inflate(R.layout.item_bluetooth_print_loading_no_zzmb, null);
        TextView tv_containerNumber = bluetoothPrintView.findViewById(R.id.tv_containerNumber);//顾家家居
        ImageView img_qrCode = bluetoothPrintView.findViewById(R.id.img_qrCode);//二维码图片
        TextView tv_qrCode = bluetoothPrintView.findViewById(R.id.tv_qrCode);//二维码地址
        TextView tv_address = bluetoothPrintView.findViewById(R.id.tv_address);//地址
        TextView tv_customer_name = bluetoothPrintView.findViewById(R.id.tv_customer_name);//客户名称
        TextView tv_goods_no = bluetoothPrintView.findViewById(R.id.tv_goods_no);//货号
        TextView tv_type = bluetoothPrintView.findViewById(R.id.tv_type);//型号
        TextView tv_specs = bluetoothPrintView.findViewById(R.id.tv_specs);//规格(父件/子件)

        tv_containerNumber.setText(Html.fromHtml("<strong><font>"+getString(R.string.GuJiaJiaJu)+"</font></strong>"));
        tv_qrCode.setText(Html.fromHtml("<strong><font>" + getLogisticNo() + "</font></strong>"));
        tv_address.setText(Html.fromHtml("<strong><font>" + rfPrintLabelScanSerialNumberEntity.getConsigneeAddress() + "</font></strong>"));
        tv_customer_name.setText(rfPrintLabelScanSerialNumberEntity.getCustomerName());
        tv_goods_no.setText(rfPrintLabelScanSerialNumberEntity.getItemNo());
        tv_type.setText(rfPrintLabelScanSerialNumberEntity.getModel());
        tv_specs.setText((TextUtils.isEmpty(rfPrintLabelScanSerialNumberEntity.getFatherSpecifications()) ? "" : rfPrintLabelScanSerialNumberEntity.getFatherSpecifications())
                + "/"
                + (TextUtils.isEmpty(rfPrintLabelScanSerialNumberEntity.getSpecifications()) ? "" : rfPrintLabelScanSerialNumberEntity.getSpecifications()));

        img_qrCode.setImageBitmap(QRUtils.getInstance().createBarcode(PalletPickingConfirmActivity.this, getLogisticNo(), 250, 50));
        //将view转成Bitmap进行打印
        Bitmap bmp = Utils.view2Bitmap(bluetoothPrintView);
        bluetoothPrintUtil.initBluetoothDevice(this, bmp);
        bluetoothPrintUtil.setOnPrintSuccess(new BluetoothPrintUtil.ICallBack() {
            @Override
            public void onPrintSuccess() {

            }
        });
    }

    public void printDSMB() {
        //初始化需要打印的页面
        View bluetoothPrintView = LayoutInflater.from(this).inflate(R.layout.item_bluetooth_print_loading_no, null);
        TextView tv_containerNumber = bluetoothPrintView.findViewById(R.id.tv_containerNumber);//顾家家居
        ImageView img_qrCode = bluetoothPrintView.findViewById(R.id.img_qrCode);//二维码图片
        TextView tv_qrCode = bluetoothPrintView.findViewById(R.id.tv_qrCode);//二维码地址
        TextView tv_address = bluetoothPrintView.findViewById(R.id.tv_address);//地址
        TextView tv_logistics_companies = bluetoothPrintView.findViewById(R.id.tv_logistics_companies);//物流公司
        TextView tv_customer_name = bluetoothPrintView.findViewById(R.id.tv_customer_name);//客户名称
        TextView tv_goods_code = bluetoothPrintView.findViewById(R.id.tv_goods_code);//料号
        TextView tv_modelNo = bluetoothPrintView.findViewById(R.id.tv_modelNo);//番号
        TextView tv_goods_no = bluetoothPrintView.findViewById(R.id.tv_goods_no);//货号
        TextView tv_type = bluetoothPrintView.findViewById(R.id.tv_type);//型号
        TextView tv_specs = bluetoothPrintView.findViewById(R.id.tv_specs);//规格(父件/子件)
        TextView tv_outdate = bluetoothPrintView.findViewById(R.id.tv_outdate);//出库日期

        tv_containerNumber.setText(Html.fromHtml("<strong><font>"+getString(R.string.GuJiaJiaJu)+"</font></strong>"));
        tv_qrCode.setText(Html.fromHtml("<strong><font>" + getLogisticNo() + "</font></strong>"));
        tv_address.setText(Html.fromHtml("<strong><font>" + rfPrintLabelScanSerialNumberEntity.getConsigneeAddress() + "</font></strong>"));
        tv_logistics_companies.setText(Html.fromHtml("<strong><font>" + rfPrintLabelScanSerialNumberEntity.getLicensePlateNumber() + "</font></strong>"));
        tv_customer_name.setText(rfPrintLabelScanSerialNumberEntity.getCustomerName());
        tv_goods_code.setText(rfPrintLabelScanSerialNumberEntity.getSkuCode());
        tv_modelNo.setText(rfPrintLabelScanSerialNumberEntity.getModelNo());
        tv_goods_no.setText(rfPrintLabelScanSerialNumberEntity.getItemNo());
        tv_type.setText(rfPrintLabelScanSerialNumberEntity.getModel());
        tv_specs.setText((TextUtils.isEmpty(rfPrintLabelScanSerialNumberEntity.getFatherSpecifications()) ? "" : rfPrintLabelScanSerialNumberEntity.getFatherSpecifications())
                + "/"
                + (TextUtils.isEmpty(rfPrintLabelScanSerialNumberEntity.getSpecifications()) ? "" : rfPrintLabelScanSerialNumberEntity.getSpecifications()));
        tv_outdate.setText(rfPrintLabelScanSerialNumberEntity.getOutDate());

        img_qrCode.setImageBitmap(QRUtils.getInstance().createBarcode(PalletPickingConfirmActivity.this, getLogisticNo(), 250, 50));
        //将view转成Bitmap进行打印
        Bitmap bmp = Utils.view2Bitmap(bluetoothPrintView);
        bluetoothPrintUtil.initBluetoothDevice(this, bmp);
        bluetoothPrintUtil.setOnPrintSuccess(new BluetoothPrintUtil.ICallBack() {
            @Override
            public void onPrintSuccess() {
                printNo++;
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                    }
                });
            }
        });

    }

    /**
     * 设置打印数据
     *
     * @param body
     */
    @Override
    public void setPrintData(String body) {
        rfPrintLabelScanSerialNumberEntity = JSON.parseObject(body, RfPrintLabelScanSerialNumberEntity.class);
    }

    @Override
    public void printNotSerial(String body) {
        if (!TextUtils.isEmpty(body)) {
            try {
                JSONArray jsonArray = JSON.parseArray(body);
                for (int i = 0; i < jsonArray.size(); i++) {
                    JSONObject jsonObject = jsonArray.getJSONObject(i);
                    if (!jsonObject.getBoolean("print")) {
                        return;
                    }

                    this.setPrintData(jsonObject.getString("printData"));

                    String printTemplate = jsonObject.getString("printTemplate");
                    if ("ZZMB".equals(printTemplate)) {
                        this.printZZMB();
                    } else if ("DSMB".equals(printTemplate)) {
                        this.printDSMB();
                    }
                }
            } catch (Exception e) {
                Log.e("打印报错", e.getMessage());
            }
        }
    }

    @Override
    public void print(String body) {
        System.out.println(body);
        if (!TextUtils.isEmpty(body)) {
            try {
                JSONObject jsonObject = JSON.parseObject(body);
                if (!jsonObject.getBoolean("print")) {
                    return;
                }

                this.setPrintData(jsonObject.getString("printData"));

                String printTemplate = jsonObject.getString("printTemplate");
                if ("ZZMB".equals(printTemplate)) {
                    this.printZZMB();
                } else if ("DSMB".equals(printTemplate)) {
                    this.printDSMB();
                }
            } catch (Exception e) {
                Log.e("打印报错", e.getMessage());
            }
        }
    }

    @Override
    public void printStockLabel(StockLabelPrintEntity.DetailListBean detailListBean) {
        //初始化需要打印的页面
        View bluetoothPrintView = LayoutInflater.from(this).inflate(R.layout.item_bluetooth_print_stock_label, null);
        ImageView img_qrCode = bluetoothPrintView.findViewById(R.id.img_qrCode);//托盘码二维码图片
        TextView tv_1 = bluetoothPrintView.findViewById(R.id.tv_1);//装载号
        TextView tv_customer_name = bluetoothPrintView.findViewById(R.id.tv_customer_name);//客户名称
        TextView tv_3 = bluetoothPrintView.findViewById(R.id.tv_3);//包装件数
        TextView tv_4 = bluetoothPrintView.findViewById(R.id.tv_4);//托数
        TextView tv_4_title = bluetoothPrintView.findViewById(R.id.tv_4_title);//托数
        TextView tv_5 = bluetoothPrintView.findViewById(R.id.tv_tray_no);//托盘码

        String logisticNo = detailListBean.getLogisticNo();
        tv_1.setText(Html.fromHtml("<strong><font>" + logisticNo + "</font></strong>"));
        tv_customer_name.setText(Html.fromHtml("<strong><font>" + detailListBean.getConsigneeName() + "</font></strong>"));
        tv_3.setText(String.format("%.1f", detailListBean.getQtyAll()));
//        tv_4.setText(String.valueOf(detailListBean.getLoTrayQtyAll().intValue()));
        tv_4.setVisibility(View.GONE);
        tv_4_title.setVisibility(View.GONE);
        tv_5.setText(String.valueOf(detailListBean.getTrayCode()));

//        img_qrCode.setImageBitmap(QRUtils.getInstance().createBarCodeWithText(StockLabelDetailActivity.this, detailListBean.getTrayCode(), 700, 60));
        img_qrCode.setImageBitmap(QRUtils.getInstance().createQRCode(detailListBean.getTrayCode(), 60, 60));
        //将view转成Bitmap进行打印
        Bitmap bmp = Utils.view2BitmapRotate90(bluetoothPrintView);
        bluetoothPrintUtil.initBluetoothDevice(this, bmp);
        bluetoothPrintUtil.setOnPrintSuccess(new BluetoothPrintUtil.ICallBack() {
            @Override
            public void onPrintSuccess() {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                    }
                });
            }
        });
    }

    @Override
    public void clearScanInfo() {
        serialNumber.setText("");
        storehouse.setText("");
        norms.setText("");
        pickingNumber.setText("");
    }
}
