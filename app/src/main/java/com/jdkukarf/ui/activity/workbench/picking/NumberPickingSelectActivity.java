package com.jdkukarf.ui.activity.workbench.picking;

import android.view.View;
import android.widget.TextView;

import com.alibaba.fastjson.JSON;
import com.jdkukarf.R;
import com.jdkukarf.global.Constants;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.SerialDetailRequest;
import com.jdkukarf.ui.adapter.Adapter_NumberPickingSelectListItem;

import java.util.List;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import butterknife.BindView;

/**
 * Author: Jimmy Zhou
 * Date:   2019/01/10
 * Description:序列号待拣货清单
 */
public class NumberPickingSelectActivity extends BaseActivity {

    @BindView(R.id.tv_hint)
    TextView tv_hint;
    @BindView(R.id.recyclerview)
    RecyclerView mRecyclerView;

    private GridLayoutManager layoutManager;
    private Adapter_NumberPickingSelectListItem adapter;


    @Override
    protected int initContentView() {
        return R.layout.activity_number_picking_select;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getString(R.string.SerialNumberPickingList));

        adapter = new Adapter_NumberPickingSelectListItem();
        mRecyclerView.setAdapter(adapter);
        layoutManager = new GridLayoutManager(this, 1);
//        layoutManager.setOrientation(LinearLayoutManager.HORIZONTAL);//设置左右划
        mRecyclerView.setLayoutManager(layoutManager);
    }

    @Override
    protected void initData() {
        List<SerialDetailRequest> serialDetail;
        try{
            serialDetail = JSON.parseArray(Constants.BIGDATA, SerialDetailRequest.class);
        }catch (Exception e){
            serialDetail = JSON.parseArray(JSON.parseObject(Constants.BIGDATA).getString("serialDetail"), SerialDetailRequest.class);
        }
        Constants.BIGDATA = "";
        //删除序列号空的商品
//        Iterator<SerialDetailRequest> iter = serialDetail.iterator();
//        while (iter.hasNext()) {
//            SerialDetailRequest item = iter.getWMSRF_PK_GetPick();
//            if (TextUtils.isEmpty(item.getSerialNo()) && "Y".equals(item.getIsSerial())) {
//                iter.remove();
//            }
//        }

        if (serialDetail != null && serialDetail.size()!= 0) {
            adapter.setNewData(serialDetail);
        } else {
            mRecyclerView.setVisibility(View.GONE);
            tv_hint.setVisibility(View.VISIBLE);
            tv_hint.setText(getString(R.string.NoPickingListAvailable));
        }
    }

    @Override
    protected void setListener() {
//        adapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
//            @Override
//            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
//                Bundle bundle = new Bundle();
//                bundle.putSerializable("serialDetail", (SerialDetailRequest) adapter.getItem(position));
//                setResult(RESULT_OK, new Intent().putExtras(bundle));
//                finish();
//            }
//        });
    }

}
