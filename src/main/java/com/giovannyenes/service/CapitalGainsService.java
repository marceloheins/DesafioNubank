package com.giovannyenes.service;

import com.giovannyenes.model.Operation;
import com.giovannyenes.model.OperationType;

import com.giovannyenes.model.TaxResult;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

public class CapitalGainsService {

    private static final BigDecimal TAX_RATE = new BigDecimal("0.20");
    private static final BigDecimal EXEMPTION_LIMIT = new BigDecimal("20000.00");
    private static final int MATH_SCALE = 8;
    private static final int FINAL_SCALE =2;



    private static class PortfolioState{
        BigDecimal weightedAveragePrice = BigDecimal.ZERO;
        int stockQuantity = 0;
        BigDecimal accumulatedLoss = BigDecimal.ZERO;

    }

    public List<TaxResult> calculateTaxes(List<Operation> operations){
        PortfolioState state = new PortfolioState();
        List<TaxResult> taxResults = new ArrayList<>();
    
        for (Operation op : operations){
            TaxResult result = (op.operation() == OperationType.BUY)
                ? processBuy(op, state)
                : processSell(op, state);
                taxResults.add(result);
        }
        return taxResults;
    }

   private TaxResult processBuy (Operation op, PortfolioState state){
    BigDecimal currentTotalCost = state.weightedAveragePrice.multiply(BigDecimal.valueOf(state.stockQuantity));
    BigDecimal newItemsCost = op.uniCost(). multiply(BigDecimal.valueOf(op.quantity()));

    int newTotalQuantity = state.stockQuantity + op.quantity();
    state.weightedAveragePrice = currentTotalCost.add(newItemsCost)
        .divide(BigDecimal.valueOf(newTotalQuantity), MATH_SCALE, RoundingMode.HALF_UP);
    state.stockQuantity = newTotalQuantity;

    return new TaxResult(BigDecimal.ZERO.setScale(FINAL_SCALE, RoundingMode.HALF_UP));
   }

    private TaxResult processSell(Operation op, PortfolioState state) {
        BigDecimal totalSaleValue = op.uniCost().multiply(BigDecimal.valueOf(op.quantity()));
        BigDecimal costOfSoldShares = state.weightedAveragePrice.multiply(BigDecimal.valueOf(op.quantity()));
        BigDecimal grossProfitOrLoss = totalSaleValue.subtract(costOfSoldShares);

        state.stockQuantity -= op.quantity();

        if (grossProfitOrLoss.compareTo(BigDecimal.ZERO) < 0) {
            state.accumulatedLoss = state.accumulatedLoss.add(grossProfitOrLoss.abs());
            return new TaxResult(BigDecimal.ZERO.setScale(FINAL_SCALE, RoundingMode.HALF_UP));
        }

        if (totalSaleValue.compareTo(EXEMPTION_LIMIT) <= 0) {
            BigDecimal remainingLoss = state.accumulatedLoss.subtract(grossProfitOrLoss);
            state.accumulatedLoss = remainingLoss.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : remainingLoss;
            return new TaxResult(BigDecimal.ZERO.setScale(FINAL_SCALE, RoundingMode.HALF_UP));
        }

        BigDecimal taxableGain = grossProfitOrLoss.subtract(state.accumulatedLoss);

        if (taxableGain.compareTo(BigDecimal.ZERO) <= 0) {
            state.accumulatedLoss = taxableGain.abs();
            return new TaxResult(BigDecimal.ZERO.setScale(FINAL_SCALE, RoundingMode.HALF_UP));
        }
        
        state.accumulatedLoss = BigDecimal.ZERO;
        BigDecimal tax = taxableGain.multiply(TAX_RATE);
        
        return new TaxResult(tax.setScale(FINAL_SCALE, RoundingMode.HALF_UP));
    }



}