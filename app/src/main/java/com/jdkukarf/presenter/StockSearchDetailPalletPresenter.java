package com.jdkukarf.presenter;

import com.jdkukarf.view.IStockSearchDetailPalletView;

public class StockSearchDetailPalletPresenter extends BasePresenter {
    private IStockSearchDetailPalletView iStockSearchDetailPalletView;

    public StockSearchDetailPalletPresenter(IStockSearchDetailPalletView iStockSearchDetailPalletView) {
        this.iStockSearchDetailPalletView = iStockSearchDetailPalletView;

    }
}
