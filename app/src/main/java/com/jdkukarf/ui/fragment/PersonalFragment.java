package com.jdkukarf.ui.fragment;

import android.text.TextUtils;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.alibaba.fastjson.JSON;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.jdkukarf.R;
import com.jdkukarf.global.App;
import com.jdkukarf.global.Constants;
import com.jdkukarf.model.base.BaseFragment;
import com.jdkukarf.model.entity.DataEntity;
import com.jdkukarf.model.entity.ItemEntity;
import com.jdkukarf.model.entity.UserWareHousesEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.HomePagePresenter;
import com.jdkukarf.ui.activity.home.HomePageActivity;
import com.jdkukarf.ui.activity.login.LoginActivity;
import com.jdkukarf.ui.activity.personal.MyPwdActivity;
import com.jdkukarf.ui.activity.workbench.picking.TransfersPickingActivity;
import com.jdkukarf.widget.ListSelectDialog;
import com.tencent.bugly.beta.Beta;

import java.util.ArrayList;

import butterknife.BindView;
import butterknife.OnClick;
import cn.pedant.SweetAlert.SweetAlertDialog;

public class PersonalFragment extends BaseFragment {

    @BindView(R.id.lblName)
    TextView lblName;
    @BindView(R.id.ll_warehouse)
    LinearLayout ll_warehouse;
    @BindView(R.id.tv_warehouse_code)
    TextView tv_warehouse_code;
    @BindView(R.id.lblVer)
    TextView lblVer;

    private DataEntity dataEntity;
    private ArrayList<ItemEntity> configsList = new ArrayList<>();
    private HomePagePresenter homePagePresenter;

    @Override
    protected int initContentView() {
        return R.layout.fragment_personal;
    }

    @Override
    public void initView() {

    }

    @Override
    public void initData() {
        lblName.post(new Runnable() {
            @Override
            public void run() {
                homePagePresenter = new HomePagePresenter((HomePageActivity) getActivity());
                dataEntity = JSON.parseObject(Utils.getStringValue(getContext(), Constants.USER), DataEntity.class);
                if (!TextUtils.isEmpty(dataEntity.getUserName())) {
                    lblName.setText(dataEntity.getUserName());
                }
                if (!TextUtils.isEmpty(dataEntity.getDefaultWareHouseName())) {
                    tv_warehouse_code.setText(dataEntity.getDefaultWareHouseName());
                }
                lblVer.setText("V" + Utils.getVersionName(getContext()));

                for (UserWareHousesEntity item : dataEntity.getUserWareHouses()) {
                    configsList.add(new ItemEntity(item.getWareHouseName(), item.getWareHouseCode()));
                }
            }
        });
    }

    @Override
    protected void setListener() {

    }

    @OnClick({R.id.btnExit, R.id.layUpdate, R.id.layPassword, R.id.ll_warehouse})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.ll_warehouse://修改仓库
                showListSelectDialog();
                break;
            case R.id.layPassword://修改密码
                Utils.start_Activity(getActivity(), MyPwdActivity.class);
                break;
            case R.id.layUpdate://版本更新
                Beta.checkUpgrade();
                break;
            case R.id.btnExit://退出登录
                onExit();
                break;
            default:
                break;
        }
    }

    public void setWarehouseCode(String warehouseName) {
        tv_warehouse_code.setText(warehouseName);
    }

    public void showListSelectDialog() {
        final ListSelectDialog dialog = new ListSelectDialog(getActivity(), getString(R.string.SelectWarehouse3), configsList);
        dialog.setCanceledOnTouchOutside(false);
        dialog.setItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                homePagePresenter.getWMSRF_UR_SelectWareHouse(dataEntity.getUserCode(), configsList.get(position).getCode(),
                        dataEntity.getDefaultAreaCode());
                dialog.dismiss();
            }
        });
        dialog.show();
    }

    private void onExit() {

        new SweetAlertDialog(getContext(), SweetAlertDialog.WARNING_TYPE)
                .setTitleText(getResources()
                        .getString(R.string.logout_info))
                .setCancelText(getString(R.string.cancel))
                .setConfirmText(getString(R.string.confirm))
                .showCancelButton(true)
                .setConfirmClickListener(new SweetAlertDialog.OnSweetClickListener() {
                    @Override
                    public void onClick(final SweetAlertDialog sDialog) {
                        //清掉SP
                        Utils.putStringValue(getContext(), Constants.USER, "");
                        Utils.putBooleanValue(getContext(), Constants.RememberPwd, false);
                        Utils.putStringValue(getContext(), Constants.PASSWORD, "");
                        // Utils.putStringValue(getContext(), Constants.HOSTURL, "");
                        Utils.start_Activity(getActivity(), LoginActivity.class);
                        App.getInstance().close();
                    }
                })
                .show();

    }

}
