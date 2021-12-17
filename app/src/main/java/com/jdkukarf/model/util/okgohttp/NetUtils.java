package com.jdkukarf.model.util.okgohttp;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;

public final class NetUtils {

	public static boolean isWIFI(Context context) {
		if (!isNetConnected(context)) {
			return false;
		}

		ConnectivityManager ConnMgr = (ConnectivityManager) context
				.getSystemService(Context.CONNECTIVITY_SERVICE);
		NetworkInfo info = ConnMgr.getActiveNetworkInfo();

		int type = info.getType();
		return type == ConnectivityManager.TYPE_WIFI;
	}

	/**
	 * 判断当前是否联网
	 *
	 * @return
	 */
	public static boolean isNetConnected(Context context) {
		ConnectivityManager ConnMgr = (ConnectivityManager) context
				.getSystemService(Context.CONNECTIVITY_SERVICE);
		NetworkInfo info = ConnMgr.getActiveNetworkInfo();
		if (info == null)
		{
			return false;
		}
		boolean available = info.isAvailable();
		return available;
	}
	
	private NetUtils(){}
}
