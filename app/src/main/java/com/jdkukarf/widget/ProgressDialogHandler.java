package com.jdkukarf.widget;

import android.content.Context;
import android.os.Handler;
import android.os.Message;

import com.jdkukarf.R;

import androidx.core.content.ContextCompat;
import cn.pedant.SweetAlert.SweetAlertDialog;


/**
 * Author: Jimmy Zhou
 * Date:   2018/11/12
 * Description:
 */
public class ProgressDialogHandler extends Handler {

    public static final int SHOW_PROGRESS_DIALOG = 1;
    public static final int DISMISS_PROGRESS_DIALOG = 0;

    private SweetAlertDialog sweetAlertDialog;

    private Context context;
    private boolean cancelable;
    private OnProgressCancleListener progressCancleListener;

    public ProgressDialogHandler(Context context) {
        this(context, false, null);
    }

    public ProgressDialogHandler(Context context, boolean cancelable, OnProgressCancleListener progressCancleListener) {
        super();
        this.context = context;
        this.cancelable = cancelable;
        this.progressCancleListener = progressCancleListener;
        initProgressDialog();
    }

    private void initProgressDialog() {
        if (sweetAlertDialog == null) {
            sweetAlertDialog = new SweetAlertDialog(context, SweetAlertDialog.PROGRESS_TYPE);
            sweetAlertDialog.getProgressHelper().setBarColor(ContextCompat.getColor(context, R.color.bar_selected));
            if (cancelable) {
                sweetAlertDialog.setCancelText(context.getResources().getString(R.string.shut));
                sweetAlertDialog.setCancelClickListener(new SweetAlertDialog.OnSweetClickListener() {
                    @Override
                    public void onClick(SweetAlertDialog sweetAlertDialog) {
                        sweetAlertDialog.cancel();
                        if (progressCancleListener != null) {
                            progressCancleListener.onCancelProgress();
                        }
                    }
                });
            }
        }
    }

    public void showProgressDialog() {
        try {
            if (sweetAlertDialog == null) {
                initProgressDialog();
            }
            if (sweetAlertDialog != null && !sweetAlertDialog.isShowing()) {
                sweetAlertDialog.show();
            }
        } catch (Exception e) {
        }
    }

    public void dismissProgressDialog() {
        try {
            if (sweetAlertDialog == null) {
                return;
            }
            if (sweetAlertDialog != null && sweetAlertDialog.isShowing()) {
                sweetAlertDialog.dismiss();
                sweetAlertDialog = null;
            }
        } catch (Exception e) {
        }
    }

    public void handleMessage(Message msg) {
        switch (msg.what) {
            case SHOW_PROGRESS_DIALOG:
                showProgressDialog();
                break;
            case DISMISS_PROGRESS_DIALOG:
                dismissProgressDialog();
                break;
        }
    }

    public interface OnProgressCancleListener {
        void onCancelProgress();
    }
}
