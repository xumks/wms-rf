package com.jdkukarf.ui.activity.workbench.inventory;

import android.content.Intent;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.TextView;

import com.alibaba.fastjson.JSON;
import com.jdkukarf.R;
import com.jdkukarf.global.Constants;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.TaskContSerialDetailEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.InventoryBySerialNoSecondPresenter;
import com.jdkukarf.view.IInventBySerialNoSecondView;
import com.jdkukarf.widget.CleanEditText;

import org.apache.http.message.BasicNameValuePair;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.OnClick;

/**
 * Description:序列号盘点
 */
public class InventoryBySerialNoSecondActivity extends BaseActivity implements IInventBySerialNoSecondView {

    @BindView(R.id.serialNo)
    CleanEditText serialNo; //序列号
    @BindView(R.id.btn_profit)
    Button btn_profit;
    @BindView(R.id.countQty)
    TextView countQty; //需盘点的商品总数
    @BindView(R.id.totalQty)
    TextView totalQty; //已盘点的商品总数

    private InventoryBySerialNoSecondPresenter inventoryBySerialNoSecondPresenter;

    private List<TaskContSerialDetailEntity> serialDetailList;
    private List<TaskContSerialDetailEntity> inventoryList;

    private String countNo; //序列号
    private String locCode; //库位

    private TextView toolBarRight;

    @Override
    protected int initContentView() {
        return R.layout.activity_inventory_by_serial_no_second;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getString(R.string.SerialNumberInventory));
        toolBarRight = getToolBarRight();
        toolBarRight.setVisibility(View.VISIBLE);
        toolBarRight.setText(getString(R.string.toView));
    }

    @Override
    protected void initData() {
        inventoryBySerialNoSecondPresenter = new InventoryBySerialNoSecondPresenter(this, this);
        inventoryList = new ArrayList<>();

        Intent intent = getIntent();
        this.countNo = (String) intent.getSerializableExtra("countNo");
        this.locCode = (String) intent.getSerializableExtra("locCode");
        inventoryBySerialNoSecondPresenter.querySerialDetailList(countNo, locCode);
    }

    @Override
    protected void setListener() {
        setToolBarRightl(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Utils.start_ActivityForResult(InventoryBySerialNoSecondActivity.this, InventoryBySerialNoSecondDetailActivity.class,
                        Constants.INVENTORY_CODE,
                        new BasicNameValuePair("inventoryList", JSON.toJSONString(inventoryList)));
            }
        });
        serialNo.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    if (TextUtils.isEmpty(serialNo.getText().toString().trim())) {
                        showMsg(R.string.PleaseScanOrEnterSerialNumber);
                        return false;
                    }
                    inventoryBySerialNoSecondPresenter.setScanValue();
                }
                return false;
            }
        });
    }

    @OnClick({R.id.btn_confirm, R.id.btn_profit, R.id.btn_confirmSerial})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.btn_confirm://确认盘点-按钮
                inventoryBySerialNoSecondPresenter.confirmInventory();
                break;
            case R.id.btn_profit://盘盈-按钮

                break;
            case R.id.btn_confirmSerial: //序列号确认-按钮
                confirmSerialAction();
                break;
        }
    }

    @Override
    public String getSerialNo() {
        return serialNo.getText().toString().trim();
    }

    @Override
    public void setBtn_profitEnabled(boolean b) {
        btn_profit.setEnabled(b);
    }

    // 将上一页跳进来序列号集合缓存起来，扫描的时候判断是不是在集合里面，
// 是的话将空值的countResult改为匹配"MATCH"，
// 如果countResult已经有值提示已盘，序列号不存在集合中才调用方法到后台，      ?????两种情况还是同时符合条件时
// 调用后台返回returnCode为0，4集合添加 countResult不一样的明细，看右边代码赋值，为3的时候调用盘盈的方法
    public void confirmSerialAction() {
        if (null != serialDetailList) {
            if (!getSerialNo().isEmpty()) {
                for (int i = 0; i < serialDetailList.size(); i++) {
                    TaskContSerialDetailEntity entity = serialDetailList.get(i);
                    if (entity.getSerialNo().equals(Utils.getSerialNum(getSerialNo()))) { //序列号已在集合中
                        if (entity.getCountResult().isEmpty()) {
                            entity.setCountResult("MATCH");
                            addTotalQty();
                            serialNo.setText("");
                            inventoryList.add(entity);
                            showMsg(R.string.SerialNumberConfirmationSuccess);
                        } else {
                            showMsg(R.string.SerialNumberAlreadyCounted);
                        }
                        break;
                    }
                    if (i == serialDetailList.size() - 1) {
                        //最后一个也没有匹配上
                        //TODO 后台查询
                        inventoryBySerialNoSecondPresenter.checkSerialNo(serialNo.getText().toString().trim());
                    }
                }
            } else {
                showMsg(R.string.PleaseEnterSerialNumber);
            }
        }

    }

    @Override
    public List<TaskContSerialDetailEntity> getInventoryDetailList() {
        return inventoryList;
    }

    @Override
    public String getCountNo() {
        return countNo;
    }

    @Override
    public String getLocCode() {
        return locCode;
    }

    @Override
    public void setSerialDetailList(List<TaskContSerialDetailEntity> serialDetailList) {
        this.serialDetailList = serialDetailList;
    }

    @Override
    public void setCountQty(String countQty) {
        this.countQty.setText(countQty);
    }

    @Override
    public void addToInventoryList(TaskContSerialDetailEntity taskContSerialDetailEntity) {
        this.inventoryList.add(taskContSerialDetailEntity);
        addTotalQty();
    }

    public void addTotalQty() {
        Integer total = Integer.parseInt(totalQty.getText().toString().trim()) + 1;
        totalQty.setText(total.toString());
    }

}
