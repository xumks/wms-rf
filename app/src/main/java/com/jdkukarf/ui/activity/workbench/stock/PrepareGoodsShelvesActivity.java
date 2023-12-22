package com.jdkukarf.ui.activity.workbench.stock;

import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.TextView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.jdkukarf.R;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.QueryTrayingResponseEntity;
import com.jdkukarf.presenter.PrepareGoodsShelvesPresenter;
import com.jdkukarf.view.IPrepareGoodsShelvesView;
import com.jdkukarf.widget.CleanEditText;

import java.util.ArrayList;
import java.util.List;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import butterknife.BindView;
import butterknife.OnClick;

/**
 * Description:备货上架
 */
public class PrepareGoodsShelvesActivity extends BaseActivity implements IPrepareGoodsShelvesView {

    @BindView(R.id.et_serial_no)
    CleanEditText etSerialNo; //序列号
    @BindView(R.id.et_pallet_code)
    CleanEditText etPalletCode; //托盘码
    @BindView(R.id.et_prepare_goods_location)
    CleanEditText etPrepareGoodsLocation; //备货库位
    @BindView(R.id.tv_loading_no)
    AppCompatTextView tvLoadingNo; //装载号
    @BindView(R.id.tv_loading_port)
    AppCompatTextView tvLoadingPort; //装车口
    @BindView(R.id.tv_location)
    AppCompatTextView tvLocation; //库位
    @BindView(R.id.tv_num)
    AppCompatTextView tvnum; //数量
    @BindView(R.id.recyclerview)
    RecyclerView recyclerview; //item
    @BindView(R.id.btn_confirm)
    Button btn_confirm; //上架确认-按钮

    private PrepareGoodsShelvesPresenter prepareGoodsShelvesPresenter;
    private BaseQuickAdapter<QueryTrayingResponseEntity.InvLotLocStockDetailBean, BaseViewHolder> adapter;
    private List<QueryTrayingResponseEntity.InvLotLocStockDetailBean> list = new ArrayList<>();

    @Override
    protected int initContentView() {
        return R.layout.activity_prepare_goods_shelves;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getString(R.string.StockShelving));
        initAdapter();
        showList(null);
    }

    @Override
    protected void initData() {
        prepareGoodsShelvesPresenter = new PrepareGoodsShelvesPresenter(this);
    }

    /**
     * 备货库位获取焦点
     */
    @Override
    public void setEtPrepareGoodsLocationOnFocus(){
        getWindow().getDecorView().post(new Runnable() {
            public void run() {
                etPrepareGoodsLocation.clearFocus();
                etPrepareGoodsLocation.requestFocus();
            }
        });
    }

    @Override
    protected void setListener() {
        etSerialNo.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    if (TextUtils.isEmpty(getSerialNo())) {
                        showMsg(R.string.ScanError);
                        return false;
                    }

                    // 使备货库位获取焦点
//                    setEtPrepareGoodsLocationOnFocus();
                    prepareGoodsShelvesPresenter.queryTraying(true);
                }
                return false;
            }
        });

        etPalletCode.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    if (TextUtils.isEmpty(getPalletCode())) {
                        showMsg(R.string.FaultyTrayCodeIdentification);
                        return false;
                    }

                    // 使备货库位获取焦点
//                    setEtPrepareGoodsLocationOnFocus();
                    prepareGoodsShelvesPresenter.queryTraying(false);
                }
                return false;
            }
        });

        etPrepareGoodsLocation.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    if (TextUtils.isEmpty(getPrepareGoodsLocation())) {
                        showMsg(R.string.IncorrectStockLocationScan);
                        return false;
                    }

                    // 使备货库位获取焦点
                    setEtPrepareGoodsLocationOnFocus();
                }
                return false;
            }
        });
    }

    @OnClick({R.id.btn_confirm})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.btn_confirm://确认接口
                prepareGoodsShelvesPresenter.updateLocStock();
                break;
        }
    }

    @Override
    public String getSerialNo() {
        return etSerialNo.getText().toString().trim();
    }

    @Override
    public String getPalletCode() {
        return etPalletCode.getText().toString().trim();
    }

    @Override
    public String getPrepareGoodsLocation() {
        return etPrepareGoodsLocation.getText().toString().trim();
    }

    @Override
    public void setSerialNo(String serialNo) {
        etSerialNo.setText(serialNo);
    }

    @Override
    public void setPalletCode(String palletCode) {
        this.etPalletCode.setText(palletCode);
    }

    @Override
    public void cleanData() {
        etSerialNo.setText("");
        etPalletCode.setText("");
        etPrepareGoodsLocation.setText("");

        showList(null);
    }

    @Override
    public void requestFocus() {
        getWindow().getDecorView().post(new Runnable() {
            public void run() {
                etSerialNo.clearFocus();
                etSerialNo.requestFocus();
            }
        });
    }

    @Override
    public void requestEtPalletCodeFocus() {
        getWindow().getDecorView().post(new Runnable() {
            public void run() {
                etPalletCode.clearFocus();
                etPalletCode.requestFocus();
            }
        });
    }

    @Override
    public void showList(QueryTrayingResponseEntity queryTrayingResponseEntity) {
        if (null == queryTrayingResponseEntity || null == queryTrayingResponseEntity.getInvLotLocStockDetail() || queryTrayingResponseEntity.getInvLotLocStockDetail().size() == 0) {
            setPalletCode("");
            tvLoadingNo.setText("");
            tvLoadingPort.setText("");
            tvLocation.setText("");
            tvnum.setText("");
            adapter.setNewData(new ArrayList<>());
        } else {
            setPalletCode(queryTrayingResponseEntity.getTrayCode());
            tvLoadingNo.setText(queryTrayingResponseEntity.getLogisticNo());
            tvLoadingPort.setText(queryTrayingResponseEntity.getLoadPort());
            tvLocation.setText(queryTrayingResponseEntity.getLocCodeStock());
            tvnum.setText(queryTrayingResponseEntity.getQtyAll() + "");
            adapter.setNewData(queryTrayingResponseEntity.getInvLotLocStockDetail());
        }
    }

    public void initAdapter() {
        adapter = new BaseQuickAdapter<QueryTrayingResponseEntity.InvLotLocStockDetailBean, BaseViewHolder>(R.layout.item_goods_list_prepare_goods_shelves, list) {
            @Override
            protected void convert(@NonNull BaseViewHolder helper, QueryTrayingResponseEntity.InvLotLocStockDetailBean item) {
                helper.setText(R.id.tv_goods_code, item.getSkuCode());
                helper.setText(R.id.tv_goods_name, item.getSkuName());
                helper.setText(R.id.tv_serial_no, item.getSerialNo());
                helper.setText(R.id.tv_qty, item.getQty() + "");
            }
        };
        recyclerview.setLayoutManager(new LinearLayoutManager(this));
        adapter.setOnLoadMoreListener(null, recyclerview);
        recyclerview.setAdapter(adapter);
    }
}
