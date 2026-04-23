package org.sysnova.factories;

import java.util.ArrayList;
import java.util.List;

import org.adempiere.base.IColumnCallout;
import org.adempiere.base.IColumnCalloutFactory;
import org.sysnova.callout.CallOutOrderLandedCostExt;
import org.sysnova.callout.CalloutAnalysis;
import org.sysnova.callout.CalloutLabTest;
import org.sysnova.callout.CalloutPI;
import org.sysnova.model.MInLine;
import org.sysnova.model.MOrderLandedCostExt;
import org.sysnova.model.MProductExt;
import org.sysnova.model.MProformaInvoiceLine;
import org.sysnova.model.MReceiving;
import org.sysnova.model.MSampleRegistration;
import org.sysnova.model.MlabTestLine;

public class CalloutFactory implements IColumnCalloutFactory {

	@Override
	public IColumnCallout[] getColumnCallouts(String tableName, String columnName) {
		List<IColumnCallout> list = new ArrayList<IColumnCallout>();

		//LC
		if (tableName.equalsIgnoreCase(MProformaInvoiceLine.Table_Name)
				&& ( 
				(columnName.equalsIgnoreCase(MProformaInvoiceLine.COLUMNNAME_M_Product_ID))
				|| (columnName.equalsIgnoreCase(MProformaInvoiceLine.COLUMNNAME_Price))
				|| (columnName.equalsIgnoreCase(MProformaInvoiceLine.COLUMNNAME_QtyOrdered))
				)) {
			list.add(new CalloutPI());
		}
		if (tableName.equalsIgnoreCase(MOrderLandedCostExt.Table_Name)
				&& (columnName.equalsIgnoreCase(MOrderLandedCostExt.COLUMNNAME_Cost))) {
			list.add(new CallOutOrderLandedCostExt());
		}
		
		//QC
		if (tableName.equalsIgnoreCase(MSampleRegistration.Table_Name)
				&& (
				(columnName.equalsIgnoreCase(MSampleRegistration.COLUMNNAME_SampleType)))
				){
			list.add(new CalloutAnalysis());
		}
		if (tableName.equalsIgnoreCase(MReceiving.Table_Name)
				&& (
				(columnName.equalsIgnoreCase(MReceiving.COLUMNNAME_M_InOutLine_ID)))
				){
			list.add(new CalloutAnalysis());
		}
		if (tableName.equalsIgnoreCase(MInLine.Table_Name)
				&& (
				( columnName.equalsIgnoreCase(MInLine.COLUMNNAME_M_ProductionBatch_ID))
				&& ( columnName.equalsIgnoreCase(MInLine.COLUMNNAME_OrderNo))
				)
				){
			list.add(new CalloutAnalysis());
		}
		if (tableName.equalsIgnoreCase(MlabTestLine.Table_Name)
				&& (
				( columnName.equalsIgnoreCase(MlabTestLine.COLUMNNAME_LT_Test_Property_ID))
 				)
				){
			list.add(new CalloutLabTest());
		}
		
		if (tableName.equalsIgnoreCase(MInLine.Table_Name)) {
			if (columnName.equalsIgnoreCase(MInLine.COLUMNNAME_M_ProductionBatch_ID))
			{
				list.add(new CalloutAnalysis());
			}			
		}
		//
		
		return list != null ? list.toArray(new IColumnCallout[0]) : new IColumnCallout[0];
	}

}
