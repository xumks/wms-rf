package com.jdkukarf.model.util.updateUtil;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.util.Log;

import java.io.File;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * Description:
 * User:
 * Date:
 * Time:
 */
public class UpdateManager {

    private static UpdateManager updateManager;
    private ThreadPoolExecutor threadPoolExecutor;
    private UpdateDownloadRequest request;

    private UpdateManager(){
        threadPoolExecutor = (ThreadPoolExecutor) Executors.newCachedThreadPool();
    }

    static{
        updateManager = new UpdateManager();
    }

    public static UpdateManager getInstance(){
        return updateManager;
    }

    public void startDownloads(String downloadUrl, String localPath, UpdateDownloadListener listener){
//        if(request != null){
//            return;
//        }
        Log.e("downloadUrl&&localPath",downloadUrl+"--" +
                "localPath "+localPath);
        checkLocalFilePath(localPath);
        request = new UpdateDownloadRequest(downloadUrl, localPath, listener);
        Future<?> future = threadPoolExecutor.submit(request);
    }

    /**
     * 检查文件路径是否存在
     * @param path
     */
    private void checkLocalFilePath(String path) {
        File dir = new File(path.substring(0, path.lastIndexOf("/")+1));
        if(!dir.exists()){
            dir.mkdir();
        }
        File file = new File(path);
        if(file.exists()){
            file.delete();
        }

        try {
            file.createNewFile();
        } catch (Exception e) {

        }

//        if(!file.exists()){
//            try{
//                file.createNewFile();
//            }catch (Exception e){
//
//            }
//        }else {
//            file.delete();
//        }
    }
}
