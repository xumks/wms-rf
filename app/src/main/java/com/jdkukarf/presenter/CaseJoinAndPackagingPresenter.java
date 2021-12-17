package com.jdkukarf.presenter;

import com.jdkukarf.view.ICaseJoinAndPackagingView;

/**
 * Created by Jimmy on 2019/7/25.
 */

public class CaseJoinAndPackagingPresenter extends BasePresenter {

    private ICaseJoinAndPackagingView iCaseJoinAndPackagingView;

    public CaseJoinAndPackagingPresenter(ICaseJoinAndPackagingView iCaseJoinAndPackagingView) {
        this.iCaseJoinAndPackagingView = iCaseJoinAndPackagingView;
    }
}
