package com.jdkukarf.ui.activity.workbench.loadvehicle;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.TextView;

import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.jakewharton.rxbinding2.view.RxView;
import com.jdkukarf.R;
import com.jdkukarf.global.Constants;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.EsCompany;
import com.jdkukarf.model.entity.ItemEntity;
import com.jdkukarf.model.entity.SerialDetailNewEntity;
import com.jdkukarf.model.entity.TransferLoadEntity;
import com.jdkukarf.model.util.ArithUtil;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.TransferLoadConfirmPresenter;
import com.jdkukarf.ui.activity.workbench.goods.CompleteLoadingActivity;
import com.jdkukarf.ui.adapter.Adapter_CompleteLoad_Add;
import com.jdkukarf.ui.adapter.Adapter_TransferLoad_Add;
import com.jdkukarf.ui.adapter.Adapter_TrayInfo_Add;
import com.jdkukarf.view.ITransferLoadConfirmView;
import com.jdkukarf.widget.CleanEditText;
import com.jdkukarf.widget.ListSelectDialog;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.functions.Consumer;

/**
 * Description: 调拨装车确认
 *
 * @author yuxueqing
 * @date 2022-02-16 16:25
 */
public class TransferLoadConfirmActivity extends BaseActivity implements ITransferLoadConfirmView {
    //序列号
    @BindView(R.id.serialNumber)
    CleanEditText serialNumber;
    //装车单号
    @BindView(R.id.ed_loadNo)
    CleanEditText edLoadNo;
    //装载号
    @BindView(R.id.ed_logisticsNo)
    CleanEditText edLogisticsNo;
    //已扫数据显示区
    @BindView(R.id.recycleView)
    RecyclerView mRecyclerView;
    //托盘信息显示区
    @BindView(R.id.trayInfoRecycleView)
    RecyclerView mTrayInfoRecycleView;
    //件数
    @BindView(R.id.numberCounts)
    TextView numberCounts;
    //板数
    @BindView(R.id.trayCounts)
    TextView trayCounts;
    //数量
    @BindView(R.id.serialNoQty)
    TextView serialNoQty;
    //装车确认
    @BindView(R.id.comfireReceive)
    Button comfireReceive;
    //序列号添加按钮（底部'确认'按钮）
    @BindView(R.id.add)
    Button add;
    //商品明细
    @BindView(R.id.skuInfo)
    Button skuInfoBtn;
    //托盘明细
    @BindView(R.id.trayInfo)
    Button trayInfoBtn;
    //托盘号扫描框
    @BindView(R.id.ed_trayNo)
    CleanEditText edTrayNo;
    // 调入仓库
    @BindView(R.id.tv_trwh)
    TextView tv_trwh;
    // 调入基地
    @BindView(R.id.tv_trbase)
    TextView tv_trbase;

    private TransferLoadConfirmPresenter transferLoadConfirmPresenter;
    private Adapter_TransferLoad_Add adapter;
    private Adapter_TrayInfo_Add trayInfoAdapter;
    private LinearLayoutManager layoutManager;
    private LinearLayoutManager trayInfoLayoutManager;
    private String ldNo = "";
    private SerialDetailNewEntity serialDetailEntity = null;// 当非序列号管理产品时，校验后的数据保存到这里

    // 仓库下拉框数据
    private List<ItemEntity> whList = new ArrayList<ItemEntity>();
    // 基地下拉框数据
    private List<ItemEntity> baseList = new ArrayList<ItemEntity>();
    // 选中的调入仓库
    private String whCode = "";
    // 选中的调入基地
    private String baseCode = "";

    @Override
    protected int initContentView() {
        return R.layout.transfer_load_confirm;
    }

    @Override
    public void initView() {
        // 装载号框获取焦点
        getWindow().getDecorView().post(new Runnable() {
            public void run() {
                edLogisticsNo.clearFocus();
                edLogisticsNo.requestFocus();
            }
        });

        initSkuAdataper();

        initTrayAdataper();

        serialNumber.setText("");
        numberCounts.setText("0");
        ldNo = "";
    }

