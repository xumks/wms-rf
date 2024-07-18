package com.jdkukarf.presenter;

import android.text.TextUtils;

import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.global.Constants;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.model.util.okgohttp.NormalObserver;
import com.jdkukarf.model.util.okgohttp.ResponseBaseBean;
import com.jdkukarf.view.ILoginView;
import com.lzy.okgo.model.HttpParams;

/**
 * Author: Jimmy Zhou
 * Date:   2018/11/12
 * Description:
 */
public class LoginPresenter extends BasePresenter {
    private String verurl = "https://kuka-jdc-update.oss-cn-hangzhou.aliyuncs.com/ver.properties";   //阿里云 配置文件的地址

    private ILoginView iLoginView;

    public LoginPresenter(ILoginView iLoginView) {
        this.iLoginView = iLoginView;
    }

    /**
     * 登录处理
     */
    public void onLogin() {


//        checkVersion();


        if (TextUtils.isEmpty(iLoginView.getPhone())) {
            iLoginView.showMsg(R.string.EnterUsername);
            return;
        }

        if (TextUtils.isEmpty(iLoginView.getPassWord())) {
            iLoginView.showMsg(R.string.EnterPassword);
            return;
        }

        iLoginView.saveHostUrl();
        HttpParams params = new HttpParams();
        params.put("username", iLoginView.getPhone());
        params.put("password", iLoginView.getPassWord());
        params.put("language", Constants.getSystemLanguage());

        HttpRequest.postStringLogin(ApiServer.login, params)
                .subscribe(new BaseObserver<String>(iLoginView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {}

                    @Override
                    protected void onSuccees(String result) {
                        WMSRF_UR_QueryLoginMessage();
                    }
                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        iLoginView.showMsg(t.getMessagesAsString());
                    }
                });

    }

    public void WMSRF_UR_QueryLoginMessage() {

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("userCode", iLoginView.getPhone());
        jsonObject.put("password", iLoginView.getPassWord());
        jsonObject.put("language", Constants.getSystemLanguage());

        HttpParams params = new HttpParams();
        params.put("data", jsonObject.toJSONString());

        HttpRequest.postStringLogin(ApiServer.WMSRF_UR_QueryLoginMessage, params)
                .subscribe(new BaseObserver<String>(iLoginView) {
                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iLoginView.saveUserInfo(body);
                        iLoginView.saveUserPhoneAndPws();
                        iLoginView.goToHome();
                        iLoginView.finish();
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        iLoginView.showMsg(t.getReturnMessage());
                    }

                });

    }

    /**
     * 检测更新
     */
    public void checkVersion() {
        ApiServer.HostUrl="";
        if(TextUtils.isEmpty(ApiServer.AutoUpdateUrl)||TextUtils.isEmpty(ApiServer.AutoUpdateVer)) {
            ApiServer.AutoUpdateUrl=Constants.AUTO_UPDATE_URL_WMS;
            ApiServer.AutoUpdateVer=Constants.AUTO_UPDATE_VER_WMS;
        }
        HttpRequest.getString(ApiServer.AutoUpdateVer)
                .subscribe(new NormalObserver<String>(iLoginView) {
                    @Override
                    protected void onSuccees(String result) {
                        boolean isAutoUpdate = iLoginView.checkAutoUpdate(result);
                        if(isAutoUpdate){
                            iLoginView.apkDownload(result);
                            return;
                        }
                        onLogin();
                    }
                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                    }
                });

    }


}
