package com.giovannyenes;

import java.math.BigDecimal;
import java.util.List;

import com.giovannyenes.model.Operation;
import com.giovannyenes.model.OperationType;
import com.giovannyenes.model.TaxResult;
import com.giovannyenes.service.CapitalGainsService;

public class Main {
    public static void main(String[] args) {
         System.out.println("--- Exemplo 1: Compra e Venda Simples ---");
        runTest(List.of(
            new Operation(OperationType.BUY, new BigDecimal("10.00"), 10000),
            new Operation(OperationType.SELL, new BigDecimal("20.00"), 5000)
           
        ));

        System.out.println("\n--- Exemplo 2: Dedução de Prejuízo ---");
        runTest(List.of(
            new Operation(OperationType.BUY, new BigDecimal("10.00"), 10000),
            new Operation(OperationType.SELL, new BigDecimal("5.00"), 5000),
            new Operation(OperationType.SELL, new BigDecimal("20.00"), 3000)
        ));

        System.out.println("\n--- Exemplo 3: Preço Médio Ponderado ---");
        runTest(List.of(
            new Operation(OperationType.BUY, new BigDecimal("10.00"), 10000),
            new Operation(OperationType.BUY, new BigDecimal("25.00"), 5000),
            new Operation(OperationType.SELL, new BigDecimal("15.00"), 10000)
        ));
        
        System.out.println("\n--- Exemplo 4: Prejuízo Acumulado ---");
        runTest(List.of(
            new Operation(OperationType.BUY, new BigDecimal("10.00"), 10000),
            new Operation(OperationType.SELL, new BigDecimal("5.00"), 5000),
            new Operation(OperationType.SELL, new BigDecimal("15.00"), 2000),
            new Operation(OperationType.SELL, new BigDecimal("20.00"), 2000)
        ));
    }

    private static void runTest(List<Operation> operations) {
        // O serviço é instanciado aqui. Ele não guarda estado entre chamadas.
        CapitalGainsService service = new CapitalGainsService();
        List<TaxResult> results = service.calculateTaxes(operations);
        
        System.out.print("[");
        for (int i = 0; i < results.size(); i++) {
            System.out.print("{\"tax\":" + results.get(i).tax() + "}");
            if (i < results.size() - 1) {
                System.out.print(",");
            }
        }
        System.out.println("]");
    }
}