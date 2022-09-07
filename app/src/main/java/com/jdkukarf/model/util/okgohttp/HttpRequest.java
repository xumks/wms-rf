package com.jdkukarf.model.util.okgohttp;

import android.util.Log;

import com.alibaba.fastjson.JSON;
import com.jdkukarf.model.api.ApiServer;
import com.lzy.okgo.OkGo;
import com.lzy.okgo.convert.StringConvert;
import com.lzy.okgo.model.HttpParams;
import com.lzy.okgo.model.Response;
import com.lzy.okrx2.adapter.ObservableResponse;

import io.reactivex.Observable;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

/**
 * Author: Jimmy Zhou
 * Date:   2018/11/12
 * Description:
 */
public class HttpRequest {

    public static Observable<Response<String>> getString(String url, HttpParams params){
        Log.e("getStringurl",ApiServer.HostUrl + url); //请求参数打印
        Observable<Response<String>> responseObservable = null;
        try {
            responseObservable = OkGo.<String>get(ApiServer.HostUrl + url)
                    .headers("Content-Type", "application/x-www-form-urlencoded")
                    .params(params)
                    .converter(new StringConvert())
                    .adapt(new ObservableResponse<String>())
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return responseObservable;
    }

    public static Observable<Response<String>> getString(String url){
        Log.e("getStringurl",ApiServer.HostUrl + url);//请求参数打印
        Observable<Response<String>> responseObservable = null;
        try {
            responseObservable = OkGo.<String>get(ApiServer.HostUrl + url)
                    .headers("Content-Type", "application/x-www-form-urlencoded")
                    .converter(new StringConvert())
                    .adapt(new ObservableResponse<String>())
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return responseObservable;
    }

    public static Observable<Response<String>> postString(String url, JSON json){
        Log.e("postStringurl",ApiServer.HostUrl + url);
        Log.e("请求参数params",json.toString());
        HttpParams params = new HttpParams();
        params.put("data", json.toString().replaceAll("\\\\n",""));
        Observable<Response<String>> responseObservable = null;
        try {
            responseObservable = OkGo.<String>post(ApiServer.HostUrl + url)
                    .retryCount(0)//超时重试次数
                    .headers("Content-Type", "application/x-www-form-urlencoded")
                    .params(params)
                    .converter(new StringConvert())
                    .adapt(new ObservableResponse<String>())
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return responseObservable;
    }

    public static Observable<Response<String>> postStringLogin(String url, HttpParams params){
        Observable<Response<String>> responseObservable = null;
        try {
            responseObservable = OkGo.<String>post(ApiServer.HostUrl + url)
                    .retryCount(0)//超时重试次数
                    .headers("Content-Type", "application/x-www-form-urlencoded")
                    .params(params)
                    .converter(new StringConvert())
                    .adapt(new ObservableResponse<String>())
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return responseObservable;
    }

    public static Observable<Response<String>> postString(String url, Object object){
        Log.e("postStringurl",ApiServer.HostUrl + url);
        HttpParams params = new HttpParams();
        params.put("data", JSON.toJSONString(object));
        Observable<Response<String>> responseObservable = null;
        try {
            responseObservable = OkGo.<String>post(ApiServer.HostUrl + url)
                    .retryCount(0)//超时重试次数
                    .headers("Content-Type", "application/x-www-form-urlencoded")
                    .params(params)
                    .converter(new StringConvert())
                    .adapt(new ObservableResponse<String>())
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return responseObservable;
    }

    public static Observable<Response<String>> postString(String url){
        Log.e("postStringurl",ApiServer.HostUrl + url);
        Observable<Response<String>> responseObservable = null;
        try {
            responseObservable = OkGo.<String>post(ApiServer.HostUrl + url)
                    .headers("Content-Type", "application/x-www-form-urlencoded")
                    .converter(new StringConvert())
                    .adapt(new ObservableResponse<String>())
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return responseObservable;
    }

    public static Observable<Response<String>> deleteString(String url, HttpParams params){
        Observable<Response<String>> responseObservable = null;
        try {
            responseObservable = OkGo.<String>delete(ApiServer.HostUrl + url)
                    .headers("Content-Type", "application/x-www-form-urlencoded")
                    .params(params)
                    .converter(new StringConvert())
                    .adapt(new ObservableResponse<String>())
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return responseObservable;
    }

    public static Observable<Response<String>> putString(String url, HttpParams params){
        Observable<Response<String>> responseObservable = null;
        try {
            responseObservable = OkGo.<String>put(ApiServer.HostUrl + url)
                    .headers("Content-Type", "application/x-www-form-urlencoded")
                    .params(params)
                    .converter(new StringConvert())
                    .adapt(new ObservableResponse<String>())
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return responseObservable;
    }

}
