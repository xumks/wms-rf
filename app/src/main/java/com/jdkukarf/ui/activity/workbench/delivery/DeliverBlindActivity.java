package com.jdkukarf.ui.activity.workbench.delivery;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.jakewharton.rxbinding2.view.RxView;
import com.jakewharton.rxbinding2.widget.RxTextView;
import com.jdkukarf.R;
import com.jdkukarf.global.Constants;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.ItemEntity;
import com.jdkukarf.model.entity.RfSeleteDetailEntity;
import com.jdkukarf.model.entity.RfU9WhCodeEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.DeliverBlindPresenter;
import com.jdkukarf.ui.activity.workbench.goods.NoSingleBlindSelectActivity;
import com.jdkukarf.view.IDeliverBlindView;
import com.jdkukarf.widget.CleanEditText;
import com.jdkukarf.widget.ListSelectDialog;

import org.apache.http.message.BasicNameValuePair;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.functions.Consumer;

/**
 * Author: Jimmy Zhou
 * Date:   2019/03/28
 * Description:盲发
 */
public class DeliverBlindActivity extends BaseActivity implements IDeliverBlindView {

    @BindView(R.id.tv_orderType)
    TextView tv_orderType;
    @BindView(R.id.ed_transferredWarehouse)
    CleanEditText ed_transferredWarehouse;
    @BindView(R.id.ed_carNo)
    CleanEditText ed_carNo;
    @BindView(R.id.ed_handlingDepartment)
    CleanEditText ed_handlingDepartment;
    @BindView(R.id.ed_documentType)
    CleanEditText ed_documentType;
    @BindView(R.id.ed_project)
    CleanEditText ed_project;
    @BindView(R.id.btn_confirm)
    Button btn_confirm;

    private int resultCode = 0;
    private String selectTitle = "";
    private ArrayList<ItemEntity> orderConfigsList = new ArrayList<>();
    private String orderType;
    private RfSeleteDetailEntity handlingDepartment;
    private RfSeleteDetailEntity documentType;
    private RfSeleteDetailEntity project;
    private RfU9WhCodeEntity rfU9WhCode;
    private DeliverBlindPresenter deliverBlindPresenter;

    @Override
    public boolean isPlaySoundPool() {
        return true;
    }

