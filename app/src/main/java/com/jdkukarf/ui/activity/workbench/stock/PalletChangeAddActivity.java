package com.jdkukarf.ui.activity.workbench.stock;

import android.content.DialogInterface;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.jdkukarf.R;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.SerialDetailEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.PalletChangeAddPresenter;
import com.jdkukarf.ui.adapter.Adapter_ReceiveGood_Add;
import com.jdkukarf.view.IPalletChangeAddView;
import com.jdkukarf.widget.CleanEditText;

import java.util.ArrayList;
import java.util.List;

import androidx.appcompat.widget.AppCompatTextView;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import butterknife.BindView;
import butterknife.OnClick;

/**
 * 组盘变更商品加入页面
 */
public class PalletChangeAddActivity extends BaseActivity implements IPalletChangeAddView {

    @BindView(R.id.tv_loading_no)
    AppCompatTextView tvLoadingNo;          //装载号
    @BindView(R.id.tv_pallet_code)
    AppCompatTextView tvPalletCode;        //托盘号
    @BindView(R.id.et_serial_number)
    CleanEditText etSerialNumber;           //序列号
    @BindView(R.id.recycleView)
    RecyclerView mRecyclerView;              //序列号列表
    @BindView(R.id.addCount)
    TextView addCount;                       //新增件数
    @BindView(R.id.save)
    Button save;                             //确认(底部的按钮)
    @BindView(R.id.countText)
    TextView countText;                      //新增件数提示文字
    @BindView(R.id.cb_serialRemove)
    CheckBox cb_serialRemove;                        //删除勾选框

    private BaseQuickAdapter adapter;
    private LinearLayoutManager layoutManager;
    private PalletChangeAddPresenter palletChangeAddPresenter;
    private String title;

    @Override
    public boolean isPlaySoundPool() {
        return true;
    }

    @Override
    protected int initContentView() {
        return R.layout.activity_pallet_change_add;
    }

    @Override
    protected void initView() {
        palletChangeAddPresenter = new PalletChangeAddPresenter(this);
        title = palletChangeAddPresenter.setToolBarTitle(this, "type");
        setToolBarTitle(title);
        adapter = new Adapter_ReceiveGood_Add(this);
        layoutManager = new LinearLayoutManager(this);
        layoutManager.setOrientation(RecyclerView.VERTICAL);
        mRecyclerView.setItemAnimator(new DefaultItemAnimator());
        mRecyclerView.setLayoutManager(layoutManager);
        mRecyclerView.setAdapter(adapter);

        Utils utils = new Utils();
        utils.setDialogListener(this);
    }

    @Override
    protected void initData() {
    }

    @Override
    protected void setListener() {
        etSerialNumber.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    if (TextUtils.isEmpty(getSerialNumber())) {
                        showMsg(R.string.PleaseScanOrEnterSerialNumber);
                        return false;
                    }
                    palletChangeAddPresenter.setScanValue();
                }
                return false;
            }
        });
        adapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter adapter, View view, int position) {
                adapter.remove(position);
                addCount.setText("" + adapter.getData().size());
            }
        });
    }

    @OnClick({R.id.add, R.id.save})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.add://序列号加入
                if (TextUtils.isEmpty(getSerialNumber())) {
                    showMsg(R.string.PleaseScanOrEnterSerialNumber);
                    return;
                }
                palletChangeAddPresenter.setScanValue();
                break;
            case R.id.save://序列号确认提交
                palletChangeAddPresenter.submit();
                break;
        }
    }

    public void setAdapterData() {
        requestFocus();
        if (TextUtils.isEmpty(getSerialNumber())) {
            showMsg(R.string.PleaseScanOrEnterSerialNumber);
            playErrorSoundPool();
            return;
        }
        if (TextUtils.isEmpty(Utils.getSerialNum(getSerialNumber()))) {
            showMsg(R.string.InvalidSerialNumber);
            playErrorSoundPool();
            return;
        }
        if (cb_serialRemove.isChecked()) {
            for (int i = 0; i < adapter.getData().size(); i++) {
                if (adapter.getData().get(i) instanceof SerialDetailEntity) {
                    if (Utils.getSerialNum(getSerialNumber()).equals(adapter.getData().get(i))) {
                        adapter.remove(i);
                        etSerialNumber.setText("");
                        addCount.setText("" + adapter.getData().size());
                        return;
                    }
                }
            }
            showMsg(R.string.SerialNumberNotAddedToList);
            playErrorSoundPool();
        } else {
            for (Object item : adapter.getData()) {
                if (item instanceof String) {
                    if (Utils.getSerialNum(getSerialNumber()).equals(item)) {
                        showMsg(R.string.SerialNumberExistsInList);
                        playErrorSoundPool();
                        return;
                    }
                }
            }
            palletChangeAddPresenter.checkTraying();
        }
    }

    @Override
    public void requestFocus() {
        etSerialNumber.postDelayed(new Runnable() {
            @Override
            public void run() {
                etSerialNumber.clearFocus();
                etSerialNumber.requestFocus();
            }
        }, 200);

    }

    @Override
    public String getLoadingNo() {
        return tvLoadingNo.getText().toString().trim();
    }

    @Override
    public String getPalletCode() {
        return tvPalletCode.getText().toString().trim();
    }

    @Override
    public String getSerialNumber() {
        return etSerialNumber.getText().toString().trim();
    }

    @Override
    public void setLoadingNo(String loadingNo) {
        tvLoadingNo.setText(loadingNo);
    }

    @Override
    public void setPalletCode(String palletCode) {
        tvPalletCode.setText(palletCode);
    }

    @Override
    public List<String> getAdapterData() {
        return adapter.getData();
    }


    @Override
    public boolean getSerialNumberFocused() {
        return etSerialNumber.isFocused();
    }

    //设置适配器数据
    @Override
    public void setAdapter(String entity) {
        adapter.addData(entity);
        addCount.setText("" + adapter.getData().size());
        etSerialNumber.setText("");       //清空上次录入的数据
    }


    @Override
    public void setCheckBoxVisibility(int v) {
        cb_serialRemove.setVisibility(v);
    }

    @Override
    public void clearAdapter() {
        adapter.setNewData(new ArrayList());
        addCount.setText("0");
    }

    @Override
    public void showAddConfirmDialog() {
        Utils utils = new Utils();
        utils.setDialogListener(this);
        utils.showAlertDialog(this, getString(R.string.Prompt), getString(R.string.DifferentItemsInTrayContinue), getString(R.string.Is), getString(R.string.No), R.id.save);
    }

    @Override
    public void setCountText(int s) {
        countText.setText(s);
    }

    @Override
    public void comfire(int id, DialogInterface dialog) {
        palletChangeAddPresenter.addOrCollectionComfire();
    }


}
