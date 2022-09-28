package com.jdkukarf.ui.adapter;

import static java.math.BigDecimal.ROUND_FLOOR;

import android.content.Context;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.widget.AppCompatSpinner;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.jdkukarf.R;
import com.jdkukarf.model.response.PackageConfigsBean;
import com.jdkukarf.model.response.QueryTaskResponse;
import com.jdkukarf.model.util.CalculateUtils;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.widget.CleanDecimalEditText;
import com.jdkukarf.widget.KeepDecimalEditText;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;

/**
 * 序列号加入适配器
 */
public class Adapter_RPInfo_Add extends BaseQuickAdapter<Object, BaseViewHolder> {
    private boolean isMin = false;
    private boolean isMax = false;
    private int currentUom = 0;//包装单位当前选中的pos
    private String[] values;//包装单位值数组
    private int decimalQuantity;
    private int currentPosition = 0;//当前显示的position

    public Adapter_RPInfo_Add(Context context) {
        super(R.layout.item_rpinfo_add);
        this.mContext = context;
    }

    @Override
    protected void convert(final BaseViewHolder helper, final Object itemObj) {
        QueryTaskResponse queryTaskResponse = (QueryTaskResponse) itemObj;
        QueryTaskResponse.TaskDetailResponseBean item = queryTaskResponse.getTaskDetailResponse().get(0);
        helper.setText(R.id.tv_replenish_good_task_id, item.getRpId());//任务id
        helper.setText(R.id.tv_commodity_code, item.getSkuCode());//商品编码
        helper.setText(R.id.tv_goods_name, item.getSkuName());//商品名称
        helper.setText(R.id.tv_shipper, item.getOwnerName());//货主名称
//        helper.setText(R.id.tv_batch_number, item.getLotNum());//批次号
//        helper.setText(R.id.tv_packing_specification, item.getCdpaFormat());//包装规格
//        helper.setText(R.id.tv_packing_unit, item.getUom());//包装单位
            helper.setText(R.id.tv_plan_replenish_good_num, CalculateUtils.keepDecimal(item.getQtyRpUom(), decimalQuantity));//计划ea数
        helper.setText(R.id.tv_source_sink_location, item.getFmLoc());//源库位
        helper.setText(R.id.tv_source_tracking_no, item.getFmId());//源跟踪号
        helper.setGone(R.id.tv_target_library, true);//目标库位
        helper.setText(R.id.tv_target_library, item.getToLoc());//目标库位
        helper.setGone(R.id.tv_target_tracking_no, true);//目标跟踪号
        helper.setText(R.id.tv_target_tracking_no, item.getToId());//目标跟踪号

        //初始化获取数据，其他可以通过滑动获取
        helper.setGone(R.id.iv_arrow_left, true);
        helper.setGone(R.id.iv_arrow_right, true);
        if (isMin) {
            helper.setGone(R.id.iv_arrow_left, false);
        }
        if (isMax) {
            helper.setGone(R.id.iv_arrow_right, false);
        }


        final List<String> uomList = new ArrayList<>();

        for (int i = 0; i < queryTaskResponse.getTaskDetailResponse().get(0).getPackageConfigs().size(); i++) {
            //初始化单位下拉框数据
            uomList.add(item.getPackageConfigs().get(i).getPackageName());
            //判断默认选中的单位
            if (item.getPackageConfigs().get(i).getPackageCode().equals(item.getUom())) {
                currentUom = i;
            }
        }

        //计划补货数
        final CleanDecimalEditText cetReplenishGoodNum = helper.getView(R.id.cet_replenish_good_num);
        //包装单位下拉框
//        final AppCompatSpinner spinner = helper.getView(R.id.spinner_packing_unit);

        //计划补货数
        values = judgeNum(item.getQtyRpUom().toString().trim(), currentUom, item.getPackageConfigs());
        cetReplenishGoodNum.setText(values[currentUom]);
//        cetReplenishGoodNum.setOnInputEditText(new KeepDecimalEditText.ICallBack() {
//            @Override
//            public void onInputEditText(String str) {
//                currentUom = spinner.getSelectedItemPosition();
//                if (!TextUtils.isEmpty(cetReplenishGoodNum.getText().toString().trim())) {
//                    Double planEa = item.getQtyRpEa();
//                    Double tempEa = CalculateUtils.stringToDouble(str) * item.getPackageConfigs().get(currentUom).getContainerValue();
//                    if (planEa < tempEa) {
//                        Utils.showLongToast(mContext.getApplicationContext(), "补货数不能大于计划补货数");
//                    } else {
//                        values = judgeNum(str, currentUom, item.getPackageConfigs());
//                    }
//                }
//            }
//        });
        cetReplenishGoodNum.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (TextUtils.isEmpty(cetReplenishGoodNum.getText().toString().trim())) {
                    Utils.showLongToast(mContext.getApplicationContext(), "请输入补货数");
                    return true;
                }
                return false;
            }
        });

        //包装单位下拉框
        ArrayAdapter<String> packageAdapter = new ArrayAdapter<String>(mContext, R.layout.layout_spinner_item, uomList);
        packageAdapter.setDropDownViewResource(R.layout.simple_spinner_dropdown_item);