    private void initTrayAdataper() {
        trayInfoAdapter = new Adapter_TrayInfo_Add(this);

        trayInfoLayoutManager = new LinearLayoutManager(this);
        trayInfoLayoutManager.setOrientation(RecyclerView.VERTICAL);

        mTrayInfoRecycleView.setItemAnimator(new DefaultItemAnimator());
        mTrayInfoRecycleView.setLayoutManager(trayInfoLayoutManager);
        mTrayInfoRecycleView.setAdapter(trayInfoAdapter);
    }

    private void initSkuAdataper() {
        adapter = new Adapter_TransferLoad_Add(this);

        layoutManager = new LinearLayoutManager(this);
        layoutManager.setOrientation(RecyclerView.VERTICAL);

        mRecyclerView.setItemAnimator(new DefaultItemAnimator());
        mRecyclerView.setLayoutManager(layoutManager);
        mRecyclerView.setAdapter(adapter);
    }

    @Override
    public void initData() {
        setToolBarTitle("调拨装车");

        transferLoadConfirmPresenter = new TransferLoadConfirmPresenter(this);

        TransferLoadEntity transferLoadEntity = (TransferLoadEntity) getIntent().getSerializableExtra("inParam");
        if (transferLoadEntity == null) {
            showMsg(R.string.FailedToRetrieveData);
            return;
        }

        edLoadNo.setText(transferLoadEntity.getLdNo());
        ldNo = transferLoadEntity.getLdNo();

        // 获取调入基地下拉框数据
        transferLoadConfirmPresenter.getBaseSelectBox();

        // 获取调入仓库下拉框数据
        transferLoadConfirmPresenter.getWhSelectBox();
    }

