package com.jdkukarf.model.util.updateUtil;

/**
 * Description:
 * User:
 * Date:
 * Time:
 */
public interface UpdateDownloadListener {

    void onStarted();
    void onProgressChanged(int progress, String downloadUrl);
    void onFinished(float completeSize, String downloadUrl);
    void onFailure();
}
