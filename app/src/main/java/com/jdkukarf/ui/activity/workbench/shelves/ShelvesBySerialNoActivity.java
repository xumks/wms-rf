package com.jdkukarf.ui.activity.workbench.shelves;

import android.content.DialogInterface;
import android.text.TextUtils;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.TextView;

import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.alibaba.fastjson.JSON;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.jdkukarf.R;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.ShelvesBySerialNoPresenter;
import com.jdkukarf.ui.adapter.Adapter_ShelvesBySerialNo_Add;
import com.jdkukarf.view.IShelvesBySerialNoView;
import com.jdkukarf.widget.CleanEditText;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.OnClick;

/**
 * Description:序列号上架
 */
public class ShelvesBySerialNoActivity extends BaseActivity implements IShelvesBySerialNoView {

    @BindView(R.id.serialNo)
    CleanEditText serialNo; //序列号
    @BindView(R.id.locCode)
    CleanEditText locCode; //推荐库位
    @BindView(R.id.paLoc)
    CleanEditText paLoc; //上架库位
    @BindView(R.id.btn_confirm)
    Button btn_confirm; //上架确认-按钮
    @BindView(R.id.recycleView)
    RecyclerView mRecyclerView;

    private Adapter_ShelvesBySerialNo_Add adapter;
    private LinearLayoutManager layoutManager;
    private ShelvesBySerialNoPresenter shelvesBySerialNoPresenter;

    @Override
    protected int initContentView() {
        return R.layout.activity_shelves_by_serial_no;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getString(R.string.ScanSerialNumberShelving));

        requestFocus();

        Utils utils = new Utils();
        utils.setDialogListener(this);

        adapter = new Adapter_ShelvesBySerialNo_Add(this);
        layoutManager = new LinearLayoutManager(this);
        layoutManager.setOrientation(RecyclerView.VERTICAL);
        mRecyclerView.setItemAnimator(new DefaultItemAnimator());
        mRecyclerView.setLayoutManager(layoutManager);
        mRecyclerView.setAdapter(adapter);
    }

    @Override
    protected void initData() {
        shelvesBySerialNoPresenter = new ShelvesBySerialNoPresenter(this);
    }

    @Override
    protected void setListener() {
        serialNo.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    if (TextUtils.isEmpty(getSerialNo())) {
                        showMsg(R.string.PleaseScanOrEnterSerialNumber);
                        return false;
                    }

                    //置空填充数据
//                    locCode.setText("");
                    shelvesBySerialNoPresenter.queryBySerialNo();
                }
                return false;
            }
        });

        adapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter adapter, View view, int position) {
                adapter.remove(position);
            }
        });
    }

    @OnClick({R.id.btn_confirm})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.btn_confirm://确认接口

                shelvesBySerialNoPresenter.confirmShelves();
                break;
        }
    }

    @Override
    public void addAdapterData(String data) {
        requestFocus();

        String traceId = null;
        try {
            traceId = JSON.parseObject(data).getString("traceId");
        } catch (Exception e) {
            Log.d("序列号上架：", "addAdapterData: " + data + "解析错误");
            showMsg(R.string.ParsingDataErrorPleaseRetry);
            return;
        }
        if (TextUtils.isEmpty(traceId)) {
            showMsg(R.string.FailedToRetrieveTrackingNumber);
            return;
        }

        for (Object item : adapter.getData()) {
            if (item instanceof String) {
                String traceIdSaved = ((String) item);
                if (traceId.equals(traceIdSaved)) {
                    showMsg(R.string.TrackingNumberAlreadyExistsInList);
                    playErrorSoundPool();
                    return;
                }
            }
        }

        adapter.addData(traceId);
    }

    @Override
    public String getSerialNo() {
        return serialNo.getText().toString().trim();
    }

    @Override
    public String getLocCode() {
        return locCode.getText().toString().trim();
    }

    @Override
    public String getPaLoc() {
        return paLoc.getText().toString().trim();
    }

    @Override
    public void setLocCode(String locCode) {
        this.locCode.setText(locCode);
//        paLoc.setText(locCode);
    }

    @Override
    public void cleanDate() {
        serialNo.setText("");
        locCode.setText("");
        paLoc.setText("");
        adapter.setNewData(new ArrayList());
    }

    @Override
    public void requestFocus() {
        serialNo.setEnabled(true);
        getWindow().getDecorView().post(new Runnable() {
            public void run() {
                serialNo.clearFocus();
                serialNo.requestFocus();
            }
        });
    }

    @Override
    public void showAddConfirmDialog() {
        Utils utils = new Utils();
        utils.setDialogListener(this);
        utils.showAlertDialog(this, getString(R.string.Prompt), getString(R.string.ShelveToNonRecommendedLocation), getString(R.string.Is), getString(R.string.No), R.id.btn_confirm);
    }

    @Override
    public void comfire(int id, DialogInterface dialog) {
        shelvesBySerialNoPresenter.confirmShelves();
    }

    @Override
    public List<Object> getAdapterData() {
        return adapter.getData();
    }

    @Override
    public boolean isPlaySoundPool() {
        return true;
    }
}
