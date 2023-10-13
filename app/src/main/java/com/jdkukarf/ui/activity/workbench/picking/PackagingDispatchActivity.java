package com.jdkukarf.ui.activity.workbench.picking;

import android.annotation.SuppressLint;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.TextView;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jakewharton.rxbinding2.view.RxView;
import com.jdkukarf.R;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.CommonResponseEntity;
import com.jdkukarf.model.entity.LoadingRecordEntity;
import com.jdkukarf.presenter.NumberPickingPresenter;
import com.jdkukarf.presenter.PackagingDispatchPresenter;
import com.jdkukarf.view.IPackagingDispatchView;
import com.jdkukarf.widget.CleanEditText;

import java.util.concurrent.TimeUnit;

import butterknife.BindView;
import io.reactivex.functions.Consumer;

/**
 * 拣货派单
 *
 * @Auth: yuxueqing
 * @Date: 2021-12-17
 */
public class PackagingDispatchActivity extends BaseActivity implements IPackagingDispatchView {
    @BindView(R.id.pda_outBill)
    CleanEditText pda_outBill;//出库单号
    @BindView(R.id.pda_loadingNo)
    CleanEditText pda_loadingNo;//装载号
    @BindView(R.id.pda_employeeNo)
    CleanEditText pda_employeeNo;//工号
    @BindView(R.id.start_package)
    Button start_package_btn;//开始拣货

    private PackagingDispatchPresenter packagingDispatchPresenter;
    private CommonResponseEntity responseEntity;

    @Override
    protected int initContentView() {
        return R.layout.activity_picking_dispatch;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getResources().getString(R.string.packaging_dispatch));
    }

    @Override
    protected void initData() {
        packagingDispatchPresenter = new PackagingDispatchPresenter(this);
    }

    @SuppressLint("CheckResult")
    @Override
    protected void setListener() {
        // 监听出库单号回车事件
        pda_outBill.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    requestFocus();
                    packagingDispatchPresenter.getRfScanOutBillNo();
                }
                return false;
            }
        });

        // 监听[开始拣货]按钮
        RxView.clicks(start_package_btn)
                .throttleFirst(1, TimeUnit.SECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        packagingDispatchPresenter.getRFLoadConfirm();
                    }
                });
    }

    public void requestFocus() {
        pda_outBill.postDelayed(new Runnable() {
            @Override
            public void run() {
                pda_outBill.clearFocus();
                pda_outBill.requestFocus();
            }
        }, 200);
    }

    // 获取出库单号
    @Override
    public String getOutBillNo() {
        return pda_outBill.getText().toString().trim();
    }

    // 获取工号
    @Override
    public String getEmployeeNo() {
        return pda_employeeNo.getText().toString().trim();
    }

    // 获取装载号
    @Override
    public String getLoadingNo() {
        return pda_loadingNo.getText().toString().trim();
    }

    // 将装载号填充到页面上
    @Override
    public void setViewData(String body) {
        responseEntity = JSON.parseObject(body, CommonResponseEntity.class);

        Object returnData = responseEntity.getReturnData();
        if (returnData != null) {
            JSONObject jsonObject = JSON.parseObject(returnData.toString());
            String logisticNo = jsonObject.getString("logisticNo");
            pda_loadingNo.setText(logisticNo);
        }
    }

    // 校验页面数据
    @Override
    public String validViewData() {
        // 校验出库单号不能为空
        String outBillNo = this.getOutBillNo();
        if (TextUtils.isEmpty(outBillNo)) {
            return getString(R.string.OutboundOrderNumberCannotBeEmpty);
        }

        // 校验装载号不能为空
        String loadingNo = this.getLoadingNo();
        if (TextUtils.isEmpty(loadingNo)) {
            return getString(R.string.LoadingNumberCannotBeEmpty);
        }

        // 校验工号不能为空
        String employeeNo = this.getEmployeeNo();
        if (TextUtils.isEmpty(employeeNo)) {
            return getString(R.string.EmployeeIDCannotBeEmpty);
        }

        return "";
    }

    // 清除页面数据
    @Override
    public void cleanView() {
        pda_outBill.setText("");
        pda_loadingNo.setText("");
        pda_employeeNo.setText("");
        requestFocus();
    }

    // 禁用开始拣货按钮
    @Override
    public void disableConfirmBtn() {
        start_package_btn.setEnabled(false);
    }

    // 开启开始拣货按钮
    @Override
    public void enableConfirmBtn() {
        start_package_btn.setEnabled(true);
    }
}
