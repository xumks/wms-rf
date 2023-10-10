package com.jdkukarf.ui.activity.workbench.goods;

import android.annotation.SuppressLint;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.jakewharton.rxbinding2.view.RxView;
import com.jdkukarf.R;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.ItemEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.SerialSapBlindReceiptPresenter;
import com.jdkukarf.view.ISerialSapBlindReceiptView;
import com.jdkukarf.widget.ListSelectDialog;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import butterknife.BindView;
import io.reactivex.functions.Consumer;

/**
 * Created by 89005386 on 2020/4/9.
 * saq完工入库
 */
public class SerialSapBlindReceiptActivity extends BaseActivity implements ISerialSapBlindReceiptView {

    @BindView(R.id.tv_shelf_area)
    TextView tv_shelf_area;
    @BindView(R.id.btn_next)
    Button btn_next;

    private SerialSapBlindReceiptPresenter serialSapBlindReceiptPresenter;
    private ArrayList<ItemEntity> configsList = new ArrayList<>();
    private ItemEntity shelfArea = null;

    private String orderType;

    @Override
    protected int initContentView() {
        return R.layout.activity_serial_sap_blind_receipt;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getIntent().getStringExtra("title"));
    }

    @Override
    protected void initData() {
        serialSapBlindReceiptPresenter = new SerialSapBlindReceiptPresenter(this);
        serialSapBlindReceiptPresenter.getWMSRF_RC_QuerySelectBox();

        orderType = getIntent().getStringExtra("orderType");
    }

    @SuppressLint("CheckResult")
    @Override
    protected void setListener() {
        RxView.clicks(tv_shelf_area)
                .throttleFirst(1, TimeUnit.SECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        if (configsList.size() == 0) {
                            showMsg(R.string.EmptyMerchantList);
                            return;
                        }
                        showListSelectDialog();
                    }
                });
        RxView.clicks(btn_next)
                .throttleFirst(1, TimeUnit.SECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {

                        if(shelfArea == null){
                            Utils.showLongToast(getApplicationContext(), getString(R.string.SelectShelfRegion));
                            return;
                        }

                        shelfArea.setOrderType(orderType);
                        Utils.start_Activity(SerialSapBlindReceiptActivity.this,
                                SerialSapBlindReceiptDetailActivity.class,
                                "floor", shelfArea);
                    }
                });
    }

    public void showListSelectDialog() {
        final ListSelectDialog dialog = new ListSelectDialog(this, getString(R.string.SelectShelfArea), configsList);
        dialog.setCanceledOnTouchOutside(false);
        dialog.setItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                tv_shelf_area.setText(configsList.get(position).getTitle());
                shelfArea = configsList.get(position);
                dialog.dismiss();
            }
        });
        dialog.show();
    }

    @Override
    public void setItemData(List<ItemEntity> rfSeleteDetail_response) {
        for (ItemEntity item : rfSeleteDetail_response) {
            configsList.add(new ItemEntity(item.getName(), item.getCode()));
        }
    }
}
