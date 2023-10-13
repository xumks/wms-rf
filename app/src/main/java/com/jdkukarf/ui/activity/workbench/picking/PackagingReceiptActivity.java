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
import com.jdkukarf.presenter.PackagingDispatchPresenter;
import com.jdkukarf.presenter.PackagingReceiptPresenter;
import com.jdkukarf.view.IPackagingDispatchView;
import com.jdkukarf.view.IPackagingReceiptView;
import com.jdkukarf.widget.CleanEditText;

import java.util.concurrent.TimeUnit;

import butterknife.BindView;
import io.reactivex.functions.Consumer;

/**
 * 拣货回单
 *
 * @Auth: yuxueqing
 * @Date: 2021-12-17
 */
public class PackagingReceiptActivity extends BaseActivity implements IPackagingReceiptView {
    @BindView(R.id.pdr_outBill)
    CleanEditText pdr_outBill;//出库单号
    @BindView(R.id.pdr_loadingNo)
    CleanEditText pdr_loadingNo;//装载号
    @BindView(R.id.pdr_pk_receipt)
    Button pdr_pk_receipt;//结束拣货

    private PackagingReceiptPresenter packagingReceiptPresenter;
    private CommonResponseEntity responseEntity;

    @Override
    protected int initContentView() {
        return R.layout.activity_picking_receipt;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getResources().getString(R.string.packaging_receipt));
    }

    @Override
    protected void initData() {
        packagingReceiptPresenter = new PackagingReceiptPresenter(this);
    }

    @SuppressLint("CheckResult")
    @Override
    protected void setListener() {
        // 监听出库单号回车事件
        pdr_outBill.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    requestFocus();
                    packagingReceiptPresenter.getRfScanOutBillNo();
                }
                return false;
            }
        });

        // 监听[结束拣货]按钮
        RxView.clicks(pdr_pk_receipt)
                .throttleFirst(1, TimeUnit.SECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        packagingReceiptPresenter.getRFLoadConfirm();
                    }
                });
    }

    public void requestFocus() {
        pdr_outBill.postDelayed(new Runnable() {
            @Override
            public void run() {
                pdr_outBill.clearFocus();
                pdr_outBill.requestFocus();
            }
        }, 200);
    }

    // 获取出库单号
    @Override
    public String getOutBillNo() {
        return pdr_outBill.getText().toString().trim();
    }

    // 获取装载号
    @Override
    public String getLoadingNo() {
        return pdr_loadingNo.getText().toString().trim();
    }

    // 将装载号填充到页面上
    @Override
    public void setViewData(String body) {
        responseEntity = JSON.parseObject(body, CommonResponseEntity.class);

        Object returnData = responseEntity.getReturnData();
        if (returnData != null) {
            JSONObject jsonObject = JSON.parseObject(returnData.toString());
            String logisticNo = jsonObject.getString("logisticNo");
            pdr_loadingNo.setText(logisticNo);
        }
    }

    // 校验页面数据
    @Override
    public String validViewData() {
        //校验出库单号不能为空
        String outBillNo = getOutBillNo();
        if (TextUtils.isEmpty(outBillNo)) {
            return getString(R.string.OutboundOrderNumberCannotBeEmpty);
        }

        // 校验装载号不能为空
        String loadingNo = this.getLoadingNo();
        if (TextUtils.isEmpty(loadingNo)) {
            return getString(R.string.LoadingNumberCannotBeEmpty);
        }

        return "";
    }

    // 清除页面数据
    @Override
    public void cleanView() {
        pdr_outBill.setText("");
        pdr_loadingNo.setText("");
        requestFocus();
    }

    // 禁用开始拣货按钮
    @Override
    public void disableConfirmBtn() {
        pdr_pk_receipt.setEnabled(false);
    }

    // 开启开始拣货按钮
    @Override
    public void enableConfirmBtn() {
        pdr_pk_receipt.setEnabled(true);
    }
}
