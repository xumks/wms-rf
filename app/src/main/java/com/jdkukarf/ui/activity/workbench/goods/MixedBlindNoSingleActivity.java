package com.jdkukarf.ui.activity.workbench.goods;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.TextView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.jakewharton.rxbinding2.view.RxView;
import com.jakewharton.rxbinding2.widget.RxTextView;
import com.jdkukarf.R;
import com.jdkukarf.global.Constants;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.AsnHeardResponseEntity;
import com.jdkukarf.model.entity.ItemEntity;
import com.jdkukarf.model.entity.OwnerDetailResponseEntity;
import com.jdkukarf.model.entity.QueryAllotSoEntity;
import com.jdkukarf.model.entity.RfSeleteDetailEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.MixedBlindNoSinglePresenter;
import com.jdkukarf.view.IMixedBlindNoSingleView;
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
 * Date:   2019/01/11
 * Description:混合盲收--无单收货
 */
public class MixedBlindNoSingleActivity extends BaseActivity implements IMixedBlindNoSingleView {

    @BindView(R.id.tv_warehouseType)
    TextView tv_warehouseType;
    @BindView(R.id.tv_shipper)
    TextView tv_shipper;
    @BindView(R.id.ed_shipper)
    CleanEditText ed_shipper;
    @BindView(R.id.ed_handlingDepartment)
    CleanEditText ed_handlingDepartment;
    @BindView(R.id.ed_documentType)
    CleanEditText ed_documentType;
    @BindView(R.id.ed_project)
    CleanEditText ed_project;
    @BindView(R.id.ed_warehouseReceiptNo)
    CleanEditText ed_warehouseReceiptNo;
    @BindView(R.id.ed_inOrganization)
    TextView ed_inOrganization;
    @BindView(R.id.ed_outOrganization)
    TextView ed_outOrganization;
    @BindView(R.id.ed_outStorageLocation)
    TextView ed_outStorageLocation;
    @BindView(R.id.btn_confirm)
    Button btn_confirm;

    private int resultCode = 0;
    private String selectTitle = "";
    private ArrayList<ItemEntity> warehouseConfigsList = new ArrayList<>();
    private String asnType;
    private RfSeleteDetailEntity handlingDepartment;
    private RfSeleteDetailEntity documentType;
    private RfSeleteDetailEntity project;
    private OwnerDetailResponseEntity shipper;
    private MixedBlindNoSinglePresenter mixedBlindNoSinglePresenter;

