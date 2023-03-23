package com.jdkukarf.ui.activity.workbench.shelves;

import android.content.DialogInterface;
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
import com.jdkukarf.R;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.ShelvesBySerialNoPresenter;
import com.jdkukarf.ui.adapter.Adapter_ReceiveGood_Add;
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
//    @BindView(R.id.traceId)
//    CleanEditText traceId; //跟踪号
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
        setToolBarTitle("扫描序列号上架");
        Utils utils = new Utils();
        utils.setDialogListener(this);

        adapter = new Adapter_ShelvesBySerialNo_Add(this);
        layoutManager = new LinearLayoutManager(this);
        layoutManager.setOrientation(RecyclerView.VERTICAL);
        mRecyclerView.setItemAnimator(new DefaultItemAnimator());
        mRecyclerView.setLayoutManager(layoutManager);
        mRecyclerView.setAdapter(adapter);

        List<Object> list = new ArrayList();
        list.add(new Object());
        adapter.setNewData(list);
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
                        showMsg("请扫描或输入序列号！");
                        return false;
                    }
                    paLoc.requestFocus();

                    //置空填充数据
//                    traceId.setText("");
                    locCode.setText("");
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

                // if (!TextUtils.isEmpty(getLocCode()) && !getLocCode().equals(getPaLoc())) {
                //     showAddConfirmDialog();
                // } else {
                //     shelvesBySerialNoPresenter.confirmShelves();
                // }
                break;
        }
    }

    @Override
    public String getSerialNo() {
        return serialNo.getText().toString().trim();
    }

//    @Override
//    public String getTraceId() {
//        return traceId.getText().toString().trim();
//    }

    @Override
    public String getLocCode() {
        return locCode.getText().toString().trim();
    }

    @Override
    public String getPaLoc() {
        return paLoc.getText().toString().trim();
    }

//    @Override
//    public void setTraceId(String traceId) {
//        this.traceId.setText(traceId);
//    }

    @Override
    public void setLocCode(String locCode) {
        this.locCode.setText(locCode);
//        paLoc.setText(locCode);
    }

    @Override
    public void cleanDate() {
        serialNo.setText("");
//        traceId.setText("");
        locCode.setText("");
        paLoc.setText("");
    }

    @Override
    public void requestFocus() {
        serialNo.requestFocus();
    }

    @Override
    public void showAddConfirmDialog() {
        Utils utils = new Utils();
        utils.setDialogListener(this);
        utils.showAlertDialog(this, "提示", "是否上架到【非推荐库位】?", "是", "否", R.id.btn_confirm);
    }

    @Override
    public void comfire(int id, DialogInterface dialog) {
        shelvesBySerialNoPresenter.confirmShelves();
    }
}
