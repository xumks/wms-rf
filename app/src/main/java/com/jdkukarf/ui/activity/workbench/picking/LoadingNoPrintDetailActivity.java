package com.jdkukarf.ui.activity.workbench.picking;

import android.annotation.SuppressLint;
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

import com.alibaba.fastjson.JSON;
import com.jakewharton.rxbinding2.view.RxView;
import com.jakewharton.rxbinding2.widget.RxTextView;
import com.jdkukarf.R;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.RfPrintLabelScanSerialNumberEntity;
import com.jdkukarf.model.util.BluetoothPrintUtil;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.LoadingNoPrintDetailPresenter;
import com.jdkukarf.view.ILoadingNoPrintDetailView;


import java.util.concurrent.TimeUnit;

import butterknife.BindView;
import cn.bertsir.zbar.utils.QRUtils;
import io.reactivex.functions.Consumer;

public class LoadingNoPrintDetailActivity extends BaseActivity implements ILoadingNoPrintDetailView {
    @BindView(R.id.ed_loadingNo)
    com.jdkukarf.widget.CleanEditText ed_loadingNo;
    @BindView(R.id.ed_barcode)
    com.jdkukarf.widget.CleanEditText ed_barcode;
    @BindView(R.id.tv_print_num_total_num)
    TextView tv_print_num_total_num;
    @BindView(R.id.tv_goods_code)
    TextView tv_goods_code;
    @BindView(R.id.tv_address)
    TextView tv_address;
    @BindView(R.id.btn_print)
    Button btn_print;
    @BindView(R.id.btn_clean)
    Button btn_clean;
    @BindView(R.id.tv_customer_name)
    TextView tv_customer_name;
    @BindView(R.id.tv_modelNo)
    TextView tv_modelNo;
    @BindView(R.id.tv_goods_no)
    TextView tv_goods_no;
    @BindView(R.id.tv_type)
    TextView tv_type;
    @BindView(R.id.tv_specs)
    TextView tv_specs;

    private LoadingNoPrintDetailPresenter loadingNoPrintDetailPresenter;
    private int printNo = 0;
    private BluetoothPrintUtil bluetoothPrintUtil;
    private RfPrintLabelScanSerialNumberEntity rfPrintLabelScanSerialNumberEntity;
    private String logisticNo = "";

    @Override
    protected int initContentView() {
        return R.layout.activity_loading_no_print_detail;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getString(R.string.PrintShippingLabel));

