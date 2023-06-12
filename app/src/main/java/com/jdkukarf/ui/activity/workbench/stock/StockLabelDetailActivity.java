package com.jdkukarf.ui.activity.workbench.stock;

import android.graphics.Bitmap;
import android.text.Html;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.jdkukarf.R;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.QueryDetailStockEntity;
import com.jdkukarf.model.entity.StockLabelPrintEntity;
import com.jdkukarf.model.util.BluetoothPrintUtil;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.StockLabelDetailPresenter;
import com.jdkukarf.view.IStockLabelDetailView;
import com.jdkukarf.widget.CleanEditText;

import java.util.ArrayList;
import java.util.List;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import butterknife.BindView;
import butterknife.OnClick;
import cn.bertsir.zbar.utils.QRUtils;

/**
 * Description:备货标签详情
 */
public class StockLabelDetailActivity extends BaseActivity implements IStockLabelDetailView {
    @BindView(R.id.tv_pallet_code)
    AppCompatTextView tvPalletCode; //托盘号
    @BindView(R.id.tv_loading_no)
    AppCompatTextView tvLoadingNo; //装载号
    @BindView(R.id.tv_loading_port)
    AppCompatTextView tvLoadingPort; //装车口
    @BindView(R.id.tv_location)
    AppCompatTextView tvLocation; //库位
    @BindView(R.id.tv_num)
    AppCompatTextView tvnum; //数量
    @BindView(R.id.et_package_num)
    CleanEditText et_package_num; //包装件数
    @BindView(R.id.recyclerview)
    RecyclerView recyclerview; //item

    private StockLabelDetailPresenter stockLabelDetailPresenter;
    private BaseQuickAdapter<QueryDetailStockEntity.InvLotLocStockDetailBean, BaseViewHolder> adapter;
    private List<QueryDetailStockEntity.InvLotLocStockDetailBean> list = new ArrayList<>();

    private BluetoothPrintUtil bluetoothPrintUtil;

    @Override
    protected int initContentView() {
        return R.layout.activity_stock_label_detail;
    }

    @Override
    protected void initView() {
        setToolBarTitle("标签打印");
        initAdapter();
    }

    @Override
    protected void initData() {
        stockLabelDetailPresenter = new StockLabelDetailPresenter(this);

        bluetoothPrintUtil = new BluetoothPrintUtil();
        bluetoothPrintUtil.setInitBluetooth(false);

        stockLabelDetailPresenter.queryDetailStock();

    }

    public void initAdapter() {
        adapter = new BaseQuickAdapter<QueryDetailStockEntity.InvLotLocStockDetailBean, BaseViewHolder>(R.layout.item_goods_list_prepare_goods_shelves, list) {
            @Override
            protected void convert(@NonNull BaseViewHolder helper, QueryDetailStockEntity.InvLotLocStockDetailBean item) {
                helper.setText(R.id.tv_goods_code, item.getSkuCode());
                helper.setText(R.id.tv_goods_name, item.getSkuName());
                helper.setText(R.id.tv_serial_no, item.getSerialNo());
                helper.setText(R.id.tv_qty, String.valueOf(item.getQty()));
            }
        };
        recyclerview.setLayoutManager(new LinearLayoutManager(this));
        adapter.setOnLoadMoreListener(null, recyclerview);
        recyclerview.setAdapter(adapter);
    }

    @Override
    public void setView(JSONObject jsonObject) {
        tvPalletCode.setText(jsonObject.getString("trayCode"));
        tvLoadingNo.setText(jsonObject.getString("logisticNo"));
        tvLoadingPort.setText(jsonObject.getString("loadPort"));
        tvLocation.setText(jsonObject.getString("locCode"));
        tvnum.setText(String.valueOf(jsonObject.getDouble("qtyAll")));
        et_package_num.setText(String.valueOf(jsonObject.getDouble("qtyAll")));

        refresh(JSONArray.parseArray(jsonObject.getString("invLotLocStockDetail"), QueryDetailStockEntity.InvLotLocStockDetailBean.class));
    }

    @Override
    public String getLogisticNo() {
        return null == tvLoadingNo ? "" : tvLoadingNo.getText().toString().trim();
    }

    @Override
    public String getTrayCode() {
        return null == tvPalletCode ? "" : tvPalletCode.getText().toString().trim();
    }

    @Override
    public String getQtyAll() {
        return null == et_package_num ? "" : et_package_num.getText().toString().trim();
    }

    @Override
    public void print(StockLabelPrintEntity.DetailListBean detailListBean) {
        //初始化需要打印的页面
        View bluetoothPrintView = LayoutInflater.from(this).inflate(R.layout.item_bluetooth_print_stock_label, null);
        ImageView img_qrCode = bluetoothPrintView.findViewById(R.id.img_qrCode);//托盘码二维码图片
        TextView tv_loading_no = bluetoothPrintView.findViewById(R.id.tv_loading_no);//装载号非后4位
        TextView tv_1 = bluetoothPrintView.findViewById(R.id.tv_1);//装载号后4位
        TextView tv_customer_name = bluetoothPrintView.findViewById(R.id.tv_customer_name);//客户名称
        TextView tv_3 = bluetoothPrintView.findViewById(R.id.tv_3);//包装件数
        TextView tv_4 = bluetoothPrintView.findViewById(R.id.tv_4);//托数
        TextView tv_5 = bluetoothPrintView.findViewById(R.id.tv_tray_no);//托盘码

        String logisticNo = detailListBean.getLogisticNo();
        int logisticNoLength = TextUtils.isEmpty(logisticNo) ? 0 : logisticNo.length();
        tv_loading_no.setText(Html.fromHtml("<font>" + (logisticNoLength > 4 ? logisticNo.substring(0, logisticNoLength - 5) : "") + "</font>"));
        tv_1.setText(Html.fromHtml("<strong><font>" + (logisticNoLength > 4 ? logisticNo.substring(logisticNoLength - 4) : logisticNo) + "</font></strong>"));
        tv_customer_name.setText(Html.fromHtml("<strong><font>" + detailListBean.getConsigneeName() + "</font></strong>"));
        tv_3.setText(String.format("%.1f", detailListBean.getQtyAll()) + "/" + String.format("%.1f", detailListBean.getLoQtyAll()));
        tv_4.setText(String.valueOf(detailListBean.getLoTrayQtyAll().intValue()));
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
    protected void setListener() {

    }

    @OnClick({R.id.btn_confirm})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.btn_confirm://操作按钮
                stockLabelDetailPresenter.stockLabelPrint();
                break;
        }
    }

    @Override
    public String getSerialNo() {
        return null == getIntent() ? "" : getIntent().getStringExtra("serialNo");
    }

    @Override
    public String getPalletCode() {
        return null == getIntent() ? "" : getIntent().getStringExtra("palletCode");
    }

    public void refresh(List<QueryDetailStockEntity.InvLotLocStockDetailBean> data) {
        list.clear();
        adapter.addData(null == data ? new ArrayList<>() : data);
        adapter.notifyDataSetChanged();
    }
}
