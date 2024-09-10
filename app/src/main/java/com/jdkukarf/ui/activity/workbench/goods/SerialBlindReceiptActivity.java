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
import com.jdkukarf.presenter.SerialBlindReceiptPresenter;
import com.jdkukarf.view.ISerialBlindReceiptView;
import com.jdkukarf.widget.ListSelectDialog;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import butterknife.BindView;
import io.reactivex.functions.Consumer;

/**
 * Created by 89005386 on 2019/1/7.
 * 序列号盲收
 */
public class SerialBlindReceiptActivity extends BaseActivity implements ISerialBlindReceiptView {

    @BindView(R.id.tv_shelf_area)
    TextView tv_shelf_area;
    @BindView(R.id.btn_next)
    Button btn_next;

    private SerialBlindReceiptPresenter serialBlindReceiptPresenter;
    private ArrayList<ItemEntity> configsList = new ArrayList<>();
    private ItemEntity shelfArea;

    @Override
    protected int initContentView() {
        return R.layout.activity_serial_blind_receipt;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getResources().getString(R.string.blindCollection));
    }

    @Override
    protected void initData() {
        serialBlindReceiptPresenter = new SerialBlindReceiptPresenter(this);
        serialBlindReceiptPresenter.getWMSRF_RC_QuerySelectBox();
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
                        Utils.start_Activity(SerialBlindReceiptActivity.this,
                                SerialBlindReceiptDetailActivity.class,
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
