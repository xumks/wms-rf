package com.jdkukarf.ui.activity.workbench.picking;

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
import com.jdkukarf.model.util.BluetoothPrintUtil;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.NumberPickingComfirePresent;
import com.jdkukarf.view.INumberPickingComfireView;
import com.jdkukarf.widget.CleanEditText;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import cn.bertsir.zbar.utils.QRUtils;

/**
 * Created by 89005386 on 2019/1/7.
 * 序列号拣货页面
 */
public class NumberPickingComfireActivity extends BaseActivity implements INumberPickingComfireView {

    @BindView(R.id.receiveAddress)
    TextView receiveAddress;//收货地址
    @BindView(R.id.finishCounts)
    TextView finishCounts;//已完成件数
    @BindView(R.id.counts)
    TextView counts;//总件数
    @BindView(R.id.serialNumber)
    CleanEditText serialNumber;//序列号
    @BindView(R.id.query)
    Button query;//查看按钮
    @BindView(R.id.storehouse)
    CleanEditText storehouse;//库位
    @BindView(R.id.norms)
    CleanEditText norms;//规格
    @BindView(R.id.itemNumber)
    CleanEditText itemNumber;//货号
    @BindView(R.id.pickingNumber)
    CleanEditText pickingNumber;//提货数
    @BindView(R.id.confirm)
    Button confirm;//确认按钮
    @BindView(R.id.statement)
    Button statement;//结单按钮

    private RfPrintLabelScanSerialNumberEntity rfPrintLabelScanSerialNumberEntity;
    private BluetoothPrintUtil bluetoothPrintUtil;
    private NumberPickingComfirePresent numberPickingComfirePresent;
    private SerialDetailRequest serialDetail;
    private List<SerialDetailRequest> serialDetailList;//能扫描的商品列表（如果拣货数量<=0会被删除）
    private List<String> seriallList = new ArrayList<>();
    private Map<String, String> seriallMap = new HashMap<>();//key:扫描的序列号，value:扫描的序列号
    private List<SerialDetailRequest> serialDetailInitList;//能扫描的商品列表（接口提供）
    private Map<String, Map<Integer, String>> serialMap = new HashMap<>();//key:【skuCode;serialNo】，value:（key:在serialDetailList的pos;,value:能拣货的pickNum）

    // key skuCode;parentSerialNo;ownercode
    private Map<String, List<Integer>> parentSerialNoMap = new HashMap<>();
    public static final String TAG = "序列号拣货";
    public long time;
    public long startTime;
    private int printNo = 0;

    @Override
    public boolean isPlaySoundPool() {
        return true;
    }

    @Override
    protected int initContentView() {
        return R.layout.activity_number_picking_comfire;
    }

    @Override
    public void initView() {
        serialNumber.setEnabled(true);

        getWindow().getDecorView().post(new Runnable() {
            public void run() {
                serialNumber.clearFocus();
                serialNumber.requestFocus();
            }
        });
        setToolBarTitle(getResources().getString(R.string.number_picking_comfire));
        storehouse.setEnabled(false);
        norms.setEnabled(false);
        itemNumber.setEnabled(false);
        pickingNumber.setEnabled(false);
        confirm.setEnabled(false);
        storehouse.setText("");
        norms.setText("");
        itemNumber.setText("");
        pickingNumber.setText("");
    }

    @Override
    protected void initData() {
        numberPickingComfirePresent = new NumberPickingComfirePresent(this);

        JSONObject jsonObject = JSON.parseObject(Constants.BIGDATA);
        if (jsonObject == null) {
            showMsg("获取数据异常");
            finish();
            return;
        }
        if (!TextUtils.isEmpty(jsonObject.getString("address"))) {
            receiveAddress.setText(jsonObject.getString("address"));
        }
        if (!TextUtils.isEmpty(jsonObject.getString("qtySoUnpkEa"))) {
            counts.setText(jsonObject.getString("qtySoUnpkEa"));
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
            String parentSerialKey = serialDetailRequest.getSkuCode() + ";" + serialDetailRequest.getParentSerialNo() + ";" + serialDetailRequest.getOwnerCode() + ";" + serialDetailRequest.getLocCode();
            List<Integer> serialKeyList = parentSerialNoMap.get(parentSerialKey);
            if (serialKeyList == null) {
                serialKeyList = new ArrayList<>();
                parentSerialNoMap.put(parentSerialKey, serialKeyList);
            }
            serialKeyList.add(pos);
        }

        bluetoothPrintUtil = new BluetoothPrintUtil();
        bluetoothPrintUtil.setInitBluetooth(false);
    }

