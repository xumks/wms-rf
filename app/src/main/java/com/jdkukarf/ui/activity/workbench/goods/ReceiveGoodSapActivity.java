package com.jdkukarf.ui.activity.workbench.goods;

import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.TextView;

import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.ReceiveGoodsSapPresenter;
import com.jdkukarf.presenter.ReceiveGoodsSapPresenter;
import com.jdkukarf.view.IReceiveGoodsView;
import com.jdkukarf.widget.CleanEditText;

import butterknife.BindView;
import butterknife.OnClick;

/**
 * 序列号收货
 * Created by 89005386 on 2019/1/2.
 */
public class ReceiveGoodSapActivity extends BaseActivity implements IReceiveGoodsView {

    @BindView(R.id.receiveBill)
    CleanEditText receiveBill;           //送货单号
    @BindView(R.id.collection)
    Button collection;               //获取订单

    private ReceiveGoodsSapPresenter receiveGoodsSapPresenter;
    public static final int CODE_100 = 100;    //跳转到序列号加入页面
    public static final int CODE_200 = 200;    //跳转到序列号剔除页面
    public static final int CODE_300 = 300;    //跳转到序列号收集页面
    public static final int CODE_400 = 400;    //查询不跳转
    public static final int CODE_500 = 500;    //跳转到序列号收集页面
    public static final String RECEIVE_ENTITY = "entity";

    private String asnNo;//入库单号

    @Override
    protected int initContentView() {
        return R.layout.activity_receive_goods_sap;
    }

    @Override
    protected void initView() {
        setToolBarTitle("序列号收货");
        setGetReceiveBill(false);
    }

    @Override
    protected void initData() {
        receiveGoodsSapPresenter = new ReceiveGoodsSapPresenter(this);
    }

    @Override
    protected void setListener() {
        //送货单号
        receiveBill.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                setGetReceiveBill(false);
                if ((i == EditorInfo.IME_ACTION_UNSPECIFIED && (keyEvent != null && keyEvent.getKeyCode() == KeyEvent.KEYCODE_ENTER && keyEvent.getAction() == KeyEvent.ACTION_UP))
                        || i == EditorInfo.IME_ACTION_DONE) {
                    receiveGoodsSapPresenter.queryWarehouseBill(CODE_500, true, false);           //查询入库单号
                }
                return false;
            }
        });
    }

    @OnClick({R.id.collection})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.collection://获取订单
                receiveGoodsSapPresenter.getRfReceiveDeliveryNoteGetLogisticNo(CODE_500);
                break;
        }
    }

    @Override
    public String getReceiveBill() {
        return receiveBill.getText().toString().trim();
    }

    @Override
    public String getWarehouseBill() {
        return asnNo;
    }

    @Override
    public void setWarehouseBill(String s) {
        this.asnNo = s;
    }

    //跳转至指定的页面
    @Override
    public void startActivity(int code) {
        Utils.start_Activity(this, ReceiveGoodAddSapActivity.class,
                Utils.getBasicNameValuePair("type", code),
                Utils.getBasicNameValuePair(RECEIVE_ENTITY, JSONObject.toJSONString(receiveGoodsSapPresenter.getEntity())));
    }

    @Override
    public void setGetReceiveBill(boolean isEnable) {
        collection.setEnabled(isEnable);
    }

    @Override
    public void requestFocus() {
        receiveBill.postDelayed(new Runnable() {
            @Override
            public void run() {
                receiveBill.clearFocus();
                receiveBill.requestFocus();
            }
        }, 200);

    }
}
