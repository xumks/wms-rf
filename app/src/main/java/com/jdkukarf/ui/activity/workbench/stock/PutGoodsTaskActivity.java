package com.jdkukarf.ui.activity.workbench.stock;

import android.text.TextUtils;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.jdkukarf.R;
import com.jdkukarf.global.Constants;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.AdvAsndetailsEntity;
import com.jdkukarf.model.entity.AsnDetailsEntity;
import com.jdkukarf.model.entity.ItemEntity;
import com.jdkukarf.model.entity.ItemPutGoodsGoEntity;
import com.jdkukarf.model.entity.SerialDetailEntity;
import com.jdkukarf.model.entity.TaskContSerialDetailEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.PutGoodsGoPresenter;
import com.jdkukarf.presenter.PutGoodsTaskPresenter;
import com.jdkukarf.ui.activity.login.ServerChangeActivity;
import com.jdkukarf.ui.adapter.Adapter_GoodsSelectListItem;
import com.jdkukarf.ui.adapter.Adapter_GoodsSelectTaskListItem;
import com.jdkukarf.ui.adapter.Adapter_ListSelect;
import com.jdkukarf.view.IPutGoodsTaskView;
import com.jdkukarf.view.ITaskCancelView;
import com.jdkukarf.widget.CleanEditText;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.OnClick;

/**
 * Description:托盘移动
 */
public class PutGoodsTaskActivity extends BaseActivity implements IPutGoodsTaskView {

    @BindView(R.id.tv_orderNo)
    TextView tv_orderNo; //

    @BindView(R.id.tv_car_no)
    TextView tv_car_no; //

    @BindView(R.id.tv_loading_port)
    TextView tvLoadingPort; //

    @BindView(R.id.tv_leftTorrCnt)
    TextView tv_leftTorrCnt; //

    @BindView(R.id.tv_selectGoodsCnt)
    TextView tv_selectGoodsCnt; //

    @BindView(R.id.cb_selectAll)
    CheckBox cb_selectAll;

    @BindView(R.id.btn_confirm)
    Button btn_confirm; //上架确认-按钮
    @BindView(R.id.tv_hint)
    TextView tv_hint;
    @BindView(R.id.recyclerview)
    RecyclerView mRecyclerView;


    private PutGoodsTaskPresenter putGoodsTaskPresenter;
    private Adapter_GoodsSelectTaskListItem adapter;
    private String palletCode;
    private String loadPort;
    private String loadPortName;

    private List<ItemPutGoodsGoEntity> itemPutGoodsGoEntities;


    private int plNum;
    private int qtyPkEa;
    private int returnCode;
    private String returnMessage;
    private String vehicleNo;

    @Override
    public void setPlNum(int plNum) {
        this.plNum = plNum;
        this.tv_leftTorrCnt.setText(plNum + "");
    }

    @Override
    public int getPlNum() {
        return plNum;
    }

    @Override
    public void setQtyPkEa(int qtyPkEa) {
        this.qtyPkEa = qtyPkEa;
        this.tv_selectGoodsCnt.setText(qtyPkEa + "");
    }

    @Override
    public int getQtyPkEa() {
        return qtyPkEa;
    }

    @Override
    public void setReturnCode(int returnCode) {
        this.returnCode = returnCode;
    }

    @Override
    public int getReturnCode() {
        return returnCode;
    }

    @Override
    public void setReturnMessage(String returnMessage) {
        this.returnMessage = returnMessage;
    }

    @Override
    public String getReturnMessage() {
        return returnMessage;
    }

    @Override
    public void setVehicleNo(String vehicleNo) {
        this.vehicleNo = vehicleNo;
        this.tv_car_no.setText(vehicleNo);
    }

    @Override
    public String getVehicleNo() {
        return vehicleNo;
    }

    @Override
    protected int initContentView() {
        return R.layout.activity_put_goods_task;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getString(R.string.LoadingTask));

        palletCode = getIntent().getStringExtra("palletCode");
        loadPort = getIntent().getStringExtra("loadPort");
        loadPortName = getIntent().getStringExtra("loadPortName");

        tv_orderNo.setText(palletCode);
        tvLoadingPort.setText(loadPortName);

