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
        ItemEntity jdcWms = new ItemEntity();
        jdcWms.setTitle("基地仓WMS");
        jdcWms.setRemark("ServerChange");
        ItemEntity supWms = new ItemEntity();
        supWms.setTitle("供应商WMS");
        supWms.setRemark("ServerChange");

        dataLiset.add(jdcWms);
        dataLiset.add(supWms);
        adapter.setNewData(dataLiset);

        if (App.isDebug) {
            if (TextUtils.isEmpty(Utils.getStringValue(this, Constants.HOSTURL))) {
                et_change.setText(ApiServer.HostUrl);
            } else {
                et_change.setText(Utils.getStringValue(this, Constants.HOSTURL));
            }

            ItemEntity jdcWmsUat = new ItemEntity();
            jdcWmsUat.setTitle("基地仓WMS UAT环境");
            jdcWmsUat.setRemark("ServerChange");

            ItemEntity supWmsUat = new ItemEntity();
            supWmsUat.setTitle("供应商WMS UAT环境");
            supWmsUat.setRemark("ServerChange");

            dataLiset.add(jdcWmsUat);
            dataLiset.add(supWmsUat);
            adapter.setNewData(dataLiset);
        } else {
            if (TextUtils.isEmpty(Utils.getStringValue(this, Constants.HOSTURL))) {
                et_change.setText(Constants.HostUrlProduction);
            } else {
                et_change.setText(Utils.getStringValue(this, Constants.HOSTURL));
            }
//            mRecyclerView.setVisibility(View.GONE);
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
                        ApiServer.HostUrl = Constants.HostUrlProduction;
                        break;
                    case 1:
                        ApiServer.HostUrl = Constants.HOST_URL_SUP_WMS;
                        break;
                    case 2:
                        ApiServer.HostUrl = Constants.HostUrlUat;
                        break;
                    case 3:
                        ApiServer.HostUrl = Constants.HOST_URL_SUP_WMS_UAT;
                        break;
                }
                Utils.showLongToast(getApplicationContext(), "已修改为" + ((ItemEntity) adapter.getItem(position)).getTitle());
                Utils.putStringValue(ServerChangeActivity.this, Constants.HOSTURL, ApiServer.HostUrl);
                finish();
            }
        });
    }

}
