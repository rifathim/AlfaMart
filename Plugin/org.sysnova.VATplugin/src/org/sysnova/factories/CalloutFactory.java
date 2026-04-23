package org.sysnova.factories;

import java.util.ArrayList;
import java.util.List;

import org.adempiere.base.IColumnCallout;
import org.adempiere.base.IColumnCalloutFactory;
import org.compiere.model.MInventoryLine;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MMovement;
import org.compiere.model.MProduct;
import org.sysnova.callout.CallOutInvoiceExt;
import org.sysnova.callout.CallOutInvoiceLineExt;
import org.sysnova.callout.CallOutMInventoryLineExt;
import org.sysnova.callout.CallOutMovementExt;
import org.sysnova.callout.CallOutMovementLineExt;
import org.sysnova.callout.CallOutPaymentInovice;
import org.sysnova.callout.CallOutPaymentInoviceLine;
import org.sysnova.callout.CallOutProductExt;
import org.sysnova.callout.CalloutVDS;
import org.sysnova.model.MInventoryLineExt;
import org.sysnova.model.MInvoiceLineExt;
import org.sysnova.model.MMovementLineExt;
import org.sysnova.model.MPaymentInovice;
import org.sysnova.model.MPaymentInoviceLine;
import org.sysnova.model.MProductExt;
import org.sysnova.model.X_T_VDSLine;
import org.sysnova.model.MInvoiceExt;

public class CalloutFactory implements IColumnCalloutFactory {

	@Override
	public IColumnCallout[] getColumnCallouts(String tableName, String columnName) {
		List<IColumnCallout> list = new ArrayList<IColumnCallout>();

		if (tableName.equalsIgnoreCase(MProductExt.Table_Name)
				&& ( 
				(columnName.equalsIgnoreCase(MProductExt.COLUMNNAME_M_Product_Category_ID))
				|| (columnName.equalsIgnoreCase(MProductExt.COLUMNNAME_CustomsTariffNumber_ID))
				)) {
			list.add(new CallOutProductExt());
		}
		if (tableName.equalsIgnoreCase(MInvoiceLineExt.Table_Name)
				&& ( 
				(columnName.equalsIgnoreCase(MInvoiceLine.COLUMNNAME_M_Product_ID))
				|| (columnName.equalsIgnoreCase(MInvoiceLine.COLUMNNAME_PriceEntered)) 
				|| (columnName.equalsIgnoreCase(MInvoiceLine.COLUMNNAME_QtyEntered))
				|| (columnName.equalsIgnoreCase(MInvoiceLineExt.COLUMNNAME_ValueAddedTax))
				|| (columnName.equalsIgnoreCase(MInvoiceLineExt.COLUMNNAME_IsExemption))
				|| (columnName.equalsIgnoreCase(MInvoiceLineExt.COLUMNNAME_IsTariff))
				|| (columnName.equalsIgnoreCase(MInvoiceLineExt.COLUMNNAME_AssessableValue))
				|| (columnName.equalsIgnoreCase(MInvoiceLineExt.COLUMNNAME_CustomsDuty))
				|| (columnName.equalsIgnoreCase(MInvoiceLineExt.COLUMNNAME_RegulatoryDuty))
				|| (columnName.equalsIgnoreCase(MInvoiceLineExt.COLUMNNAME_SupplementaryDuty))
				|| (columnName.equalsIgnoreCase(MInvoiceLineExt.COLUMNNAME_AdvanceIncomeTax))
				|| (columnName.equalsIgnoreCase(MInvoiceLineExt.COLUMNNAME_AdvanceTax))
				|| (columnName.equalsIgnoreCase(MInvoiceLineExt.COLUMNNAME_Rebate))
				)) {
			list.add(new CallOutInvoiceLineExt());
		}
		if (tableName.equalsIgnoreCase(MPaymentInoviceLine.Table_Name)) {
			list.add(new CallOutPaymentInoviceLine());
		}
		if (tableName.equalsIgnoreCase(MPaymentInovice.Table_Name)) {
			list.add(new CallOutPaymentInovice());
		}
		
		if (tableName.equalsIgnoreCase(MMovementLineExt.Table_Name)
				&& ( 
				(columnName.equalsIgnoreCase(MMovementLineExt.COLUMNNAME_M_Product_ID))
				|| (columnName.equalsIgnoreCase(MMovementLineExt.COLUMNNAME_M_Locator_ID))
				)) {
			list.add(new CallOutMovementLineExt());
		}
		
		if (tableName.equalsIgnoreCase(MInventoryLineExt.Table_Name)
				&& ( 
				(columnName.equalsIgnoreCase(MInventoryLineExt.COLUMNNAME_M_Product_ID))
				)) {
			list.add(new CallOutMInventoryLineExt());
		}
		
		if (tableName.equalsIgnoreCase(X_T_VDSLine.Table_Name)
				&& ( 
				(columnName.equalsIgnoreCase(X_T_VDSLine.COLUMNNAME_C_Invoice_ID))
				)) {
			list.add(new CalloutVDS());
		}
		//2024-12-10 added by shanzida
		if ((tableName.equalsIgnoreCase(MInvoiceExt.Table_Name)) && 
				((columnName.equalsIgnoreCase(MInvoiceExt.COLUMNNAME_Note_Ref_Invoice_ID)))) {
			list.add(new CallOutInvoiceExt());
		}//
		
		if ((tableName.equalsIgnoreCase(MMovement.Table_Name)) && 
				((columnName.equalsIgnoreCase(MMovement.COLUMNNAME_M_Warehouse_ID)))) {
			list.add(new CallOutMovementExt());
		}//

		return list != null ? list.toArray(new IColumnCallout[0]) : new IColumnCallout[0];
	}

}