    @Override
    protected void setListener() {
        //RF扫描调用事件
        //商品编码
        serialNumber.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if ((i == EditorInfo.IME_ACTION_UNSPECIFIED && (keyEvent != null && keyEvent.getKeyCode() == KeyEvent.KEYCODE_ENTER && keyEvent.getAction() == KeyEvent.ACTION_UP))
                        || i == EditorInfo.IME_ACTION_DONE) {
                    time = new Date().getTime();
                    startTime = new Date().getTime();
                    serialNumber.setEnabled(false);
                    numberPickingComfirePresent.getWMSRF_PK_CheckSerialNo();
                }
                return true;
            }
        });
    }

    @OnClick({R.id.query, R.id.statement, R.id.confirm})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.query://查看（只能看，不能点，所以onActivityResult代码无效）
                if (serialDetailList == null) {
                    showMsg("序列号列表为空！");
                    return;
                }
                Constants.BIGDATA = JSON.toJSONString(serialDetailList);
                Utils.start_ActivityForResult(this, NumberPickingSelectActivity.class, Constants.INVENTORY_CODE);
                break;
            case R.id.confirm://确认
                numberPickingComfirePresent.getWMSRF_PK_SavePick_new(true);
                break;
            case R.id.statement://结单
                numberPickingComfirePresent.getWMSRF_PK_SavePick_new(false);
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
                    numberPickingComfirePresent.getWMSRF_PK_CheckSerialNo();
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
        itemNumber.setText(serialDetail.getDef4() + serialDetail.getSkuCode());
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
            requestFocus();
        }
    }

    @Override
    public String getSerialNumber() {
//        return Utils.getNewInput(getApplicationContext(), serialNumber.getText().toString().trim());
        return serialNumber.getText().toString().trim();
    }

    @Override
    public String getPickingNumber() {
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
        System.out.println("serialDetail1111---->"+ JSON.toJSONString(serialDetail));
        System.out.println("serialDetailList1--```1111```-->"+ JSON.toJSONString(serialDetailList));

        try {
            int count = Integer.parseInt(counts.getText().toString().trim());//未扫件数
            int finishCount = Integer.parseInt(finishCounts.getText().toString().trim());//已完成件数
            int qtyUnpkEa = Integer.parseInt(serialDetail.getQtyUnpkEa());//商品的qtyUnpkEa
            int picking = Integer.parseInt(getPickingNumber());//拣货输入框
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

            System.out.println("serialDetail-22222---->"+ JSON.toJSONString(serialDetail));
            System.out.println("serialDetailList1--```2222```-->"+ JSON.toJSONString(serialDetailList));

            if (Integer.parseInt(serialDetail.getQtyUnpkEa()) <= 0) {//判断商品的qtyUnpkEa是否小于等于0

                System.out.println("asdfasdfasdfasdfasdfads");
                //serialDetailList.remove(serialDetail);//在拣货列表删除商品

                for (int i = 0; i < serialDetailList.size(); i++) {
                    SerialDetailRequest serialDetailRequest = serialDetailList.get(i);

                    if (serialDetailRequest.getAllocId().equals(serialDetail.getAllocId())) {
                        serialDetailList.remove(i);
                    }
                }
            }
            System.out.println("serialDetailList1--```33333```-->"+ JSON.toJSONString(serialDetailList));


            for (SerialDetailRequest serialDetailRequest : serialDetailList) {
                System.out.println("serialDetailRequest.getAllocId()--->"+serialDetailRequest.getAllocId());
            }

            //非序列号商品在扫完之后需要点击确认才能放开序列号输入框，并添加到搜索框
            serialNumber.setEnabled(true);
            //非序列号商品可以重复扫描序列号
//            seriallList.add(getSerialNumber());

            Map<Integer, String> pickNoMap = new HashMap<>();
            if (serialMap.get(serialDetail.getSkuCode() + ";" + serialDetail.getSerialNo() + ";" + serialDetail.getOwnerCode()) != null) {//取相同商品、相同序列号、相同货主的HashMap
                pickNoMap = serialMap.get(serialDetail.getSkuCode() + ";" + serialDetail.getSerialNo() + ";" + serialDetail.getOwnerCode());
            }
//            else if(parentSerialNoMap.get(serialDetail.getSkuCode() + ";" + serialDetail.getParentSerialNo() + ";" + serialDetail.getOwnerCode() + ";" + serialDetail.getLocCode()) != null) {
//                List<Integer> posList = parentSerialNoMap.get(serialDetail.getSkuCode() + ";" + serialDetail.getParentSerialNo() + ";" + serialDetail.getOwnerCode() + ";" + serialDetail.getLocCode());
//                pickNoMap = new HashMap<>();
//                for (Integer pos : posList) {
//                    pickNoMap.put(pos, serialDetailInitList.get(pos).getQtyUnpkEa());
//                }
//            }
            else if (serialMap.get(serialDetail.getSkuCode() + ";;" + serialDetail.getOwnerCode()) != null) {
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
            showMsg("数据异常！");
        }
    }

    @Override
    public void setPallets(String pallets) {

    }

    @Override
    public void scanSerialDetail(String skuCode) {
        //搜索序列号商品
        serialNumber.clearFocus();
        serialNumber.requestFocus();
        String currentSerialNumber = getSerialNumber();

        if (seriallMap.get(currentSerialNumber) != null) {
            showMsg("该序列号已扫描过了！");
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
                    numberPickingComfirePresent.getWMSRF_PK_GetInvBySerialNo(item);
                    return;
                } else {
                    if (serialNum.equals(item.getSerialNo())) {
                        numberPickingComfirePresent.getWMSRF_PK_UpdateSoSerial(item);
                        return;
                    }
                }
            } else {
                //搜索非序列号商品
                setViewData(item);
                return;
            }
        }

        // 商品不存在列表
        showMsg("该商品不存在拣货集合中！");
        if (serialDetailList.size() != 0) {
            numberPickingComfirePresent.getRfSavePickLog(serialDetailList.get(0).getSoNo(), skuCode);
        } else {
            numberPickingComfirePresent.getRfSavePickLog(getSoNo(), skuCode);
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
        String parentSerialNo = jsonObject.getString("parentSerialNo");
        String locCode = jsonObject.getString("locCode");
        //搜索序列号商品
        serialNumber.clearFocus();
        serialNumber.requestFocus();
        String currentSerialNumber = getSerialNumber();

        if (seriallMap.get(currentSerialNumber) != null) {
            showMsg("该序列号已扫描过了！");
            playErrorSoundPool();
            return;
        }

        boolean isEqual = TextUtils.equals(currentSerialNumber, Utils.getProductCode(currentSerialNumber));
        skuCode = isEqual ? skuCode : Utils.getProductCode(currentSerialNumber);
        String serialNum = Utils.getSerialNum(currentSerialNumber);

        Map<Integer, String> pickNoMap = new HashMap<>();
        if (serialMap.get(skuCode + ";" + serialNum + ";" + ownerCode) != null) {//商品列表有扫描的（商品编码;序列号;货主）
            pickNoMap = serialMap.get(skuCode + ";" + serialNum + ";" + ownerCode);
        }
//        else if(parentSerialNoMap.get(skuCode + ";" + parentSerialNo + ";" + ownerCode + ";" + locCode) != null) {
//            List<Integer> posList = parentSerialNoMap.get(skuCode + ";" + parentSerialNo + ";" + ownerCode + ";" + locCode);
//            pickNoMap = new HashMap<>();
//            for (Integer pos : posList) {
//                SerialDetailRequest serialDetailRequest = serialDetailInitList.get(pos);
//                if(!TextUtils.isEmpty(serialDetailRequest.getParentSerialNo()) && serialDetailRequest.getParentSerialNo().equals(parentSerialNo)){
//                    pickNoMap.put(pos, serialDetailInitList.get(pos).getQtyUnpkEa());
//                } else if(TextUtils.isEmpty(serialDetailRequest.getParentSerialNo())) {
//                    pickNoMap.put(pos, serialDetailInitList.get(pos).getQtyUnpkEa());
//                }
//            }
//        }
        else if (serialMap.get(skuCode + ";;" + ownerCode) != null && !TextUtils.isEmpty(ownerCode)) {
            pickNoMap = serialMap.get(skuCode + ";;" + ownerCode);

            Map<Integer, String> pickNoMapNew = new HashMap<>();
            for (Integer pos : pickNoMap.keySet()) {
                SerialDetailRequest serialDetailRequest = serialDetailInitList.get(pos);
                if(!TextUtils.isEmpty(serialDetailRequest.getParentSerialNo())){
                    System.out.println(serialDetailRequest.getParentSerialNo());
                    System.out.println(parentSerialNo);

                    System.out.println("-------");

                    System.out.println(serialDetailRequest.getLocCode());
                    System.out.println(locCode);

                    System.out.println("========");

                    if(serialDetailRequest.getParentSerialNo().equals(parentSerialNo) && serialDetailRequest.getLocCode().equals(locCode)) {
                        pickNoMapNew.put(pos,serialDetailRequest.getQtyUnpkEa());
                    }
                } else {
                    String key1 = serialDetailRequest.getSkuCode() +";"+ serialDetailRequest.getOwnerCode() +";" + serialDetailRequest.getLocCode();
                    String key2 = skuCode +";"+ ownerCode +";" + locCode;
                    System.out.println(key1);
                    System.out.println(key2);
                    System.out.println("------------");
                    if (key1.equals(key2)) {
                        pickNoMapNew.put(pos,serialDetailRequest.getQtyUnpkEa());
                    }
                }
            }

            pickNoMap = pickNoMapNew;
        } else if (serialMap.get(skuCode + ";" + serialNum + ";") != null) {
            pickNoMap = serialMap.get(skuCode + ";" + serialNum + ";");
        } else if (serialMap.get(skuCode + ";;") != null) {
            pickNoMap = serialMap.get(skuCode + ";;");
        }

        for (Integer pos : pickNoMap.keySet()) {
            SerialDetailRequest item = serialDetailInitList.get(pos);
            if(!TextUtils.isEmpty(item.getParentSerialNo()) && !item.getParentSerialNo().equals(parentSerialNo)){
                continue;
            }

            System.out.println("pickNoMap--->"+pickNoMap);


            if ("Y".equals(item.getIsSerial())) {//判断是否是序列号商品
                // 如果是分配到套前缀的，则当成分配到库位的处理，即新增出库序列号信息
                if (TextUtils.isEmpty(item.getSerialNo()) || !TextUtils.isEmpty(item.getParentSerialNo())) {//商品中的序列号为空
                    numberPickingComfirePresent.getWMSRF_PK_GetInvBySerialNo(item);
                    return;
                } else {
                    if (serialNum.equals(item.getSerialNo())) {
                        numberPickingComfirePresent.getWMSRF_PK_UpdateSoSerial(item);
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
        showMsg("该商品不存在拣货集合中！");
        if (serialDetailList.size() != 0) {
            numberPickingComfirePresent.getRfSavePickLog(serialDetailList.get(0).getSoNo(), skuCode);
        } else {
            numberPickingComfirePresent.getRfSavePickLog(getSoNo(), skuCode);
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
        Utils.start_Activity(this, NumberPickingActivity.class);
        showMsg("序列号拣货成功！");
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
        return "";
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

        tv_containerNumber.setText(Html.fromHtml("<strong><font>顾家家居</font></strong>"));
        tv_qrCode.setText(Html.fromHtml("<strong><font>" + getLogisticNo() + "</font></strong>"));
//        tv_address.setText(Html.fromHtml("<strong><font>" + rfPrintLabelScanSerialNumberEntity.getConsigneeAddress() + "</font></strong>"));
//        tv_customer_name.setText(rfPrintLabelScanSerialNumberEntity.getCustomerName());
        tv_address.setText(rfPrintLabelScanSerialNumberEntity.getConsigneeAddress());
        tv_customer_name.setText(Html.fromHtml("<strong><font>" + rfPrintLabelScanSerialNumberEntity.getCustomerName()+ "</font></strong>"));
        tv_goods_no.setText(rfPrintLabelScanSerialNumberEntity.getItemNo());
        tv_type.setText(rfPrintLabelScanSerialNumberEntity.getModel());
        tv_specs.setText((TextUtils.isEmpty(rfPrintLabelScanSerialNumberEntity.getFatherSpecifications()) ? "" : rfPrintLabelScanSerialNumberEntity.getFatherSpecifications())
                + "/"
                + (TextUtils.isEmpty(rfPrintLabelScanSerialNumberEntity.getSpecifications()) ? "" : rfPrintLabelScanSerialNumberEntity.getSpecifications()));

        img_qrCode.setImageBitmap(QRUtils.getInstance().createBarcode(NumberPickingComfireActivity.this, getLogisticNo(), 250, 50));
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

        tv_containerNumber.setText(Html.fromHtml("<strong><font>顾家家居</font></strong>"));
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

        img_qrCode.setImageBitmap(QRUtils.getInstance().createBarcode(NumberPickingComfireActivity.this, getLogisticNo(), 250, 50));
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
}
