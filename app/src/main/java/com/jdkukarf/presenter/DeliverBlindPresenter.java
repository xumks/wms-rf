package com.jdkukarf.presenter;

import android.text.TextUtils;

import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.view.IDeliverBlindView;

/**
 * Created by Jimmy on 2019/3/28.
 */

public class DeliverBlindPresenter extends BasePresenter {

    private IDeliverBlindView iDeliverBlindView;

    public DeliverBlindPresenter(IDeliverBlindView iDeliverBlindView) {
        this.iDeliverBlindView = iDeliverBlindView;
    }

    public void getRfCreateBlindShips() {

        if(TextUtils.isEmpty(iDeliverBlindView.getSoType())){
            iDeliverBlindView.showMsg(R.string.UpperCamelCase);
            iDeliverBlindView.playErrorSoundPool();
            return;
        }

        if("AO".equals(iDeliverBlindView.getSoType() ) && TextUtils.isEmpty(iDeliverBlindView.getDefCombobox1())){
            iDeliverBlindView.showMsg(R.string.OutboundTransferMustSelectDocumentType);
            iDeliverBlindView.playErrorSoundPool();
            return;
        }

        if("AO".equals(iDeliverBlindView.getSoType() ) && TextUtils.isEmpty(iDeliverBlindView.getDef1())){
            iDeliverBlindView.showMsg(R.string.OutboundTransferMustSelectDestinationWarehouse);
            iDeliverBlindView.playErrorSoundPool();
            return;
        }

        if("OO".equals(iDeliverBlindView.getSoType() ) && TextUtils.isEmpty(iDeliverBlindView.getDefCombobox1())){
            iDeliverBlindView.showMsg(R.string.MiscellaneousIssueMustSelectDocumentType);
            iDeliverBlindView.playErrorSoundPool();
            return;
        }

        if("OO".equals(iDeliverBlindView.getSoType() ) && TextUtils.isEmpty(iDeliverBlindView.getDefCombobox2())){
            iDeliverBlindView.showMsg(R.string.MiscellaneousIssuanceMustSelectHandlingDepartment);
            iDeliverBlindView.playErrorSoundPool();
            return;
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("soType", iDeliverBlindView.getSoType()); //订单类型
        jsonObject.put("def3", ""); //调入货主
        jsonObject.put("def1", iDeliverBlindView.getDef1()); //调入仓库
        jsonObject.put("vehicleNo", iDeliverBlindView.getVehicleNo()); //车牌号
        jsonObject.put("defCombobox1", iDeliverBlindView.getDefCombobox1().split("/")[0]); //单据类型
        jsonObject.put("defCombobox2", iDeliverBlindView.getDefCombobox2().split("/")[0]); //经手部门
        jsonObject.put("defCombobox3", iDeliverBlindView.getDefCombobox3().split("/")[0]); //项目

        iDeliverBlindView.startDeliverBlindDetail(jsonObject.toJSONString().trim());
    }
}
