package com.jdkukarf.ui.activity.workbench.goods;

import android.annotation.SuppressLint;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.TextView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.jakewharton.rxbinding2.view.RxView;
import com.jdkukarf.R;
import com.jdkukarf.model.base.BaseRecyclerViewActivity;
import com.jdkukarf.model.entity.AsnResponseEntity;
import com.jdkukarf.model.entity.ItemEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.ScanSelectGoodsListPresenter;
import com.jdkukarf.ui.adapter.Adapter_GoodsSelectListItem;
import com.jdkukarf.view.IScanSelectGoodsListView;
import com.jdkukarf.widget.CleanEditText;
import com.jdkukarf.widget.ListSelectDialog;

import org.apache.http.message.BasicNameValuePair;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.functions.Consumer;

/**
 * Author: Jimmy Zhou
 * Date:   2019/01/09
 * Description:选择商品编码列表
 */
public class ScanSelectGoodsListActivity extends BaseRecyclerViewActivity<ScanSelectGoodsListPresenter>
        implements IScanSelectGoodsListView {

    @BindView(R.id.tv_scan_title)
    TextView tv_scan_title;
    @BindView(R.id.ed_scan_content)
    CleanEditText ed_scan_content;
    @BindView(R.id.btn_query)
    Button btn_query;
    @BindView(R.id.recyclerview)
    RecyclerView mRecyclerView;
    @BindView(R.id.swipeLayout)
    SwipeRefreshLayout mSwipeRefreshLayout;
    @BindView(R.id.tv_hint)
    TextView tv_hint;

    private List<AsnResponseEntity> AsnResponseList = new ArrayList<>();
    private List<ItemEntity> scanConfigsList = new ArrayList<>();
    private String scanCode = "";
    private boolean isTotal = true;//从扫描收货页面跳转过来，返回false

    @Override
    protected void onResume() {
        super.onResume();
        presenter.loadData();
    }

    @Override
    public void setHintVisibility(int v) {
        tv_hint.setVisibility(v);
    }

    @Override
    protected SwipeRefreshLayout getSwipeRefreshLayout() {
        return mSwipeRefreshLayout;
    }

    @Override
    protected RecyclerView getRecyclerView() {
        return mRecyclerView;
    }

    @Override
    protected ScanSelectGoodsListPresenter getPresenter() {
        return new ScanSelectGoodsListPresenter(this);
    }

    @Override
    protected BaseQuickAdapter getAdapter() {
        return new Adapter_GoodsSelectListItem(R.layout.item_goods_list, this);
    }

    @Override
    protected int initContentView() {
        return R.layout.activity_scan_select_goods_list;
    }

    @Override
    protected void initData() {
        setToolBarTitle(getString(R.string.SelectProductCode));
        try {
            status = Integer.parseInt(getIntent().getStringExtra("status"));
        } catch (Exception e) {
            status = 1;
        }

        scanCode = "skuCode";
        scanConfigsList.add(new ItemEntity(getString(R.string.SelectProductCode), "skuCode"));
        scanConfigsList.add(new ItemEntity(getString(R.string.ProductName2), "skuName"));
        scanConfigsList.add(new ItemEntity(getString(R.string.PackageSpecifications), "cdpaFormat"));
        scanConfigsList.add(new ItemEntity(getString(R.string.PackagingUnit), "uom"));
        scanConfigsList.add(new ItemEntity(getString(R.string.PreReceivingQuantity), "qtyPlanEa"));
    }

    @SuppressLint("CheckResult")
    @Override
    protected void setListener() {
        super.setListener();
        //RF扫描调用事件
        ed_scan_content.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_DONE) {
                    if (TextUtils.isEmpty(ed_scan_content.getText().toString().trim())) {
                        showMsg(R.string.ScanOrInputQueryCriteria);
                        return false;
                    }
                    setScanContent();
                }
                return false;
            }
        });
        RxView.clicks(btn_query)
                .throttleFirst(1, TimeUnit.SECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        if (TextUtils.isEmpty(ed_scan_content.getText().toString().trim())) {
                            showMsg(R.string.ScanOrInputQueryCriteria);
                            return;
                        }
                        setScanContent();
                    }
                });
        RxView.clicks(tv_hint)
                .throttleFirst(300, TimeUnit.MILLISECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        onRefresh();
                    }
                });
        adapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                Utils.start_Activity(ScanSelectGoodsListActivity.this, ScanGoodsDetailActivity.class,
                        "item", (AsnResponseEntity) adapter.getItem(position),
                        new BasicNameValuePair("type", getIntent().getStringExtra("type")));
            }
        });
    }

    @OnClick({R.id.tv_scan_title})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.tv_scan_title:
                showListSelectDialog(scanConfigsList);
                break;
        }
    }

    public void showListSelectDialog(final List<ItemEntity> itemEntityList) {
        final ListSelectDialog dialog = new ListSelectDialog(this, getString(R.string.ScanCriteria), itemEntityList);
        dialog.setCanceledOnTouchOutside(false);
        dialog.setItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                tv_scan_title.setText(itemEntityList.get(position).getTitle());
                scanCode = itemEntityList.get(position).getCode();
                if (!TextUtils.isEmpty(ed_scan_content.getText().toString().trim())) {
                    setScanContent();
                }
                dialog.dismiss();
            }
        });
        dialog.show();
    }

    public void setScanContent() {
        String scan = ed_scan_content.getText().toString().trim();
        adapter.setNewData(new ArrayList());
        for (AsnResponseEntity item : AsnResponseList) {
            switch (scanCode) {
                case "skuCode":
                    if (item.getSkuCode().contains(scan)) {
                        adapter.addData(item);
                    }
                    break;
                case "skuName":
                    if (item.getSkuName().contains(scan)) {
                        adapter.addData(item);
                    }
                    break;
                case "cdpaFormat":
                    if (item.getCdpaFormat().contains(scan)) {
                        adapter.addData(item);
                    }
                    break;
                case "uom":
                    if (item.getUom().contains(scan)) {
                        adapter.addData(item);
                    }
                    break;
                case "qtyPlanEa":
                    try {
                        if (item.getQtyPlanEa() == Double.parseDouble(scan)) {
                            adapter.addData(item);
                        }
                    } catch (Exception e) {
                        showMsg(R.string.InputError);
                    }
                    break;
            }
        }
    }

    @Override
    public String getReceiptNo() {
        return getIntent().getStringExtra("asnNo");
    }

    @Override
    public void addAllAsn(List<AsnResponseEntity> asnResponse) {
        AsnResponseList.clear();
        AsnResponseList.addAll(asnResponse);
        adapter.setNewData(asnResponse);
    }

    @Override
    public Boolean isTotal() {
        return !TextUtils.equals("N",getIntent().getStringExtra("isTotal"));
    }

}