    @Override
    protected int initContentView() {
        return R.layout.activity_mixed_blind_no_single;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getString(R.string.EnterOrderInformation));
    }

    @Override
    protected void initData() {
        mixedBlindNoSinglePresenter = new MixedBlindNoSinglePresenter(this);
        warehouseConfigsList.add(new ItemEntity(getString(R.string.TransferIn), "AI"));
        warehouseConfigsList.add(new ItemEntity(getString(R.string.MiscellaneousReceipt), "OI"));
    }

    @SuppressLint("CheckResult")
    @Override
    protected void setListener() {
        //RF扫描调用事件
        ed_warehouseReceiptNo.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    mixedBlindNoSinglePresenter.getWMSRF_RC_QueryAllotSo();
                }
                return false;
            }
        });
        RxTextView.textChanges(ed_shipper)
                .subscribe(new Consumer<CharSequence>() {
                    @Override
                    public void accept(CharSequence charSequence) throws Exception {
                        if (TextUtils.isEmpty(ed_shipper.getText().toString().trim())) {
                            tv_shipper.setText("");
                        }
                    }
                });
        RxView.clicks(tv_warehouseType)
                .throttleFirst(300, TimeUnit.MILLISECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        showListSelectDialog(warehouseConfigsList);
                    }
                });
        RxView.clicks(btn_confirm)
                .throttleFirst(1, TimeUnit.SECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        mixedBlindNoSinglePresenter.getSaveAsnHeader();
                    }
                });
    }

    @OnClick({R.id.btn_shipper, R.id.btn_handlingDepartment, R.id.btn_documentType, R.id.btn_project})
    void onClick(View v) {
        if (v.getId() == R.id.btn_shipper) {//货主选择
            Utils.start_ActivityForResult(this, NoSingleBlindSelectActivity.class, Constants.SHIPPER_CODE,
                    new BasicNameValuePair("title", getString(R.string.SelectShipper)));
            return;
        } else if (v.getId() == R.id.btn_handlingDepartment) {//经手部门选择
            if (TextUtils.isEmpty(asnType)) {
                showMsg(R.string.SelectReceiptTypeFirst);
                return;
            }
            resultCode = Constants.HANDLINGDEPARTMENT_CODE;
            selectTitle = getString(R.string.SelectDepartment);
        } else if (v.getId() == R.id.btn_documentType) {//单据类型选择
            if (TextUtils.isEmpty(asnType)) {
                showMsg(R.string.SelectReceiptTypeFirst);
                return;
            }
            resultCode = Constants.DOCUMENTTYPE_CODE;
            selectTitle = getString(R.string.SelectDocumentType);
        } else if (v.getId() == R.id.btn_project) {//项目选择
            resultCode = Constants.PROJECT_CODE;
            selectTitle = getString(R.string.SelectProject);
        }
        Utils.start_ActivityForResult(this, NoSingleBlindSelectActivity.class, resultCode,
                new BasicNameValuePair("asnType", asnType),
                new BasicNameValuePair("title", selectTitle));
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (data != null) {
            switch (requestCode) {
                case Constants.SHIPPER_CODE:
                    shipper = (OwnerDetailResponseEntity) data.getSerializableExtra("ownerDetail");
                    tv_shipper.setText(shipper.getEbcuNameCn());
                    ed_shipper.setText(shipper.getPmCode());
                    break;
                case Constants.HANDLINGDEPARTMENT_CODE:
                    handlingDepartment = (RfSeleteDetailEntity) data.getSerializableExtra("rfSeleteDetail");
                    ed_handlingDepartment.setText(handlingDepartment.getCode() + "/" + handlingDepartment.getName());
                    break;
                case Constants.DOCUMENTTYPE_CODE:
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
        final ListSelectDialog dialog = new ListSelectDialog(this, getString(R.string.InboundOrderType), itemEntityList);
        dialog.setCanceledOnTouchOutside(false);
        dialog.setItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                tv_warehouseType.setText(itemEntityList.get(position).getTitle());
                asnType = itemEntityList.get(position).getCode();
                dialog.dismiss();
            }
        });
        dialog.show();
    }

    @Override
    public String getAsnType() {
        return asnType;
    }

    @Override
    public String getOwnerCode() {
        return ed_shipper.getText().toString().trim();
    }

    @Override
    public String getDef7() {
        return ed_project.getText().toString().trim();
    }

    @Override
    public String getDef8() {
        return ed_documentType.getText().toString().trim();
    }

    @Override
    public String getDepartment() {
        return ed_handlingDepartment.getText().toString().trim();
    }

    @Override
    public String getSoNo() {
        return ed_warehouseReceiptNo.getText().toString().trim();
    }

    @Override
    public String getInOrganization() {
        return ed_inOrganization.getText().toString().trim();
    }

    @Override
    public String getOutOrganization() {
        return ed_outOrganization.getText().toString().trim();
    }

    @Override
    public String getU9WhCode() {
        return ed_outStorageLocation.getText().toString().trim();
    }

    @Override
    public RfSeleteDetailEntity getDocumentType() {
        return documentType;
    }

    @Override
    public void setWarehouseReceiptNoView(QueryAllotSoEntity queryAllotSoEntity) {
        ed_inOrganization.setText(queryAllotSoEntity.getToOwnerCode());
        ed_outOrganization.setText(queryAllotSoEntity.getU9TowhCode());
        ed_outStorageLocation.setText(queryAllotSoEntity.getU9WhCode());
    }

    @Override
    public void setAsnHeardView(AsnHeardResponseEntity asnHeardResponseEntity) {
        Utils.start_Activity(this, MixedBlindScanQrCodeActivity.class,
                "item", asnHeardResponseEntity,
                new BasicNameValuePair("type","noSap"));
    }
}
