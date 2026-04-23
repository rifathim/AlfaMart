package org.sysnova.callout;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Properties;

import org.adempiere.exceptions.AdempiereException;
import org.adempiere.exceptions.DBException;
import org.compiere.model.MDocType;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Msg;
import org.sysnova.model.MDocTypeExt;
import org.sysnova.model.MInvoiceExt;
import org.sysnova.model.MInvoiceLineExt;
//2025-10-30 added by shanzida
public class InvoiceLineCalculationService {

    private static final CLogger log = CLogger.getCLogger(InvoiceLineCalculationService.class);

    /**
     * Recalculate all tax, duty, and amount fields for an invoice line.
     * This replicates the logic from CallOutInvoiceLineExt.
     */
    public void recalculate(Properties ctx, MInvoiceLineExt line) {

        if (line == null || line.getC_Invoice_ID() == 0)
            throw new AdempiereException("Invoice Line or Invoice ID missing");

        MInvoiceExt invoice = new MInvoiceExt(ctx, line.getC_Invoice_ID(), null);
        String docBaseType = invoice.getDocBaseType();

        BigDecimal qtyEntered = nvl(line.getQtyEntered());
        BigDecimal priceEntered = nvl(line.getPriceEntered());
        BigDecimal assessableValue = nvl(line.getAssessableValue());
        BigDecimal customsDuty = nvl(line.getCustomsDuty());
        BigDecimal supplementaryDuty = nvl(line.getSupplementaryDuty());
        BigDecimal regulatoryDuty = nvl(line.getRegulatoryDuty());
        BigDecimal advanceIncomeTax = nvl(line.getAdvanceIncomeTax());
        BigDecimal advanceTax = nvl(line.getAdvanceTax());
        BigDecimal rebate = nvl(line.getRebate());
        BigDecimal vatRate = nvl(line.getValueAddedTax());
//        boolean isTariff = line.isTariff();
//        boolean isExemption = line.isExemption();
        boolean isTariff = "Y".equals(line.get_ValueAsString("IsTariff"));
        boolean isExemption = "Y".equals(line.get_ValueAsString("IsExemption"));

        BigDecimal lineNetAmt = Env.ZERO;
        BigDecimal taxAmt = Env.ZERO;
        BigDecimal vatAmt = Env.ZERO;
        BigDecimal supplementaryDutyAmt = Env.ZERO;

        try {
            // ==== Local Sales ====
            if (MDocType.DOCBASETYPE_ARInvoice.equals(docBaseType)) {
                if (isExemption) vatRate = Env.ZERO;

                supplementaryDutyAmt = qtyEntered.multiply(priceEntered)
                        .multiply(supplementaryDuty)
                        .divide(Env.ONEHUNDRED, 2, RoundingMode.HALF_UP);

                vatAmt = ((qtyEntered.multiply(priceEntered)).add(supplementaryDutyAmt))
                        .multiply(vatRate)
                        .divide(Env.ONEHUNDRED, 2, RoundingMode.HALF_UP);

                lineNetAmt = qtyEntered.multiply(priceEntered);
                taxAmt = vatAmt.add(supplementaryDutyAmt);

                line.setVATAmt(vatAmt);
                line.setSupplementaryDutyAmt(supplementaryDutyAmt);
                line.setLineNetAmt(lineNetAmt);
                line.setTaxAmt(taxAmt);
                line.setLineTotalAmt(lineNetAmt.add(taxAmt));
            }

            // ==== Local Purchase ====
            else if (MDocType.DOCBASETYPE_APInvoice.equals(docBaseType)) {
                if (isExemption) vatRate = Env.ZERO;

                supplementaryDutyAmt = qtyEntered.multiply(priceEntered)
                        .multiply(supplementaryDuty)
                        .divide(Env.ONEHUNDRED, 2, RoundingMode.HALF_UP);

                vatAmt = ((qtyEntered.multiply(priceEntered)).add(supplementaryDutyAmt))
                        .multiply(vatRate)
                        .divide(Env.ONEHUNDRED, 2, RoundingMode.HALF_UP);

                lineNetAmt = qtyEntered.multiply(priceEntered);
                taxAmt = vatAmt.add(supplementaryDutyAmt);

                line.setVATAmt(vatAmt);
                line.setSupplementaryDutyAmt(supplementaryDutyAmt);
                line.setLineNetAmt(lineNetAmt);
                line.setTaxAmt(taxAmt);
                line.setLineTotalAmt(lineNetAmt.add(taxAmt));
                line.setRebateAmt(vatAmt.multiply(rebate).divide(Env.ONEHUNDRED, 2, RoundingMode.HALF_UP));
            }

            // ==== Import Purchase ====
            else if (MDocTypeExt.DOCBASETYPE_APLCInvoice.equals(docBaseType)) {
                BigDecimal customsDutyAmt = assessableValue.multiply(customsDuty).divide(Env.ONEHUNDRED, 2, RoundingMode.HALF_UP);
                BigDecimal regulatoryDutyAmt = assessableValue.multiply(regulatoryDuty).divide(Env.ONEHUNDRED, 2, RoundingMode.HALF_UP);
                BigDecimal supplementaryDutyAmt2 = (assessableValue.add(customsDutyAmt).add(regulatoryDutyAmt))
                        .multiply(supplementaryDuty).divide(Env.ONEHUNDRED, 2, RoundingMode.HALF_UP);
                BigDecimal totalVatAmt = (assessableValue.add(customsDutyAmt).add(regulatoryDutyAmt).add(supplementaryDutyAmt2))
                        .multiply(vatRate).divide(Env.ONEHUNDRED, 2, RoundingMode.HALF_UP);

                BigDecimal advanceTaxAmt = (assessableValue.add(customsDutyAmt).add(regulatoryDutyAmt)
                        .add(supplementaryDutyAmt2)).multiply(advanceTax).divide(Env.ONEHUNDRED, 2, RoundingMode.HALF_UP);
                BigDecimal advanceIncomeTaxAmt = assessableValue.multiply(advanceIncomeTax).divide(Env.ONEHUNDRED, 2, RoundingMode.HALF_UP);

                line.setCustomsDutyAmt(customsDutyAmt);
                line.setRegulatoryDutyAmt(regulatoryDutyAmt);
                line.setSupplementaryDutyAmt(supplementaryDutyAmt2);
                line.setVATAmt(totalVatAmt);
                line.setAdvanceTaxAmt(advanceTaxAmt);
                line.setAdvanceIncomeTaxAmt(advanceIncomeTaxAmt);

                BigDecimal totalTax = customsDutyAmt.add(regulatoryDutyAmt)
                        .add(supplementaryDutyAmt2).add(totalVatAmt)
                        .add(advanceTaxAmt).add(advanceIncomeTaxAmt);

                lineNetAmt = qtyEntered.multiply(priceEntered);
                line.setLineNetAmt(lineNetAmt);
                line.setTaxAmt(totalTax);
                line.setLineTotalAmt(lineNetAmt.add(totalTax));
                line.setRebateAmt(totalVatAmt.multiply(rebate).divide(Env.ONEHUNDRED, 2, RoundingMode.HALF_UP));
            }

            // Save updated amounts
            line.saveEx();

        } catch (Exception e) {
            log.severe("Error in calculation: " + e.getMessage());
            throw new AdempiereException("Error in InvoiceLineCalculationService: " + e.getMessage());
        }
    }

    private BigDecimal nvl(BigDecimal val) {
        return val == null ? Env.ZERO : val;
    }
}