    @Override
    protected void setListener() {
        // 扫描序列号
        serialNumber.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if ((i == EditorInfo.IME_ACTION_UNSPECIFIED && (keyEvent != null && keyEvent.getKeyCode() == KeyEvent.KEYCODE_ENTER && keyEvent.getAction() == KeyEvent.ACTION_UP))
                        || i == EditorInfo.IME_ACTION_DONE) {
                    setAdapterData(false);
                }
                return true;
            }
        });
        // 删除商品信息
        adapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter adapter, View view, int position) {
                if (adapter.getData().get(position) == null) {
                    return;
                }
                //删除后台数据
                SerialDetailNewEntity data = (SerialDetailNewEntity) adapter.getData().get(position);
                transferLoadConfirmPresenter.removeTransferLoadSerialByPk(data, position);
            }
        });
        // 删除托盘信息
        trayInfoAdapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter adapter, View view, int position) {
                if (trayInfoAdapter.getData().get(position) == null) {
                    return;
                }
                SerialDetailNewEntity data = (SerialDetailNewEntity) trayInfoAdapter.getData().get(position);
                if (data == null) {
                    showMsg(R.string.DeleteFailed);
                    playErrorSoundPool();
                    return;
                }

                transferLoadConfirmPresenter.removeTrayInfoSerialByTrayNo(data, position);
            }
        });
        // 扫描装载号后自动聚焦到序列号框
        edLogisticsNo.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if ((i == EditorInfo.IME_ACTION_UNSPECIFIED && (keyEvent != null && keyEvent.getKeyCode() == KeyEvent.KEYCODE_ENTER && keyEvent.getAction() == KeyEvent.ACTION_UP)) || i == EditorInfo.IME_ACTION_DONE) {
                    requestSerialNumFocus();
                }
                return true;
            }
        });
        // 扫描托盘号
        edTrayNo.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if ((i == EditorInfo.IME_ACTION_UNSPECIFIED && (keyEvent != null && keyEvent.getKeyCode() == KeyEvent.KEYCODE_ENTER && keyEvent.getAction() == KeyEvent.ACTION_UP)) || i == EditorInfo.IME_ACTION_DONE) {
                    setAdapterData(false);
                }
                return true;
            }
        });
        RxView.clicks(tv_trwh)
                .throttleFirst(300, TimeUnit.MILLISECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        showListWhSelectDialog(whList);

                    }
                });
        RxView.clicks(tv_trbase)
                .throttleFirst(300, TimeUnit.MILLISECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        showListBaseSelectDialog(baseList);
                    }
                });
    }

    @OnClick({R.id.add, R.id.comfireReceive, R.id.skuInfo, R.id.trayInfo})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.add: {// 确认
                //
                setAdapterData(true);
                break;
            }
            case R.id.comfireReceive: {// 确认装车
                transferLoadConfirmPresenter.confirmLd();
                break;
            }
            case R.id.skuInfo: {
                mRecyclerView.setVisibility(View.VISIBLE);
                skuInfoBtn.setBackground(getResources().getDrawable(R.drawable.border1));
                skuInfoBtn.setTextColor(getResources().getColor(R.color.black));

                mTrayInfoRecycleView.setVisibility(View.GONE);
                trayInfoBtn.setBackground(getResources().getDrawable(R.color.text_color_hint));
                trayInfoBtn.setTextColor(getResources().getColor(R.color.white));
                break;
            }
            case R.id.trayInfo: {
                mRecyclerView.setVisibility(View.GONE);
                skuInfoBtn.setBackground(getResources().getDrawable(R.color.text_color_hint));
                skuInfoBtn.setTextColor(getResources().getColor(R.color.white));

                mTrayInfoRecycleView.setVisibility(View.VISIBLE);
                trayInfoBtn.setBackground(getResources().getDrawable(R.drawable.border1));
                trayInfoBtn.setTextColor(getResources().getColor(R.color.black));
                break;
            }
        }
    }

    // 非序列号管理产品，手动向适配器加入数据
    @Override
    public void addAdapterDataManual(SerialDetailNewEntity serialDetailEntity, Boolean addFlag) {
        Double goodsQuantity = Utils.getGoodsQuantity(this.getSerialNumber());
        if (goodsQuantity == 0D) {
            goodsQuantity = 1D;
        }
        this.enableQtyAndConfirm();
        this.setSerialDetailEntity(serialDetailEntity);
        this.setQty(goodsQuantity.intValue());

        if (addFlag) {
            addAdapterData(serialDetailEntity);
            this.disableQtyAndConfirm();
            this.setQty(1);
        }
    }

    @Override
    public String getSerialNumber() {
        return serialNumber.getText().toString().trim();
    }

    @Override
    public String getTrayNo() {
        return edTrayNo.getText().toString().trim();
    }

    @Override
    public boolean isPlaySoundPool() {
        return true;
    }

    @Override
    public void requestSerialNumFocus() {
        serialNumber.setEnabled(true);
        getWindow().getDecorView().post(new Runnable() {
            public void run() {
                serialNumber.clearFocus();
                serialNumber.requestFocus();
            }
        });
    }

    // 托盘号获取焦点
    @Override
    public void requestTrayNoFocus() {
        edTrayNo.setEnabled(true);
        getWindow().getDecorView().post(new Runnable() {
            public void run() {
                edTrayNo.clearFocus();
                edTrayNo.requestFocus();
            }
        });
    }

    @Override
    public Integer getQty() {
        return Integer.valueOf(serialNoQty.getText().toString().trim());
    }

    public void setQty(Integer qty) {
        serialNoQty.setText(qty + "");
    }

    private void setAdapterData(Boolean addFlag) {
        if (!TextUtils.isEmpty(getTrayNo())) {
            this.requestTrayNoFocus();
        } else {
            this.requestSerialNumFocus();
        }

        if (TextUtils.isEmpty(whCode) && TextUtils.isEmpty(getEdLogisticsNo())) {
//            showMsg(R.string.ScanOrEnterLoadNumber);
            showMsg(R.string.PleaseEnterLoadingNumberOrDestinationWarehouse);
            playErrorSoundPool();
            return;
        }
        if (TextUtils.isEmpty(getSerialNumber()) && TextUtils.isEmpty(getTrayNo())) {
            showMsg(R.string.PleaseScanOrEnterSerialNumberOrPalletNumber);
            playErrorSoundPool();
            return;
        }
        if (!TextUtils.isEmpty(getSerialNumber()) && TextUtils.isEmpty(Utils.getSerialNum(getSerialNumber()))) {
            showMsg(R.string.InvalidSerialNumber);
            playErrorSoundPool();
            return;
        }

        if (TextUtils.isEmpty(getQty().toString()) || !(getQty() instanceof Integer)) {
            showMsg(R.string.InvalidQuantityEntered);
            setQty(1);
            playErrorSoundPool();
            return;
        }

        // 当只扫描托盘号时，不管是序列号或非序列号直接保存
        if (TextUtils.isEmpty(getSerialNumber()) && !TextUtils.isEmpty(getTrayNo())) {
            addFlag = true;
        }

        // 检查序列号
        transferLoadConfirmPresenter.checkSerialNo(addFlag);
    }

    @Override
    public void addAdapterData(SerialDetailNewEntity entity) {
//        List<Object> list = adapter.getData();
//        Boolean addFlag = false;
//        if (list != null && list.size() > 0 && entity != null && !entity.isSerial()) {
//            for (int i = 0; i < list.size(); i++) {
//                Object item = list.get(i);
//                SerialDetailNewEntity one = (SerialDetailNewEntity) item;
//                if (!entity.isSerial() && entity.getSkuCode().equals(one.getSkuCode())) {
//                    Double qty = one.qty + entity.qty;
//                    one.setQty(qty);
//                    list.set(i, one);
//                    adapter.setData(i, one);
//                    numberCounts.setText("" + getAdaptSumQty());
//                    addFlag = true;
//                    break;
//                }
//            }
//        }

        adapter.addData(entity);
        numberCounts.setText("" + getAdaptSumQty());

        List<Object> trayInfoAdapterAddData = new ArrayList<>();

        List<Object> trayInfoAdapterDataList = trayInfoAdapter.getData();
        if (trayInfoAdapterDataList != null && trayInfoAdapterDataList.size() > 0) {
            Boolean traceIsExistsFlag = false;
            for (Object obj : trayInfoAdapterDataList) {
                SerialDetailNewEntity item = (SerialDetailNewEntity) obj;
                if (!TextUtils.isEmpty(entity.getTraceId()) && entity.getTraceId().equals(item.getTraceId())) {
                    traceIsExistsFlag = traceIsExistsFlag || true;
                }
            }

            if (!traceIsExistsFlag) {
                trayInfoAdapterAddData.add(entity);
            }

            if (trayInfoAdapterAddData != null && trayInfoAdapterAddData.size() > 0) {
                trayInfoAdapter.addData(trayInfoAdapterAddData);
                trayCounts.setText(trayInfoAdapter.getData().size() + "");
            }
        } else {
            if (!TextUtils.isEmpty(entity.getTraceId())) {
                trayInfoAdapter.addData(entity);
                trayCounts.setText(trayInfoAdapter.getData().size() + "");
            }
        }
    }

    public Double getAdaptSumQty() {
        Double sumQty = 0D;
        List<Object> list = adapter.getData();
        if (list != null && list.size() > 0) {
            for (int i = 0; i < list.size(); i++) {
                Object item = list.get(i);
                if (item instanceof List) {
                    List<SerialDetailNewEntity> items = (List<SerialDetailNewEntity>) item;
                    for (SerialDetailNewEntity serialDetailNewEntity : items) {
                        sumQty = ArithUtil.add(sumQty, serialDetailNewEntity.getQty());
                    }
                } else {
                    SerialDetailNewEntity one = (SerialDetailNewEntity) item;
                    sumQty = ArithUtil.add(sumQty, one.getQty());
                }
            }
        }

        return sumQty;
    }

    // 删除适配器中数据
    @Override
    public void removeAdaptData(int position) {
        adapter.remove(position);
        numberCounts.setText("" + getAdaptSumQty());
        this.requestSerialNumFocus();
    }

    // 删除商品信息
    @Override
    public void removeSkuAdaptData(String traceId) {
        if (TextUtils.isEmpty(traceId)) {
            return;
        }
        List<Object> list = adapter.getData();
        if (list.isEmpty()) {
            return;
        }

        List<SerialDetailNewEntity> skuAdaptData = new ArrayList<>();
        for (Object obj : list) {
            if (obj instanceof List) {
                List<SerialDetailNewEntity> entities = (List<SerialDetailNewEntity>) obj;
                for (SerialDetailNewEntity item : entities) {
                    if (TextUtils.isEmpty(item.getTraceId())) {
                        skuAdaptData.add(item);
                    } else if (!TextUtils.isEmpty(item.getTraceId()) && !traceId.equals(item.getTraceId())) {
                        skuAdaptData.add(item);
                    }
                }
            } else {
                SerialDetailNewEntity item = (SerialDetailNewEntity) obj;
                if (TextUtils.isEmpty(item.getTraceId())) {
                    skuAdaptData.add(item);
                } else if (!TextUtils.isEmpty(item.getTraceId()) && !traceId.equals(item.getTraceId())) {
                    skuAdaptData.add(item);
                }
            }
        }

        adapter.setNewData(new ArrayList());

        if (skuAdaptData.isEmpty()) {
            numberCounts.setText("" + 0);
            return;
        }

        for (SerialDetailNewEntity skuAdaptDatum : skuAdaptData) {
            adapter.addData(skuAdaptDatum);
        }

        numberCounts.setText("" + getAdaptSumQty());
    }

    // 删除托盘信息
    @Override
    public void removeTrayAdaptData(int position) {
        trayInfoAdapter.remove(position);
        trayCounts.setText("" + trayInfoAdapter.getData().size());
    }

    @Override
    public void removeTrayAdaptDataByIds(String traceId, Boolean flag) {
        if (TextUtils.isEmpty(traceId)) {
            return;
        }

        List<Object> adapterData = adapter.getData();
        if (adapterData.isEmpty()) {
            trayInfoAdapter.setNewData(null);
            trayCounts.setText("" + 0);
            return;
        }

        // 如果商品明细中还有这个托盘，则托盘不删除，否则删除托盘号
        if (!flag) {
            for (Object obj : adapterData) {
                SerialDetailNewEntity item = (SerialDetailNewEntity) obj;
                if (!TextUtils.isEmpty(item.getTraceId()) && traceId.equals(item.getTraceId())) {
                    return;
                }
            }
        }

        int traceCount = 0;
        for (Object obj : adapterData) {
            SerialDetailNewEntity item = (SerialDetailNewEntity) obj;
            if (!TextUtils.isEmpty(item.getTraceId()) && traceId.equals(item.getTraceId())) {
                traceCount += 1;
            }
        }

        if (traceCount >= 1) {
            return;
        }

        List<Object> list = trayInfoAdapter.getData();
        if (list.isEmpty()) {
            return;
        }

        List<SerialDetailNewEntity> trayAdaptData = new ArrayList<>();
        for (Object obj : list) {
            SerialDetailNewEntity item = (SerialDetailNewEntity) obj;
            if (!TextUtils.isEmpty(item.getTraceId()) && !traceId.equals(item.getTraceId())) {
                trayAdaptData.add(item);
            }
        }

        trayInfoAdapter.setNewData(new ArrayList<>());

        if (trayAdaptData.isEmpty()) {
            trayCounts.setText("" + 0);
            return;
        }

        for (SerialDetailNewEntity item : trayAdaptData) {
            trayInfoAdapter.addData(item);
        }
        trayCounts.setText("" + trayInfoAdapter.getData().size());
    }

    @Override
    public void setLdNo(String ldNo) {
        this.ldNo = ldNo;
    }

    @Override
    public String getLdNo() {
        return this.ldNo;
    }

    @Override
    public String getEdLogisticsNo() {
        return edLogisticsNo.getText().toString().trim();
    }

    @Override
    public void disableQtyAndConfirm() {
        add.setEnabled(false);
        serialNoQty.setEnabled(false);
    }

    @Override
    public void enableQtyAndConfirm() {
        add.setEnabled(true);
        serialNoQty.setEnabled(true);
    }

    public SerialDetailNewEntity getSerialDetailEntity() {
        return serialDetailEntity;
    }

    public void setSerialDetailEntity(SerialDetailNewEntity serialDetailEntity) {
        this.serialDetailEntity = serialDetailEntity;
    }

    /**
     * 回到调拨装车确认前页面
     */
    @Override
    public void toLastPage() {
        initView();
        //回到调拨装车确认前页面
        Bundle bundle = new Bundle();
        bundle.putString(Constants.BROADCAST_CODE, "clean");
        Intent i = new Intent(Constants.BROADCAST_ACTION);
        i.putExtras(bundle);
        sendBroadcast(i);
        Utils.start_Activity(this, TransferLoadActivity.class);
    }

    /**
     * 初始化仓库下拉框
     *
     * @param itemEntityList
     */
    @Override
    public void initWhSelectData(ArrayList<ItemEntity> itemEntityList) {
        whList = itemEntityList;
    }

    // 选择调入基地
    public void showListBaseSelectDialog(final List<ItemEntity> itemEntityList) {
        final ListSelectDialog dialog = new ListSelectDialog(this, "选择调入基地", itemEntityList);
        dialog.setCanceledOnTouchOutside(false);
        dialog.setItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                if (TextUtils.isEmpty(itemEntityList.get(position).getCode()) || TextUtils.isEmpty(itemEntityList.get(position).getTitle())) {
                    showMsg(R.string.BaseConfigurationError);
                } else {
                    if (!baseCode.equals(itemEntityList.get(position).getCode())) {
                        tv_trbase.setText(itemEntityList.get(position).getTitle());
                        baseCode = itemEntityList.get(position).getCode();

                        whCode = "";
                        tv_trwh.setText(R.string.PleaseSelectTheReceivingWarehouse);
                    }
                }
                dialog.dismiss();
            }
        });
        dialog.show();
    }

    // 选择调入仓库
    public void showListWhSelectDialog(final List<ItemEntity> itemEntityList) {
        if (TextUtils.isEmpty(baseCode) || baseList == null || baseList.size() < 1) {
            return;
        }
        List<ItemEntity> itemEntityListNew = filterByBaseCode(itemEntityList);

        final ListSelectDialog dialog = new ListSelectDialog(this, "选择调入仓库", itemEntityListNew);
        dialog.setCanceledOnTouchOutside(false);

        dialog.setItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                if (itemEntityListNew.get(position).getCode().lastIndexOf("_") == -1) {
                    showMsg(R.string.SAPInventoryLocationConfigurationError);
                } else {
                    tv_trwh.setText(itemEntityListNew.get(position).getTitle());
                    whCode = itemEntityListNew.get(position).getCode();

                    // 聚焦到序列号输入框
                    requestSerialNumFocus();
                }
                dialog.dismiss();
            }
        });
        dialog.show();
    }

    private List<ItemEntity> filterByBaseCode(List<ItemEntity> itemEntityList) {
        if (TextUtils.isEmpty(baseCode) || baseList == null || baseList.size() < 1) {
            return new ArrayList<ItemEntity>();
        }

        ArrayList<ItemEntity> list = new ArrayList<>();
        for (ItemEntity item : itemEntityList) {
            // 获取当前仓库
            String defaultWareHouseId = item.getCode();
            String[] orgIdAndWareHouseId = defaultWareHouseId.split("_");
            if (orgIdAndWareHouseId != null && orgIdAndWareHouseId.length > 0) {
                String userOrgId = orgIdAndWareHouseId[0];
                if (userOrgId.equals(baseCode)) {
                    list.add(item);
                }
            }
        }

        return list;
    }

    /**
     * 初始化基地下拉框
     *
     * @param esCompanyList
     */
    @Override
    public void initBaseSelectData(ArrayList<EsCompany> esCompanyList) {
        ArrayList<ItemEntity> list = new ArrayList<>();

        for (EsCompany esCompany : esCompanyList) {
            ItemEntity itemEntity = new ItemEntity();
            itemEntity.setCode(esCompany.getOrgId());
            itemEntity.setTitle(esCompany.getEscoCompanyName());
            list.add(itemEntity);
        }

        baseList = list;
    }

    /**
     * 获取基地
     */
    @Override
    public String getBaseId() {
        return this.baseCode;
    }

    /**
     * 获取仓库
     */
    @Override
    public String getWhId() {
        return this.whCode;
    }

    public void setDefaultBase() {
        // 获取当前仓库
        String defaultWareHouseId = Utils.getDefaultWareHouseId(TransferLoadConfirmActivity.this);
        String[] orgIdAndWareHouseId = defaultWareHouseId.split("_");
        if (orgIdAndWareHouseId != null && orgIdAndWareHouseId.length > 0) {
            String userOrgId = orgIdAndWareHouseId[0];

            for (ItemEntity item : baseList) {
                if (userOrgId.equals(item.getCode())) {
                    tv_trbase.setText(item.getTitle());
                    baseCode = item.getCode();
                }
            }
        }
    }

    /**
     * 获取焦点,序列号为空时，聚焦托盘号上；托盘号为空时聚焦序列号上；都不为空时，聚焦托盘号上
     */
    @Override
    public void requestFocus() {
        String trayNo = getTrayNo();
        String serialNumber = getSerialNumber();
        if (!TextUtils.isEmpty(serialNumber) && TextUtils.isEmpty(trayNo)) {
            requestSerialNumFocus();
        } else {
            requestTrayNoFocus();
        }
    }
}