//        spinner.setAdapter(packageAdapter);
//        spinner.setSelection(currentUom);
//        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
//            @Override
//            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
//                currentUom = i;
//
//                if (!TextUtils.isEmpty(cetReplenishGoodNum.getText().toString().trim())) {
//                    //判断是否输入小数
//                    boolean isInputDecimal = !mContext.getResources().getStringArray(R.array.formatCode)[3].equals(item.getFormatCode());
//                    cetReplenishGoodNum.setChangeDecimal(isInputDecimal);
//
//                    cetReplenishGoodNum.setDefaultDecimal(decimalQuantity);
//
//                    cetReplenishGoodNum.setText(values[currentUom]);
//                }
//            }
//
//            @Override
//            public void onNothingSelected(AdapterView<?> adapterView) {
//
//            }
//        });
//
        //源库位
        final EditText cetSourceSinkLocation = helper.getView(R.id.cet_source_sink_location);
        //源跟踪号
        final EditText cetSourceTrackingNo = helper.getView(R.id.cet_source_tracking_no);
        //目标库位
        final EditText cetTargetLibrary = helper.getView(R.id.cet_target_library);
        //目标跟踪号
        final EditText cetTargetTrackingNo = helper.getView(R.id.cet_target_tracking_no);

        //源库位
        cetSourceSinkLocation.requestFocus();
        cetSourceSinkLocation.setText("");
        cetSourceSinkLocation.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (!cetSourceSinkLocation.getText().toString().trim().equals(item.getFmLoc())) {
//                    showToast(R.string.input_source_sink_location_should_same);
                } else {
                    cetSourceTrackingNo.requestFocus();
                }
                return true;
            }
        });

        //源跟踪号
        cetSourceTrackingNo.setText("");
        cetSourceTrackingNo.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (!TextUtils.isEmpty(cetSourceTrackingNo.getText().toString().trim()) && !cetSourceTrackingNo.getText().toString().trim().equals(item.getFmId())) {
//                    showToast(R.string.input_source_tracking_no_should_same);
                } else {
                    cetTargetLibrary.requestFocus();
                }
                return true;
            }
        });

        //目标库位
        cetTargetLibrary.setText("");
        cetTargetLibrary.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (!cetTargetLibrary.getText().toString().trim().equals(item.getToLoc())) {
//                    showToast(R.string.input_target_library_should_same);
                } else {
                    cetTargetTrackingNo.requestFocus();
                }
                return true;
            }
        });

        //目标跟踪号
        cetTargetTrackingNo.setText("");
        cetTargetTrackingNo.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (!TextUtils.isEmpty(cetTargetTrackingNo.getText().toString().trim()) && !cetTargetTrackingNo.getText().toString().trim().equals(item.getToId())) {
//                    showToast(R.string.input_target_tracking_no_should_same);
                    return true;
                }
                return false;
            }
        });

        helper.setText(R.id.tv_page_number, (currentPosition + 1) + "/" + (queryTaskResponse.getTotalNumber() - queryTaskResponse.getCompleteNumber()));
        helper.addOnClickListener(R.id.iv_arrow_right);
        helper.addOnClickListener(R.id.iv_arrow_left);
    }

    public boolean isMin() {
        return isMin;
    }

    public void setMin(boolean min) {
        isMin = min;
    }

    public boolean isMax() {
        return isMax;
    }

    public void setMax(boolean max) {
        isMax = max;
    }

    private String[] judgeNum(String inputValue, int spinnerPos, List<PackageConfigsBean> packageConfigsBeen) {
        String[] values = new String[packageConfigsBeen.size()];
        BigDecimal inputBigDecimal = new BigDecimal(inputValue);
        BigDecimal valueEA = inputBigDecimal.multiply(BigDecimal.valueOf(packageConfigsBeen.get(spinnerPos).getContainerValue()));
        for (int pos = 0; pos < values.length; pos++) {
            values[pos] = "" + CalculateUtils.keepDecimal(Double.parseDouble(valueEA.divide(BigDecimal.valueOf(packageConfigsBeen.get(pos).getContainerValue()), decimalQuantity, ROUND_FLOOR).toString().trim()), decimalQuantity);
        }

        return values;
    }

    public interface addEditChangeListener {
        void addEditChange(int position,String num);
    }

    public int getCurrentPosition() {
        return currentPosition;
    }

    public void setCurrentPosition(int currentPosition) {
        this.currentPosition = currentPosition;
    }
}