        adapter = new Adapter_GoodsSelectTaskListItem(R.layout.item_put_goods_go_select, this);

        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setOrientation(RecyclerView.VERTICAL);
        mRecyclerView.setItemAnimator(new DefaultItemAnimator());
        mRecyclerView.setLayoutManager(layoutManager);

        mRecyclerView.setAdapter(adapter);
    }

    @Override
    protected void initData() {
        putGoodsTaskPresenter = new PutGoodsTaskPresenter(this);
        putGoodsTaskPresenter.loadData(PutGoodsTaskActivity.this);
    }

    @Override
    protected void setListener() {
//        etOrderCode.setOnEditorActionListener(new TextView.OnEditorActionListener() {
//            @Override
//            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
//                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
//                    if (TextUtils.isEmpty(getPalletCode())) {
//                        showMsg(R.string.InvalidBookingNumber);
//                        return false;
//                    }
//                    putGoodsTaskPresenter.cancelTask("", true, false);
//                }
//                return false;
//            }
//        });


        if (cb_selectAll.isChecked()) {
            for (ItemPutGoodsGoEntity item : itemPutGoodsGoEntities) {
                if (item instanceof ItemPutGoodsGoEntity) {
                    item.setiSel(1);
                }
            }
        }

        adapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter adapter, View view, int position) {
                try {
                    for (ItemPutGoodsGoEntity item : itemPutGoodsGoEntities) {
                        if (adapter.getItem(position) instanceof ItemPutGoodsGoEntity) {
                            if (item.getiSel() == 0) {
                                item.setiSel(1);
                            } else {
                                item.setiSel(0);
                            }
                        }
                    }

                } catch (Exception e) {
                    Log.d(PutGoodsTaskActivity.class.getName(), e.getMessage());
                    return;
                }
            }
        });

        adapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                try {
                    if (adapter.getItem(position) instanceof ItemPutGoodsGoEntity) {
                        ItemPutGoodsGoEntity  itemPutGoodsGoEntity = (ItemPutGoodsGoEntity) adapter.getItem(position);
                        if (itemPutGoodsGoEntity.getiSel() == 0) {
                            itemPutGoodsGoEntity.setiSel(1);
                        } else {
                            itemPutGoodsGoEntity.setiSel(0);
                        }

                        adapter.notifyDataSetChanged();
                    }

                } catch (Exception e) {
                    Log.d(PutGoodsTaskActivity.class.getName(), e.getMessage());
                    return;
                }
            }
        });


    }

    @OnClick({R.id.btn_confirm, R.id.cb_selectAll})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.btn_confirm://确认接口
                putGoodsTaskPresenter.createTask(PutGoodsTaskActivity.this, false, true);
                break;
            case R.id.cb_selectAll:
                if (cb_selectAll.isChecked()) {
                    for (ItemPutGoodsGoEntity item : itemPutGoodsGoEntities) {
                        if (item instanceof ItemPutGoodsGoEntity) {
                            item.setiSel(1);
                        }
                    }
                }

        }
    }


    @Override
    public String getPalletCode() {
        return palletCode;
    }

    @Override
    public void setPalletCode(String palletCode) {
        this.palletCode = palletCode;
    }

    @Override
    public String getLoadPort() {
        return loadPort;
    }

    @Override
    public void setLoadPort(String loadPort) {
        this.loadPort = loadPort;
    }

    @Override
    public void setItemPutGoodsGoEntities(List<ItemPutGoodsGoEntity> itemPutGoodsGoEntities) {
        this.itemPutGoodsGoEntities = itemPutGoodsGoEntities;

        if (itemPutGoodsGoEntities == null || itemPutGoodsGoEntities.size() == 0) {
            mRecyclerView.setVisibility(View.GONE);
            tv_hint.setVisibility(View.VISIBLE);
            tv_hint.setText(getString(R.string.NoBoxDataAvailable));
        } else {
            adapter.setNewData(new ArrayList<Object>(itemPutGoodsGoEntities));
            adapter.notifyDataSetChanged();
        }
    }

    @Override
    public List<ItemPutGoodsGoEntity> getItemPutGoodsGoEntities() {
        return this.itemPutGoodsGoEntities;
    }


}

