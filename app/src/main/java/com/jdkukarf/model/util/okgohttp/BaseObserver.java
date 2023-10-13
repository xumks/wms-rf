package com.jdkukarf.model.util.okgohttp;

import android.text.TextUtils;
import android.util.Log;
import android.view.View;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONException;
import com.google.zxing.common.StringUtils;
import com.jdkukarf.R;
import com.jdkukarf.global.App;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.util.okgohttp.exception.BaseException;
import com.jdkukarf.model.util.okgohttp.exception.RxErrorHandler;
import com.jdkukarf.view.IBaseNetView;
import com.jdkukarf.view.IRecyclerView;
import com.lzy.okgo.model.Response;

import io.reactivex.Observer;
import io.reactivex.disposables.Disposable;

/**
 * Author: Jimmy Zhou
 * Date:   2018/11/12
 * Description:
 */

public abstract class BaseObserver<T> implements Observer<Response<T>> {
    protected IBaseNetView mBaseNetView;
    protected RxErrorHandler rxErrorHandler = null;

    public BaseObserver(IBaseNetView mBaseNetView) {
        this.rxErrorHandler = RxErrorHandler.getInstance();
        this.mBaseNetView = mBaseNetView;
    }

    @Override
    public void onSubscribe(Disposable d) {
        onRequestStart();
    }

    @Override
    public void onNext(final Response<T> tResponse) {
        try {
            if (tResponse.body() == null) {
                mBaseNetView.showMsg(R.string.ServerErrorResponseBodyEmpty);
                return;
            }
            Log.e("response",tResponse.body().toString());//打印返回值
            ResponseBaseBean responseBaseBean = JSON.parseObject(tResponse.body().toString(), ResponseBaseBean.class);
            if (responseBaseBean.isSuccess()) {//虚拟登录
                onSuccees(responseBaseBean.getData());
                return;
            } else if (responseBaseBean.getExeFlag() == 1) {//登录获取json
                onSucceesBaseBean(tResponse.body().toString());
            } else if (responseBaseBean.getReturnCode() == 0) {//0：表示成功
                if (!TextUtils.isEmpty(responseBaseBean.getData())) {
                    onSuccees(responseBaseBean.getData());
                } else if (!TextUtils.isEmpty(responseBaseBean.getResult())) {
                    onSuccees(responseBaseBean.getResult());
                } else {
                    onSucceesBaseBean(tResponse.body().toString());
                }
            } else if (responseBaseBean.getReturnCode() == 1) {//表示业务失败
                onCodeError(responseBaseBean);
            } else if (responseBaseBean.getReturnCode() == 3) {//盘点--盘盈
                onSucceesBaseBean(tResponse.body().toString());
            } else if (responseBaseBean.getReturnCode() == 4) {//打包--扫描装载号
                onSucceesBaseBean(tResponse.body().toString());
            } else {//2：表示登录失效
                onCodeError(responseBaseBean);
            }
        } catch (Exception e) {
            if (e instanceof JSONException) {//服务器返回的不是json格式。
                ResponseBaseBean responseBaseBean = new ResponseBaseBean();
                responseBaseBean.setReturnMessage(R.string.BackendResponseNotJson+tResponse.body().toString());
                onCodeError(responseBaseBean);
            }else{
                onError(e);
            }
        }
        onRequestEnd();
    }

    protected abstract void onSucceesBaseBean(String body);

    @Override
    public void onError(Throwable e) {
        onRequestEnd();
        if (mBaseNetView.getIsNet()) {
            if (e != null) {
                e.printStackTrace();
                if (e instanceof IllegalArgumentException) {
                    ApiServer.HostUrl = mBaseNetView.getHostUrl();
                }
                if (App.isDebug) {
                    mBaseNetView.showMsg(R.string.ServerBusyPleaseRetryLater);
                    return;
                }
                BaseException baseException = rxErrorHandler.handlerError(e);
                if (!TextUtils.isEmpty(baseException.getDisplayMessage())) {
                    mBaseNetView.showMsg(baseException.getDisplayMessage());
                } else {
                    try {
                        mBaseNetView.showMsgCode(baseException.getDisplayMessageCode());
                    } catch (Exception e1) {
                        mBaseNetView.showMsg("" + baseException.getDisplayMessageCode());
                    }
                }
            }
        } else {
            if (mBaseNetView instanceof IRecyclerView) {
                try {
                    ((IRecyclerView) mBaseNetView).setSRLRefreshing(false);
                    ((IRecyclerView) mBaseNetView).setSRLVisibility(View.GONE);
                    ((IRecyclerView) mBaseNetView).setHintVisibility(View.VISIBLE);
                } catch (Exception e1) {
                }
            }
            mBaseNetView.showMsg(R.string.PleaseConnectToNetwork);
        }

    }

    @Override
    public void onComplete() {
    }

    /**
     * 返回成功
     *
     * @param result
     * @throws Exception
     */
    protected void onSuccees(String result) {
    }

    /**
     * 返回成功了,但是code错误
     *
     * @param t
     * @throws Exception
     */
    protected void onCodeError(ResponseBaseBean t) {
        if (!TextUtils.isEmpty(t.getReturnMessage())) {
            if (t.getReturnCode() == 302) { //特殊符
                mBaseNetView.toLogin(t.getReturnMessage());
            } else {
                if(!TextUtils.isEmpty(t.getErrorCode())&&!TextUtils.isEmpty(t.getPageId())){ //errorcode 不为空 且pageId不为空 用dialog弹框
                    mBaseNetView.toZSK(t.getErrorCode(),t.getReturnMessage(),t.getPageId());
                }else{ //普通的Toast弹框
                    mBaseNetView.showMsg(t.getReturnMessage());
                }

            }
        } else if (!TextUtils.isEmpty(t.getMessage())) {
            mBaseNetView.showMsg(t.getMessage());
        }
    }

    public boolean isShowProgress() {
        return true;
    }

    protected void onRequestStart() {
        if (mBaseNetView != null) {
            if (isShowProgress()) {
                mBaseNetView.showProgress();
            }
        }
    }

    protected void onRequestEnd() {
        try {
            if (mBaseNetView != null) {
                mBaseNetView.hideProgress();
            }
        } catch (Exception e) {
        }
    }

}