        requestFocus();
    }

    @Override
    protected void initData() {
        loadingNoPrintDetailPresenter = new LoadingNoPrintDetailPresenter(this);
        bluetoothPrintUtil = new BluetoothPrintUtil();
        bluetoothPrintUtil.setInitBluetooth(false);

        // modified by yuxueqing on 2022-10-11 废弃，https://wiki-sso.kukahome.com/pages/viewpage.action?pageId=28600168
//        rfPrintLabelScanSerialNumberEntity = JSON.parseObject(getIntent().getStringExtra("rfPrintLabelScanSerialNumberEntity"), RfPrintLabelScanSerialNumberEntity.class);
//        tv_loadingNo.setText(getIntent().getStringExtra("logisticNo"));
//        tv_address.setText(rfPrintLabelScanSerialNumberEntity.getConsigneeAddress());
//        tv_customer_name.setText(rfPrintLabelScanSerialNumberEntity.getCustomerName());
//        tv_print_num_total_num.setText(printNo + "/" + rfPrintLabelScanSerialNumberEntity.getTotalNumber());
        btn_print.setEnabled(false);
    }

    @SuppressLint("CheckResult")
    @Override
    protected void setListener() {
        RxView.clicks(btn_print).throttleFirst(1, TimeUnit.SECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        print();
                        requestFocus();
                    }
                });
        RxView.clicks(btn_clean).throttleFirst(1, TimeUnit.SECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        ed_barcode.setText("");
                        setGoodsData(new RfPrintLabelScanSerialNumberEntity());
                        btn_print.setEnabled(false);
                        requestFocus();
                    }
                });
        //RF扫描调用事件
        ed_barcode.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    loadingNoPrintDetailPresenter.RfPrintLabelScanSerialNumber();
                }
                return false;
            }
        });

        //RF扫描调用事件
        ed_loadingNo.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    loadingNoPrintDetailPresenter.RfPrintLabelScanLogisticNo();
                }
                return false;
            }
        });

        RxTextView.textChanges(ed_barcode)
                .subscribe(new Consumer<CharSequence>() {
                    @Override
                    public void accept(CharSequence charSequence) throws Exception {
                        if (charSequence.length() == 0) {
                            setGoodsData(new RfPrintLabelScanSerialNumberEntity());
                            btn_print.setEnabled(false);
                        }
                    }
                });
    }

    public void requestFocus() {
        ed_barcode.postDelayed(new Runnable() {
            @Override
            public void run() {
                ed_barcode.clearFocus();
                ed_barcode.requestFocus();
            }
        }, 200);
    }

    @Override
    public String getLoadingNo() {
        return ed_loadingNo.getText().toString().trim();
    }

    @Override
    public String getBarcode() {
        return ed_barcode.getText().toString().trim();
    }

    @Override
    public void scan(boolean isPrint, String json) {
        btn_print.setEnabled(isPrint);
        RfPrintLabelScanSerialNumberEntity current = JSON.parseObject(json, RfPrintLabelScanSerialNumberEntity.class);
        if (null != current) {
            rfPrintLabelScanSerialNumberEntity.setSkuCode(current.getSkuCode());
            rfPrintLabelScanSerialNumberEntity.setModelNo(current.getModelNo());
            rfPrintLabelScanSerialNumberEntity.setItemNo(current.getItemNo());
            rfPrintLabelScanSerialNumberEntity.setModel(current.getModel());
            rfPrintLabelScanSerialNumberEntity.setSpecifications(current.getSpecifications());
            rfPrintLabelScanSerialNumberEntity.setOutDate(current.getOutDate());
            rfPrintLabelScanSerialNumberEntity.setFatherSpecifications(TextUtils.isEmpty(current.getFatherSpecifications()) ? "" : current.getFatherSpecifications());
            rfPrintLabelScanSerialNumberEntity.setPrintTemplate(current.getPrintTemplate());
            setGoodsData(rfPrintLabelScanSerialNumberEntity);

            print();
            requestFocus();
        }
    }

    public void print() {
        if (rfPrintLabelScanSerialNumberEntity != null && "ZZMB".equals(rfPrintLabelScanSerialNumberEntity.getPrintTemplate())) {
            printZZMB();
        } else {
            printDSMB();
        }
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
        if (!TextUtils.isEmpty(rfPrintLabelScanSerialNumberEntity.getCategoryName()) &&
                rfPrintLabelScanSerialNumberEntity.getCategoryName().toUpperCase().indexOf("LAZBOY") >= 0) {
            tv_containerNumber.setText(Html.fromHtml("<strong><font>乐至宝</font></strong>"));
        } else {
            tv_containerNumber.setText(Html.fromHtml("<strong><font>"+getString(R.string.GuJiaJiaJu)+"</font></strong>"));
        }
        tv_qrCode.setText(Html.fromHtml("<strong><font>" + getLogisticNo() + "</font></strong>"));
        tv_address.setText(Html.fromHtml("<strong><font>" + rfPrintLabelScanSerialNumberEntity.getConsigneeAddress() + "</font></strong>"));
        tv_logistics_companies.setText(Html.fromHtml("<strong><font>" + rfPrintLabelScanSerialNumberEntity.getLicensePlateNumber() + "</font></strong>"));
        tv_customer_name.setText(Html.fromHtml("<strong><font>" + rfPrintLabelScanSerialNumberEntity.getCustomerName() + "</font></strong>"));
        // tv_goods_code.setText(Html.fromHtml("<strong><font>" + rfPrintLabelScanSerialNumberEntity.getSkuCode() + "</font></strong>"));
        // tv_customer_name.setText(rfPrintLabelScanSerialNumberEntity.getCustomerName());
        tv_goods_code.setText(rfPrintLabelScanSerialNumberEntity.getSkuCode());
        tv_modelNo.setText(rfPrintLabelScanSerialNumberEntity.getModelNo());
        // tv_goods_no.setText(rfPrintLabelScanSerialNumberEntity.getItemNo());

        tv_goods_no.setText(Html.fromHtml("<strong><font>" + rfPrintLabelScanSerialNumberEntity.getItemNo()+ "</font></strong>"));

        tv_type.setText(rfPrintLabelScanSerialNumberEntity.getModel());
        tv_specs.setText((TextUtils.isEmpty(rfPrintLabelScanSerialNumberEntity.getFatherSpecifications()) ? "" : rfPrintLabelScanSerialNumberEntity.getFatherSpecifications())
                + "/"
                + (TextUtils.isEmpty(rfPrintLabelScanSerialNumberEntity.getSpecifications()) ? "" : rfPrintLabelScanSerialNumberEntity.getSpecifications()));
        tv_outdate.setText(rfPrintLabelScanSerialNumberEntity.getOutDate());

        img_qrCode.setImageBitmap(QRUtils.getInstance().createBarcode(LoadingNoPrintDetailActivity.this, getLogisticNo(), 250, 50));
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
                        tv_print_num_total_num.setText(printNo + "/" + rfPrintLabelScanSerialNumberEntity.getTotalNumber());
                    }
                });
            }
        });

    }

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
        tv_address.setText(rfPrintLabelScanSerialNumberEntity.getConsigneeAddress());
        tv_customer_name.setText(Html.fromHtml("<strong><font>" + rfPrintLabelScanSerialNumberEntity.getCustomerName()+ "</font></strong>"));
        tv_goods_no.setText(rfPrintLabelScanSerialNumberEntity.getItemNo());
        tv_type.setText(rfPrintLabelScanSerialNumberEntity.getModel());
        tv_specs.setText((TextUtils.isEmpty(rfPrintLabelScanSerialNumberEntity.getFatherSpecifications()) ? "" : rfPrintLabelScanSerialNumberEntity.getFatherSpecifications())
                + "/"
                + (TextUtils.isEmpty(rfPrintLabelScanSerialNumberEntity.getSpecifications()) ? "" : rfPrintLabelScanSerialNumberEntity.getSpecifications()));

        img_qrCode.setImageBitmap(QRUtils.getInstance().createBarcode(LoadingNoPrintDetailActivity.this, getLogisticNo(), 250, 50));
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
                        tv_print_num_total_num.setText(printNo + "/" + rfPrintLabelScanSerialNumberEntity.getTotalNumber());
                    }
                });
            }
        });

    }

    private void setGoodsData(RfPrintLabelScanSerialNumberEntity rfPrintLabelScanSerialNumberEntity) {
        tv_goods_code.setText(rfPrintLabelScanSerialNumberEntity.getSkuCode());
        tv_modelNo.setText(rfPrintLabelScanSerialNumberEntity.getModelNo());
        tv_goods_no.setText(rfPrintLabelScanSerialNumberEntity.getItemNo());
        tv_type.setText(rfPrintLabelScanSerialNumberEntity.getModel());
        tv_specs.setText((TextUtils.isEmpty(rfPrintLabelScanSerialNumberEntity.getFatherSpecifications()) ? "" : rfPrintLabelScanSerialNumberEntity.getFatherSpecifications())
                + "/"
                + (TextUtils.isEmpty(rfPrintLabelScanSerialNumberEntity.getSpecifications()) ? "" : rfPrintLabelScanSerialNumberEntity.getSpecifications()));
    }

    /**
     * 设置打印数据
     *
     * @param body
     */
    @Override
    public void setPrintData(String body) {
        rfPrintLabelScanSerialNumberEntity = JSON.parseObject(body, RfPrintLabelScanSerialNumberEntity.class);
        if (TextUtils.isEmpty(getLoadingNo())) {
            setLogisticNo(rfPrintLabelScanSerialNumberEntity.getLogisticNo());
        } else {
            setLogisticNo(getLoadingNo());
        }
        tv_address.setText(rfPrintLabelScanSerialNumberEntity.getConsigneeAddress());
        tv_customer_name.setText(rfPrintLabelScanSerialNumberEntity.getCustomerName());
        tv_print_num_total_num.setText(printNo + "/" + rfPrintLabelScanSerialNumberEntity.getTotalNumber());
    }

    @Override
    public void setLoadingNo(String loadingNo) {
        ed_loadingNo.setText(loadingNo);
    }

    public String getLogisticNo() {
        return logisticNo;
    }

    public void setLogisticNo(String logisticNo) {
        this.logisticNo = logisticNo;
    }
}
