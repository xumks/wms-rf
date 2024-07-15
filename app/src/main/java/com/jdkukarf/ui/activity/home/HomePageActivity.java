package com.jdkukarf.ui.activity.home;

import android.content.Intent;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.View;

import com.alibaba.fastjson.JSON;
import com.jdkukarf.R;
import com.jdkukarf.global.App;
import com.jdkukarf.global.Constants;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.base.BaseNoToolBarActivity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.HomePagePresenter;
import com.jdkukarf.ui.fragment.MainFragment;
import com.jdkukarf.ui.fragment.PersonalFragment;
import com.jdkukarf.view.IHomePageView;
import com.jdkukarf.widget.CustomViewPager;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentPagerAdapter;
import androidx.viewpager.widget.ViewPager;

import butterknife.BindView;
import butterknife.OnClick;

/**
 * Author: Jimmy Zhou
 * Date:   2018/11/16
 * Description:ViewPager主页：主要功能显示界面
 */
public class HomePageActivity extends BaseNoToolBarActivity implements IHomePageView {

    @BindView(R.id.id_viewpager)
    CustomViewPager mViewPager;
    @BindView(R.id.tab_view_main)
    View tab_view_main;
    @BindView(R.id.tab_view_personal)
    View tab_view_personal;

    private FragmentPagerAdapter mAdapter;
    private List<Fragment> mFragments = new ArrayList<Fragment>();
    private int keyBackClickCount = 0;
    private HomePagePresenter homePagePresenter;


    @Override
    protected int initContentView() {
        return R.layout.activity_home_page;
    }

    @Override
    protected void initView() {
        App.getInstance().addActivity(this);
        mSwipeBackLayout.setEnableGesture(false);

        mFragments.add(new MainFragment());
        mFragments.add(new PersonalFragment());

        mAdapter = new FragmentPagerAdapter(getSupportFragmentManager()) {

            @Override
            public int getCount() {
                return mFragments.size();
            }

            @Override
            public Fragment getItem(int arg0) {
                return mFragments.get(arg0);
            }
        };

        mViewPager.setAdapter(mAdapter);
        //设置屏外加载页面数量、。
        mViewPager.setOffscreenPageLimit(2);

        mViewPager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {

            @Override
            public void onPageSelected(int position) {
                selectTab(position);
            }

            @Override
            public void onPageScrolled(int arg0, float arg1, int arg2) {
            }

            @Override
            public void onPageScrollStateChanged(int arg0) {
            }
        });

        selectTab(0);

    }

    @Override
    protected void initData() {
        if (!Utils.getVersionName(this).equals(Utils.getStringValue(this, Constants.VERSION))) {
            Utils.putStringValue(this, Constants.VERSION, Utils.getVersionName(this));
            Utils.putStringValue(this, Constants.HOSTURL, "");
        }
        saveHostUrl();
        homePagePresenter = new HomePagePresenter(this);
    }

    @Override
    protected void setListener() {

    }

    @OnClick({R.id.tab_view_main, R.id.tab_view_personal})
    void onClick(View v) {
        //根据点击的Tab切换不同的页面及设置对应的ImageButton为绿色
        switch (v.getId()) {
            case R.id.tab_view_main:
                mViewPager.setCurrentItem(0);
                break;
            case R.id.tab_view_personal:
                mViewPager.setCurrentItem(1);
                break;
        }
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            switch (keyBackClickCount++) {
                case 0:
                    Utils.showLongToast(this, getString(R.string.PressBackAgainToExit));
                    Timer timer = new Timer();
                    timer.schedule(new TimerTask() {
                        @Override
                        public void run() {
                            keyBackClickCount = 0;
                        }
                    }, 3000);
                    break;
                case 1:
//                    System.exit(0);
                    finish();
                    break;
            }
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    public void selectTab(int position) {
        resetTabBtn();
        switch (position) {
            case 0:
                tab_view_main.setSelected(true);
                break;
            case 1:
                tab_view_personal.setSelected(true);
                break;
        }
        mViewPager.setCurrentItem(position);
    }

    protected void resetTabBtn() {
        tab_view_main.setSelected(false);
        tab_view_personal.setSelected(false);
    }

    public void saveHostUrl() {
        if (!TextUtils.isEmpty(Utils.getStringValue(this, Constants.HOSTURL))) {
            ApiServer.HostUrl = Utils.getStringValue(this, Constants.HOSTURL);
        } else {
            if (App.isDebug) {
                //测试环境
                ApiServer.HostUrl = Constants.HostUrlTest;
                Utils.putStringValue(this, Constants.HOSTURL, Constants.HostUrlTest);
            } else {
                //生产环境
                ApiServer.HostUrl = Constants.HostUrlProduction;
                Utils.putStringValue(this, Constants.HOSTURL, Constants.HostUrlProduction);
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
    }

    @Override
    public void saveWareHouseName(String defaultWareHouseName, String defaultWareHouseCode, String defaultWareHouseId) {
        Map map = JSON.parseObject(Utils.getStringValue(this, Constants.USER), Map.class);
        map.put("defaultWareHouseName", defaultWareHouseName);
        map.put("defaultWareHouseCode", defaultWareHouseCode);
        map.put("defaultWareHouseId", defaultWareHouseId);
        Utils.putStringValue(this, Constants.USER, JSON.toJSONString(map));
        ((PersonalFragment) mFragments.get(1)).setWarehouseCode(defaultWareHouseName);
    }
}