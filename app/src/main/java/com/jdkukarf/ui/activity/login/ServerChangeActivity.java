package com.jdkukarf.ui.activity.login;

import android.annotation.SuppressLint;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.jakewharton.rxbinding2.view.RxView;
import com.jdkukarf.R;
import com.jdkukarf.global.App;
import com.jdkukarf.global.Constants;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.ItemEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.ui.adapter.Adapter_ListSelect;
import com.jdkukarf.widget.DividerGridItemDecoration;

import java.util.ArrayList;
import java.util.concurrent.TimeUnit;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import butterknife.BindView;
import io.reactivex.functions.Consumer;

/**
 * Author: Jimmy Zhou
 * Date:   2018/11/12
 * Description:修改服务器地址
 */
public class ServerChangeActivity extends BaseActivity {

    @BindView(R.id.recyclerview)
    RecyclerView mRecyclerView;
    @BindView(R.id.et_change)
    EditText et_change;
    @BindView(R.id.btn_submit)
    Button btn_submit;
    private Adapter_ListSelect adapter;
    private ArrayList<Object> dataLiset = new ArrayList<>();

    @Override
    protected int initContentView() {
        return R.layout.activity_server_add;
    }

    @Override
    protected void initView() {
        App.getInstance().addActivity(this);
        setToolBarTitle("选择服务器地址");
        GridLayoutManager categroyTypeLayout = new GridLayoutManager(this, 1);
        adapter = new Adapter_ListSelect(R.layout.item_text, this);
        mRecyclerView.setAdapter(adapter);
        mRecyclerView.addItemDecoration(new DividerGridItemDecoration(this, 1));
        mRecyclerView.setLayoutManager(categroyTypeLayout);
    }

    @Override
    protected void initData() {
        if (App.isDebug) {
            if (TextUtils.isEmpty(Utils.getStringValue(this, Constants.HOSTURL))) {
                et_change.setText(ApiServer.HostUrl);
            } else {
                et_change.setText(Utils.getStringValue(this, Constants.HOSTURL));
            }
            ItemEntity item1 = new ItemEntity();
            item1.setTitle("测试环境");
            item1.setRemark("ServerChange");
            ItemEntity item2 = new ItemEntity();
            item2.setTitle("UAT环境");
            item2.setRemark("ServerChange");
            ItemEntity item3 = new ItemEntity();
            item3.setTitle("生产环境");
            item3.setRemark("ServerChange");
            dataLiset.add(item1);
            dataLiset.add(item2);
            dataLiset.add(item3);
            adapter.setNewData(dataLiset);
        } else {
            if (TextUtils.isEmpty(Utils.getStringValue(this, Constants.HOSTURL))) {
                et_change.setText(Constants.HostUrlProduction);
            } else {
                et_change.setText(Utils.getStringValue(this, Constants.HOSTURL));
            }
            mRecyclerView.setVisibility(View.GONE);
        }
    }

    @SuppressLint("CheckResult")
    @Override
    protected void setListener() {
        RxView.clicks(btn_submit)
                .throttleFirst(1, TimeUnit.SECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        ApiServer.HostUrl = et_change.getText().toString().trim();
                        Utils.putStringValue(ServerChangeActivity.this, Constants.HOSTURL, ApiServer.HostUrl);
                        Utils.showLongToast(getApplicationContext(), "已修改为" + ApiServer.HostUrl);
                        finish();
                    }
                });
        adapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                switch (position) {
                    case 0:
                        ApiServer.HostUrl = Constants.HostUrlTest;
                        break;
                    case 1:
                        ApiServer.HostUrl = Constants.HostUrlUat;
                        break;
                    case 2:
                        ApiServer.HostUrl = Constants.HostUrlProduction;
                        break;
                }
                Utils.showLongToast(getApplicationContext(), "已修改为" + ((ItemEntity) adapter.getItem(position)).getTitle());
                Utils.putStringValue(ServerChangeActivity.this, Constants.HOSTURL, ApiServer.HostUrl);
                finish();
            }
        });
    }

}
