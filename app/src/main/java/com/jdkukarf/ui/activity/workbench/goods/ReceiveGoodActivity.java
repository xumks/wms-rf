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
import com.jdkukarf.presenter.ReceiveGoodsPresenter;
import com.jdkukarf.view.IReceiveGoodsView;
import com.jdkukarf.widget.CleanEditText;

import butterknife.BindView;
import butterknife.OnClick;

/**
 * 序列号收货
 * Created by 89005386 on 2019/1/2.
 */
public class ReceiveGoodActivity extends BaseActivity implements IReceiveGoodsView {

    @BindView(R.id.receiveBill)
    CleanEditText receiveBill;           //送货单号
    @BindView(R.id.warehouseBill)
    CleanEditText warehouseBill;       //入库单号
    @BindView(R.id.add)
    Button add;                        //序列号添加
    @BindView(R.id.collection)
    Button collection;               //序列号采集
    @BindView(R.id.remove)
    Button remove;                    //序列号剔除
    @BindView(R.id.query)
    Button query;                     //查询按钮

    private ReceiveGoodsPresenter receiveGoodsPresenter;
    public static final int CODE_100 = 100;    //跳转到序列号加入页面
    public static final int CODE_200 = 200;    //跳转到序列号剔除页面
    public static final int CODE_300 = 300;    //跳转到序列号收集页面
    public static final int CODE_400 = 400;    //查询不跳转
    public static final String RECEIVE_ENTITY = "entity";

    @Override
    protected int initContentView() {
        return R.layout.activity_receive_goods;
    }

    @Override
    protected void initView() {
        setToolBarTitle("序列号收货");
    }

    @Override
    protected void initData() {
        receiveGoodsPresenter = new ReceiveGoodsPresenter(this);
    }

    @Override
    protected void setListener() {
        //入库单号
        warehouseBill.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if ((i == EditorInfo.IME_ACTION_UNSPECIFIED && (keyEvent != null && keyEvent.getKeyCode() == KeyEvent.KEYCODE_ENTER && keyEvent.getAction() == KeyEvent.ACTION_UP))
                        || i == EditorInfo.IME_ACTION_DONE) {
                    receiveGoodsPresenter.queryWarehouseBill(CODE_400, false, true);           //查询入库单号
                }
                return false;
            }
        });
        //送货单号
        receiveBill.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if ((i == EditorInfo.IME_ACTION_UNSPECIFIED && (keyEvent != null && keyEvent.getKeyCode() == KeyEvent.KEYCODE_ENTER && keyEvent.getAction() == KeyEvent.ACTION_UP))
                        || i == EditorInfo.IME_ACTION_DONE) {
                    receiveGoodsPresenter.queryWarehouseBill(CODE_400, true, false);           //查询入库单号
                }
                return false;
            }
        });
    }

    @OnClick({R.id.add, R.id.remove, R.id.collection, R.id.query})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.add://序列号加入
                receiveGoodsPresenter.queryWarehouseBill(CODE_100, false, true);
                break;
            case R.id.remove://序列号剔除
                receiveGoodsPresenter.queryWarehouseBill(CODE_200, false, true);
                break;
            case R.id.collection://序列号采集
                receiveGoodsPresenter.queryWarehouseBill(CODE_300, false, true);
                break;
            case R.id.query: {
                receiveGoodsPresenter.queryWarehouseBill(CODE_400, true, false);
                break;
            }
        }
    }

    @Override
    public String getReceiveBill() {
        return receiveBill.getText().toString().trim();
    }

    @Override
    public String getWarehouseBill() {
        return warehouseBill.getText().toString().trim();
    }

    @Override
    public void setWarehouseBill(String s) {
        warehouseBill.setText(s);
        warehouseBill.setSelection(warehouseBill.length());
        warehouseBill.requestFocus();
    }

    //跳转至指定的页面
    @Override
    public void startActivity(int code) {
        Utils.start_Activity(this, ReceiveGoodAddActivity.class,
                Utils.getBasicNameValuePair("type", code),
                Utils.getBasicNameValuePair(RECEIVE_ENTITY, JSONObject.toJSONString(receiveGoodsPresenter.getEntity())));
    }

    @Override
    public void setGetReceiveBill(boolean isEnable) {

    }

    @Override
    public void requestFocus() {

    }

}