    @Override
    protected int initContentView() {
        return R.layout.activity_deliver_blind;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getString(R.string.BlindSend));
    }

    @Override
    protected void initData() {
        deliverBlindPresenter = new DeliverBlindPresenter(this);
        orderConfigsList.add(new ItemEntity(getString(R.string.AllocationOutbound), "AO"));
        orderConfigsList.add(new ItemEntity(getString(R.string.MiscellaneousIssue), "OO"));
    }

    @SuppressLint("CheckResult")
    @Override
    protected void setListener() {
        RxView.clicks(tv_orderType)
                .throttleFirst(300, TimeUnit.MILLISECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        showListSelectDialog(orderConfigsList);
                    }
                });
        RxView.clicks(btn_confirm)
                .throttleFirst(1, TimeUnit.SECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        deliverBlindPresenter.getRfCreateBlindShips();
                    }
                });

        RxTextView.textChanges(ed_transferredWarehouse).subscribe(new Consumer<CharSequence>() {
            @Override
            public void accept(CharSequence charSequence) throws Exception {
                if (charSequence.length() == 0) {
                    rfU9WhCode = null;
                }
            }
        });

        RxTextView.textChanges(ed_documentType).subscribe(new Consumer<CharSequence>() {
            @Override
            public void accept(CharSequence charSequence) throws Exception {
                if (charSequence.length() == 0) {
                    documentType = null;
                }
            }
        });
    }

    @OnClick({R.id.btn_transferredWarehouse, R.id.btn_handlingDepartment, R.id.btn_documentType, R.id.btn_project})
    void onClick(View v) {
        if (v.getId() == R.id.btn_transferredWarehouse) {//调入仓库选择
            resultCode = Constants.TRANSFERRED_WAREHOUSE_CODE;
            selectTitle = getString(R.string.SelectInboundWarehouse);
        } else if (v.getId() == R.id.btn_handlingDepartment) {//经手部门选择
            if (TextUtils.isEmpty(orderType)) {
                showMsg(R.string.PleaseSelectOrderType);
                return;
            }
            resultCode = Constants.HANDLINGDEPARTMENT_CODE;
            selectTitle = getString(R.string.SelectDepartment);
        } else if (v.getId() == R.id.btn_documentType) {//单据类型选择
            if (TextUtils.isEmpty(orderType)) {
                showMsg(R.string.PleaseSelectOrderType);
                return;
            }
            resultCode = Constants.DOCUMENTTYPE_CODE;
            selectTitle = getString(R.string.SelectDocumentType);
        } else if (v.getId() == R.id.btn_project) {//项目选择
            resultCode = Constants.PROJECT_CODE;
            selectTitle = getString(R.string.SelectProject);
        }
        Utils.start_ActivityForResult(this, NoSingleBlindSelectActivity.class, resultCode,
                new BasicNameValuePair("orderType", orderType),
                new BasicNameValuePair("title", selectTitle));
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (data != null) {
            switch (requestCode) {
                case Constants.TRANSFERRED_WAREHOUSE_CODE:
                    if (documentType != null && TextUtils.equals("TransOut002", documentType.getCode()) &&
                            ((RfU9WhCodeEntity) data.getSerializableExtra("rfU9WhCode")) != null &&
                            TextUtils.equals(((RfU9WhCodeEntity) data.getSerializableExtra("rfU9WhCode")).getU9WhCode(), Utils.getProjectId(this))) {
                        showMsg(R.string.DocumentTypeMismatchError);
                        return;
                    }
                    rfU9WhCode = (RfU9WhCodeEntity) data.getSerializableExtra("rfU9WhCode");
                    ed_transferredWarehouse.setText(rfU9WhCode.getU9WhCode());
                    break;
                case Constants.HANDLINGDEPARTMENT_CODE:
                    handlingDepartment = (RfSeleteDetailEntity) data.getSerializableExtra("rfSeleteDetail");
                    ed_handlingDepartment.setText(handlingDepartment.getCode() + "/" + handlingDepartment.getName());
                    break;
                case Constants.DOCUMENTTYPE_CODE:
                    if (((RfSeleteDetailEntity) data.getSerializableExtra("rfSeleteDetail")) != null &&
                            TextUtils.equals("TransOut002", ((RfSeleteDetailEntity) data.getSerializableExtra("rfSeleteDetail")).getCode()) &&
                            rfU9WhCode != null && TextUtils.equals(rfU9WhCode.getU9WhCode(), Utils.getProjectId(this))) {
                        showMsg(R.string.DocumentTypeMismatchError);
                        return;
                    }
                    documentType = (RfSeleteDetailEntity) data.getSerializableExtra("rfSeleteDetail");
                    ed_documentType.setText(documentType.getCode() + "/" + documentType.getName());
                    break;
                case Constants.PROJECT_CODE:
                    project = (RfSeleteDetailEntity) data.getSerializableExtra("rfSeleteDetail");
                    ed_project.setText(project.getCode() + "/" + project.getName());
                    break;

            }
        }
    }

    public void showListSelectDialog(final List<ItemEntity> itemEntityList) {
        final ListSelectDialog dialog = new ListSelectDialog(this, getString(R.string.OrderType), itemEntityList);
        dialog.setCanceledOnTouchOutside(false);
        dialog.setItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                tv_orderType.setText(itemEntityList.get(position).getTitle());
                orderType = itemEntityList.get(position).getCode();
                dialog.dismiss();
            }
        });
        dialog.show();
    }

    @Override
    public String getSoType() {
        return orderType;
    }

    @Override
    public String getDef1() {
        return ed_transferredWarehouse.getText().toString().trim();
    }

    @Override
    public String getVehicleNo() {
        return ed_carNo.getText().toString().trim();
    }

    @Override
    public String getDefCombobox1() {
        return ed_documentType.getText().toString().trim();
    }

    @Override
    public String getDefCombobox2() {
        return ed_handlingDepartment.getText().toString().trim();
    }

    @Override
    public String getDefCombobox3() {
        return ed_project.getText().toString().trim();
    }

    @Override
    public void startDeliverBlindDetail(String hearderRequest) {
        Utils.start_Activity(DeliverBlindActivity.this, DeliverBlindDetailActivity.class,
                new BasicNameValuePair("hearderRequest", hearderRequest));
        finish();
    }
}